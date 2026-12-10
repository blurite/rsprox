package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.info.npcinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.rs3.common.TypedVariable
import net.rsprox.protocol.rs3.common.g1sAlt2Wrapped
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.npcinfo.NpcMorphVariables
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.readSpotanimRemovals
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcMask
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.UnusedExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.ATTACHMENTS
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.BAS_OVERRIDE
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.BODY_CUSTOMISATION
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.COMBAT_LEVEL_CHANGE
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.DISABLED_OPS
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.EXACT_MOVE
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.FACE_ENTITY
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.FACE_TILE
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.HEADICON_CUSTOMISATION
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.HEAD_CUSTOMISATION
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.HITMARKS_AND_HEADBARS_V1
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.HITMARKS_AND_HEADBARS_V2
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.NAME_CHANGE
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.NPC_STATS
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.OVERLAP_CULLING
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.PRIORITY_OFFSET
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.SAY
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.SEQUENCE
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.SPOTANIM
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.TINTING
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.TRANSFORMATION
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.VARNPC_DELTA
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey.VARNPC_FULL
import net.rsprox.protocol.rs3v952.buffer.readNativeString

/** Revision-952 wire bits/order, mapped to revision-independent semantic keys. */
internal object NpcExtendedInfoDecoder {
    private enum class Mask(
        val bit: Int,
        val key: Rs3NpcUpdateMaskKey? = null,
    ) {
        BAS_OVERRIDE(12, Rs3NpcUpdateMaskKey.BAS_OVERRIDE),
        PRIORITY_OFFSET(33, Rs3NpcUpdateMaskKey.PRIORITY_OFFSET),
        FACE_TILE(3, Rs3NpcUpdateMaskKey.FACE_TILE),
        VARNPC_FULL(17, Rs3NpcUpdateMaskKey.VARNPC_FULL),
        UNUSED_28(28),
        BODY_CUSTOMISATION(10, Rs3NpcUpdateMaskKey.BODY_CUSTOMISATION),
        COMBAT_LEVEL_CHANGE(20, Rs3NpcUpdateMaskKey.COMBAT_LEVEL_CHANGE),
        EXACT_MOVE(15, Rs3NpcUpdateMaskKey.EXACT_MOVE),
        HEADICON_CUSTOMISATION(22, Rs3NpcUpdateMaskKey.HEADICON_CUSTOMISATION),
        DISABLED_OPS(26, Rs3NpcUpdateMaskKey.DISABLED_OPS),
        ATTACHMENTS(34, Rs3NpcUpdateMaskKey.ATTACHMENTS),
        OVERLAP_CULLING(25, Rs3NpcUpdateMaskKey.OVERLAP_CULLING),
        HITMARKS_AND_HEADBARS_V2(32, Rs3NpcUpdateMaskKey.HITMARKS_AND_HEADBARS_V2),
        TRANSFORMATION(2, Rs3NpcUpdateMaskKey.TRANSFORMATION),
        SPOTANIM(31, Rs3NpcUpdateMaskKey.SPOTANIM),
        UNUSED_9(9),
        SAY(5, Rs3NpcUpdateMaskKey.SAY),
        NAME_CHANGE(18, Rs3NpcUpdateMaskKey.NAME_CHANGE),
        UNUSED_13(13),
        UNUSED_24(24),
        TINTING(30, Rs3NpcUpdateMaskKey.TINTING),
        UNUSED_14(14),
        SEQUENCE(0, Rs3NpcUpdateMaskKey.SEQUENCE),
        VARNPC_DELTA(23, Rs3NpcUpdateMaskKey.VARNPC_DELTA),
        HEAD_CUSTOMISATION(19, Rs3NpcUpdateMaskKey.HEAD_CUSTOMISATION),
        FACE_ENTITY(4, Rs3NpcUpdateMaskKey.FACE_ENTITY),
        UNUSED_6(6),
        NPC_STATS(16, Rs3NpcUpdateMaskKey.NPC_STATS),
        HITMARKS_AND_HEADBARS_V1(7, Rs3NpcUpdateMaskKey.HITMARKS_AND_HEADBARS_V1),
        UNUSED_27(27),
        ;

        val flag: Long = 1L shl bit
    }

    private val continuations = intArrayOf(1, 8, 21, 29)
    private val known =
        continuations.fold(Mask.entries.fold(0L) { bits, mask -> bits or mask.flag }) { bits, bit ->
            bits or (1L shl bit)
        }

