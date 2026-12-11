package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcAnimSpecific
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class NpcAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, NpcAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: NpcAnimSpecific,
    ) {
        buffer.p1Alt2(message.delay)
        buffer.p2Alt1(message.npc)
        buffer.p4Alt3(message.stationary)
        buffer.p4Alt3(message.crawl)
        buffer.p4Alt3(message.walk)
        buffer.p4Alt3(message.run)
    }
}
