package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.map.lighting

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightShadow
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class PointLightShadowDecoder : ProxyMessageDecoder<PointLightShadow> {
    override val prot: ClientProt = GameServerProt.POINTLIGHT_SHADOW

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PointLightShadow {
        val encodedControl = buffer.g1()
        val id = buffer.g2Alt2().toShort().toInt()
        return PointLightShadow(id, encodedControl, encodedControl and 0xF)
    }
}
