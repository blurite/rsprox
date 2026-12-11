package net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public class NpcInfo(
    public val updates: Map<Int, NpcUpdateType>,
    public val coordinateBits: Int = 0,
    public val retained: List<Retained> = emptyList(),
    public val additions: List<Addition> = emptyList(),
    public val terminatedAdditions: Boolean = false,
    public val extensionBlocks: List<ExtensionBlock> = emptyList(),
) : IncomingServerGameMessage {
    public data class Retained(
        public val movement: NpcUpdateType,
        public val hasExtensions: Boolean,
    )

    public data class Addition(
        public val index: Int,
        public val hasExtensions: Boolean,
    )

    public data class ExtensionBlock(
        public val index: Int,
        public val reserved: Int,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as NpcInfo

        return updates == other.updates &&
            coordinateBits == other.coordinateBits &&
            retained == other.retained &&
            additions == other.additions &&
            terminatedAdditions == other.terminatedAdditions &&
            extensionBlocks == other.extensionBlocks
    }

    override fun hashCode(): Int {
        var result = updates.hashCode()
        result = 31 * result + coordinateBits
        result = 31 * result + retained.hashCode()
        result = 31 * result + additions.hashCode()
        result = 31 * result + terminatedAdditions.hashCode()
        result = 31 * result + extensionBlocks.hashCode()
        return result
    }

    override fun toString(): String {
        return "NpcInfo(updates=$updates)"
    }
}
