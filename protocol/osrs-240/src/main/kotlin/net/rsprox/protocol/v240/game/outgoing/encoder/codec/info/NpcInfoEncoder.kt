package net.rsprox.protocol.v240.game.outgoing.encoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal abstract class NpcInfoEncoder(
    private val large: Boolean,
    private val version: Int,
) : MessageEncoder<GameServerProt, NpcInfo> {
    final override fun encode(
        buffer: JagByteBuf,
        message: NpcInfo,
    ) {
        val movement = requireNotNull(message.movement) { "$prot requires NPC movement commands" }
        val extensionIndices = buffer.writeNpcMovement(movement, large, version)
        val extensions =
            message.updates.mapValues { (_, update) ->
                when (update) {
                    is NpcUpdateType.Active -> update.extendedInfo
                    is NpcUpdateType.LowResolutionToHighResolution -> update.extendedInfo
                    else -> emptyList()
                }
            }
        validateEntityExtensions(extensionIndices, extensions)
        for (index in extensionIndices) {
            buffer.writeNpcExtensions(extensions[index].orEmpty())
        }
    }
}
