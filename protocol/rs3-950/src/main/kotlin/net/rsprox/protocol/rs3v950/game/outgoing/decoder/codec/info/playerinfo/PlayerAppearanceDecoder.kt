package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.info.playerinfo

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprox.cache.api.rs3.Rs3AppearanceDefinitions
import net.rsprox.protocol.common.g1OrMinusOne
import net.rsprox.protocol.common.g2OrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.appearance.AppearanceBody
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo.Equipment
import net.rsprox.protocol.rs3v950.buffer.readNativeString

/** Native shared appearance grammar plus the player-profile prefix/footer. */
internal object PlayerAppearanceDecoder {
    fun decode(
        bytes: ByteArray,
        definitions: Rs3AppearanceDefinitions,
    ): PlayerExtendedInfo.Appearance {
        val storage = Unpooled.wrappedBuffer(bytes)
        try {
            val buffer = storage.toJagByteBuf()
            val flags = buffer.g1()
            val title = if (flags and 0x40 != 0) buffer.gSmart1or2() else null
            val icons =
                if (flags and 2 != 0) {
                    List(buffer.g1()) { PlayerExtendedInfo.NameIcon(buffer.g2(), buffer.g1()) }
                } else {
                    emptyList()
                }
            val visibility = buffer.g1().toByte().toInt()
            val appearance = decodeBody(buffer, definitions)
            val name = buffer.readNativeString()
            val combat = buffer.g1()
            val skillLevel = if (flags and 4 != 0) buffer.g2OrMinusOne() else null
            val effectiveCombat = if (flags and 4 == 0) buffer.g1() else null
            val colourParameter = if (flags and 4 == 0) buffer.g1OrMinusOne() else null
            val soundRange = buffer.g1().toByte().toInt()
            val backgroundSound =
                if (soundRange != 0) {
                    // Native applies these four IDs as signed shorts; 65535 is the absent sound -1.
                    PlayerExtendedInfo.BackgroundSound(
                        range = soundRange,
                        stationary = buffer.g2s(),
                        crawl = buffer.g2s(),
                        walk = buffer.g2s(),
                        run = buffer.g2s(),
                        volume = buffer.g1(),
                    )
                } else {
                    null
                }
            require(!storage.isReadable) { "Player appearance has ${storage.readableBytes()} trailing bytes" }
            return PlayerExtendedInfo.Appearance(
                flags = flags,
                size = (flags ushr 3 and 7) + 1,
                title = title,
                icons = icons,
                visibility = visibility,
                npc = appearance.npc,
                npcTeam = appearance.npcTeam,
                equipment = appearance.equipment,
                customisations = appearance.customisations,
                primaryColours = appearance.primaryColours,
                secondaryColours = appearance.secondaryColours,
                renderAnimationSet = appearance.renderAnimationSet,
                name = name,
                combatLevel = combat,
                skillLevel = skillLevel,
                effectiveCombatLevel = effectiveCombat,
                combatColourParameter = colourParameter,
                backgroundSound = backgroundSound,
            )
        } finally {
            storage.release()
        }
    }

    fun decodeBody(
        buffer: JagByteBuf,
        definitions: Rs3AppearanceDefinitions,
    ): AppearanceBody {
        var npc: Int? = null
        var npcTeam: Int? = null
        val equipment =
            buildList {
                for ((slot, kind) in definitions.equipmentSlotKinds.withIndex()) {
                    if (kind == UNUSED_EQUIPMENT_SLOT) continue
                    val value = buffer.gEquipmentVarInt()
                    if (slot == FIRST_EQUIPMENT_SLOT && value == NPC_TRANSFORM) {
                        npc = buffer.gSmart2or4null()
                        npcTeam = buffer.g1()
                        break
                    }
                    add(
                        when {
                            value == EMPTY_EQUIPMENT -> Equipment(slot, Equipment.Kind.EMPTY, -1)
                            value in KIT_ID_OFFSET until ITEM_ID_OFFSET ->
                                Equipment(
                                    slot,
                                    Equipment.Kind.KIT,
                                    value - KIT_ID_OFFSET,
                                )
                            value >= ITEM_ID_OFFSET -> Equipment(slot, Equipment.Kind.ITEM, value - ITEM_ID_OFFSET)
                            else -> error("Invalid equipment value $value in slot $slot")
                        },
                    )
                }
            }
        val customisations =
            if (npc == null || npc == -1) {
                readCustomisations(buffer, definitions, equipment)
            } else {
                emptyList()
            }
        val recolours = List(RECOLOUR_COUNT) { buffer.g1() }
        val rematerials = List(REMATERIAL_COUNT) { buffer.g1() }
        val renderAnimationSet = buffer.g2s()
        return AppearanceBody(npc, npcTeam, equipment, customisations, recolours, rematerials, renderAnimationSet)
    }

