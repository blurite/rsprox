package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.info.npcinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.common.TypedVariable
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcMask
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.UnusedExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey
import net.rsprox.protocol.toInt

internal object NpcExtendedInfoEncoder {
    private enum class Mask(
        val bit: Int,
        val key: Rs3NpcUpdateMaskKey? = null,
    ) {
        UNUSED_0(0),
        ATTACHMENTS(33, Rs3NpcUpdateMaskKey.ATTACHMENTS),
        DISABLED_OPS(24, Rs3NpcUpdateMaskKey.DISABLED_OPS),
        HEAD_CUSTOMISATION(16, Rs3NpcUpdateMaskKey.HEAD_CUSTOMISATION),
        UNUSED_25(25),
        TRANSFORMATION(3, Rs3NpcUpdateMaskKey.TRANSFORMATION),
        UNUSED_8(8),
        COMBAT_LEVEL_CHANGE(18, Rs3NpcUpdateMaskKey.COMBAT_LEVEL_CHANGE),
        UNUSED_14(14),
        FACE_ENTITY(4, Rs3NpcUpdateMaskKey.FACE_ENTITY),
        SAY(7, Rs3NpcUpdateMaskKey.SAY),
        BAS_OVERRIDE(12, Rs3NpcUpdateMaskKey.BAS_OVERRIDE),
        UNUSED_31(31),
        FACE_TILE(2, Rs3NpcUpdateMaskKey.FACE_TILE),
        HITMARKS_AND_HEADBARS_V2(34, Rs3NpcUpdateMaskKey.HITMARKS_AND_HEADBARS_V2),
        NPC_STATS(23, Rs3NpcUpdateMaskKey.NPC_STATS),
        TINTING(27, Rs3NpcUpdateMaskKey.TINTING),
        SPOTANIM(29, Rs3NpcUpdateMaskKey.SPOTANIM),
        BODY_CUSTOMISATION(11, Rs3NpcUpdateMaskKey.BODY_CUSTOMISATION),
        PRIORITY_OFFSET(32, Rs3NpcUpdateMaskKey.PRIORITY_OFFSET),
        OVERLAP_CULLING(28, Rs3NpcUpdateMaskKey.OVERLAP_CULLING),
        EXACT_MOVE(10, Rs3NpcUpdateMaskKey.EXACT_MOVE),
        UNUSED_30(30),
        VARNPC_DELTA(22, Rs3NpcUpdateMaskKey.VARNPC_DELTA),
        UNUSED_9(9),
        VARNPC_FULL(21, Rs3NpcUpdateMaskKey.VARNPC_FULL),
        HITMARKS_AND_HEADBARS_V1(6, Rs3NpcUpdateMaskKey.HITMARKS_AND_HEADBARS_V1),
        NAME_CHANGE(20, Rs3NpcUpdateMaskKey.NAME_CHANGE),
        HEADICON_CUSTOMISATION(19, Rs3NpcUpdateMaskKey.HEADICON_CUSTOMISATION),
        SEQUENCE(5, Rs3NpcUpdateMaskKey.SEQUENCE),
        ;

        val flag: Long = 1L shl bit
    }

    private val continuations = intArrayOf(1, 15, 17, 26)
    private val masksByKey = Mask.entries.filter { it.key != null }.associateBy(Mask::key)
    private val discardedMasksByBit = Mask.entries.filter { it.key == null }.associateBy(Mask::bit)
    private const val SEQUENCE_COUNT = 4
    private const val REMOVE_HIT = 32766
    private const val EXTENDED_HIT = 32767
    private const val REMOVE_HEADBAR = 32767
    private const val MODEL_RESET_FLAG = 0x1
    private const val REPLACE_MODELS_FLAG = 0x2
    private const val REPLACE_COLOURS_FLAG = 0x4
    private const val REPLACE_TEXTURES_FLAG = 0x8
    private const val MODEL_TRANSFORM_FLAG = 0x10
    private const val MODEL_RECOLOUR_FLAG = 0x20
    private const val MODEL_RETEXTURE_FLAG = 0x40
    private const val PALETTE_FLAG = 0x80
    private const val PALETTE_COUNT = 10

