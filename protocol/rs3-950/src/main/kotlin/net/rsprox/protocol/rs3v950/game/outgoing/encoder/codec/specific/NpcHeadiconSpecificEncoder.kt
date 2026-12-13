package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcHeadiconSpecific
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class NpcHeadiconSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, NpcHeadiconSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: NpcHeadiconSpecific,
    ) {
        buffer.p1Alt2(message.slot)
        buffer.p4Alt3(message.id)
        buffer.p2Alt1(message.npcIndex)
        buffer.p2Alt2(message.spriteIndex)
    }
}
