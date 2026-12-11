package net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo

import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.CustomisationType
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo

public class HeadCustomisationExtendedInfo(
    public val type: CustomisationType,
    public val legacyFormat: Boolean,
) : ExtendedInfo {
    public constructor(type: CustomisationType) : this(type, false)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as HeadCustomisationExtendedInfo

        return type == other.type && legacyFormat == other.legacyFormat
    }

    override fun hashCode(): Int {
        return 31 * type.hashCode() + legacyFormat.hashCode()
    }

    override fun toString(): String {
        return "HeadCustomisationExtendedInfo(type=$type)"
    }
}
