package net.rsprox.protocol.v224.game.outgoing.encoder.codec.info

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.encodePayload
import net.rsprox.protocol.game.outgoing.encoder.LegacyWorldEntityEncoding
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfo
import net.rsprox.protocol.v224.game.outgoing.decoder.prot.GameServerProt

public class WorldEntityInfoEncoder {
    public fun encode(
        message: WorldEntityInfo,
        baseCoord: CoordGrid,
    ): ByteArray =
        encodePayload(GameServerProt.WORLDENTITY_INFO) { buffer ->
            LegacyWorldEntityEncoding.write(buffer, message, baseCoord, 1)
        }
}
