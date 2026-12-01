package net.rsprox.protocol.v238.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.SoundAreaV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInZone
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class SoundAreaV2Decoder : ProxyMessageDecoder<SoundAreaV2> {
    override val prot: ClientProt = GameServerProt.SOUND_AREA_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SoundAreaV2 {
        val coordInZone = CoordInZone(buffer.g1Alt3())
        val id = buffer.g2Alt2()
        val loops = buffer.g1Alt2()
        val radius = buffer.g1Alt1()
        val delay = buffer.g1Alt1()
        val size = buffer.g1Alt2()
        return SoundAreaV2(
            id,
            delay,
            loops,
            radius,
            size,
            coordInZone,
        )
    }
}
