package net.rsprox.protocol.v243.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.ObjUnlockReset
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class ObjUnlockResetEncoder : MessageEncoder<GameServerProt, ObjUnlockReset> {
    override val prot: GameServerProt = GameServerProt.OBJUNLOCK_RESET

    override fun encode(
        buffer: JagByteBuf,
        message: ObjUnlockReset,
    ) = Unit
}
