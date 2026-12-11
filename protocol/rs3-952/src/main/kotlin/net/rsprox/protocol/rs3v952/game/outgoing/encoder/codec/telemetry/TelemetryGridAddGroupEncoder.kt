package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddGroup
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridAddGroupEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridAddGroup> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridAddGroup,
    ) {
        buffer.p4(message.id)
        buffer.p1Alt2(message.index)
    }
}
