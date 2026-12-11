package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.TriggerOnDialogAbort

@Consistent
public class TriggerOnDialogAbortEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, TriggerOnDialogAbort> {
    override fun encode(
        buffer: JagByteBuf,
        message: TriggerOnDialogAbort,
    ) {
    }
}
