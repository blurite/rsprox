package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcSaySpecific
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class NpcSaySpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, NpcSaySpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: NpcSaySpecific,
    ) {
        buffer.p1Alt3(message.effect)
        buffer.p2(message.npcIndex)
        buffer.pjstr(message.text)
        buffer.p1(message.colour)
    }
}
