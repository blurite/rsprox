package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.selection.SetLocOpOverride
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class SetLocOpOverrideEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetLocOpOverride> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetLocOpOverride,
    ) {
        buffer.p2Alt3(message.cursor)
        buffer.p4Alt2(message.paramValue)
        buffer.p1Alt2(message.opIndex)
        buffer.p4Alt2(message.paramId)
        buffer.pjstr(message.op)
    }
}
