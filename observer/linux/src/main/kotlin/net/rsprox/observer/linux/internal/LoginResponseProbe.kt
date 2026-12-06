package net.rsprox.observer.linux.internal

/** Only the greeting and login control bytes are parsed while a native read is held. */
internal class LoginResponseProbe {
    private var greeting = 9
    private var skip = 0
    private var lengthBytes = 0
    private var length = 0
    private var done = false

    fun accepts(bytes: ByteArray): Boolean {
        for (byte in bytes) {
            val value = byte.toInt() and 255
            if (done) return false
            when {
                greeting > 0 -> {
                    if (greeting == 9 && value != 0) done = true
                    greeting--
                }
                skip > 0 -> skip--
                lengthBytes > 0 -> {
                    length = (length shl 8) or value
                    if (--lengthBytes == 0) skip = length
                }
                value in setOf(2, 15, 64) -> {
                    done = true
                    return true
                }
                value == 69 -> {
                    lengthBytes = 2
                    length = 0
                }
                value == 61 -> skip = 1
                else -> done = true
            }
        }
        return false
    }
}
