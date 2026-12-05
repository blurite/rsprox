package net.rsprox.observer.nativeclient.internal

import com.github.icedland.iced.x86.Instruction
import com.github.icedland.iced.x86.Mnemonic
import com.github.icedland.iced.x86.OpKind

/** Queries verify raw-byte matches against decoded instruction boundaries. */
internal class MacX64Code(
    val image: MacNativeImage,
) {
    data class Site(
        val body: List<Instruction>,
        val index: Int,
    )

    private val decoded = HashMap<Long, List<Instruction>>()

    fun body(address: Long): List<Instruction> {
        val index = image.starts.binarySearch(address).let { if (it >= 0) it else -it - 2 }
        require(index in 0 until image.starts.lastIndex)
        val start = image.starts[index]
        return decoded.getOrPut(start) { image.function(start) }
    }

    fun initializer(): Long {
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
                    isInitializer(body(address))
            }
        return candidates.singleOrNull()
            ?: error("Cannot uniquely identify macOS native ISAAC initialization (${candidates.size} candidates).")
    }

    fun callsTo(target: Long): List<Site> {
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

    fun references(target: Long): List<Site> {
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

    fun vtables(method: Long): Set<Long> =
        image.constants
            .flatMap { section ->
                (section.offset until section.offset + section.size - Long.SIZE_BYTES step Long.SIZE_BYTES)
                    .filter { image.buffer.getLong(it) == method }
                    .mapNotNull { slot ->
                        var first = slot
                        while (first >= section.offset + 16 &&
                            (image.buffer.getLong(first - 16) != 0L || image.buffer.getLong(first - 8) != 0L)
                        ) {
                            first -= Long.SIZE_BYTES
                        }
                        if (first < section.offset + 16) null else section.address + first - section.offset
                    }
            }.toSet()

    private fun isInitializer(function: List<Instruction>): Boolean {
        val shifts =
            function
                .filter {
                    it.mnemonic in setOf(Mnemonic.SHL, Mnemonic.SHR) && it.op1Kind == OpKind.IMMEDIATE8
                }.map { it.mnemonic to it.getImmediate(1).toInt() }
                .toSet()
        val constants =
            function
                .filter {
                    it.mnemonic == Mnemonic.MOV && it.op1Kind in IMMEDIATES
                }.map { it.getImmediate(1).toInt() }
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
        val IMMEDIATES =
            setOf(
                OpKind.IMMEDIATE8,
                OpKind.IMMEDIATE8TO64,
                OpKind.IMMEDIATE32,
                OpKind.IMMEDIATE32TO64,
                OpKind.IMMEDIATE64,
            )

        // The native compiler folds four unseeded ISAAC scrambles into these eight words.
        val PREMIXED_WORDS =
            setOf(
                0x1367df5a,
                -0x6a26ffa7,
                -0x3ce9c1b5,
                0x0f421ad8,
                -0x26d5b588,
                -0x5ae5c3b7,
                -0x3b1015e5,
                0x30609119,
            )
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