    fun decode(
        buffer: JagByteBuf,
        initialType: Int,
        definitions: Rs3PacketDefinitions?,
        morphVariables: NpcMorphVariables = NpcMorphVariables(),
    ): List<NpcExtendedInfo> {
        var mask = buffer.g1().toLong()
        for ((index, bit) in continuations.withIndex()) {
            if (mask and (1L shl bit) == 0L) break
            mask = mask or (buffer.g1().toLong() shl ((index + 1) * 8))
        }
        require(mask and known.inv() == 0L) { "Unknown NPC mask bits: ${mask.toString(16)}" }
        var type = initialType
        return buildList {
            for (entry in Mask.entries) {
                if (mask and entry.flag == 0L) continue
                val key = entry.key
                if (key == null) {
                    // Note(revision): native reads and discards these blocks; retain their wire fields.
                    val fields =
                        when (entry) {
                            Mask.UNUSED_28 -> listOf(buffer.g2(), buffer.g4Alt3(), buffer.g1())
                            Mask.UNUSED_9 -> listOf(buffer.g1Alt1(), buffer.g2(), buffer.g2(), buffer.g2Alt3())
                            Mask.UNUSED_13 -> listOf(buffer.g1Alt3(), buffer.g1Alt1(), buffer.g2Alt1())
                            Mask.UNUSED_24 -> listOf(buffer.g2Alt1(), buffer.g4Alt2(), buffer.g1Alt2())
                            Mask.UNUSED_14 -> listOf(buffer.g2Alt1(), buffer.g4Alt3(), buffer.g1Alt3())
                            Mask.UNUSED_6 -> listOf(buffer.g2Alt2(), buffer.g4Alt3(), buffer.g1Alt1())
                            Mask.UNUSED_27 -> listOf(buffer.g2(), buffer.g4(), buffer.g1Alt2())
                            else -> error("Unregistered discarded NPC mask ${entry.bit}")
                        }
                    add(UnusedExtendedInfo(entry.bit, fields))
                    continue
                }

                val value =
                    when (key) {
                        SAY, NAME_CHANGE -> NpcMask.Text(key, buffer.readNativeString())
                        PRIORITY_OFFSET -> {
                            // Native -128 clears the override; zero is an explicit priority offset.
                            val offset = buffer.g1s()
                            NpcMask.PriorityOffset(offset.takeUnless { it == -128 })
                        }
                        BAS_OVERRIDE -> NpcMask.BasOverride(buffer.g2Alt2().takeUnless { it == 0xFFFF })
                        HEAD_CUSTOMISATION -> customisation(buffer, key, type, definitions, morphVariables, false)
                        OVERLAP_CULLING -> NpcMask.OverlapCulling(buffer.g1Alt3() == 1)
                        TINTING ->
                            NpcMask.Tinting(
                                buffer.g1Alt1(),
                                buffer.g1Alt3(),
                                buffer.g1Alt3(),
                                buffer.g1(),
                                buffer.g2(),
                                buffer.g2Alt3(),
                            )
                        TRANSFORMATION -> {
                            type = buffer.gSmart2or4null()
                            NpcMask.Transformation(type)
                        }
                        EXACT_MOVE ->
                            NpcMask.ExactMove(
                                deltaX1 = buffer.g1sAlt1(),
                                deltaZ1 = buffer.g1s(),
                                deltaX2 = buffer.g1s(),
                                deltaZ2 = buffer.g1sAlt2Wrapped(),
                                deltaLevel1 = buffer.g1sAlt3(),
                                deltaLevel2 = buffer.g1sAlt2Wrapped(),
                                delay1 = buffer.g2Alt1(),
                                delay2 = buffer.g2(),
                                angle = buffer.g2Alt2(),
                            )
                        VARNPC_FULL, VARNPC_DELTA -> variables(buffer, key)
                        NPC_STATS ->
                            NpcMask.Stats(
                                List(buffer.g1()) {
                                    NpcMask.Stat(buffer.g1Alt2(), buffer.g4Alt3(), buffer.g3Alt1())
                                },
                            )
                        FACE_ENTITY -> NpcMask.FaceEntity(buffer.g3Alt1())
                        FACE_TILE -> NpcMask.FaceTile(buffer.g2Alt1(), buffer.g2Alt3())
                        ATTACHMENTS -> attachments(buffer)
                        BODY_CUSTOMISATION -> customisation(buffer, key, type, definitions, morphVariables, true)
                        SPOTANIM -> {
                            val removals = buffer.readSpotanimRemovals()
                            val additions =
                                List(buffer.g1Alt3()) {
                                    NpcMask.Spotanim(
                                        buffer.g1Alt3(),
                                        buffer.g2(),
                                        buffer.g4Alt3(),
                                        buffer.g1Alt2(),
                                        buffer.g3Alt3(),
                                    )
                                }
                            NpcMask.Spotanims(removals, additions)
                        }
                        HITMARKS_AND_HEADBARS_V2, HITMARKS_AND_HEADBARS_V1 ->
                            hits(
                                buffer,
                                key == HITMARKS_AND_HEADBARS_V2,
                            )
                        COMBAT_LEVEL_CHANGE -> NpcMask.CombatLevelChange(buffer.g2Alt2())
                        SEQUENCE -> NpcMask.Sequence(List(4) { buffer.gSmart2or4null() }, buffer.g1Alt1())
                        HEADICON_CUSTOMISATION -> {
                            val presence = buffer.g1Alt1()
                            // Native expands omitted head-icon slots to -1/-1, not an unchanged-slot delta.
                            NpcMask.HeadIconCustomisation(
                                List(8) { slot ->
                                    if (presence and (1 shl slot) != 0) {
                                        NpcMask.HeadIcon(slot, buffer.gSmart2or4null(), buffer.gSmart1or2() - 1)
                                    } else {
                                        NpcMask.HeadIcon(slot, -1, -1)
                                    }
                                },
                            )
                        }
                        // One replacement bitmask: set bits suppress NPC interaction options.
                        DISABLED_OPS -> NpcMask.DisabledOps(buffer.g1Alt1())
                        else -> error("Unimplemented NPC mask $key")
                    }
                add(value)
            }
        }
    }

