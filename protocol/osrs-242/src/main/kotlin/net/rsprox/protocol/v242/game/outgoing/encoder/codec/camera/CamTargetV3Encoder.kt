package net.rsprox.protocol.v242.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV3
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class CamTargetV3Encoder : MessageEncoder<GameServerProt, CamTargetV3> {
    override val prot: GameServerProt = GameServerProt.CAM_TARGET_V3

    override fun encode(
        buffer: JagByteBuf,
        message: CamTargetV3,
    ) {
        val (kind, value) =
            when (val type = message.type) {
                is CamTargetV3.PlayerCamTarget -> 0 to type.index
                is CamTargetV3.NpcCamTarget -> 1 to type.index
                is CamTargetV3.WorldEntityTarget -> 2 to type.index
                is CamTargetV3.CoordGridTarget -> 3 to type.coordGrid.packed
            }
        buffer.p4(if (kind != 3 && value == -1) 65535 else value)
        buffer.p1Alt1(kind)
    }
}
