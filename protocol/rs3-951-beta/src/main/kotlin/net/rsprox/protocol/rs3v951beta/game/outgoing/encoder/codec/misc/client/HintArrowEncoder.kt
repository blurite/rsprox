package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.writeHintArrowPayload
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.HintArrow
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class HintArrowEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, HintArrow> {
    override fun encode(
        buffer: JagByteBuf,
        message: HintArrow,
    ) {
        buffer.p1((message.slot shl 5) or message.kind)
        buffer.writeHintArrowPayload(message)
    }
}
