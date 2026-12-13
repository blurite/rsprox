package net.rsprox.protocol.v227.game.outgoing.encoder.codec.info

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.encodePayload
import net.rsprox.protocol.game.outgoing.encoder.LegacyWorldEntityEncoding
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV3
import net.rsprox.protocol.v227.game.outgoing.decoder.prot.GameServerProt

public class WorldEntityInfoV3Encoder {
    public fun encode(
        message: WorldEntityInfoV3,
        baseCoord: CoordGrid,
    ): ByteArray =
        encodePayload(GameServerProt.WORLDENTITY_INFO_V3) { buffer ->
            LegacyWorldEntityEncoding.write(buffer, message, baseCoord, 3)
        }
}
