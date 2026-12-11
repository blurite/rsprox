package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddGroup
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridAddGroupEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridAddGroup> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridAddGroup,
    ) {
        buffer.p1(message.index)
        buffer.p4Alt1(message.id)
    }
}
