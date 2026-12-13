package net.rsprox.protocol.game.outgoing.model.info.npcinfo

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

/**
 * [updates] contains the decoded coordinates and extension blocks.
 * [movement] carries the ordered commands used to encode the movement section.
 */
public class NpcInfo(
    public val updates: Map<Int, NpcUpdateType>,
    public val movement: NpcInfoMovement?,
) : IncomingServerGameMessage {
    public constructor(updates: Map<Int, NpcUpdateType>) : this(updates, null)

    /** Replaces the decoded updates or the movement commands sent for this tick. */
    public fun copy(
        updates: Map<Int, NpcUpdateType> = this.updates,
        movement: NpcInfoMovement? = this.movement,
    ): NpcInfo = NpcInfo(updates, movement)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as NpcInfo

        return updates == other.updates && movement == other.movement
    }

    override fun hashCode(): Int {
        return 31 * updates.hashCode() + movement.hashCode()
    }

    override fun toString(): String {
        return "NpcInfo(updates=$updates)"
    }
}
