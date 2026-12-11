package net.rsprox.protocol.v238.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateRebootTimerV2
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class UpdateRebootTimerV2Encoder : MessageEncoder<GameServerProt, UpdateRebootTimerV2> {
    override val prot: GameServerProt = GameServerProt.UPDATE_REBOOT_TIMER_V2

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateRebootTimerV2,
    ) {
        val text =
            when (val type = message.messageType) {
                UpdateRebootTimerV2.IgnoreUpdateMessage -> ""
                UpdateRebootTimerV2.ClearUpdateMessage -> "\u0018"
                is UpdateRebootTimerV2.SetUpdateMessage -> type.message
            }
        buffer.p2Alt2(message.gameCycles)
        buffer.pjstr(text)
    }
}