    private fun variables(
        buffer: JagByteBuf,
        key: Rs3NpcUpdateMaskKey,
    ): NpcMask.Variables {
        val prefix = buffer.g2()
        val variables =
            List(buffer.g1()) {
                val tag = if (key == VARNPC_FULL) buffer.g1Alt1() else buffer.g1Alt3()
                val id = buffer.g2()
                val value =
                    when (tag) {
                        0 -> TypedVariable.IntValue(buffer.g4())
                        1 -> TypedVariable.LongValue(buffer.g8())
                        2 -> TypedVariable.StringValue(buffer.readNativeString())
                        3 -> TypedVariable.Coordinate(buffer.g1(), buffer.g4(), buffer.g4(), buffer.g4())
                        else -> error("Unknown NPC variable tag $tag")
                    }
                TypedVariable(id, listOf(0, 110, 36, 50)[tag], value)
            }
        return NpcMask.Variables(key, prefix, variables)
    }

    private fun customisation(
        buffer: JagByteBuf,
        key: Rs3NpcUpdateMaskKey,
        type: Int,
        definitions: Rs3PacketDefinitions?,
        morphVariables: NpcMorphVariables,
        body: Boolean,
    ): NpcMask.Customisation {
        val flags = if (body) buffer.g1Alt1() else buffer.g1Alt2()
        if (flags and 1 != 0) {
            return NpcMask.Customisation(key, flags, emptyList(), emptyList(), emptyList(), emptyList())
        }
        val models =
            if (flags and 2 == 0) {
                emptyList()
            } else {
                List(if (body) buffer.g1Alt1() else buffer.g1Alt3()) {
                    val id = buffer.gSmart2or4null()
                    val transformed = body && id != -1 && flags and 16 != 0
                    val scale = if (transformed) Float.fromBits(buffer.g4()) else null
                    val translation = if (transformed) List(3) { buffer.g2sAlt1() } else emptyList()
                    val rotation = if (transformed) List(3) { buffer.g2s() } else emptyList()
                    val recolours =
                        if (body && id != -1 && flags and 32 != 0) {
                            List(buffer.g1Alt2()) { buffer.g2sAlt1() }
                        } else {
                            emptyList()
                        }
                    val retextures =
                        if (body && id != -1 && flags and 64 != 0) {
                            List(buffer.g1Alt3()) { buffer.g2sAlt3() }
                        } else {
                            emptyList()
                        }
                    NpcMask.Model(id, scale, rotation, translation, recolours, retextures)
                }
            }
        val definition =
            if (flags and 12 != 0) {
                morphVariables.resolve(
                    type,
                    checkNotNull(definitions) { "NPC palette customisation requires the live cache" },
                )
            } else {
                null
            }
        val recolours =
            if (flags and 4 == 0) {
                emptyList()
            } else {
                List(checkNotNull(definition).recolourCount) {
                    if (body) buffer.g2() else buffer.g2Alt1()
                }
            }
        val retextures =
            if (flags and 8 == 0) {
                emptyList()
            } else {
                List(checkNotNull(definition).retextureCount) { if (body) buffer.g2Alt1() else buffer.g2Alt2() }
            }
        val paletteIndices = if (body && flags and 128 != 0) List(10) { buffer.g1Alt3() } else emptyList()
        return NpcMask.Customisation(
            key,
            flags,
            models,
            recolours,
            retextures,
            paletteIndices,
            if (flags and 4 != 0) checkNotNull(definition).recolourSlots else emptyList(),
            if (flags and 8 != 0) checkNotNull(definition).retextureSlots else emptyList(),
        )
    }