    fun encode(
        buffer: JagByteBuf,
        updates: List<NpcExtendedInfo>,
    ) {
        val byMask = updates.associateBy(::maskFor)
        require(byMask.size == updates.size) { "Duplicate NPC extension mask" }
        var flags = byMask.keys.fold(0L) { flags, mask -> flags or mask.flag }
        var byteCount = 1
        for ((index, bit) in continuations.withIndex()) {
            if (flags ushr ((index + 1) * Byte.SIZE_BITS) == 0L) {
                break
            }
            flags = flags or (1L shl bit)
            byteCount++
        }
        repeat(byteCount) { index ->
            buffer.p1((flags ushr (index * Byte.SIZE_BITS)).toInt())
        }
        for (mask in Mask.entries) {
            val value = byMask[mask] ?: continue
            writeMask(buffer, mask, value)
        }
    }

    private fun maskFor(value: NpcExtendedInfo): Mask {
        return when (value) {
            is NpcMask -> masksByKey.getValue(value.key)
            is UnusedExtendedInfo -> discardedMasksByBit.getValue(value.bit)
            else -> error("Unsupported NPC extension type ${value::class.simpleName}")
        }
    }

    private fun writeMask(
        buffer: JagByteBuf,
        mask: Mask,
        value: NpcExtendedInfo,
    ) {
        when (mask) {
            Mask.UNUSED_0 -> {
                val fields = (value as UnusedExtendedInfo).fields
                buffer.p2Alt3(fields[0])
                buffer.p4Alt2(fields[1])
                buffer.p1Alt1(fields[2])
            }
            Mask.ATTACHMENTS -> writeAttachments(buffer, value as NpcMask.Attachments)
            Mask.DISABLED_OPS -> buffer.p1Alt2((value as NpcMask.DisabledOps).flags)
            Mask.HEAD_CUSTOMISATION -> writeCustomisation(buffer, value as NpcMask.Customisation)
            Mask.UNUSED_25 -> {
                val fields = (value as UnusedExtendedInfo).fields
                buffer.p2Alt3(fields[0])
                buffer.p4(fields[1])
                buffer.p1Alt1(fields[2])
            }
            Mask.TRANSFORMATION -> buffer.pSmart2or4null((value as NpcMask.Transformation).id)
            Mask.UNUSED_8 -> {
                val fields = (value as UnusedExtendedInfo).fields
                buffer.p1(fields[0])
                buffer.p2Alt2(fields[1])
                buffer.p2Alt2(fields[2])
                buffer.p2Alt1(fields[3])
            }
            Mask.COMBAT_LEVEL_CHANGE -> buffer.p2Alt3((value as NpcMask.CombatLevelChange).level)
            Mask.UNUSED_14 -> {
                val fields = (value as UnusedExtendedInfo).fields
                buffer.p1Alt1(fields[0])
                buffer.p1Alt1(fields[1])
                buffer.p2Alt2(fields[2])
            }
            Mask.FACE_ENTITY -> buffer.p3((value as NpcMask.FaceEntity).target)
            Mask.SAY -> buffer.pStringCp1252((value as NpcMask.Text).text)
            Mask.BAS_OVERRIDE -> buffer.p2Alt2((value as NpcMask.BasOverride).bas ?: UShort.MAX_VALUE.toInt())
            Mask.UNUSED_31 -> {
                val fields = (value as UnusedExtendedInfo).fields
                buffer.p2(fields[0])
                buffer.p4Alt2(fields[1])
                buffer.p1(fields[2])
            }
            Mask.FACE_TILE -> {
                val update = value as NpcMask.FaceTile
                buffer.p2Alt3(update.halfTileX)
                buffer.p2Alt3(update.halfTileZ)
            }
            Mask.HITMARKS_AND_HEADBARS_V2 -> writeHits(buffer, value as NpcMask.Hits)
            Mask.NPC_STATS -> {
                val stats = (value as NpcMask.Stats).stats
                require(stats.size <= UByte.MAX_VALUE.toInt())
                buffer.p1(stats.size)
                for (stat in stats) {
                    buffer.p1(stat.slot)
                    buffer.p4(stat.currentLevel)
                    buffer.p3Alt3(stat.baseLevel)
                }
            }
            Mask.TINTING -> {
                val update = value as NpcMask.Tinting
                buffer.p1Alt2(update.hue)
                buffer.p1Alt1(update.saturation)
                buffer.p1Alt3(update.lightness)
                buffer.p1Alt2(update.weight)
                buffer.p2Alt3(update.start)
                buffer.p2Alt3(update.end)
            }
            Mask.SPOTANIM -> {
                val spotanims = value as NpcMask.Spotanims
                require(
                    spotanims.removals.size <= UByte.MAX_VALUE.toInt() &&
                        spotanims.additions.size <= UByte.MAX_VALUE.toInt(),
                )
                buffer.p1(spotanims.removals.size)
                for (slot in spotanims.removals) {
                    buffer.p2(slot)
                }
                buffer.p1Alt1(spotanims.additions.size)
                for (spotanim in spotanims.additions) {
                    buffer.p1(spotanim.slot)
                    buffer.p2Alt1(spotanim.id)
                    buffer.p4Alt2(spotanim.packedHeightDelay)
                    buffer.p1Alt2(spotanim.rotationFlags)
                    buffer.p3(spotanim.packedOffsets)
                }
            }
            Mask.BODY_CUSTOMISATION -> writeCustomisation(buffer, value as NpcMask.Customisation)
            Mask.PRIORITY_OFFSET -> buffer.p1Alt2((value as NpcMask.PriorityOffset).offset ?: Byte.MIN_VALUE.toInt())
            Mask.OVERLAP_CULLING -> buffer.p1Alt2((value as NpcMask.OverlapCulling).disabled.toInt())
            Mask.EXACT_MOVE -> {
                val update = value as NpcMask.ExactMove
                buffer.p1Alt2(update.deltaX1)
                buffer.p1Alt3(update.deltaZ1)
                buffer.p1Alt2(update.deltaX2)
                buffer.p1Alt3(update.deltaZ2)
                buffer.p1Alt3(update.deltaLevel1)
                buffer.p1Alt1(update.deltaLevel2)
                buffer.p2Alt2(update.delay1)
                buffer.p2Alt3(update.delay2)
                buffer.p2Alt2(update.angle)
            }
            Mask.UNUSED_30 -> {
                val fields = (value as UnusedExtendedInfo).fields
                buffer.p2Alt2(fields[0])
                buffer.p4Alt2(fields[1])
                buffer.p1Alt2(fields[2])
            }
            Mask.VARNPC_DELTA -> writeVariables(buffer, value as NpcMask.Variables)
            Mask.UNUSED_9 -> {
                val fields = (value as UnusedExtendedInfo).fields
                buffer.p2Alt2(fields[0])
                buffer.p4Alt1(fields[1])
                buffer.p1Alt2(fields[2])
            }
            Mask.VARNPC_FULL -> writeVariables(buffer, value as NpcMask.Variables)
            Mask.HITMARKS_AND_HEADBARS_V1 -> writeHits(buffer, value as NpcMask.Hits)
            Mask.NAME_CHANGE -> buffer.pStringCp1252((value as NpcMask.Text).text)
            Mask.HEADICON_CUSTOMISATION -> {
                val slots = (value as NpcMask.HeadIconCustomisation).slots
                require(slots.map(NpcMask.HeadIcon::slot) == (0..<Byte.SIZE_BITS).toList())
                val present = slots.filter { it.group != -1 || it.spriteIndex != -1 }
                val presence = present.fold(0) { flags, icon -> flags or (1 shl icon.slot) }
                buffer.p1Alt1(presence)
                for (icon in present) {
                    buffer.pSmart2or4null(icon.group)
                    buffer.pSmart1or2(icon.spriteIndex + 1)
                }
            }
            Mask.SEQUENCE -> {
                val sequence = value as NpcMask.Sequence
                require(sequence.ids.size == SEQUENCE_COUNT)
                for (id in sequence.ids) {
                    buffer.pSmart2or4null(id)
                }
                buffer.p1Alt3(sequence.delay)
            }
        }
    }

