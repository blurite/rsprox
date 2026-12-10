package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsFull
import net.rsprox.protocol.rs3v950beta.buffer.readNativeString
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class ClanSettingsFullDecoder : ProxyMessageDecoder<ClanSettingsFull> {
    override val prot: ClientProt = GameServerProt.CLANSETTINGS_FULL

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ClanSettingsFull {
        val channelIndex = buffer.g1s()
        if (!buffer.isReadable) return ClanSettingsFull(channelIndex, null)
        val version = buffer.g1()
        require(version in 1..6) { "Unsupported clan-settings version $version" }
        val flags = buffer.g1()
        require(flags and IDENTITY_FLAGS == HAS_NAMES) { "Unsupported clan-settings name/hash flags $flags" }
        val updateNumber = buffer.g4()
        val legacyTimestamp = buffer.g4()
        val memberCount = buffer.g2()
        val bannedCount = buffer.g1()
        val name = buffer.readNativeString()
        val extra = if (version >= EXTRA_FIELD_VERSION) buffer.g4() else null
        val allowGuests = buffer.g1() == 1
        val rank0 = buffer.g1s()
        val rank1 = buffer.g1s()
        val rank2 = buffer.g1s()
        val headerBoolean = buffer.g1() == 1
        val minimumMemberSize =
            2 + (if (version >= MEMBER_BITS_VERSION) 4 else 0) +
                (if (version >= JOIN_DAY_VERSION) 2 else 0) + (if (version >= MEMBER_MUTED_VERSION) 1 else 0)
        require(memberCount <= buffer.readableBytes() / minimumMemberSize) { "Truncated clan-settings members" }
        val members =
            List(memberCount) {
                val memberName = buffer.readNativeString()
                val rank = buffer.g1s()
                val bits = if (version >= MEMBER_BITS_VERSION) buffer.g4() else null
                val joinedDay = if (version >= JOIN_DAY_VERSION) buffer.g2() else null
                val muted = if (version >= MEMBER_MUTED_VERSION) buffer.g1() == 1 else null
                ClanSettingsFull.Member(memberName, rank, bits, joinedDay, muted)
            }
        require(bannedCount <= buffer.readableBytes()) { "Truncated clan-settings banned names" }
        val banned = List(bannedCount) { buffer.readNativeString() }
        val parameters =
            if (version >= PARAMETERS_VERSION) {
                val count = buffer.g2()
                require(count <= buffer.readableBytes() / 4) { "Truncated clan-settings parameters" }
                List(count) {
                    val keyAndType = buffer.g4()
                    val key = keyAndType and PARAMETER_KEY_MASK
                    when (keyAndType ushr PARAMETER_TYPE_SHIFT) {
                        INT_PARAMETER -> ClanSettingsFull.IntParameter(key, buffer.g4())
                        LONG_PARAMETER -> ClanSettingsFull.LongParameter(key, buffer.g8())
                        STRING_PARAMETER -> ClanSettingsFull.StringParameter(key, buffer.readNativeString())
                        else -> ClanSettingsFull.NullParameter(key)
                    }
                }
            } else {
                emptyList()
            }
        return ClanSettingsFull(
            channelIndex,
            ClanSettingsFull.Settings(
                version,
                flags,
                updateNumber,
                legacyTimestamp,
                name,
                extra,
                allowGuests,
                rank0,
                rank1,
                rank2,
                headerBoolean,
                members,
                banned,
                parameters,
            ),
        )
    }

    private companion object {
        const val IDENTITY_FLAGS = 0x3
        const val HAS_NAMES = 0x2
        const val MEMBER_BITS_VERSION = 2
        const val PARAMETERS_VERSION = 3
        const val EXTRA_FIELD_VERSION = 4
        const val JOIN_DAY_VERSION = 5
        const val MEMBER_MUTED_VERSION = 6
        const val PARAMETER_KEY_MASK = 0x3FFF_FFFF
        const val PARAMETER_TYPE_SHIFT = 30
        const val INT_PARAMETER = 0
        const val LONG_PARAMETER = 1
        const val STRING_PARAMETER = 2
    }
}
