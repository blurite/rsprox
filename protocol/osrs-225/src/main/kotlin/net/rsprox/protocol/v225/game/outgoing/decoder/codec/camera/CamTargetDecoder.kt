package net.rsprox.protocol.v225.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.camera.CamTarget
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

@Consistent
internal class CamTargetDecoder : ProxyMessageDecoder<CamTarget> {
    override val prot: ClientProt = GameServerProt.CAM_TARGET

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CamTarget {
        val type = buffer.g1()
        val index = buffer.g2()
        return CamTarget(
            when (type) {
                0 ->
                    CamTarget.PlayerCamTarget(index)
                1 ->
                    CamTarget.NpcCamTarget(index)
                2 ->
                    CamTarget.WorldEntityTarget(
                        index,
                    )
                else -> throw IllegalStateException("Unknown type: $type")
            },
        )
    }
}
