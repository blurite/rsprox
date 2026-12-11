package net.rsprox.protocol.game.outgoing.model.info.worldentityinfo

public class WorldEntityInfoV7(
    public val earlyRemovals: Set<Int>,
    override val updates: Map<Int, WorldEntityUpdateType>,
    override val additionOrder: List<Int>,
    override val retained: List<WorldEntityMovement> = emptyList(),
) : WorldEntityInfoMessage {
    public constructor(
        earlyRemovals: Set<Int>,
        updates: Map<Int, WorldEntityUpdateType>,
    ) : this(
        earlyRemovals,
        updates,
        updates
            .filterValues {
                it is WorldEntityUpdateType.LowResolutionToHighResolutionV4
            }.keys
            .toList(),
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WorldEntityInfoV7

        return earlyRemovals == other.earlyRemovals &&
            updates == other.updates &&
            additionOrder == other.additionOrder &&
            retained == other.retained
    }

    override fun hashCode(): Int {
        return 31 * (31 * (31 * earlyRemovals.hashCode() + updates.hashCode()) + additionOrder.hashCode()) +
            retained.hashCode()
    }

    override fun toString(): String {
        return "WorldEntityInfoV7(earlyRemovals=$earlyRemovals, updates=$updates)"
    }
}
