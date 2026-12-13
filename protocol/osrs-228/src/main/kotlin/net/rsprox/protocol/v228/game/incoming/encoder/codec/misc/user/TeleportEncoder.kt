package net.rsprox.protocol.v228.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.Teleport
import net.rsprox.protocol.v228.game.incoming.decoder.prot.GameClientProt

internal class TeleportEncoder : MessageEncoder<GameClientProt, Teleport> {
    override val prot: GameClientProt = GameClientProt.TELEPORT

    override fun encode(
        buffer: JagByteBuf,
        message: Teleport,
    ) {
        buffer.p2Alt2(message.x)
        buffer.p2Alt3(message.z)
        buffer.p4Alt2(message.oculusSyncValue)
        buffer.p1Alt2(message.level)
    }
}
