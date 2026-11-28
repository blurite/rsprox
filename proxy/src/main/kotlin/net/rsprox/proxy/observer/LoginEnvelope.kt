package net.rsprox.proxy.observer

/** Login control records are clear; the RSA block is never decrypted or retained in recordings. */
internal data class LoginEnvelope(
    val gameOffset: Int,
    val metadataOffset: Int,
    val tokenValues: Int,
    val reconnect: Boolean,
) {
    companion object {
        fun parse(bytes: ByteArray): LoginEnvelope? {
            if (bytes.size < 10) return null
            require(bytes[0].toInt() == 0)
            var position = 9
            var tokens = 0
            while (position < bytes.size) {
                when (val response = bytes[position].toInt() and 255) {
                    61 -> {
                        require(tokens == 0) { "Login retried after cipher consumption." }
                        if (bytes.size < position + 2) return null
                        position += 2
                    }
                    64 -> {
                        if (bytes.size < position + 2) return null
                        val length = bytes[position + 1].toInt() and 255
                        if (bytes.size < position + 2 + length) return null
                        tokens += length
                        require(tokens <= 65536) { "Too many login cipher values." }
                        position += 2 + length
                    }
                    69 -> {
                        if (bytes.size < position + 3) return null
                        val length = u16(bytes, position + 1)
                        if (bytes.size < position + 3 + length) return null
                        position += 3 + length
                    }
                    2 -> {
                        if (bytes.size < position + 2) return null
                        val length = bytes[position + 1].toInt() and 255
                        // The length includes the first scene packet's opcode and size header.
                        require(length >= 13) { "Invalid login metadata length." }
                        val metadata = position + 2
                        val game = metadata + length - 3
                        if (bytes.size < game) return null
                        val flag = bytes[metadata].toInt() and 255
                        require(flag in 0..1)
                        return LoginEnvelope(game, metadata, tokens + if (flag == 1) 4 else 0, false)
                    }
                    15 -> {
                        if (bytes.size < position + 3) return null
                        val metadata = position + 3
                        val game = metadata + u16(bytes, position + 1)
                        if (bytes.size < game) return null
                        return LoginEnvelope(game, metadata, tokens, true)
                    }
                    else -> throw LoginRejected(response)
                }
            }
            return null
        }

        fun lastRequest(bytes: ByteArray): Int? {
            if (bytes.isEmpty()) return null
            require(bytes[0].toInt() == 14)
            var position = 1
            var last: Int? = null
            while (position < bytes.size) {
                if (bytes.size < position + 3) return null
                val opcode = bytes[position].toInt() and 255
                require(opcode in listOf(16, 18, 19)) { "Unexpected login request." }
                val length = u16(bytes, position + 1)
                if (bytes.size < position + 3 + length) return null
                if (opcode != 19) {
                    require(length >= 14)
                    last = position
                }
                position += 3 + length
            }
            return last
        }

        fun u16(
            bytes: ByteArray,
            offset: Int,
        ): Int = ((bytes[offset].toInt() and 255) shl 8) or (bytes[offset + 1].toInt() and 255)
    }
}

internal class LoginRejected(
    val response: Int,
) : Exception("Login ended with response $response.")
