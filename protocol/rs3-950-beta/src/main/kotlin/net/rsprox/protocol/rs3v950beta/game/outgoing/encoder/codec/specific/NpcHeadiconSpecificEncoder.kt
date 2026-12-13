package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcHeadiconSpecific
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class NpcHeadiconSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, NpcHeadiconSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: NpcHeadiconSpecific,
    ) {
        buffer.p4(message.id)
        buffer.p1Alt3(message.slot)
        buffer.p2(message.spriteIndex)
        buffer.p2Alt3(message.npcIndex)
    }
}
