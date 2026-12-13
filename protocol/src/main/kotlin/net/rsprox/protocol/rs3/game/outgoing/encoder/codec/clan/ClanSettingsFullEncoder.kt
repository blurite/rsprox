package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsFull
import net.rsprox.protocol.toInt

@Consistent
public class ClanSettingsFullEncoder<P : ServerProt>(
    override val prot: P,
    private val definitions: Rs3PacketDefinitions?,
) : MessageEncoder<P, ClanSettingsFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanSettingsFull,
    ) {
        buffer.p1(message.channelIndex)
        val settings = message.settings ?: return
        val version = settings.version
        require(version in 1..MEMBER_MUTED_VERSION)
        require(settings.flags and IDENTITY_FLAGS == HAS_NAMES)
        require(settings.members.size <= UShort.MAX_VALUE.toInt())
        require(settings.banned.size <= UByte.MAX_VALUE.toInt())
        buffer.p1(version)
        buffer.p1(settings.flags)
        buffer.p4(settings.updateNumber)
        buffer.p4(settings.legacyTimestamp)
        buffer.p2(settings.members.size)
        buffer.p1(settings.banned.size)
        buffer.pStringCp1252(settings.name)
        if (version >= EXTRA_FIELD_VERSION) {
            buffer.p4(requireNotNull(settings.extra))
        }
        buffer.p1(settings.allowGuests.toInt())
        buffer.p1(settings.rank0)
        buffer.p1(settings.rank1)
        buffer.p1(settings.rank2)
        buffer.p1(settings.headerBoolean.toInt())
        for (member in settings.members) {
            buffer.pStringCp1252(member.name)
            buffer.p1(member.rank)
            if (version >= MEMBER_BITS_VERSION) {
                buffer.p4(requireNotNull(member.bits))
            }
            if (version >= JOIN_DAY_VERSION) {
                buffer.p2(requireNotNull(member.joinedDay))
            }
            if (version >= MEMBER_MUTED_VERSION) {
                buffer.p1(requireNotNull(member.muted).toInt())
            }
        }
        for (name in settings.banned) {
            buffer.pStringCp1252(name)
        }
        if (version >= PARAMETERS_VERSION) {
            require(settings.parameters.size <= UShort.MAX_VALUE.toInt())
            buffer.p2(settings.parameters.size)
            for (parameter in settings.parameters) {
                require(parameter.key in 0..PARAMETER_KEY_MASK)
                when (parameter) {
                    is ClanSettingsFull.IntParameter -> {
                        buffer.p4((INT_PARAMETER shl PARAMETER_TYPE_SHIFT) or parameter.key)
                        buffer.p4(parameter.value)
                    }
                    is ClanSettingsFull.LongParameter -> {
                        buffer.p4((LONG_PARAMETER shl PARAMETER_TYPE_SHIFT) or parameter.key)
                        buffer.p8(parameter.value)
                    }
                    is ClanSettingsFull.StringParameter -> {
                        buffer.p4((STRING_PARAMETER shl PARAMETER_TYPE_SHIFT) or parameter.key)
                        buffer.pStringCp1252(parameter.value)
                    }
                    is ClanSettingsFull.NullParameter -> buffer.p4((3 shl PARAMETER_TYPE_SHIFT) or parameter.key)
                }
            }
        }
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
