package net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo

import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.CustomisationType
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo

public class BodyCustomisationExtendedInfo(
    public val type: CustomisationType,
    public val playerComposition: PlayerComposition?,
    public val format: Format?,
) : ExtendedInfo {
    public constructor(
        type: CustomisationType,
        playerComposition: PlayerComposition? = null,
    ) : this(type, playerComposition, null)

    public enum class Format { V1, V2, V3, V4 }

    public data class PlayerComposition(
        public val bodyType: Int,
        public val identKit: List<Int>,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as BodyCustomisationExtendedInfo

        return type == other.type && playerComposition == other.playerComposition && format == other.format
    }

    override fun hashCode(): Int {
        return 31 * (31 * type.hashCode() + playerComposition.hashCode()) + format.hashCode()
    }

    override fun toString(): String {
        return "BodyCustomisationExtendedInfo(type=$type)"
    }
}
