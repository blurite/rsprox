package net.rsprox.protocol.v230.game.outgoing.encoder.codec.info

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.encodePayload
import net.rsprox.protocol.game.outgoing.encoder.LegacyWorldEntityEncoding
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV5
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

public class WorldEntityInfoV5Encoder {
    public fun encode(
        message: WorldEntityInfoV5,
        baseCoord: CoordGrid,
    ): ByteArray =
        encodePayload(GameServerProt.WORLDENTITY_INFO_V5) { buffer ->
            LegacyWorldEntityEncoding.write(buffer, message, baseCoord, 5)
        }
}
