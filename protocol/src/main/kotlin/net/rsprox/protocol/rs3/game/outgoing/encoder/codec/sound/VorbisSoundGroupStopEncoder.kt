package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSoundGroupStop

@Consistent
public class VorbisSoundGroupStopEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, VorbisSoundGroupStop> {
    override fun encode(
        buffer: JagByteBuf,
        message: VorbisSoundGroupStop,
    ) {
        buffer.p2(message.group)
    }
}
