package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.info.playerinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3AppearanceDefinitions
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.info.playerinfo.encodePlayerAppearance
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.info.playerinfo.encodePlayerHeadIcons
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo.Headbar
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo.VariableValue
import net.rsprox.protocol.toInt

internal object PlayerExtendedInfoEncoder {
    private enum class Mask(
        val bit: Int,
    ) {
        HITMARKS_AND_HEADBARS_V1(5),
        APPEARANCE(2),
        ATTACHMENTS(25),
        CLAN_MEMBER(20),
        SAY_V2(22),
        UNUSED_10(10),
        HEAD_ICONS(13),
        FACE_ENTITY(1),
        HITMARKS_AND_HEADBARS_V2(26),
        SPOTANIMS(27),
        UNUSED_3(3),
        VARP_DELTA(23),
        PLAYER_STATUS(11),
        VARP_FULL(16),
        UNUSED_8(8),
        UNUSED_19(19),
        UNUSED_14(14),
        SAY_V1(15),
        UNUSED_17(17),
        FACE_ANGLE(4),
        SEQUENCE(0),
        TINTING(21),
        UNUSED_24(24),
        EXACT_MOVE(6),
        ;

        val flag: Int = 1 shl bit
    }

    private const val SEQUENCE_COUNT = 4
    private const val EXTENDED_HIT = 32767
    private const val EMPTY_HIT = 32766
    private const val REMOVE_HEADBAR = 32767
    private val continuationBits = intArrayOf(7, 12, 18)

    fun encode(
        buffer: JagByteBuf,
        updates: List<PlayerExtendedInfo>,
        definitions: Rs3AppearanceDefinitions?,
    ) {
        val byMask = updates.associateBy(::maskFor)
        require(byMask.size == updates.size) { "Duplicate player extension mask" }
        var flags = byMask.keys.fold(0) { flags, mask -> flags or mask.flag }
        var byteCount = 1
        for ((index, bit) in continuationBits.withIndex()) {
            if (flags ushr ((index + 1) * Byte.SIZE_BITS) == 0) {
                break
            }
            flags = flags or (1 shl bit)
            byteCount++
        }
        repeat(byteCount) { index ->
            buffer.p1(flags ushr (index * Byte.SIZE_BITS))
        }
        for (mask in Mask.entries) {
            val value = byMask[mask] ?: continue
            writeMask(buffer, mask, value, definitions)
        }
    }

    private fun maskFor(value: PlayerExtendedInfo): Mask {
        return when (value) {
            is PlayerExtendedInfo.Hits -> {
                if (!value.wide) Mask.HITMARKS_AND_HEADBARS_V1 else Mask.HITMARKS_AND_HEADBARS_V2
            }
            is PlayerExtendedInfo.Appearance, is PlayerExtendedInfo.UndecodedAppearance -> Mask.APPEARANCE
            is PlayerExtendedInfo.Attachments -> Mask.ATTACHMENTS
            is PlayerExtendedInfo.ClanMember -> Mask.CLAN_MEMBER
            is PlayerExtendedInfo.SayV2 -> Mask.SAY_V2
            is PlayerExtendedInfo.UnusedFields ->
                when (value.bit) {
                    10 -> Mask.UNUSED_10
                    3 -> Mask.UNUSED_3
                    8 -> Mask.UNUSED_8
                    19 -> Mask.UNUSED_19
                    14 -> Mask.UNUSED_14
                    17 -> Mask.UNUSED_17
                    24 -> Mask.UNUSED_24
                    else -> error("Unknown player mask bit ${value.bit}")
                }
            is PlayerExtendedInfo.HeadIcons -> Mask.HEAD_ICONS
            is PlayerExtendedInfo.FaceEntity -> Mask.FACE_ENTITY
            is PlayerExtendedInfo.Spotanims -> Mask.SPOTANIMS
            is PlayerExtendedInfo.Variables -> if (!value.full) Mask.VARP_DELTA else Mask.VARP_FULL
            is PlayerExtendedInfo.PlayerStatus -> Mask.PLAYER_STATUS
            is PlayerExtendedInfo.SayV1 -> Mask.SAY_V1
            is PlayerExtendedInfo.FaceAngle -> Mask.FACE_ANGLE
            is PlayerExtendedInfo.Sequence -> Mask.SEQUENCE
            is PlayerExtendedInfo.Tinting -> Mask.TINTING
            is PlayerExtendedInfo.ExactMove -> Mask.EXACT_MOVE
            else -> error("Player extension is not defined for this revision")
        }
    }

