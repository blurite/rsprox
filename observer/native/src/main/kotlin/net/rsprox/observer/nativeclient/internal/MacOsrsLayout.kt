package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Instruction
import com.github.icedland.iced.x86.MemorySize
import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind
import com.github.icedland.iced.x86.Register
import java.nio.file.Path

internal data class MacOsrsLayout(
    val roots: List<Long>,
    val ownerOffset: Long,
    val ownerVtable: Long,
    val connectionOffset: Long,
    val stateOffset: Long,
)

/** Resolves the connection through verified ISAAC calls and its compiled owner, without build offsets. */
internal fun locateMacOsrs(path: Path): MacOsrsLayout = MacOsrsAnalyzer(MacNativeImage(path)).locate()

private class MacOsrsAnalyzer(
    private val image: MacNativeImage,
) {
    private data class Site(
        val body: List<Instruction>,
        val index: Int,
    )

    private val decoded = HashMap<Long, List<Instruction>>()

    fun locate(): MacOsrsLayout {
        val candidates =
            image.starts.dropLast(1).filter { address ->
                val index = image.starts.binarySearch(address)
                val begin = image.text.offset + (address - image.text.address).toInt()
                val end = begin + (image.starts[index + 1] - address).toInt()
                (begin until end - 2).any { offset ->
                    image.bytes[offset] == 0xc1.toByte() &&
                        image.bytes[offset + 1].toInt() and 0xf8 == 0xe0 &&
                        image.bytes[offset + 2] == 11.toByte()
                } &&
                    initializer(body(address))
            }
        val initializer =
            candidates.singleOrNull()
                ?: error("Cannot uniquely identify macOS native ISAAC initialization (${candidates.size} candidates).")
        val calls = callsTo(initializer)
        val pairs =
            calls
                .mapNotNull { site ->
                    assignment(site, Register.RDI, 14)
                        ?.takeIf { it.mnemonic == Mnemonic.LEA && it.op1Kind == OpKind.MEMORY }
                        ?.takeIf { it.memoryIndex == Register.NONE && it.memoryDisplacement64 > 0 }
                        ?.let { Triple(site.body.first().ip, it.memoryBase, it.memoryDisplacement64) }
                }.groupBy { it.first to it.second }
                .values
                .mapNotNull { group ->
                    val offsets = group.map { it.third }
                    if (offsets.size == 2 &&
                        offsets.max() - offsets.min() == STATE_BYTES
                    ) {
                        group.first().first to offsets.min()
                    } else {
                        null
                    }
                }.distinct()
        val (constructor, state) =
            pairs.singleOrNull()
                ?: error("Cannot uniquely identify the native cipher pair owner.")
        val guards =
            (listOf(body(constructor)) + callsTo(constructor).map { it.body })
                .flatMap { function ->
                    function
                        .take(24)
                        .filter { instruction ->
                            instruction.mnemonic == Mnemonic.CMP &&
                                instruction.op0Kind == OpKind.MEMORY &&
                                instruction.memorySize == MemorySize.UINT64 &&
                                instruction.memoryBase == Register.RDI &&
                                instruction.memoryIndex == Register.NONE &&
                                instruction.memoryDisplacement64 > 0 &&
                                instruction.op1Kind in IMMEDIATES &&
                                instruction.getImmediate(1) == 0L
                        }.map { function.first().ip to it.memoryDisplacement64 }
                }.distinct()
        val (handler, connection) = guards.singleOrNull() ?: error("Cannot uniquely identify the game connection slot.")
        val handlers = callsTo(handler).map { it.body.first().ip }.toSet() + handler
        val vtables =
            image.constants
                .flatMap { section ->
                    (section.offset until section.offset + section.size - Long.SIZE_BYTES step Long.SIZE_BYTES)
                        .filter { image.buffer.getLong(it) in handlers }
                        .map { slot ->
                            var first = slot
                            while (first >= section.offset + 16 &&
                                (image.buffer.getLong(first - 16) != 0L || image.buffer.getLong(first - 8) != 0L)
                            ) {
                                first -= Long.SIZE_BYTES
                            }
                            require(first >= section.offset + 16) { "Missing native owner vtable header." }
                            section.address + first - section.offset
                        }
                }.distinct()
        val vtable = vtables.singleOrNull() ?: error("Cannot uniquely identify the game connection vtable.")
        val parents =
            references(vtable)
                .filter { it.body[it.index].mnemonic == Mnemonic.LEA }
                .flatMap { site ->
                    callsTo(site.body.first().ip).mapNotNull { call ->
                        argumentOffset(call)?.let { call.body.first().ip to it }
                    }
                }.distinct()
        val roots =
            parents
                .flatMap { (gameConstructor, offset) ->
                    callsTo(gameConstructor).flatMap { call ->
                        call.body
                            .drop(call.index + 1)
                            .take(5)
                            .filter { instruction ->
                                instruction.mnemonic == Mnemonic.MOV &&
                                    instruction.op0Kind == OpKind.MEMORY &&
                                    instruction.isIPRelativeMemoryOperand &&
                                    instruction.op1Kind == OpKind.REGISTER
                            }.groupBy { it.op1Register }
                            .values
                            .filter { it.size in 1..2 }
                            .map { instructions ->
                                offset to instructions.map { it.ipRelativeMemoryAddress() - image.base }
                            }
                    }
                }.distinct()
        val (ownerOffset, rootSlots) = roots.singleOrNull() ?: error("Cannot uniquely identify the native game roots.")
        return MacOsrsLayout(rootSlots, ownerOffset, vtable - image.base, connection, state)
    }

    private fun body(address: Long): List<Instruction> = decoded.getOrPut(address) { image.function(address) }

    private fun callsTo(target: Long): List<Site> {
        val result = ArrayList<Site>()
        val begin = image.text.offset
        for (offset in begin until begin + image.text.size - 4) {
            if (image.bytes[offset] != 0xe8.toByte()) continue
            val address = image.text.address + offset - begin
            if (address + 5 + image.buffer.getInt(offset + 1) != target) continue
            val function = body(address)
            val index =
                function.indexOfFirst {
                    it.ip == address &&
                        it.mnemonic == Mnemonic.CALL &&
                        it.op0Kind == OpKind.NEAR_BRANCH64 &&
                        it.nearBranchTarget == target
                }
            if (index >= 0) result += Site(function, index)
        }
        return result
    }

    private fun references(target: Long): List<Site> {
        val result = ArrayList<Site>()
        val begin = image.text.offset
        for (offset in begin until begin + image.text.size - 6) {
            if (image.bytes[offset].toInt() and 255 !in setOf(0x8b, 0x8d, 0x89) ||
                image.bytes[offset + 1].toInt() and 0xc7 != 5
            ) {
                continue
            }
            val address = image.text.address + offset - begin
            if (address + 6 + image.buffer.getInt(offset + 2) != target) continue
            val function = body(address)
            val index =
                function.indexOfFirst {
                    address >= it.ip &&
                        address < it.nextIP &&
                        it.isIPRelativeMemoryOperand &&
                        it.ipRelativeMemoryAddress() == target
                }
            if (index >= 0) result += Site(function, index)
        }
        return result.distinct()
    }

    private fun assignment(
        site: Site,
        register: Int,
        distance: Int = 12,
    ): Instruction? =
        site.body.subList(maxOf(0, site.index - distance), site.index).lastOrNull {
            it.op0Kind == OpKind.REGISTER && it.op0Register == register && it.mnemonic !in READ_ONLY
        }

    private fun argumentOffset(site: Site): Long? {
        var instruction = assignment(site, Register.RDI) ?: return null
        if (instruction.mnemonic == Mnemonic.MOV && instruction.op1Kind == OpKind.REGISTER) {
            instruction = assignment(site, instruction.op1Register) ?: return null
        }
        return instruction
            .takeIf {
                it.mnemonic == Mnemonic.LEA &&
                    it.op1Kind == OpKind.MEMORY &&
                    it.memoryIndex == Register.NONE &&
                    !it.isIPRelativeMemoryOperand &&
                    it.memoryDisplacement64 > 0
            }?.memoryDisplacement64
    }

    private fun initializer(function: List<Instruction>): Boolean {
        val shifts =
            function
                .filter {
                    it.mnemonic in setOf(Mnemonic.SHL, Mnemonic.SHR) &&
                        it.op1Kind == OpKind.IMMEDIATE8
                }.map { it.mnemonic to it.getImmediate(1).toInt() }
                .toSet()
        val constants =
            function
                .filter { it.mnemonic == Mnemonic.MOV && it.op1Kind in IMMEDIATES }
                .map { it.getImmediate(1).toInt() }
                .toSet()
        return shifts.containsAll(INITIALIZATION_SHIFTS) &&
            constants.containsAll(PREMIXED_WORDS) &&
            function.any {
                it.mnemonic == Mnemonic.MOV &&
                    it.op0Kind == OpKind.MEMORY &&
                    it.op1Kind in IMMEDIATES &&
                    it.getImmediate(1) == 256L
            }
    }

    private companion object {
        const val STATE_BYTES = 0x810L
        val IMMEDIATES =
            setOf(
                OpKind.IMMEDIATE8,
                OpKind.IMMEDIATE8TO64,
                OpKind.IMMEDIATE32,
                OpKind.IMMEDIATE32TO64,
                OpKind.IMMEDIATE64,
            )
        val READ_ONLY = setOf(Mnemonic.CMP, Mnemonic.TEST, Mnemonic.PUSH)

        // Four unseeded ISAAC scrambles are folded into these eight words by the native compiler.
        val PREMIXED_WORDS =
            setOf(0x1367df5a, -0x6a26ffa7, -0x3ce9c1b5, 0x0f421ad8, -0x26d5b588, -0x5ae5c3b7, -0x3b1015e5, 0x30609119)
        val INITIALIZATION_SHIFTS =
            setOf(
                Mnemonic.SHL to 11,
                Mnemonic.SHR to 2,
                Mnemonic.SHL to 8,
                Mnemonic.SHR to 16,
                Mnemonic.SHL to 10,
                Mnemonic.SHR to 4,
                Mnemonic.SHR to 9,
            )
    }
}
