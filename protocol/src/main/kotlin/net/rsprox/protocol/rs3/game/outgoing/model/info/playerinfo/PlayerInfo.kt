package net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public class PlayerInfo(
    public val updates: Map<Int, PlayerUpdateType>,
    public val movementPasses: List<List<PlayerMovement>> = emptyList(),
    public val extensionBlocks: List<PlayerMovement.ExtensionBlock> = emptyList(),
) : IncomingServerGameMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PlayerInfo

        return updates == other.updates &&
            movementPasses == other.movementPasses &&
            extensionBlocks == other.extensionBlocks
    }

    override fun hashCode(): Int {
        var result = updates.hashCode()
        result = 31 * result + movementPasses.hashCode()
        result = 31 * result + extensionBlocks.hashCode()
        return result
    }

    override fun toString(): String {
        return "PlayerInfo(updates=$updates)"
    }
}
