package net.rsprox.protocol.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.SendSnapshot
import net.rsprox.protocol.toInt

@Consistent
public class SendSnapshotEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, SendSnapshot> {
    override fun encode(
        buffer: JagByteBuf,
        message: SendSnapshot,
    ) {
        buffer.pjstr(message.name)
        buffer.p1(message.ruleId)
        buffer.p1(message.mute.toInt())
    }
}
