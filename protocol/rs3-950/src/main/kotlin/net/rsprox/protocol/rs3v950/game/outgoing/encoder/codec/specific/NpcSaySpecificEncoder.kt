package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcSaySpecific
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class NpcSaySpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, NpcSaySpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: NpcSaySpecific,
    ) {
        buffer.pStringCp1252(message.text)
        buffer.p1(message.colour)
        buffer.p2Alt2(message.npcIndex)
        buffer.p1Alt2(message.effect)
    }
}
