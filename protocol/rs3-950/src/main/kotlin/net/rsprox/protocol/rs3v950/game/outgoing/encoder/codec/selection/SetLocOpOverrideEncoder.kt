package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.selection.SetLocOpOverride
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class SetLocOpOverrideEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetLocOpOverride> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetLocOpOverride,
    ) {
        buffer.p4Alt2(message.paramId)
        buffer.p1Alt2(message.opIndex)
        buffer.pStringCp1252(message.op)
        buffer.p2(message.cursor)
        buffer.p4Alt3(message.paramValue)
    }
}
