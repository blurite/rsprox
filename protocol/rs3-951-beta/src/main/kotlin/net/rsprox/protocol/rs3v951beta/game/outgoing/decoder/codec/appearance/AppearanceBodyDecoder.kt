package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.appearance

import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3AppearanceDefinitions
import net.rsprox.protocol.rs3.game.outgoing.model.appearance.AppearanceBody
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo.Equipment

/** Shared player, lobby and snapshot appearance body. */
internal object AppearanceBodyDecoder {
    fun decodeBody(
        buffer: JagByteBuf,
        definitions: Rs3AppearanceDefinitions,
    ): AppearanceBody {
        var npc: Int? = null
        var npcTeam: Int? = null
        val equipment =
            buildList {
                for ((slot, kind) in definitions.equipmentSlotKinds.withIndex()) {
                    if (kind == 1) continue
                    val value = buffer.readVarIntLE()
                    if (slot == 0 && value == 1) {
                        npc = buffer.gSmart2or4null()
                        npcTeam = buffer.g1()
                        break
                    }
                    add(
                        when {
                            value == 0 -> Equipment(slot, Equipment.Kind.EMPTY, -1)
                            value in 2..2047 -> Equipment(slot, Equipment.Kind.KIT, value - 2)
                            value >= 2048 -> Equipment(slot, Equipment.Kind.ITEM, value - 2048)
                            else -> error("Invalid equipment value $value in slot $slot")
                        },
                    )
                }
            }
        val customisations =
            buildList {
                if (npc == null || npc == -1) {
                    val mask = buffer.g2()
                    var bit = 0
                    for ((slot, kind) in definitions.equipmentSlotKinds.withIndex()) {
                        if (kind != 0) continue
                        require(bit < 16) { "Too many customisable equipment slots" }
                        if (mask and (1 shl bit++) == 0) continue
                        val item = equipment.first { it.slot == slot }
                        require(item.kind == Equipment.Kind.ITEM) { "Customisation without an item in slot $slot" }
                        val customFlags = buffer.g1()
                        val definition = if (customFlags and 3 != 0) definitions.getItem(item.id) else null

                        fun models(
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
                        val body =
                            if (customFlags and 1 != 0) {
                                models(checkNotNull(definition).maleBodyModels, definition.femaleBodyModels)
                            } else {
                                emptyList()
                            }
                        val head =
                            if (customFlags and 2 != 0) {
                                models(checkNotNull(definition).maleHeadModels, definition.femaleHeadModels)
                            } else {
                                emptyList()
                            }
                        val recolours = if (customFlags and 4 != 0) buffer.palette(buffer.g2(), 4) else emptyList()
                        val retextures = if (customFlags and 8 != 0) buffer.palette(buffer.g1(), 2) else emptyList()
                        add(PlayerExtendedInfo.Customisation(slot, customFlags, body, head, recolours, retextures))
                    }
                    require(mask ushr bit == 0) { "Customisation mask exceeds equipment slots" }
                }
            }
        val primary = List(10) { buffer.g1() }
        val secondary = List(10) { buffer.g1() }
        val renderAnimationSet = buffer.g2().toShort().toInt()
        return AppearanceBody(npc, npcTeam, equipment, customisations, primary, secondary, renderAnimationSet)
    }

    private fun JagByteBuf.readVarIntLE(): Int {
        var value = 0
        for (index in 0..4) {
            val next = g1()
            require(index != 4 || next <= 15) { "Equipment varint exceeds 32 bits" }
            value = value or ((next and 127) shl (index * 7))
            if (next and 128 == 0) return value
        }
        error("Unterminated equipment varint")
    }

    private fun JagByteBuf.palette(
        packed: Int,
        count: Int,
    ): List<PlayerExtendedInfo.PaletteReplacement> {
        return buildList {
            repeat(count) {
                val index = packed ushr (it * 4) and 15
                if (index != 15) add(PlayerExtendedInfo.PaletteReplacement(index, g2()))
            }
        }
    }
}
