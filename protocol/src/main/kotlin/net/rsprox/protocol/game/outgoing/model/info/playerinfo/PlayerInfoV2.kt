package net.rsprox.protocol.game.outgoing.model.info.playerinfo

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

/**
 * [updates] contains the decoded coordinates and extension blocks.
 * [movement] carries the ordered commands used to encode the movement section.
 */
public class PlayerInfoV2(
    public val updates: Map<Int, PlayerUpdateType>,
    public val movement: PlayerInfoMovementV2?,
) : IncomingServerGameMessage {
    public constructor(updates: Map<Int, PlayerUpdateType>) : this(updates, null)

    /** Replaces the decoded updates or the movement commands sent for this tick. */
    public fun copy(
        updates: Map<Int, PlayerUpdateType> = this.updates,
        movement: PlayerInfoMovementV2? = this.movement,
    ): PlayerInfoV2 = PlayerInfoV2(updates, movement)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PlayerInfoV2

        return updates == other.updates && movement == other.movement
    }

    override fun hashCode(): Int {
        return 31 * updates.hashCode() + movement.hashCode()
    }

    override fun toString(): String {
        return "PlayerInfoV2(updates=$updates)"
    }
}
