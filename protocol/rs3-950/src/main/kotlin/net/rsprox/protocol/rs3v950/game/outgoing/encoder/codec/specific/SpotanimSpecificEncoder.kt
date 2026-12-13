package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.SpotanimSpecific
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class SpotanimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SpotanimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: SpotanimSpecific,
    ) {
        buffer.p2Alt3(message.height)
        buffer.p2Alt1(message.packedDelay)
        buffer.p1Alt2(message.rotationFlags)
        buffer.p4(message.target)
        buffer.p2Alt3(message.id)
        buffer.p1Alt1(message.slot)
    }
}
