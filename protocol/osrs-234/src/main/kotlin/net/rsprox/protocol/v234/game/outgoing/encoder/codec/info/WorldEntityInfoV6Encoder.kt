package net.rsprox.protocol.v234.game.outgoing.encoder.codec.info

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.encodePayload
import net.rsprox.protocol.game.outgoing.encoder.LegacyWorldEntityEncoding
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV6
import net.rsprox.protocol.v234.game.outgoing.decoder.prot.GameServerProt

public class WorldEntityInfoV6Encoder {
    public fun encode(
        message: WorldEntityInfoV6,
        baseCoord: CoordGrid,
    ): ByteArray =
        encodePayload(GameServerProt.WORLDENTITY_INFO_V6) { buffer ->
            LegacyWorldEntityEncoding.write(buffer, message, baseCoord, 6, sequenceUpdates = true)
        }
}
