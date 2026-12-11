package net.rsprox.protocol.v243.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.ObjUnlockUpdate
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class ObjUnlockUpdateEncoder : MessageEncoder<GameServerProt, ObjUnlockUpdate> {
    override val prot: GameServerProt = GameServerProt.OBJUNLOCK_UPDATE

    override fun encode(
        buffer: JagByteBuf,
        message: ObjUnlockUpdate,
    ) {
        var previousIndex = 0
        for (entry in message.entries) {
            buffer.pSmart1or2(entry.wordIndex - previousIndex)
            buffer.p8(entry.flags)
            previousIndex = entry.wordIndex
        }
    }
}
