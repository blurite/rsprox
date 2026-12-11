package net.rsprox.protocol.game.outgoing.model.info.worldentityinfo

public class WorldEntityInfoV6(
    public val earlyRemovals: Set<Int>,
    override val updates: Map<Int, WorldEntityUpdateType>,
    override val additionOrder: List<Int> = emptyList(),
    override val retained: List<WorldEntityMovement> = emptyList(),
) : WorldEntityInfoMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WorldEntityInfoV5

        return updates == other.updates && additionOrder == other.additionOrder && retained == other.retained
    }

    override fun hashCode(): Int {
        return 31 * (31 * (updates.hashCode()) + additionOrder.hashCode()) + retained.hashCode()
    }

    override fun toString(): String {
        return "WorldEntityInfoV6(earlyRemovals=$earlyRemovals, updates=$updates)"
    }
}
