package net.rsprox.protocol.v241.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetAnim
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class IfSetAnimEncoder : MessageEncoder<GameServerProt, IfSetAnim> {
    override val prot: GameServerProt = GameServerProt.IF_SETANIM

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetAnim,
    ) {
        buffer.p4(message.combinedId.combinedId)
        buffer.p2Alt3(message.anim)
    }
}
