package net.rsprox.protocol.v228.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.v228.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubEncoder : MessageEncoder<GameServerProt, IfOpenSub> {
    override val prot: GameServerProt = GameServerProt.IF_OPENSUB

    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSub,
    ) {
        buffer.p4Alt1(CombinedId(message.destinationInterfaceId, message.destinationComponentId).combinedId)
        buffer.p1Alt3(message.type)
        buffer.p2Alt1(message.interfaceId)
    }
}
