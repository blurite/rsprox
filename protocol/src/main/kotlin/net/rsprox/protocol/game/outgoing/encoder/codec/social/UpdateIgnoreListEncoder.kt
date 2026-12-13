package net.rsprox.protocol.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.social.UpdateIgnoreList
import net.rsprox.protocol.toInt

@Consistent
public class UpdateIgnoreListEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateIgnoreList> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateIgnoreList,
    ) {
        for (entry in message.ignores) {
            when (entry) {
                is UpdateIgnoreList.RemovedIgnoredEntry -> {
                    buffer.p1(4)
                    buffer.pjstr(entry.name)
                }
                is UpdateIgnoreList.AddedIgnoredEntry -> {
                    buffer.p1(entry.added.toInt())
                    buffer.pjstr(entry.name)
                    buffer.pjstr(entry.previousName.orEmpty())
                    buffer.pjstr(entry.note)
                }
            }
        }
    }
}
