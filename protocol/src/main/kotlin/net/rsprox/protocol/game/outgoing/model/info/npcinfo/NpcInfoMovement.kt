package net.rsprox.protocol.game.outgoing.model.info.npcinfo

/** The ordered slots and additions sent in an NPC info tick. */
public data class NpcInfoMovement(
    val retained: List<Retained>,
    val additions: List<Addition>,
    val hasTerminator: Boolean,
) {
    public data class Retained(
        val index: Int,
        val movement: Movement,
    )

    public sealed interface Movement {
        public data object Idle : Movement

        public data object ExtendedInfo : Movement

        public data object Remove : Movement

        public data class Walk(
            val direction: Int,
            val hasExtendedInfo: Boolean,
        ) : Movement

        public data class Crawl(
            val direction: Int,
            val hasExtendedInfo: Boolean,
        ) : Movement

        public data class Run(
            val firstDirection: Int,
            val secondDirection: Int,
            val hasExtendedInfo: Boolean,
        ) : Movement
    }

    public data class Addition(
        val index: Int,
        val id: Int,
        val jump: Boolean,
        val hasExtendedInfo: Boolean,
        val angle: Int,
        val deltaX: Int,
        val deltaZ: Int,
        val spawnCycle: Int?,
        val typeIdSize: TypeIdSize = TypeIdSize.forValue(id),
        val spawnCycleSize: SpawnCycleSize? = spawnCycle?.let(SpawnCycleSize::forValue),
    )

    public enum class TypeIdSize(
        public val bits: Int,
    ) {
        SMALL(12),
        MEDIUM(14),
        LARGE(17),
        FULL(24),
        ;

        public companion object {
            public fun forValue(value: Int): TypeIdSize {
                require(value in 0..0xFFFFFF) { "NPC id $value exceeds 24 bits" }
                return entries.first { value ushr it.bits == 0 }
            }
        }
    }

    public enum class SpawnCycleSize(
        public val bits: Int,
    ) {
        SMALL(18),
        MEDIUM(19),
        LARGE(20),
        FULL(32),
        ;

        public companion object {
            public fun forValue(value: Int): SpawnCycleSize = entries.first { it.bits == 32 || value ushr it.bits == 0 }
        }
    }
}
