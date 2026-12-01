package net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV3
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class CamTargetV3Decoder : ProxyMessageDecoder<CamTargetV3> {
    override val prot: ClientProt = GameServerProt.CAM_TARGET_V3

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CamTargetV3 {
        val type = buffer.g1Alt2()
        val value = buffer.g4Alt1()
        return CamTargetV3(
            when (type) {
                0 -> CamTargetV3.PlayerCamTarget(if (value == 65535) -1 else value)
                1 -> CamTargetV3.NpcCamTarget(if (value == 65535) -1 else value)
                2 -> CamTargetV3.WorldEntityTarget(if (value == 65535) -1 else value)
                3 -> CamTargetV3.CoordGridTarget(CoordGrid(value))
                else -> throw IllegalStateException("Unknown type: $type")
            },
        )
    }
}
