package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcSaySpecific
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class NpcSaySpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, NpcSaySpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: NpcSaySpecific,
    ) {
        buffer.p1Alt1(message.colour)
        buffer.p1Alt3(message.effect)
        buffer.p2Alt1(message.npcIndex)
        buffer.pjstr(message.text)
    }
}
