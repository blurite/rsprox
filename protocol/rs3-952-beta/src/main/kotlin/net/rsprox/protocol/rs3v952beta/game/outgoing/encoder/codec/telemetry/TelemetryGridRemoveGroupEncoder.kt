package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridRemoveGroup
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridRemoveGroupEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridRemoveGroup> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridRemoveGroup,
    ) {
        buffer.p1Alt3(message.group)
    }
}
