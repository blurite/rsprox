package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Instruction
import com.github.icedland.iced.x86.MemorySize
import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind
import com.github.icedland.iced.x86.Register
import net.rsprox.observer.analyzeClientLayout
import net.rsprox.observer.nativeclient.internal.MacX64Code.Site
import java.nio.file.Path

internal data class MacOsrsLayout(
    val roots: List<Long>,
    val ownerOffset: Long,
    val ownerVtable: Long,
    val connectionOffset: Long,
    val stateOffset: Long,
)

/** Resolves the connection through verified ISAAC calls and its compiled owner, without build offsets. */
@JvmOverloads
internal fun locateMacOsrs(
    path: Path,
    architecture: MacNativeArchitecture? = null,
): MacOsrsLayout = analyzeClientLayout { MacOsrsAnalyzer(MacNativeImage(path, architecture)).locate() }

private class MacOsrsAnalyzer(
    private val image: MacNativeImage,
) {
    private val code = MacX64Code(image)

    fun locate(): MacOsrsLayout {
        val initializer = code.initializer()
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

    private fun body(address: Long): List<Instruction> = code.body(address)

    private fun callsTo(target: Long): List<Site> = code.callsTo(target)

    private fun references(target: Long): List<Site> = code.references(target)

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
    }
}
