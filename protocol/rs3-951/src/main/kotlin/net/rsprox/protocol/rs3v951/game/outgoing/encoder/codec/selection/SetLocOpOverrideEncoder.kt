package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.selection.SetLocOpOverride
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class SetLocOpOverrideEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetLocOpOverride> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetLocOpOverride,
    ) {
        buffer.p4Alt2(message.paramValue)
        buffer.pjstr(message.op)
        buffer.p4(message.paramId)
        buffer.p1Alt3(message.opIndex)
        buffer.p2Alt1(message.cursor)
    }
}
