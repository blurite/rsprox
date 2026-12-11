package net.rsprox.protocol.v241.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.buttons.IfScriptTrigger
import net.rsprox.protocol.v241.game.incoming.decoder.prot.GameClientProt

internal class IfScriptTriggerEncoder : MessageEncoder<GameClientProt, IfScriptTrigger> {
    override val prot: GameClientProt = GameClientProt.IF_SCRIPT_TRIGGER

    override fun encode(
        buffer: JagByteBuf,
        message: IfScriptTrigger,
    ) {
        buffer.p4Alt2(message.combinedId)
        buffer.p2Alt1(message.obj)
        buffer.p2Alt1(message.sub)
        buffer.p4Alt2(message.crc)
        buffer.pdata(message.bytes)
    }
}
