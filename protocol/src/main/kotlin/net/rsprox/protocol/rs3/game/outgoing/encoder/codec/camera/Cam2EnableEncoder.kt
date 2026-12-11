package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.Cam2Enable
import net.rsprox.protocol.toInt

@Consistent
public class Cam2EnableEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, Cam2Enable> {
    override fun encode(
        buffer: JagByteBuf,
        message: Cam2Enable,
    ) {
        buffer.p1(message.enabled.toInt())
    }
}