    private fun readCustomisations(
        buffer: JagByteBuf,
        definitions: Rs3AppearanceDefinitions,
        equipment: List<Equipment>,
    ): List<PlayerExtendedInfo.Customisation> {
        val mask = buffer.g2()
        var bit = 0
        return buildList {
            for ((slot, kind) in definitions.equipmentSlotKinds.withIndex()) {
                if (kind != CUSTOMISABLE_EQUIPMENT_SLOT) continue
                require(bit < CUSTOMISATION_MASK_BITS) { "Too many customisable equipment slots" }
                val slotFlag = 1 shl bit
                bit++
                if (mask and slotFlag == 0) continue

                val item = equipment.first { it.slot == slot }
                require(item.kind == Equipment.Kind.ITEM) { "Customisation without an item in slot $slot" }
                add(readCustomisation(buffer, definitions, item))
            }
            require(mask ushr bit == 0) { "Customisation mask exceeds equipment slots" }
        }
    }

    private fun readCustomisation(
        buffer: JagByteBuf,
        definitions: Rs3AppearanceDefinitions,
        item: Equipment,
    ): PlayerExtendedInfo.Customisation {
        val flags = buffer.g1()
        val hasBodyModels = flags and BODY_MODELS_FLAG != 0
        val hasHeadModels = flags and HEAD_MODELS_FLAG != 0
        val definition = if (hasBodyModels || hasHeadModels) definitions.getItem(item.id) else null
        val body =
            if (hasBodyModels && definition != null) {
                readModels(buffer, definition.maleBodyModels, definition.femaleBodyModels)
            } else {
                emptyList()
            }
        val head =
            if (hasHeadModels && definition != null) {
                readModels(buffer, definition.maleHeadModels, definition.femaleHeadModels)
            } else {
                emptyList()
            }
        val recolours =
            if (flags and RECOLOURS_FLAG != 0) {
                buffer.readPaletteReplacements(buffer.g2(), RECOLOUR_SLOTS)
            } else {
                emptyList()
            }
        val retextures =
            if (flags and RETEXTURES_FLAG != 0) {
                buffer.readPaletteReplacements(buffer.g1(), RETEXTURE_SLOTS)
            } else {
                emptyList()
            }
        return PlayerExtendedInfo.Customisation(item.slot, flags, body, head, recolours, retextures)
    }

    private fun readModels(
        buffer: JagByteBuf,
        male: List<Int>,
        female: List<Int>,
    ): List<PlayerExtendedInfo.ModelPair> {
        return buildList {
            for (index in male.indices) {
                if (index == 0 || male[index] != -1 || female[index] != -1) {
                    add(
                        PlayerExtendedInfo.ModelPair(
                            index,
                            buffer.gSmart2or4null(),
                            buffer.gSmart2or4null(),
                        ),
                    )
                }
            }
        }
    }

    // ReNXT calls this gVarInt; RSProt uses that name for the opposite byte order.
    private fun JagByteBuf.gEquipmentVarInt(): Int {
        var value = 0
        for (index in 0..4) {
            val next = g1()
            require(index != 4 || next <= 15) { "Equipment varint exceeds 32 bits" }
            value = value or ((next and VAR_INT_VALUE_MASK) shl (index * VAR_INT_VALUE_BITS))
            if (next and VAR_INT_CONTINUATION_FLAG == 0) return value
        }
        error("Unterminated equipment varint")
    }

    private fun JagByteBuf.readPaletteReplacements(
        packed: Int,
        count: Int,
    ): List<PlayerExtendedInfo.PaletteReplacement> {
        return buildList {
            repeat(count) {
                val shift = it * PALETTE_INDEX_BITS
                val index = (packed ushr shift) and NO_PALETTE_INDEX
                if (index != NO_PALETTE_INDEX) {
                    add(PlayerExtendedInfo.PaletteReplacement(index, g2()))
                }
            }
        }
    }

    private const val UNUSED_EQUIPMENT_SLOT = 1
    private const val CUSTOMISABLE_EQUIPMENT_SLOT = 0

    private const val FIRST_EQUIPMENT_SLOT = 0
    private const val EMPTY_EQUIPMENT = 0
    private const val NPC_TRANSFORM = 1
    private const val KIT_ID_OFFSET = 2
    private const val ITEM_ID_OFFSET = 2048

    private const val CUSTOMISATION_MASK_BITS = 16
    private const val BODY_MODELS_FLAG = 0x1
    private const val HEAD_MODELS_FLAG = 0x2
    private const val RECOLOURS_FLAG = 0x4
    private const val RETEXTURES_FLAG = 0x8

    private const val RECOLOUR_SLOTS = 4
    private const val RETEXTURE_SLOTS = 2
    private const val PALETTE_INDEX_BITS = 4
    private const val NO_PALETTE_INDEX = 0xF
    private const val RECOLOUR_COUNT = 10
    private const val REMATERIAL_COUNT = 10

    private const val VAR_INT_VALUE_BITS = 7
    private const val VAR_INT_VALUE_MASK = 0x7F
    private const val VAR_INT_CONTINUATION_FLAG = 0x80
}
