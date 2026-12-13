package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.appearance

import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3AppearanceDefinitions
import net.rsprox.protocol.rs3.buffer.pVarIntLE
import net.rsprox.protocol.rs3.game.outgoing.model.appearance.AppearanceBody
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo.Equipment
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo.ModelPair
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo.PaletteReplacement

public fun JagByteBuf.writeAppearanceBody(
    appearance: AppearanceBody,
    definitions: Rs3AppearanceDefinitions,
) {
    val npc = appearance.npc
    val equipment = appearance.equipment.associateBy(Equipment::slot)
    if (npc != null) {
        require(equipment.isEmpty() && definitions.equipmentSlotKinds.first() != UNUSED_EQUIPMENT_SLOT)
        pVarIntLE(NPC_TRANSFORM)
        pSmart2or4null(npc)
        p1(requireNotNull(appearance.npcTeam))
    } else {
        require(appearance.npcTeam == null)
        for ((slot, kind) in definitions.equipmentSlotKinds.withIndex()) {
            if (kind == UNUSED_EQUIPMENT_SLOT) {
                continue
            }
            val item = requireNotNull(equipment[slot]) { "Missing appearance equipment slot $slot" }
            val value =
                when (item.kind) {
                    Equipment.Kind.EMPTY -> 0
                    Equipment.Kind.KIT ->
                        (item.id + KIT_ID_OFFSET).also {
                            require(
                                it in KIT_ID_OFFSET..<ITEM_ID_OFFSET,
                            )
                        }
                    Equipment.Kind.ITEM -> Math.addExact(item.id, ITEM_ID_OFFSET).also { require(it >= ITEM_ID_OFFSET) }
                }
            pVarIntLE(value)
        }
    }
    if (npc == null || npc == -1) {
        writeCustomisations(appearance.customisations, definitions, equipment)
    } else {
        require(appearance.customisations.isEmpty())
    }
    require(appearance.primaryColours.size == COLOUR_COUNT && appearance.secondaryColours.size == COLOUR_COUNT)
    for (colour in appearance.primaryColours) {
        p1(colour)
    }
    for (colour in appearance.secondaryColours) {
        p1(colour)
    }
    p2(appearance.renderAnimationSet)
}

private fun JagByteBuf.writeCustomisations(
    customisations: List<PlayerExtendedInfo.Customisation>,
    definitions: Rs3AppearanceDefinitions,
    equipment: Map<Int, Equipment>,
) {
    val slots =
        definitions.equipmentSlotKinds.withIndex().mapNotNull { (slot, kind) ->
            if (kind == CUSTOMISABLE_SLOT) slot else null
        }
    require(slots.size <= Short.SIZE_BITS)
    val bySlot = customisations.associateBy(PlayerExtendedInfo.Customisation::slot)
    require(bySlot.size == customisations.size && slots.containsAll(bySlot.keys))
    var mask = 0
    for ((bit, slot) in slots.withIndex()) {
        if (slot in bySlot) {
            mask = mask or (1 shl bit)
        }
    }
    p2(mask)
    for (slot in slots) {
        val customisation = bySlot[slot] ?: continue
        val item = requireNotNull(equipment[slot])
        require(item.kind == Equipment.Kind.ITEM)
        writeCustomisation(customisation, definitions, item.id)
    }
}

private fun JagByteBuf.writeCustomisation(
    customisation: PlayerExtendedInfo.Customisation,
    definitions: Rs3AppearanceDefinitions,
    itemId: Int,
) {
    val flags = customisation.flags
    p1(flags)
    val item = if (flags and (BODY_MODELS_FLAG or HEAD_MODELS_FLAG) != 0) definitions.getItem(itemId) else null
    if (flags and BODY_MODELS_FLAG != 0 && item != null) {
        writeModels(customisation.bodyModels, item.maleBodyModels, item.femaleBodyModels)
    } else {
        require(customisation.bodyModels.isEmpty())
    }
    if (flags and HEAD_MODELS_FLAG != 0 && item != null) {
        writeModels(customisation.headModels, item.maleHeadModels, item.femaleHeadModels)
    } else {
        require(customisation.headModels.isEmpty())
    }
    if (flags and RECOLOURS_FLAG != 0) {
        p2(packPaletteIndices(customisation.recolours, RECOLOUR_SLOTS))
        for (replacement in customisation.recolours) {
            p2(replacement.value)
        }
    }
    if (flags and RETEXTURES_FLAG != 0) {
        p1(packPaletteIndices(customisation.retextures, RETEXTURE_SLOTS))
        for (replacement in customisation.retextures) {
            p2(replacement.value)
        }
    }
}

private fun JagByteBuf.writeModels(
    replacements: List<ModelPair>,
    male: List<Int>,
    female: List<Int>,
) {
    val slots = male.indices.filter { it == 0 || male[it] != -1 || female[it] != -1 }
    require(replacements.map(ModelPair::slot) == slots)
    for ((_, maleId, femaleId) in replacements) {
        pSmart2or4null(maleId)
        pSmart2or4null(femaleId)
    }
}

private fun packPaletteIndices(
    replacements: List<PaletteReplacement>,
    capacity: Int,
): Int {
    require(replacements.size <= capacity)
    var packed = 0
    repeat(capacity) { slot ->
        val replacement = replacements.getOrNull(slot)
        require(replacement == null || replacement.index in 0..<NO_PALETTE_INDEX)
        val index = replacement?.index ?: NO_PALETTE_INDEX
        packed = packed or (index shl (slot * PALETTE_INDEX_BITS))
    }
    return packed
}

private const val UNUSED_EQUIPMENT_SLOT = 1
private const val CUSTOMISABLE_SLOT = 0
private const val NPC_TRANSFORM = 1
private const val KIT_ID_OFFSET = 2
private const val ITEM_ID_OFFSET = 2048
private const val COLOUR_COUNT = 10
private const val BODY_MODELS_FLAG = 0x1
private const val HEAD_MODELS_FLAG = 0x2
private const val RECOLOURS_FLAG = 0x4
private const val RETEXTURES_FLAG = 0x8
private const val RECOLOUR_SLOTS = 4
private const val RETEXTURE_SLOTS = 2
private const val PALETTE_INDEX_BITS = 4
private const val NO_PALETTE_INDEX = 0xF
