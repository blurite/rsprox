package net.rsprox.protocol.v231.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateRebootTimer
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class UpdateRebootTimerEncoder : MessageEncoder<GameServerProt, UpdateRebootTimer> {
    override val prot: GameServerProt = GameServerProt.UPDATE_REBOOT_TIMER

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateRebootTimer,
    ) {
        buffer.p2Alt3(message.gameCycles)
    }
}
