package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.SpotanimSpecific
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class SpotanimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SpotanimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: SpotanimSpecific,
    ) {
        buffer.p2Alt2(message.packedDelay)
        buffer.p2(message.id)
        buffer.p4(message.target)
        buffer.p2(message.height)
        buffer.p1(message.rotationFlags)
        buffer.p1Alt3(message.slot)
    }
}