    private fun writeVariables(
        buffer: JagByteBuf,
        variables: NpcMask.Variables,
    ) {
        require(variables.variables.size <= UByte.MAX_VALUE.toInt())
        buffer.p2(variables.discardedPrefix)
        buffer.p1(variables.variables.size)
        for ((id, scriptType, value) in variables.variables) {
            val tag =
                when (scriptType) {
                    0 -> 0
                    110 -> 1
                    36 -> 2
                    50 -> 3
                    else -> error("Unsupported NPC variable type $scriptType")
                }
            if (variables.key == Rs3NpcUpdateMaskKey.VARNPC_FULL) {
                buffer.p1(tag)
            } else {
                buffer.p1Alt3(tag)
            }
            buffer.p2(id)
            when (value) {
                is TypedVariable.IntValue -> buffer.p4(value.value)
                is TypedVariable.LongValue -> buffer.p8(value.value)
                is TypedVariable.StringValue -> buffer.pStringCp1252(value.value)
                is TypedVariable.Coordinate -> {
                    buffer.p1(value.plane)
                    buffer.p4(value.x)
                    buffer.p4(value.y)
                    buffer.p4(value.z)
                }
            }
        }
    }

    private fun writeCustomisation(
        buffer: JagByteBuf,
        value: NpcMask.Customisation,
    ) {
        val body = value.key == Rs3NpcUpdateMaskKey.BODY_CUSTOMISATION
        val flags = value.flags
        if (body) {
            buffer.p1Alt1(flags)
        } else {
            buffer.p1Alt3(flags)
        }
        if (flags and MODEL_RESET_FLAG != 0) {
            return
        }
        if (flags and REPLACE_MODELS_FLAG != 0) {
            require(value.models.size <= UByte.MAX_VALUE.toInt())
            if (body) {
                buffer.p1Alt3(value.models.size)
            } else {
                buffer.p1(value.models.size)
            }
            for (model in value.models) {
                buffer.pSmart2or4null(model.id)
                val hasBodyModel = body && model.id != -1
                if (hasBodyModel && flags and MODEL_TRANSFORM_FLAG != 0) {
                    buffer.p4(requireNotNull(model.scale).toRawBits())
                    require(model.translation.size == 3)
                    for (axis in model.translation) {
                        buffer.p2Alt3(axis)
                    }
                    require(model.rotation.size == 3)
                    for (axis in model.rotation) {
                        buffer.p2Alt2(axis)
                    }
                }
                if (hasBodyModel && flags and MODEL_RECOLOUR_FLAG != 0) {
                    require(model.recolours.size <= UByte.MAX_VALUE.toInt())
                    buffer.p1Alt3(model.recolours.size)
                    for (replacement in model.recolours) {
                        buffer.p2Alt1(replacement)
                    }
                }
                if (hasBodyModel && flags and MODEL_RETEXTURE_FLAG != 0) {
                    require(model.retextures.size <= UByte.MAX_VALUE.toInt())
                    buffer.p1(model.retextures.size)
                    for (replacement in model.retextures) {
                        buffer.p2Alt2(replacement)
                    }
                }
            }
        }
        if (flags and REPLACE_COLOURS_FLAG != 0) {
            for (replacement in value.recolours) {
                buffer.p2Alt3(replacement)
            }
        }
        if (flags and REPLACE_TEXTURES_FLAG != 0) {
            for (replacement in value.retextures) {
                if (body) {
                    buffer.p2Alt3(replacement)
                } else {
                    buffer.p2(replacement)
                }
            }
        }
        if (body && flags and PALETTE_FLAG != 0) {
            require(value.paletteIndices.size == PALETTE_COUNT)
            for (index in value.paletteIndices) {
                buffer.p1(index)
            }
        }
    }

