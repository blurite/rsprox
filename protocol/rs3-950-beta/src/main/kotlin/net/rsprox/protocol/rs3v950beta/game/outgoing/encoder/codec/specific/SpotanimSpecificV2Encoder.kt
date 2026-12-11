package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.SpotanimSpecificV2
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class SpotanimSpecificV2Encoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SpotanimSpecificV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: SpotanimSpecificV2,
    ) {
        buffer.p2Alt2(message.packedDelay)
        buffer.p2Alt1(message.id)
        buffer.p3(message.offset.packed)
        buffer.p2Alt2(message.height)
        buffer.p4Alt1(message.target)
        buffer.p1Alt3(message.slot)
        buffer.p1Alt1(message.rotationFlags)
    }
}
