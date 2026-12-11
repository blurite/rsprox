package net.rsprox.protocol.game.outgoing.model.info.worldentityinfo

import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo

/** A command applied to a world entity that was visible at the start of the tick. */
public data class WorldEntityMovement(
    val index: Int,
    val command: Command,
) {
    public sealed interface Command {
        public data object Remove : Command

        public data class Idle(
            val extendedInfo: List<ExtendedInfo> = emptyList(),
        ) : Command

        public data class GridStep(
            val deltaX: Int,
            val deltaZ: Int,
            val angle: Int,
            val moveSpeed: WorldEntityMoveSpeed,
        ) : Command

        public data class FineStep(
            val opcode: Int,
            val delta: WorldEntityCoordDelta,
            val extendedInfo: List<ExtendedInfo> = emptyList(),
        ) : Command
    }
}