    private fun writeAttachments(
        buffer: JagByteBuf,
        attachments: NpcMask.Attachments,
    ) {
        require(attachments.attachments.size == attachments.count.coerceAtLeast(0))
        buffer.p1Alt1(attachments.count)
        for (attachment in attachments.attachments) {
            buffer.p2Alt1(attachment.flags)
            buffer.p2Alt3(attachment.slot)
            if (attachment.flags and 0xC00 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.id))
            }
            if (attachment.flags and 0x1 != 0) {
                buffer.p4Alt2(requireNotNull(attachment.translation[0]))
            }
            if (attachment.flags and 0x2 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.translation[1]))
            }
            if (attachment.flags and 0x4 != 0) {
                buffer.p4(requireNotNull(attachment.translation[2]))
            }
            if (attachment.flags and 0x8 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.rotation[0]))
            }
            if (attachment.flags and 0x10 != 0) {
                buffer.p4Alt1(requireNotNull(attachment.rotation[1]))
            }
            if (attachment.flags and 0x20 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.rotation[2]))
            }
            if (attachment.flags and 0x80 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.scale[0]))
            }
            if (attachment.flags and 0x100 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.scale[1]))
            }
            if (attachment.flags and 0x200 != 0) {
                buffer.p4Alt3(requireNotNull(attachment.scale[2]))
            }
        }
    }

    private fun writeHits(
        buffer: JagByteBuf,
        hits: NpcMask.Hits,
    ) {
        val wide = hits.wide
        require(hits.hits.size <= UByte.MAX_VALUE.toInt() && hits.headbars.size <= UByte.MAX_VALUE.toInt())
        if (wide) {
            buffer.p1Alt3(hits.hits.size)
        } else {
            buffer.p1(hits.hits.size)
        }
        for (hit in hits.hits) {
            when {
                hit.secondaryId != -1 -> {
                    buffer.pSmart1or2(EXTENDED_HIT)
                    buffer.pSmart1or2(hit.id)
                    if (wide) {
                        buffer.p4Alt3(hit.value)
                    } else {
                        buffer.pSmart1or2(hit.value)
                    }
                    buffer.pSmart1or2(hit.secondaryId)
                    if (wide) {
                        buffer.p4Alt2(hit.secondaryValue)
                    } else {
                        buffer.pSmart1or2(hit.secondaryValue)
                    }
                }
                hit.id == -1 -> {
                    buffer.pSmart1or2(REMOVE_HIT)
                    if (wide) {
                        buffer.p1Alt3(hit.value)
                    } else {
                        buffer.p1Alt2(hit.value)
                    }
                }
                else -> {
                    buffer.pSmart1or2(hit.id)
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
            buffer.p1Alt2(hits.headbars.size)
        } else {
            buffer.p1(hits.headbars.size)
        }
        for (headbar in hits.headbars) {
            buffer.pSmart1or2(headbar.id)
            buffer.pSmart1or2(headbar.duration)
            if (headbar.duration == REMOVE_HEADBAR) {
                continue
            }
            buffer.pSmart1or2(requireNotNull(headbar.delay))
            if (wide) {
                buffer.p1Alt1(requireNotNull(headbar.startFill))
            } else {
                buffer.p1(requireNotNull(headbar.startFill))
            }
            if (headbar.duration != 0) {
                if (wide) {
                    buffer.p1Alt3(requireNotNull(headbar.endFill))
                } else {
                    buffer.p1(requireNotNull(headbar.endFill))
                }
            }
            val secondaryId = headbar.secondaryId
            buffer.pSmart1or2((secondaryId ?: -1) + 1)
            if (secondaryId != null) {
                if (wide) {
                    buffer.p1(requireNotNull(headbar.secondaryStartFill))
                } else {
                    buffer.p1Alt2(requireNotNull(headbar.secondaryStartFill))
                }
                if (headbar.duration != 0) {
                    if (wide) {
                        buffer.p1Alt1(requireNotNull(headbar.secondaryEndFill))
                    } else {
                        buffer.p1Alt3(requireNotNull(headbar.secondaryEndFill))
                    }
                }
            }
        }
    }
}
