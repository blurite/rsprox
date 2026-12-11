package net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo

/** Movement operations in the order of the four resolution and skip passes. */
public sealed interface PlayerMovement {
    public data class Skip(
        public val following: Int,
    ) : PlayerMovement

    public data class HighResolution(
        public val hasExtensions: Boolean,
        public val update: Local,
    ) : PlayerMovement

    public sealed interface Local {
        public data class IdleOrRemove(
            public val removed: Boolean,
            public val transition: External?,
        ) : Local

        public data class Walk(
            public val direction: Int,
            public val intermediateDirection: Int?,
        ) : Local

        public data class Run(
            public val direction: Int,
        ) : Local

        public data class Teleport(
            public val large: Boolean,
            public val mode: Int,
            public val levelDelta: Int,
            public val xDelta: Int,
            public val zDelta: Int,
        ) : Local
    }

    public sealed interface External : PlayerMovement {
        public data class Add(
            public val preceding: External?,
            public val x: Int,
            public val z: Int,
            public val hasExtensions: Boolean,
        ) : External

        public data class ChangeLevel(
            public val delta: Int,
        ) : External

        public data class StepRegion(
            public val levelDelta: Int,
            public val direction: Int,
        ) : External

        public data class MoveRegion(
            public val movementMode: Int,
            public val levelDelta: Int,
            public val xDelta: Int,
            public val zDelta: Int,
        ) : External
    }

    public data class ExtensionBlock(
        public val index: Int,
        public val reserved: Int,
    )
}
