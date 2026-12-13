package net.rsprox.protocol.v229.game.outgoing.encoder.codec.info

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.encodePayload
import net.rsprox.protocol.game.outgoing.encoder.LegacyWorldEntityEncoding
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV4
import net.rsprox.protocol.v229.game.outgoing.decoder.prot.GameServerProt

public class WorldEntityInfoV4Encoder {
    public fun encode(
        message: WorldEntityInfoV4,
        baseCoord: CoordGrid,
    ): ByteArray =
        encodePayload(GameServerProt.WORLDENTITY_INFO_V4) { buffer ->
            LegacyWorldEntityEncoding.write(buffer, message, baseCoord, 4)
        }
}
