package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.SpotanimSpecificV2
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class SpotanimSpecificV2Encoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SpotanimSpecificV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: SpotanimSpecificV2,
    ) {
        buffer.p4Alt2(message.target)
        buffer.p2Alt1(message.packedDelay)
        buffer.p1Alt1(message.slot)
        buffer.p1Alt1(message.rotationFlags)
        buffer.p3Alt3(message.offset.packed)
        buffer.p2Alt2(message.id)
        buffer.p2(message.height)
    }
}
