package net.rsprox.protocol.v230.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class PlayerInfoV2Encoder(
    private val huffman: HuffmanCodec,
) : MessageEncoder<GameServerProt, PlayerInfoV2> {
    override val prot: GameServerProt = GameServerProt.PLAYER_INFO_V2

    override fun encode(
        buffer: JagByteBuf,
        message: PlayerInfoV2,
    ) {
        val movement = requireNotNull(message.movement) { "$prot requires player movement passes" }
        val extensionIndices = buffer.writePlayerMovement(movement)
        val extensions =
            message.updates.mapValues { (_, update) ->
                when (update) {
                    is PlayerUpdateType.HighResolutionIdle -> update.extendedInfo
                    is PlayerUpdateType.HighResolutionMovement -> update.extendedInfo
                    is PlayerUpdateType.LowResolutionToHighResolution -> update.extendedInfo
                    else -> emptyList()
                }
            }
        validateEntityExtensions(extensionIndices, extensions)
        for (index in extensionIndices) {
            buffer.writePlayerExtensions(extensions[index].orEmpty(), huffman)
        }
    }
}
