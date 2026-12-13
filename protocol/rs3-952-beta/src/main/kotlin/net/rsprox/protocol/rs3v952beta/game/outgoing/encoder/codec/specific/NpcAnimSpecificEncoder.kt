package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcAnimSpecific
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class NpcAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, NpcAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: NpcAnimSpecific,
    ) {
        buffer.p1Alt2(message.delay)
        buffer.p2Alt2(message.npc)
        buffer.p4(message.stationary)
        buffer.p4(message.crawl)
        buffer.p4(message.walk)
        buffer.p4(message.run)
    }
}
