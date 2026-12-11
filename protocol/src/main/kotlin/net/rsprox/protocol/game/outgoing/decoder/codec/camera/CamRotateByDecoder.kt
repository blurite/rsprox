package net.rsprox.protocol.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateBy
import net.rsprox.protocol.session.Session

@Consistent
public class CamRotateByDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<CamRotateBy> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CamRotateBy {
        val yAngle = buffer.g2()
        val xAngle = buffer.g2()
        val duration = buffer.g2()
        val function = buffer.g1()
        return CamRotateBy(
            xAngle,
            yAngle,
            duration,
            function,
        )
    }
}
