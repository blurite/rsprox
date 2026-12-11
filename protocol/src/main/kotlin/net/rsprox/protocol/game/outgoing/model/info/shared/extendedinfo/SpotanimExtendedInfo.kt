package net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo

public class SpotanimExtendedInfo(
    public val spotanims: Map<Int, Spotanim>,
    public val legacyFormat: Boolean,
) : ExtendedInfo {
    public constructor(spotanims: Map<Int, Spotanim>) : this(spotanims, false)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SpotanimExtendedInfo

        return spotanims == other.spotanims && legacyFormat == other.legacyFormat
    }

    override fun hashCode(): Int {
        return 31 * spotanims.hashCode() + legacyFormat.hashCode()
    }

    override fun toString(): String {
        return "SpotanimExtendedInfo(spotanims=$spotanims)"
    }
}
