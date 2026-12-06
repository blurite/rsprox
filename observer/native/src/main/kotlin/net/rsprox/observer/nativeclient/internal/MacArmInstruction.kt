package net.rsprox.observer.nativeclient.internal

/** Decodes pointer-relevant ARM64 operations. Other data operations invalidate their destinations. */
internal class MacArmInstruction(
    val ip: Long,
    val word: Int,
) {
    enum class Kind {
        OTHER,
        PAGE,
        ADDRESS,
        MOVE,
        WIDE,
        ADD,
        LOAD,
        STORE,
        CALL,
        JUMP,
        CONDITIONAL,
        INDIRECT,
        RETURN,
        STOP,
    }

    val destination = word and 31
    val source = word ushr 5 and 31
    val second = word ushr 16 and 31
    val wide: Boolean get() = word < 0
    val pair: Boolean get() = word and 0x3a000000 == 0x28000000
    val vector: Boolean get() = word and 0x04000000 != 0
    private val memoryLoad: Boolean get() = if (vector) word and 0x00400000 != 0 else word ushr 22 and 3 != 0
    val secondDestination: Int get() = word ushr 10 and 31
    val memoryIndex: Int? get() = if (word and 0x3b200c00 == 0x38200800) second else null
    val memoryShift: Int get() = if (word and 0x1000 != 0) word ushr 30 else 0
    val signedIndex: Boolean get() = word ushr 13 and 7 == 6
    val index32: Boolean get() = word ushr 13 and 7 in setOf(2, 6)
    val writesBack: Boolean get() =
        if (pair) {
            word ushr 23 and 3 in setOf(1, 3)
        } else {
            word and 0x3b200000 == 0x38000000 &&
                word ushr 10 and 3 in setOf(1, 3)
        }
    val postIndex: Boolean get() = if (pair) word ushr 23 and 3 == 1 else word ushr 10 and 3 == 1
    val memorySize: Int get() =
        if (pair) {
            if (vector) {
                4 shl (word ushr 30 and 3)
            } else if (word < 0) {
                8
            } else {
                4
            }
        } else if (vector && word ushr 22 and 2 != 0) {
            16
        } else {
            1 shl (word ushr 30)
        }
    val displacement: Long get() =
        when {
            word and 0x3ffffc00 == 0x38bfc000 -> 0 // LDAPR/LDAPRB/LDAPRH have an unoffset base register.
            pair -> signed((word ushr 15 and 127).toLong(), 7) * memorySize
            word and 0x3b000000 == 0x39000000 -> (word ushr 10 and 4095).toLong() * memorySize
            memoryIndex != null -> 0
            else -> signed((word ushr 12 and 511).toLong(), 9)
        }
    val moveShift: Int get() = (word ushr 21 and 3) * 16
    val moveImmediate: Long get() = (word ushr 5 and 65535).toLong() shl moveShift
    val moveOperation: Int get() = word ushr 29 and 3
    val arithmeticImmediate: Long? get() =
        if (word and 0x1f000000 == 0x11000000) {
            (word ushr 10 and 4095).toLong() shl if (word and 0x00400000 != 0) 12 else 0
        } else {
            null
        }
    val subtract: Boolean get() = word and 0x40000000 != 0
    val arithmeticShift: Int get() = word ushr 10 and 63
    val arithmeticShiftKind: Int get() = word ushr 22 and 3
    val destinationIsStack: Boolean get() = destination == 31 && kind == Kind.ADD && word and 0x20000000 == 0
    val target: Long? get() =
        when {
            word and 0x7c000000 == 0x14000000 -> ip + signed((word and 0x03ffffff).toLong(), 26) * 4
            word and 0xff000010.toInt() == 0x54000000 || word and 0x7e000000 == 0x34000000 ->
                ip +
                    signed((word ushr 5 and 0x7ffff).toLong(), 19) * 4
            word and 0x7e000000 == 0x36000000 -> ip + signed((word ushr 5 and 0x3fff).toLong(), 14) * 4
            word and 0x9f000000.toInt() == 0x10000000 -> ip + addressDelta
            word and 0x9f000000.toInt() == 0x90000000.toInt() -> (ip and -4096L) + (addressDelta shl 12)
            else -> null
        }
    private val addressDelta: Long get() =
        signed(
            ((word ushr 5 and 0x7ffff).toLong() shl 2) or (word ushr 29 and 3).toLong(),
            21,
        )
    val kind: Kind get() =
        when {
            word and 0x7c000000 == 0x14000000 -> if (word < 0) Kind.CALL else Kind.JUMP
            word and 0xfffffc1f.toInt() == 0xd63f0000.toInt() -> Kind.CALL
            word and 0xfffffc1f.toInt() == 0xd65f0000.toInt() -> Kind.RETURN
            word and 0xfffffc1f.toInt() == 0xd61f0000.toInt() -> Kind.INDIRECT
            word and 0xff000010.toInt() == 0x54000000 ||
                word and 0x7e000000 == 0x34000000 ||
                word and 0x7e000000 == 0x36000000 -> Kind.CONDITIONAL
            word and 0xffe00000.toInt() in
                setOf(
                    0xd4200000.toInt(),
                    0xd4000000.toInt(),
                ) ||
                word ushr 16 == 0 -> Kind.STOP
            word and 0x9f000000.toInt() == 0x90000000.toInt() -> Kind.PAGE
            word and 0x9f000000.toInt() == 0x10000000 -> Kind.ADDRESS
            word and 0x7fe0ffe0 == 0x2a0003e0 -> Kind.MOVE
            word and 0x1f800000 == 0x12800000 -> Kind.WIDE
            word and 0x1f000000 == 0x11000000 || word and 0x1f200000 == 0x0b000000 -> Kind.ADD
            pair -> if (word and 0x00400000 != 0) Kind.LOAD else Kind.STORE
            word and 0x3ffffc00 == 0x38bfc000 -> Kind.LOAD
            word and 0x3b200c00 == 0x38200000 -> Kind.OTHER // LSE read-modify-write, not an ordinary pointer load.
            word and 0x3b000000 == 0x39000000 || word and 0x3b000000 == 0x38000000 ->
                if (memoryLoad) Kind.LOAD else Kind.STORE
            else -> Kind.OTHER
        }

    fun writes(register: Int): Boolean {
        if (writesBack && source == register) return true
        return when (kind) {
            Kind.LOAD -> !vector && register != 31 && (destination == register || pair && secondDestination == register)
            Kind.STORE, Kind.JUMP, Kind.CONDITIONAL, Kind.INDIRECT, Kind.RETURN, Kind.STOP -> false
            Kind.CALL -> register in 0..18 || register == 30
            Kind.PAGE, Kind.ADDRESS, Kind.MOVE, Kind.WIDE, Kind.ADD ->
                if (destinationIsStack) {
                    register == 31
                } else {
                    destination !=
                        31 &&
                        destination == register
                }
            Kind.OTHER -> {
                val category = word ushr 25 and 15
                when {
                    category in setOf(5, 8, 9, 13) -> destination != 31 && destination == register
                    word and 0x3f000000 == 0x08000000 ->
                        register in setOf(destination, destination + 1, second, second + 1, secondDestination) &&
                            register != 31
                    word and 0x3b200c00 == 0x38200000 -> destination != 31 && destination == register
                    word and 0xbf20fc00.toInt() in setOf(0x0e003c00, 0x0e002c00) || convertsToGeneral ->
                        destination !=
                            31 &&
                            destination == register
                    word and 0xff000000.toInt() == 0xd5000000.toInt() -> destination != 31 && destination == register
                    category in setOf(7, 15) -> false
                    else -> true // Unclassified operations cannot leave a guessed live pointer behind.
                }
            }
        }
    }

    private val convertsToGeneral: Boolean get() {
        // Integer/FP conversions and FMOV to a GPR; ordinary scalar FP arithmetic writes vector registers.
        val conversion = word and 0x5f20fc00 == 0x1e200000 || word and 0x5f200000 == 0x1e000000
        val operation = word ushr 16 and 7
        return conversion && operation != 2 && operation != 3 && operation != 7
    }

    private fun signed(
        value: Long,
        bits: Int,
    ): Long = value shl (64 - bits) shr (64 - bits)
}
