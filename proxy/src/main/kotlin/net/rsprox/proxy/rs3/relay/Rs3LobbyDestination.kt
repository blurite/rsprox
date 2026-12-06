package net.rsprox.proxy.rs3.relay

import java.nio.ByteBuffer
import java.nio.charset.Charset

/** Shared lobby-success destination fields and byte spans used by observation and rewriting. */
internal data class Rs3LobbyDestination(
    val world: Int,
    val host: String,
    val primaryPort: Int,
    val alternatePort: Int,
    val hostStart: Int,
    val hostEnd: Int,
    val portStart: Int,
) {
    companion object {
        fun decode(payload: ByteArray): Rs3LobbyDestination? {
            val input = ByteBuffer.wrap(payload)

            fun u1(): Int = input.get().toInt() and 255

            fun u2(): Int = input.short.toInt() and 65535

            fun skip(count: Int) {
                require(count <= input.remaining()) { "Truncated RS3 lobby success." }
                input.position(input.position() + count)
            }

            fun string(): String {
                if (u1() != 0) return ""
                val start = input.position()
                while (u1() != 0) { /* ByteBuffer enforces the payload bound. */ }
                return String(payload, start, input.position() - start - 1, CP1252).replace("\uFFFD", "")
            }
            if (u1() == 1) skip(AUTH_TOKEN_BYTES)
            skip(ACCOUNT_FIELDS_BYTES)
            string()
            skip(WORLD_PREFIX_BYTES)
            val world = u2()
            val hostStart = input.position()
            val host = string()
            val hostEnd = input.position()
            val portStart = input.position()
            val primary = u2()
            val alternate = u2()
            skip(SESSION_VALUES_BYTES)
            require(!input.hasRemaining()) { "Unexpected RS3 lobby success fields." }
            if (world == NO_WORLD) return null
            require(host.isNotEmpty() && primary in 1..65535 && alternate in 1..65535)
            return Rs3LobbyDestination(world, host, primary, alternate, hostStart, hostEnd, portStart)
        }

        private val CP1252 = Charset.forName("windows-1252")
        private const val AUTH_TOKEN_BYTES = 4
        private const val ACCOUNT_FIELDS_BYTES = 47
        private const val WORLD_PREFIX_BYTES = 5
        private const val SESSION_VALUES_BYTES = 16
        private const val NO_WORLD = 65535
    }
}
