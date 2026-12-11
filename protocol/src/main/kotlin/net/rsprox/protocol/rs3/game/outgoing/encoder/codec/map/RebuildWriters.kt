package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.toBitBuf
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.util.PlayerInfoInitBlock
import net.rsprox.protocol.rs3.game.outgoing.model.map.RebuildRegion

private const val LOCAL_POSITION_BITS = 30
private const val REMOTE_POSITION_BITS = 20
private const val REGION_TEMPLATE_BITS = 26
private const val PLAYER_LIMIT = 2048
private const val LEVEL_COUNT = 4

public fun JagByteBuf.writeInitialPlayerPositions(block: PlayerInfoInitBlock) {
    require(block.localPlayerIndex in 1..<PLAYER_LIMIT) { "Invalid local player index" }
    require(
        block.localPlayerLevel in 0..<LEVEL_COUNT && block.localPlayerX in 0..0x3FFF && block.localPlayerZ in 0..0x3FFF,
    ) {
        "Invalid local player coordinate"
    }
    val bitCount = LOCAL_POSITION_BITS + (PLAYER_LIMIT - 2) * REMOTE_POSITION_BITS
    buffer.ensureWritable((bitCount + 7) / Byte.SIZE_BITS)
    buffer.toBitBuf().use { bits ->
        bits.pBits(
            LOCAL_POSITION_BITS,
            (block.localPlayerLevel shl 28) or (block.localPlayerX shl 14) or block.localPlayerZ,
        )
        for (index in 1..<PLAYER_LIMIT) {
            if (index != block.localPlayerIndex) {
                bits.pBits(REMOTE_POSITION_BITS, block.getLowResolutionPosition(index))
            }
        }
    }
}

public fun JagByteBuf.writeRegionTemplates(message: RebuildRegion) {
    require(message.rows in 0..255 && message.columns in 0..255) { "Invalid region dimensions" }
    require(message.templates.size == LEVEL_COUNT)
    val bitCount =
        message.templates.sumOf { plane ->
            require(plane.size == message.rows)
            plane.sumOf { row ->
                require(row.size == message.columns)
                row.sumOf { template ->
                    require(template in -1..<(1 shl REGION_TEMPLATE_BITS)) { "Invalid region template" }
                    if (template == -1) 1 else 1 + REGION_TEMPLATE_BITS
                }
            }
        }
    buffer.ensureWritable((bitCount + 7) / Byte.SIZE_BITS)
    buffer.toBitBuf().use { bits ->
        for (plane in message.templates) {
            for (row in plane) {
                for (template in row) {
                    if (template == -1) {
                        bits.pBits(1, 0)
                    } else {
                        bits.pBits(1, 1)
                        bits.pBits(REGION_TEMPLATE_BITS, template)
                    }
                }
            }
        }
    }
}