    private fun writeMask(
        buffer: JagByteBuf,
        key: Mask,
        value: PlayerExtendedInfo,
        definitions: Rs3AppearanceDefinitions?,
    ) {
        when (key) {
            Mask.HITMARKS_AND_HEADBARS_V1 -> {
                writeHits(buffer, value as PlayerExtendedInfo.Hits)
            }
            Mask.APPEARANCE -> {
                writeAppearance(buffer, value, definitions)
            }
            Mask.ATTACHMENTS -> {
                writeAttachments(buffer, value as PlayerExtendedInfo.Attachments)
            }
            Mask.CLAN_MEMBER -> {
                val mask = value as PlayerExtendedInfo.ClanMember
                buffer.p1(mask.enabled.toInt())
            }
            Mask.SAY_V2 -> {
                val mask = value as PlayerExtendedInfo.SayV2
                buffer.pStringCp1252(mask.text)
                buffer.p1(mask.flags)
            }
            Mask.UNUSED_10 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt3(unused.fields[0])
                buffer.p4Alt1(unused.fields[1])
                buffer.p1Alt3(unused.fields[2])
            }
            Mask.HEAD_ICONS -> {
                writeHeadIcons(buffer, value as PlayerExtendedInfo.HeadIcons)
            }
            Mask.FACE_ENTITY -> {
                val mask = value as PlayerExtendedInfo.FaceEntity
                buffer.p3Alt2(mask.target)
            }
            Mask.HITMARKS_AND_HEADBARS_V2 -> {
                writeHits(buffer, value as PlayerExtendedInfo.Hits)
            }
            Mask.SPOTANIMS -> {
                writeSpotanims(buffer, value as PlayerExtendedInfo.Spotanims)
            }
            Mask.UNUSED_3 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt2(unused.fields[0])
                buffer.p4Alt3(unused.fields[1])
                buffer.p1Alt3(unused.fields[2])
            }
            Mask.VARP_DELTA -> {
                writeVariables(buffer, value as PlayerExtendedInfo.Variables)
            }
            Mask.PLAYER_STATUS -> {
                val mask = value as PlayerExtendedInfo.PlayerStatus
                buffer.p1Alt2(mask.value)
            }
            Mask.VARP_FULL -> {
                writeVariables(buffer, value as PlayerExtendedInfo.Variables)
            }
            Mask.UNUSED_8 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p1Alt2(unused.fields[0])
                buffer.p1Alt2(unused.fields[1])
                buffer.p2(unused.fields[2])
            }
            Mask.UNUSED_19 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p1Alt1(unused.fields[0])
                buffer.p2Alt1(unused.fields[1])
                buffer.p2Alt1(unused.fields[2])
                buffer.p2Alt2(unused.fields[3])
            }
            Mask.UNUSED_14 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt1(unused.fields[0])
                buffer.p4Alt3(unused.fields[1])
                buffer.p1Alt2(unused.fields[2])
            }
            Mask.SAY_V1 -> {
                val mask = value as PlayerExtendedInfo.SayV1
                buffer.pStringCp1252(mask.text)
            }
            Mask.UNUSED_17 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt2(unused.fields[0])
                buffer.p4Alt2(unused.fields[1])
                buffer.p1Alt1(unused.fields[2])
            }
            Mask.FACE_ANGLE -> {
                val mask = value as PlayerExtendedInfo.FaceAngle
                buffer.p2(mask.angle)
            }
            Mask.SEQUENCE -> {
                val mask = value as PlayerExtendedInfo.Sequence
                require(mask.ids.size == SEQUENCE_COUNT)
                for (id in mask.ids) {
                    buffer.pSmart2or4null(id)
                }
                buffer.p1Alt2(mask.delay)
            }
            Mask.TINTING -> {
                val mask = value as PlayerExtendedInfo.Tinting
                buffer.p1Alt3(mask.hue)
                buffer.p1Alt3(mask.saturation)
                buffer.p1(mask.lightness)
                buffer.p1Alt2(mask.weight)
                buffer.p2Alt3(mask.start)
                buffer.p2(mask.end)
            }
            Mask.UNUSED_24 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt3(unused.fields[0])
                buffer.p4Alt1(unused.fields[1])
                buffer.p1Alt3(unused.fields[2])
            }
            Mask.EXACT_MOVE -> {
                val mask = value as PlayerExtendedInfo.ExactMove
                buffer.p1(mask.deltaX1)
                buffer.p1Alt2(mask.deltaZ1)
                buffer.p1Alt2(mask.deltaX2)
                buffer.p1Alt1(mask.deltaZ2)
                buffer.p1Alt1(mask.deltaLevel1)
                buffer.p1Alt3(mask.deltaLevel2)
                buffer.p2Alt3(mask.delay1)
                buffer.p2(mask.delay2)
                buffer.p2Alt1(mask.angle)
            }
        }
    }

    private fun writeAppearance(
        buffer: JagByteBuf,
        appearance: PlayerExtendedInfo,
        definitions: Rs3AppearanceDefinitions?,
    ) {
        val bytes = encodePlayerAppearance(appearance, definitions)
        require(bytes.size <= UByte.MAX_VALUE.toInt())
        buffer.p1Alt3(bytes.size)
        for (index in bytes.indices) {
            buffer.p1(bytes[index].toInt())
        }
    }

    private fun writeHeadIcons(
        buffer: JagByteBuf,
        icons: PlayerExtendedInfo.HeadIcons,
    ) {
        val bytes = encodePlayerHeadIcons(icons)
        require(bytes.size <= UByte.MAX_VALUE.toInt())
        buffer.p1Alt2(bytes.size)
        for (index in bytes.indices.reversed()) {
            buffer.p1(bytes[index].toInt())
        }
    }

    private fun writeSpotanims(
        buffer: JagByteBuf,
        spotanims: PlayerExtendedInfo.Spotanims,
    ) {
        require(
            spotanims.removals.size <= UByte.MAX_VALUE.toInt() && spotanims.additions.size <= UByte.MAX_VALUE.toInt(),
        )
        buffer.p1(spotanims.removals.size)
        for (slot in spotanims.removals) {
            buffer.p2(slot)
        }
        buffer.p1(spotanims.additions.size)
        for (spotanim in spotanims.additions) {
            buffer.p1Alt1(spotanim.slot)
            buffer.p2Alt3(spotanim.id)
            buffer.p4Alt3(spotanim.packedHeightDelay)
            buffer.p1(spotanim.rotationFlags)
            buffer.p3(spotanim.packedOffsets)
        }
    }

    private fun writeVariables(
        buffer: JagByteBuf,
        variables: PlayerExtendedInfo.Variables,
    ) {
        require(variables.entries.size <= UByte.MAX_VALUE.toInt())
        buffer.p2(variables.reservedPrefix)
        buffer.p1(variables.entries.size)
        for ((id, value) in variables.entries) {
            val tag =
                when (value) {
                    is VariableValue.IntegerValue -> 0
                    is VariableValue.LongValue -> 1
                    is VariableValue.StringValue -> 2
                    is VariableValue.Coordinate -> 3
                }
            if (variables.full) {
                buffer.p1Alt1(tag)
            } else {
                buffer.p1Alt2(tag)
            }
            buffer.p2(id)
            when (value) {
                is VariableValue.IntegerValue -> buffer.p4(value.value)
                is VariableValue.LongValue -> buffer.p8(value.value)
                is VariableValue.StringValue -> buffer.pStringCp1252(value.value)
                is VariableValue.Coordinate -> {
                    buffer.p1(value.level)
                    buffer.p4(value.x)
                    buffer.p4(value.y)
                    buffer.p4(value.z)
                }
            }
        }
    }

    private fun writeAttachments(
        buffer: JagByteBuf,
        attachments: PlayerExtendedInfo.Attachments,
    ) {
        require(attachments.attachments.size == attachments.count.coerceAtLeast(0))
        buffer.p1Alt1(attachments.count)
        for (attachment in attachments.attachments) {
            buffer.p2Alt1(attachment.flags)
            buffer.p2Alt2(attachment.slot)
            if (attachment.flags and 0xC00 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.id))
            }
            if (attachment.flags and 0x1 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.translation.x))
            }
            if (attachment.flags and 0x2 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.translation.y))
            }
            if (attachment.flags and 0x4 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.translation.z))
            }
            if (attachment.flags and 0x8 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.rotation.x))
            }
            if (attachment.flags and 0x10 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.rotation.y))
            }
            if (attachment.flags and 0x20 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.rotation.z))
            }
            if (attachment.flags and 0x80 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.scale.x))
            }
            if (attachment.flags and 0x100 != 0) {
                buffer.p4(requireNotNull(attachment.scale.y))
            }
            if (attachment.flags and 0x200 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.scale.z))
            }
        }
    }

    private fun writeHits(
        buffer: JagByteBuf,
        hits: PlayerExtendedInfo.Hits,
    ) {
        val wide = hits.wide
        require(hits.hits.size <= UByte.MAX_VALUE.toInt() && hits.headbars.size <= UByte.MAX_VALUE.toInt())
        if (wide) {
            buffer.p1Alt2(hits.hits.size)
        } else {
            buffer.p1(hits.hits.size)
        }
        for (hit in hits.hits) {
            when {
                hit.secondaryType != -1 -> {
                    buffer.pSmart1or2(EXTENDED_HIT)
                    buffer.pSmart1or2(hit.type)
                    if (wide) {
                        buffer.p4Alt1(hit.value)
                    } else {
                        buffer.pSmart1or2(hit.value)
                    }
                    buffer.pSmart1or2(hit.secondaryType)
                    if (wide) {
                        buffer.p4Alt1(hit.secondaryValue)
                    } else {
                        buffer.pSmart1or2(hit.secondaryValue)
                    }
                }
                hit.type == -1 -> {
                    buffer.pSmart1or2(EMPTY_HIT)
                    if (wide) {
                        buffer.p1Alt1(hit.value)
                    } else {
                        buffer.p1(hit.value)
                    }
                }
                else -> {
                    buffer.pSmart1or2(hit.type)
                    if (wide) {
                        buffer.p4Alt1(hit.value)
                    } else {
                        buffer.pSmart1or2(hit.value)
                    }
                }
            }
            buffer.pSmart1or2(hit.delay)
        }
        if (wide) {
            buffer.p1Alt1(hits.headbars.size)
        } else {
            buffer.p1Alt2(hits.headbars.size)
        }
        for (headbar in hits.headbars) {
            writeHeadbar(buffer, headbar, wide)
        }
    }

    private fun writeHeadbar(
        buffer: JagByteBuf,
        headbar: Headbar,
        wide: Boolean,
    ) {
        buffer.pSmart1or2(headbar.type)
        when (headbar) {
            is Headbar.Remove -> buffer.pSmart1or2(REMOVE_HEADBAR)
            is Headbar.Update -> {
                buffer.pSmart1or2(headbar.duration)
                buffer.pSmart1or2(headbar.delay)
                if (wide) {
                    buffer.p1Alt2(headbar.startFill)
                } else {
                    buffer.p1Alt1(headbar.startFill)
                }
                if (headbar.duration != 0) {
                    buffer.p1Alt3(headbar.endFill)
                }
                val secondary = headbar.secondary
                buffer.pSmart1or2((secondary?.id ?: -1) + 1)
                if (secondary != null) {
                    buffer.p1Alt1(secondary.startFill)
                    if (headbar.duration != 0) {
                        if (wide) {
                            buffer.p1(secondary.endFill)
                        } else {
                            buffer.p1Alt3(secondary.endFill)
                        }
                    }
                }
            }
        }
    }
}
