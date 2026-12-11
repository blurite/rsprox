package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.SpotanimSpecific
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class SpotanimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SpotanimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: SpotanimSpecific,
    ) {
        buffer.p1(message.slot)
        buffer.p2(message.packedDelay)
        buffer.p2Alt3(message.id)
        buffer.p1Alt2(message.rotationFlags)
        buffer.p4Alt3(message.target)
        buffer.p2Alt3(message.height)
    }
}
