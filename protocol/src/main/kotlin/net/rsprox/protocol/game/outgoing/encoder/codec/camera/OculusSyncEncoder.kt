package net.rsprox.protocol.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.OculusSync

@Consistent
public class OculusSyncEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, OculusSync> {
    override fun encode(
        buffer: JagByteBuf,
        message: OculusSync,
    ) {
        buffer.p4(message.value)
    }
}
