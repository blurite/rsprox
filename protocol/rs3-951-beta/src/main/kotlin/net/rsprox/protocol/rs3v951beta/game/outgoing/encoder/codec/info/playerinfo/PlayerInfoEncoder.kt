package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.info.playerinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.info.playerinfo.writePlayerMovement
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class PlayerInfoEncoder(
    override val prot: GameServerProt,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<GameServerProt, PlayerInfo> {
    override fun encode(
        buffer: JagByteBuf,
        message: PlayerInfo,
    ) {
        buffer.writePlayerMovement(message.movementPasses)
        for ((index, reserved) in message.extensionBlocks) {
            val extensions =
                when (val update = message.updates[index]) {
                    is PlayerUpdateType.HighResolutionIdle -> update.extendedInfo
                    is PlayerUpdateType.HighResolutionMovement -> update.extendedInfo
                    is PlayerUpdateType.LowResolutionToHighResolution -> update.extendedInfo
                    else -> error("Expected an active player update for index $index")
                }
            buffer.p2(reserved)
            PlayerExtendedInfoEncoder.encode(buffer, extensions, definitions)
        }
    }
}
