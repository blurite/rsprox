package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.world

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.Prot
import net.rsprox.protocol.encodePayload
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.world.WorldlistFetchReply
import net.rsprox.protocol.rs3.game.outgoing.model.world.WorldlistFetchReply.MarkedString

private const val FINAL_CHUNK = 1
private const val REPLY_VERSION = 2
private const val HAS_DEFINITIONS = 1
private const val MAX_ACCUMULATED_BYTES = 20_000

public fun JagByteBuf.writeWorldListChunk(message: WorldlistFetchReply) {
    require(message.completeFlag == FINAL_CHUNK && message.chunkLength == message.accumulatedLength) {
        "Encode a multipart world list as a complete reply"
    }
    p1(message.completeFlag)
    writeReply(requireNotNull(message.reply))
}

public fun encodeWorldList(
    prot: Prot,
    chunks: List<WorldlistFetchReply>,
): List<ByteArray> {
    require(chunks.isNotEmpty()) { "World-list reply has no chunks" }
    val last = chunks.last()
    require(last.completeFlag == FINAL_CHUNK)
    var accumulated = 0
    for ((index, chunk) in chunks.withIndex()) {
        require(chunk.chunkLength in 0..MAX_ACCUMULATED_BYTES)
        accumulated += chunk.chunkLength
        require(accumulated == chunk.accumulatedLength && accumulated <= MAX_ACCUMULATED_BYTES)
        if (index != chunks.lastIndex) {
            require(chunk.completeFlag != FINAL_CHUNK && chunk.reply == null)
        }
    }
    val raw = Unpooled.buffer()
    try {
        JagByteBuf(raw).writeReply(requireNotNull(last.reply))
        require(raw.readableBytes() <= MAX_ACCUMULATED_BYTES) { "World list exceeds the native accumulator" }
        return chunks.mapIndexed { index, chunk ->
            val length =
                if (index ==
                    chunks.lastIndex
                ) {
                    raw.readableBytes()
                } else {
                    minOf(chunk.chunkLength, raw.readableBytes())
                }
            encodePayload(prot) { buffer ->
                buffer.p1(chunk.completeFlag)
                buffer.buffer.writeBytes(raw, length)
            }
        }
    } finally {
        raw.release()
    }
}

private fun JagByteBuf.writeReply(reply: WorldlistFetchReply.Reply) {
    require(reply.version == REPLY_VERSION)
    p1(reply.version)
    p1(reply.definitionsFlag)
    val definitions = reply.definitions
    require((reply.definitionsFlag == HAS_DEFINITIONS) == (definitions != null))
    if (definitions != null) {
        pSmart1or2(definitions.countries.size)
        for (country in definitions.countries) {
            pSmart1or2(country.id)
            writeMarkedString(country.name)
        }
        pSmart1or2(definitions.minimumWorldId)
        pSmart1or2(definitions.maximumWorldId)
        pSmart1or2(definitions.worlds.size)
        for (world in definitions.worlds) {
            pSmart1or2(world.index)
            p1(world.countryIndex)
            p4(world.properties)
            pSmart1or2(world.extraId)
            if (world.extraId != 0) {
                writeMarkedString(requireNotNull(world.extraName))
            }
            writeMarkedString(world.activity)
            writeMarkedString(world.hostname)
        }
        p4(definitions.checksum)
        require(reply.populations.size == definitions.worlds.size) { "Incomplete world populations" }
    }
    for (population in reply.populations) {
        pSmart1or2(population.index)
        p2(population.population)
    }
}

private fun JagByteBuf.writeMarkedString(string: MarkedString) {
    p1(string.marker)
    if (string.marker == 0) {
        pStringCp1252(requireNotNull(string.text))
    }
}
