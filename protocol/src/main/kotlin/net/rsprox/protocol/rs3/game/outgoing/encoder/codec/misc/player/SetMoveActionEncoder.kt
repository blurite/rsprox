package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetMoveAction

@Consistent
public class SetMoveActionEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SetMoveAction> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetMoveAction,
    ) {
        val action = message.action
        if (action != null) {
            buffer.pStringCp1252(action)
        }
        if (action != null || message.cursor != -1) {
            buffer.p2(message.cursor)
        }
    }
}
