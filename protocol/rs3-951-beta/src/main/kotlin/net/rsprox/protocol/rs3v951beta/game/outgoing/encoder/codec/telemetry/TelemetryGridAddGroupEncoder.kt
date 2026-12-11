package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddGroup
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridAddGroupEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridAddGroup> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridAddGroup,
    ) {
        buffer.p4Alt2(message.id)
        buffer.p1Alt1(message.index)
    }
}
