package net.rsprox.protocol.game.outgoing.model.info.worldentityinfo

public class WorldEntityInfoV7(
    public val earlyRemovals: Set<Int>,
    override val updates: Map<Int, WorldEntityUpdateType>,
) : WorldEntityInfoMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WorldEntityInfoV5

        return updates == other.updates
    }

    override fun hashCode(): Int {
        return updates.hashCode()
    }

    override fun toString(): String {
        return "WorldEntityInfoV7(earlyRemovals=$earlyRemovals, updates=$updates)"
    }
}
