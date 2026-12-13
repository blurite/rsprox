package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamRemoveRoof
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class CamRemoveRoofEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, CamRemoveRoof> {
    override fun encode(
        buffer: JagByteBuf,
        message: CamRemoveRoof,
    ) {
        buffer.p4Alt2(message.coordinate)
    }
}
