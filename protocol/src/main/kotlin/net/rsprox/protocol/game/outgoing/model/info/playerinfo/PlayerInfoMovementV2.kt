package net.rsprox.protocol.game.outgoing.model.info.playerinfo

/** The four byte-aligned movement passes of a player info tick. */
public data class PlayerInfoMovementV2(
    val activeHighResolution: List<HighResolutionEntry>,
    val inactiveHighResolution: List<HighResolutionEntry>,
    val inactiveLowResolution: List<LowResolutionEntry>,
    val activeLowResolution: List<LowResolutionEntry>,
) {
    public sealed interface HighResolutionEntry

    public sealed interface LowResolutionEntry

    /** The count omits the current slot, which is also stationary. */
    public data class Skip(
        val count: Int,
        val size: SkipSize = SkipSize.forCount(count),
    ) : HighResolutionEntry,
        LowResolutionEntry

    public enum class SkipSize(
        public val bits: Int,
    ) {
        NONE(0),
        SMALL(5),
        MEDIUM(8),
        LARGE(11),
        ;

        public companion object {
            public fun forCount(count: Int): SkipSize {
                require(count in 0..2047) { "Player skip count $count exceeds 11 bits" }
                return entries.first { count ushr it.bits == 0 }
            }
        }
    }

    public data class HighResolutionUpdate(
        val index: Int,
        val movement: HighResolutionMovement,
        val hasExtendedInfo: Boolean,
    ) : HighResolutionEntry

    public data class LowResolutionUpdate(
        val index: Int,
        val movement: LowResolutionMovement,
    ) : LowResolutionEntry

    public sealed interface HighResolutionMovement {
        public data object Stationary : HighResolutionMovement

        public data class Remove(
            val regionUpdate: LowResolutionMovement?,
        ) : HighResolutionMovement

        public data class Walk(
            val direction: Int,
        ) : HighResolutionMovement

        public data class Run(
            val direction: Int,
        ) : HighResolutionMovement

        public data class LocalTeleport(
            val levelDelta: Int,
            val deltaX: Int,
            val deltaZ: Int,
        ) : HighResolutionMovement

        public data class GlobalTeleport(
            val levelDelta: Int,
            val deltaX: Int,
            val deltaZ: Int,
        ) : HighResolutionMovement
    }

    public sealed interface LowResolutionMovement {
        public data class Add(
            val x: Int,
            val z: Int,
            val hasExtendedInfo: Boolean,
            val priorRegionUpdate: LowResolutionMovement?,
        ) : LowResolutionMovement

        public data class LevelChange(
            val levelDelta: Int,
        ) : LowResolutionMovement

        public data class AdjacentRegion(
            val levelDelta: Int,
            val direction: Int,
        ) : LowResolutionMovement

        public data class RegionChange(
            val levelDelta: Int,
            val deltaX: Int,
            val deltaZ: Int,
        ) : LowResolutionMovement
    }
}
