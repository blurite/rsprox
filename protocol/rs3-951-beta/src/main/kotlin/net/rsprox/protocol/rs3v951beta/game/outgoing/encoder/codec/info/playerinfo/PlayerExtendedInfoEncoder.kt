package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.info.playerinfo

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
        SEQUENCE(4),
        EXACT_MOVE(2),
        APPEARANCE(3),
        FACE_ENTITY(5),
        UNUSED_17(17),
        TINTING(19),
        UNUSED_22(22),
        VARP_FULL(21),
        UNUSED_24(24),
        HITMARKS_AND_HEADBARS_V2(25),
        UNUSED_8(8),
        FACE_ANGLE(0),
        SAY_V2(23),
        VARP_DELTA(20),
        HEAD_ICONS(15),
        UNUSED_1(1),
        UNUSED_11(11),
        CLAN_MEMBER(16),
        UNUSED_9(9),
        HITMARKS_AND_HEADBARS_V1(7),
        SPOTANIMS(26),
        ATTACHMENTS(27),
        PLAYER_STATUS(10),
        SAY_V1(14),
        ;

        val flag: Int = 1 shl bit
    }

    private const val SEQUENCE_COUNT = 4
    private const val EXTENDED_HIT = 32767
    private const val EMPTY_HIT = 32766
    private const val REMOVE_HEADBAR = 32767
    private val continuationBits = intArrayOf(6, 12, 18)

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
            is PlayerExtendedInfo.Sequence -> Mask.SEQUENCE
            is PlayerExtendedInfo.ExactMove -> Mask.EXACT_MOVE
            is PlayerExtendedInfo.Appearance, is PlayerExtendedInfo.UndecodedAppearance -> Mask.APPEARANCE
            is PlayerExtendedInfo.FaceEntity -> Mask.FACE_ENTITY
            is PlayerExtendedInfo.UnusedFields ->
                when (value.bit) {
                    17 -> Mask.UNUSED_17
                    22 -> Mask.UNUSED_22
                    24 -> Mask.UNUSED_24
                    8 -> Mask.UNUSED_8
                    1 -> Mask.UNUSED_1
                    11 -> Mask.UNUSED_11
                    9 -> Mask.UNUSED_9
                    else -> error("Unknown player mask bit ${value.bit}")
                }
            is PlayerExtendedInfo.Tinting -> Mask.TINTING
            is PlayerExtendedInfo.Variables -> if (value.full) Mask.VARP_FULL else Mask.VARP_DELTA
            is PlayerExtendedInfo.Hits -> {
                if (value.wide) Mask.HITMARKS_AND_HEADBARS_V2 else Mask.HITMARKS_AND_HEADBARS_V1
            }
            is PlayerExtendedInfo.FaceAngle -> Mask.FACE_ANGLE
            is PlayerExtendedInfo.SayV2 -> Mask.SAY_V2
            is PlayerExtendedInfo.HeadIcons -> Mask.HEAD_ICONS
            is PlayerExtendedInfo.ClanMember -> Mask.CLAN_MEMBER
            is PlayerExtendedInfo.Spotanims -> Mask.SPOTANIMS
            is PlayerExtendedInfo.Attachments -> Mask.ATTACHMENTS
            is PlayerExtendedInfo.PlayerStatus -> Mask.PLAYER_STATUS
            is PlayerExtendedInfo.SayV1 -> Mask.SAY_V1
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
            Mask.SEQUENCE -> {
                val mask = value as PlayerExtendedInfo.Sequence
                require(mask.ids.size == SEQUENCE_COUNT)
                for (id in mask.ids) {
                    buffer.pSmart2or4null(id)
                }
                buffer.p1Alt1(mask.delay)
            }
            Mask.EXACT_MOVE -> {
                val mask = value as PlayerExtendedInfo.ExactMove
                buffer.p1(mask.deltaX1)
                buffer.p1Alt3(mask.deltaZ1)
                buffer.p1Alt3(mask.deltaX2)
                buffer.p1Alt2(mask.deltaZ2)
                buffer.p1Alt2(mask.deltaLevel1)
                buffer.p1Alt3(mask.deltaLevel2)
                buffer.p2(mask.delay1)
                buffer.p2Alt1(mask.delay2)
                buffer.p2Alt2(mask.angle)
            }
            Mask.APPEARANCE -> {
                writeAppearance(buffer, value, definitions)
            }
            Mask.FACE_ENTITY -> {
                val mask = value as PlayerExtendedInfo.FaceEntity
                buffer.p3Alt2(mask.target)
            }
            Mask.UNUSED_17 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p1Alt3(unused.fields[0])
                buffer.p2Alt1(unused.fields[1])
                buffer.p2(unused.fields[2])
                buffer.p2(unused.fields[3])
            }
            Mask.TINTING -> {
                val mask = value as PlayerExtendedInfo.Tinting
                buffer.p1Alt2(mask.hue)
                buffer.p1Alt2(mask.saturation)
                buffer.p1Alt3(mask.lightness)
                buffer.p1(mask.weight)
                buffer.p2(mask.start)
                buffer.p2Alt3(mask.end)
            }
            Mask.UNUSED_22 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt3(unused.fields[0])
                buffer.p4(unused.fields[1])
                buffer.p1Alt3(unused.fields[2])
            }
            Mask.VARP_FULL -> {
                writeVariables(buffer, value as PlayerExtendedInfo.Variables)
            }
            Mask.UNUSED_24 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt3(unused.fields[0])
                buffer.p4Alt3(unused.fields[1])
                buffer.p1Alt2(unused.fields[2])
            }
            Mask.HITMARKS_AND_HEADBARS_V2 -> {
                writeHits(buffer, value as PlayerExtendedInfo.Hits)
            }
            Mask.UNUSED_8 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt2(unused.fields[0])
                buffer.p4Alt3(unused.fields[1])
                buffer.p1Alt1(unused.fields[2])
            }
            Mask.FACE_ANGLE -> {
                val mask = value as PlayerExtendedInfo.FaceAngle
                buffer.p2Alt3(mask.angle)
            }
            Mask.SAY_V2 -> {
                val mask = value as PlayerExtendedInfo.SayV2
                buffer.pStringCp1252(mask.text)
                buffer.p1(mask.flags)
            }
            Mask.VARP_DELTA -> {
                writeVariables(buffer, value as PlayerExtendedInfo.Variables)
            }
            Mask.HEAD_ICONS -> {
                writeHeadIcons(buffer, value as PlayerExtendedInfo.HeadIcons)
            }
            Mask.UNUSED_1 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt3(unused.fields[0])
                buffer.p4Alt3(unused.fields[1])
                buffer.p1(unused.fields[2])
            }
            Mask.UNUSED_11 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p2Alt2(unused.fields[0])
                buffer.p4Alt3(unused.fields[1])
                buffer.p1Alt3(unused.fields[2])
            }
            Mask.CLAN_MEMBER -> {
                val mask = value as PlayerExtendedInfo.ClanMember
                buffer.p1Alt3(mask.enabled.toInt())
            }
            Mask.UNUSED_9 -> {
                val unused = value as PlayerExtendedInfo.UnusedFields
                buffer.p1Alt3(unused.fields[0])
                buffer.p1Alt3(unused.fields[1])
                buffer.p2Alt3(unused.fields[2])
            }
            Mask.HITMARKS_AND_HEADBARS_V1 -> {
                writeHits(buffer, value as PlayerExtendedInfo.Hits)
            }
            Mask.SPOTANIMS -> {
                writeSpotanims(buffer, value as PlayerExtendedInfo.Spotanims)
            }
            Mask.ATTACHMENTS -> {
                writeAttachments(buffer, value as PlayerExtendedInfo.Attachments)
            }
            Mask.PLAYER_STATUS -> {
                val mask = value as PlayerExtendedInfo.PlayerStatus
                buffer.p1Alt1(mask.value)
            }
            Mask.SAY_V1 -> {
                val mask = value as PlayerExtendedInfo.SayV1
                buffer.pStringCp1252(mask.text)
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
            buffer.p1Alt1(bytes[index].toInt())
        }
    }

    private fun writeHeadIcons(
        buffer: JagByteBuf,
        icons: PlayerExtendedInfo.HeadIcons,
    ) {
        val bytes = encodePlayerHeadIcons(icons)
        require(bytes.size <= UByte.MAX_VALUE.toInt())
        buffer.p1Alt1(bytes.size)
        for (index in bytes.indices.reversed()) {
            buffer.p1Alt1(bytes[index].toInt())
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
            buffer.p1Alt2(spotanim.slot)
            buffer.p2Alt2(spotanim.id)
            buffer.p4Alt3(spotanim.packedHeightDelay)
            buffer.p1Alt1(spotanim.rotationFlags)
            buffer.p3Alt3(spotanim.packedOffsets)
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
                buffer.p1Alt2(tag)
            } else {
                buffer.p1(tag)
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
        buffer.p1Alt3(attachments.count)
        for (attachment in attachments.attachments) {
            buffer.p2Alt1(attachment.flags)
            buffer.p2Alt2(attachment.slot)
            if (attachment.flags and 0xC00 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.id))
            }
            if (attachment.flags and 0x1 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.translation.x))
            }
            if (attachment.flags and 0x2 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.translation.y))
            }
            if (attachment.flags and 0x4 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.translation.z))
            }
            if (attachment.flags and 0x8 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.rotation.x))
            }
            if (attachment.flags and 0x10 != 0) {
                buffer.p4(requireNotNull(attachment.rotation.y))
            }
            if (attachment.flags and 0x20 != 0) {
                buffer.p4(requireNotNull(attachment.rotation.z))
            }
            if (attachment.flags and 0x80 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.scale.x))
            }
            if (attachment.flags and 0x100 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.scale.y))
            }
            if (attachment.flags and 0x200 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.scale.z))
            }
        }
    }

    private fun writeHits(
        buffer: JagByteBuf,
        hits: PlayerExtendedInfo.Hits,
    ) {
        val wide = hits.wide
        require(hits.hits.size <= UByte.MAX_VALUE.toInt() && hits.headbars.size <= UByte.MAX_VALUE.toInt())
        buffer.p1(hits.hits.size)
        for (hit in hits.hits) {
            when {
                hit.secondaryType != -1 -> {
                    buffer.pSmart1or2(EXTENDED_HIT)
                    buffer.pSmart1or2(hit.type)
                    if (wide) {
                        buffer.p4Alt3(hit.value)
                    } else {
                        buffer.pSmart1or2(hit.value)
                    }
                    buffer.pSmart1or2(hit.secondaryType)
                    if (wide) {
                        buffer.p4Alt2(hit.secondaryValue)
                    } else {
                        buffer.pSmart1or2(hit.secondaryValue)
                    }
                }
                hit.type == -1 -> {
                    buffer.pSmart1or2(EMPTY_HIT)
                    if (wide) {
                        buffer.p1Alt3(hit.value)
                    } else {
                        buffer.p1(hit.value)
                    }
                }
                else -> {
                    buffer.pSmart1or2(hit.type)
                    if (wide) {
                        buffer.p4Alt3(hit.value)
                    } else {
                        buffer.pSmart1or2(hit.value)
                    }
                }
            }
            buffer.pSmart1or2(hit.delay)
        }
        buffer.p1Alt2(hits.headbars.size)
        for (headbar in hits.headbars) {
            writeHeadbar(buffer, headbar)
        }
    }

    private fun writeHeadbar(
        buffer: JagByteBuf,
        headbar: Headbar,
    ) {
        buffer.pSmart1or2(headbar.type)
        when (headbar) {
            is Headbar.Remove -> buffer.pSmart1or2(REMOVE_HEADBAR)
            is Headbar.Update -> {
                buffer.pSmart1or2(headbar.duration)
                buffer.pSmart1or2(headbar.delay)
                buffer.p1(headbar.startFill)
                if (headbar.duration != 0) {
                    buffer.p1Alt3(headbar.endFill)
                }
                val secondary = headbar.secondary
                buffer.pSmart1or2((secondary?.id ?: -1) + 1)
                if (secondary != null) {
                    buffer.p1(secondary.startFill)
                    if (headbar.duration != 0) {
                        buffer.p1Alt2(secondary.endFill)
                    }
                }
            }
        }
    }
}
