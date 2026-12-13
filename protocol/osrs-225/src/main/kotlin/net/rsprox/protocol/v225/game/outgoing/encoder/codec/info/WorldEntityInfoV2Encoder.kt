package net.rsprox.protocol.v225.game.outgoing.encoder.codec.info

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.encodePayload
import net.rsprox.protocol.game.outgoing.encoder.LegacyWorldEntityEncoding
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV2
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

public class WorldEntityInfoV2Encoder {
    public fun encode(
        message: WorldEntityInfoV2,
        baseCoord: CoordGrid,
    ): ByteArray =
        encodePayload(GameServerProt.WORLDENTITY_INFO_V2) { buffer ->
            LegacyWorldEntityEncoding.write(buffer, message, baseCoord, 2)
        }
}
