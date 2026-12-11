package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info

import net.rsprot.buffer.JagByteBuf

public fun JagByteBuf.readSpotanimRemovals(): List<Int> {
    return buildList {
        val count = g1()
        for (index in 0 until count) {
            val id = g2s()
            add(id)
            // A -1 entry terminates removals early. The next byte is the addition count.
            if (id == -1) break
        }
    }
}
