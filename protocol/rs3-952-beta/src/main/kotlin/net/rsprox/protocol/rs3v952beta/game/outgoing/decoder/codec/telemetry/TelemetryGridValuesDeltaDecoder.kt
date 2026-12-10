package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.telemetry.TelemetryGridValuesDeltaReader
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridValuesDelta
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class TelemetryGridValuesDeltaDecoder : ProxyMessageDecoder<TelemetryGridValuesDelta> {
    override val prot: ClientProt = GameServerProt.TELEMETRY_GRID_VALUES_DELTA

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): TelemetryGridValuesDelta {
        return TelemetryGridValuesDeltaReader.read(buffer)
    }
}
