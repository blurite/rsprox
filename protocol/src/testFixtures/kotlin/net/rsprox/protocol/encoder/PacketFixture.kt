package net.rsprox.protocol.encoder

import net.rsprot.protocol.message.IncomingMessage
import kotlin.test.assertEquals

internal class PacketFixture(
    val packet: String,
    val message: IncomingMessage,
    val enclosedPacket: String?,
    val assertModel: (IncomingMessage, IncomingMessage) -> Unit,
)

public fun fixtureBytes(hex: String): ByteArray {
    return hex
        .split(' ')
        .filter(String::isNotEmpty)
        .map { it.toInt(16).toByte() }
        .toByteArray()
}

internal fun fixtureCatalog(
    revision: Int,
    define: FixtureCatalog.() -> Unit,
): List<PacketFixture> {
    val fixtures = mutableListOf<PacketFixture>()
    FixtureCatalog(revision, fixtures).define()
    return fixtures
}

internal class FixtureCatalog(
    private val revision: Int,
    private val fixtures: MutableList<PacketFixture>,
) {
    fun fixture(
        packet: String,
        message: IncomingMessage,
        revisions: String? = null,
        enclosedPacket: String? = null,
        assertModel: (
            IncomingMessage,
            IncomingMessage,
        ) -> Unit = { expected, actual -> assertEquals(expected, actual) },
    ) {
        if (revisions == null || parseRevisions(revisions).any { revision in it }) {
            fixtures += PacketFixture(packet, message, enclosedPacket, assertModel)
        }
    }
}

private fun parseRevisions(revisions: String): List<IntRange> {
    return revisions.split(',').map { range ->
        val first = range.substringBefore('-').trim().toInt()
        val last = range.substringAfter('-', range).trim().toInt()
        require(first <= last) { "Invalid fixture revision range: $range" }
        first..last
    }
}