    private fun hits(
        buffer: JagByteBuf,
        wide: Boolean,
    ): NpcMask.Hits {
        val hits =
            List(if (wide) buffer.g1Alt3() else buffer.g1Alt3()) {
                var id = buffer.gSmart1or2()
                var secondary = -1
                var secondaryValue = -1
                val value =
                    when (id) {
                        32767 -> {
                            id = buffer.gSmart1or2()
                            val first = if (wide) buffer.g4Alt2() else buffer.gSmart1or2()
                            secondary = buffer.gSmart1or2()
                            secondaryValue = if (wide) buffer.g4() else buffer.gSmart1or2()
                            first
                        }
                        32766 -> {
                            id = -1
                            if (wide) buffer.g1Alt2() else buffer.g1Alt2()
                        }
                        else -> if (wide) buffer.g4Alt2() else buffer.gSmart1or2()
                    }
                NpcMask.Hit(id, value, secondary, secondaryValue, buffer.gSmart1or2())
            }
        val bars =
            List(if (wide) buffer.g1() else buffer.g1Alt1()) {
                val id = buffer.gSmart1or2()
                val duration = buffer.gSmart1or2()
                if (duration == 32767) {
                    NpcMask.Headbar(id, duration, null, null, null, null, null, null)
                } else {
                    val delay = buffer.gSmart1or2()
                    val startFill = if (wide) buffer.g1Alt1() else buffer.g1()
                    val endFill =
                        if (duration == 0) {
                            startFill
                        } else if (wide) {
                            buffer.g1()
                        } else {
                            buffer.g1Alt3()
                        }
                    val secondaryId = buffer.gSmart1or2() - 1
                    val secondaryStartFill =
                        if (secondaryId == -1) {
                            null
                        } else if (wide) {
                            buffer.g1()
                        } else {
                            buffer.g1()
                        }
                    val secondaryEndFill =
                        if (secondaryId == -1) {
                            null
                        } else if (duration == 0) {
                            secondaryStartFill
                        } else {
                            if (wide) buffer.g1Alt2() else buffer.g1Alt2()
                        }
                    NpcMask.Headbar(
                        id,
                        duration,
                        delay,
                        startFill,
                        endFill,
                        secondaryId.takeIf { it != -1 },
                        secondaryStartFill,
                        secondaryEndFill,
                    )
                }
            }
        return NpcMask.Hits(wide, hits, bars)
    }

    private fun attachments(buffer: JagByteBuf): NpcMask.Attachments {
        val count = buffer.g1s()
        val attachments =
            List(count.coerceAtLeast(0)) {
                val flags = buffer.g2sAlt3()
                val slot = buffer.g2sAlt1()
                val id = if (flags and 0xc00 != 0) buffer.g4Alt3() else null
                val translation =
                    listOf(
                        if (flags and 1 != 0) buffer.g4Alt2() else null,
                        if (flags and 2 != 0) buffer.g4Alt1() else null,
                        if (flags and 4 != 0) buffer.g4Alt2() else null,
                    )
                val rotation =
                    listOf(
                        if (flags and 8 != 0) buffer.g4Alt1() else null,
                        if (flags and 16 != 0) buffer.g4Alt3() else null,
                        if (flags and 32 != 0) buffer.g4Alt2() else null,
                    )
                val scale =
                    listOf(
                        if (flags and 128 != 0) buffer.g4Alt1() else null,
                        if (flags and 256 != 0) buffer.g4Alt2() else null,
                        if (flags and 512 != 0) buffer.g4() else null,
                    )
                NpcMask.Attachment(flags, slot, id, translation, rotation, scale)
            }
        return NpcMask.Attachments(count, attachments)
    }
}
