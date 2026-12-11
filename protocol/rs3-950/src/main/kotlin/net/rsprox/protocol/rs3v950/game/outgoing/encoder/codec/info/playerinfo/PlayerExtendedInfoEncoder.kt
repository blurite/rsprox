package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.info.playerinfo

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
        SPOTANIMS(26),
        UNUSED_8(8),
        UNUSED_20(20),
        SEQUENCE(3),
        CLAN_MEMBER(23),
        FACE_ENTITY(7),
        UNUSED_12(12),
        UNUSED_24(24),
        VARP_DELTA(19),
        HITMARKS_AND_HEADBARS_V1(6),
        HEAD_ICONS(11),
        SAY_V2(22),
        APPEARANCE(5),
        EXACT_MOVE(0),
        VARP_FULL(17),
        TINTING(21),
        UNUSED_16(16),
        HITMARKS_AND_HEADBARS_V2(25),
        ATTACHMENTS(27),
        PLAYER_STATUS(9),
        SAY_V1(10),
        FACE_ANGLE(1),
        UNUSED_2(2),
        UNUSED_13(13),
        ;

        val flag: Int = 1 shl bit
    }

    private const val SEQUENCE_COUNT = 4
    private const val EXTENDED_HIT = 32767
    private const val EMPTY_HIT = 32766
    private const val REMOVE_HEADBAR = 32767
    private val continuationBits = intArrayOf(4, 15, 18)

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
            is PlayerExtendedInfo.Spotanims -> Mask.SPOTANIMS
            is PlayerExtendedInfo.Unused ->
                when (value.kind) {
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_8 -> Mask.UNUSED_8
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_20 -> Mask.UNUSED_20
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_12 -> Mask.UNUSED_12
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_24 -> Mask.UNUSED_24
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_2 -> Mask.UNUSED_2
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_13 -> Mask.UNUSED_13
                }
            is PlayerExtendedInfo.Sequence -> Mask.SEQUENCE
            is PlayerExtendedInfo.ClanMember -> Mask.CLAN_MEMBER
            is PlayerExtendedInfo.FaceEntity -> Mask.FACE_ENTITY
            is PlayerExtendedInfo.Variables -> if (!value.full) Mask.VARP_DELTA else Mask.VARP_FULL
            is PlayerExtendedInfo.Hits -> {
                if (!value.wide) Mask.HITMARKS_AND_HEADBARS_V1 else Mask.HITMARKS_AND_HEADBARS_V2
            }
            is PlayerExtendedInfo.HeadIcons -> Mask.HEAD_ICONS
            is PlayerExtendedInfo.SayV2 -> Mask.SAY_V2
            is PlayerExtendedInfo.Appearance, is PlayerExtendedInfo.UndecodedAppearance -> Mask.APPEARANCE
            is PlayerExtendedInfo.ExactMove -> Mask.EXACT_MOVE
            is PlayerExtendedInfo.Tinting -> Mask.TINTING
            is PlayerExtendedInfo.UnusedMask16 -> Mask.UNUSED_16
            is PlayerExtendedInfo.Attachments -> Mask.ATTACHMENTS
            is PlayerExtendedInfo.PlayerStatus -> Mask.PLAYER_STATUS
            is PlayerExtendedInfo.SayV1 -> Mask.SAY_V1
            is PlayerExtendedInfo.FaceAngle -> Mask.FACE_ANGLE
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
            Mask.SPOTANIMS -> {
                writeSpotanims(buffer, value as PlayerExtendedInfo.Spotanims)
            }
            Mask.UNUSED_8 -> {
                val unused = value as PlayerExtendedInfo.Unused
                buffer.p1Alt3(unused.field0)
                buffer.p1Alt1(unused.field1)
                buffer.p2(unused.field2)
            }
            Mask.UNUSED_20 -> {
                val unused = value as PlayerExtendedInfo.Unused
                buffer.p2Alt2(unused.field0)
                buffer.p4Alt2(unused.field1)
                buffer.p1Alt1(unused.field2)
            }
            Mask.SEQUENCE -> {
                val mask = value as PlayerExtendedInfo.Sequence
                require(mask.ids.size == SEQUENCE_COUNT)
                for (id in mask.ids) {
                    buffer.pSmart2or4null(id)
                }
                buffer.p1(mask.delay)
            }
            Mask.CLAN_MEMBER -> {
                val mask = value as PlayerExtendedInfo.ClanMember
                buffer.p1Alt3(mask.enabled.toInt())
            }
            Mask.FACE_ENTITY -> {
                val mask = value as PlayerExtendedInfo.FaceEntity
                buffer.p3Alt1(mask.target)
            }
            Mask.UNUSED_12 -> {
                val unused = value as PlayerExtendedInfo.Unused
                buffer.p2Alt2(unused.field0)
                buffer.p4(unused.field1)
                buffer.p1(unused.field2)
            }
            Mask.UNUSED_24 -> {
                val unused = value as PlayerExtendedInfo.Unused
                buffer.p2Alt1(unused.field0)
                buffer.p4Alt1(unused.field1)
                buffer.p1Alt1(unused.field2)
            }
            Mask.VARP_DELTA -> {
                writeVariables(buffer, value as PlayerExtendedInfo.Variables)
            }
            Mask.HITMARKS_AND_HEADBARS_V1 -> {
                writeHits(buffer, value as PlayerExtendedInfo.Hits)
            }
            Mask.HEAD_ICONS -> {
                writeHeadIcons(buffer, value as PlayerExtendedInfo.HeadIcons)
            }
            Mask.SAY_V2 -> {
                val mask = value as PlayerExtendedInfo.SayV2
                buffer.pStringCp1252(mask.text)
                buffer.p1(mask.flags)
            }
            Mask.APPEARANCE -> {
                writeAppearance(buffer, value, definitions)
            }
            Mask.EXACT_MOVE -> {
                val mask = value as PlayerExtendedInfo.ExactMove
                buffer.p1Alt3(mask.deltaX1)
                buffer.p1(mask.deltaZ1)
                buffer.p1Alt2(mask.deltaX2)
                buffer.p1Alt1(mask.deltaZ2)
                buffer.p1Alt2(mask.deltaLevel1)
                buffer.p1Alt3(mask.deltaLevel2)
                buffer.p2Alt1(mask.delay1)
                buffer.p2(mask.delay2)
                buffer.p2Alt1(mask.angle)
            }
            Mask.VARP_FULL -> {
                writeVariables(buffer, value as PlayerExtendedInfo.Variables)
            }
            Mask.TINTING -> {
                val mask = value as PlayerExtendedInfo.Tinting
                buffer.p1(mask.hue)
                buffer.p1Alt3(mask.saturation)
                buffer.p1(mask.lightness)
                buffer.p1Alt3(mask.weight)
                buffer.p2Alt3(mask.start)
                buffer.p2(mask.end)
            }
            Mask.UNUSED_16 -> {
                val unused = value as PlayerExtendedInfo.UnusedMask16
                buffer.p1(unused.field0)
                buffer.p2Alt3(unused.field1)
                buffer.p2Alt3(unused.field2)
                buffer.p2Alt3(unused.field3)
            }
            Mask.HITMARKS_AND_HEADBARS_V2 -> {
                writeHits(buffer, value as PlayerExtendedInfo.Hits)
            }
            Mask.ATTACHMENTS -> {
                writeAttachments(buffer, value as PlayerExtendedInfo.Attachments)
            }
            Mask.PLAYER_STATUS -> {
                val mask = value as PlayerExtendedInfo.PlayerStatus
                buffer.p1Alt2(mask.value)
            }
            Mask.SAY_V1 -> {
                val mask = value as PlayerExtendedInfo.SayV1
                buffer.pStringCp1252(mask.text)
            }
            Mask.FACE_ANGLE -> {
                val mask = value as PlayerExtendedInfo.FaceAngle
                buffer.p2(mask.angle)
            }
            Mask.UNUSED_2 -> {
                val unused = value as PlayerExtendedInfo.Unused
                buffer.p2Alt1(unused.field0)
                buffer.p4Alt3(unused.field1)
                buffer.p1(unused.field2)
            }
            Mask.UNUSED_13 -> {
                val unused = value as PlayerExtendedInfo.Unused
                buffer.p2Alt2(unused.field0)
                buffer.p4Alt2(unused.field1)
                buffer.p1Alt2(unused.field2)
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
        buffer.p1Alt1(bytes.size)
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
        buffer.p1Alt2(bytes.size)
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
            buffer.p1Alt3(spotanim.slot)
            buffer.p2Alt3(spotanim.id)
            buffer.p4Alt1(spotanim.packedHeightDelay)
            buffer.p1(spotanim.rotationFlags)
            buffer.p3Alt1(spotanim.packedOffsets)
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
        buffer.p1Alt3(attachments.count)
        for (attachment in attachments.attachments) {
            buffer.p2Alt2(attachment.flags)
            buffer.p2(attachment.slot)
            if (attachment.flags and 0xC00 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.id))
            }
            if (attachment.flags and 0x1 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.translation.x))
            }
            if (attachment.flags and 0x2 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.translation.y))
            }
            if (attachment.flags and 0x4 != 0) {
                buffer.p4(requireNotNull(attachment.translation.z))
            }
            if (attachment.flags and 0x8 != 0) {
                buffer.p4(requireNotNull(attachment.rotation.x))
            }
            if (attachment.flags and 0x10 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.rotation.y))
            }
            if (attachment.flags and 0x20 != 0) {
                buffer.p4(requireNotNull(attachment.rotation.z))
            }
            if (attachment.flags and 0x80 != 0) {
                buffer.p4(requireNotNull(attachment.scale.x))
            }
            if (attachment.flags and 0x100 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.scale.y))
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
            buffer.p1Alt1(hits.hits.size)
        }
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
                        buffer.p4Alt1(hit.secondaryValue)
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
                    buffer.p1Alt1(headbar.startFill)
                } else {
                    buffer.p1Alt2(headbar.startFill)
                }
                if (headbar.duration != 0) {
                    if (wide) {
                        buffer.p1Alt1(headbar.endFill)
                    } else {
                        buffer.p1Alt3(headbar.endFill)
                    }
                }
                val secondary = headbar.secondary
                buffer.pSmart1or2((secondary?.id ?: -1) + 1)
                if (secondary != null) {
                    if (wide) {
                        buffer.p1(secondary.startFill)
                    } else {
                        buffer.p1Alt1(secondary.startFill)
                    }
                    if (headbar.duration != 0) {
                        if (wide) {
                            buffer.p1(secondary.endFill)
                        } else {
                            buffer.p1Alt1(secondary.endFill)
                        }
                    }
                }
            }
        }
    }
}
