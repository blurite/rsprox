package net.rsprox.transcriber.rs3.text

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.AnimationExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcMask
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.OpaqueExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.UnusedExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.util.Rs3NpcUpdateMaskKey
import net.rsprox.shared.ScriptVarType
import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.any
import net.rsprox.shared.property.filteredBoolean
import net.rsprox.shared.property.group
import net.rsprox.shared.property.int
import net.rsprox.shared.property.namedEnum
import net.rsprox.shared.property.regular.AnyProperty
import net.rsprox.shared.property.regular.ScriptVarTypeProperty
import net.rsprox.shared.property.scriptVarType
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.rs3.interfaces.Rs3NpcInfoTranscriber
import net.rsprox.transcriber.rs3.state.Rs3SessionState

public class TextRs3NpcInfoTranscriber(
    private val sessionState: Rs3SessionState,
    private val filterSetStore: PropertyFilterSetStore,
    private val settingSetStore: SettingSetStore,
) : Rs3NpcInfoTranscriber {
    private val coordinates = Rs3CoordinateProperties(sessionState, settingSetStore)
    private val entities = Rs3EntityProperties(sessionState, settingSetStore)

    private fun Property.coordGrid(
        level: Int,
        x: Int,
        z: Int,
        name: String = "coord",
    ): ScriptVarTypeProperty<*> = coordinates.append(this, level, x, z, name)

    private val root: RootProperty
        get() =
            checkNotNull(sessionState.root.lastOrNull()) {
                "No active root - onTranscribeStart() must run before dispatching to a transcriber method"
            }
    private val filters: PropertyFilterSet
        get() = filterSetStore.getActive()

    private fun includePacket(filter: PropertyFilter): Boolean {
        return sessionState.retainedTranscript.include(filter, filters)
    }

    private val settings: SettingSet
        get() = settingSetStore.getActive()

    private fun omit() {
        sessionState.deleteRoot()
    }

    private fun Property.npc(index: Int): ChildProperty<*> {
        return entities.npc(this, index)
    }

    private fun filterFor(info: NpcExtendedInfo): PropertyFilter {
        val filter =
            when (info) {
                is AnimationExtendedInfo -> PropertyFilter.NPC_SEQUENCE
                is OpaqueExtendedInfo -> PropertyFilter.NPC_UNKNOWN_EXT_INFO
                is UnusedExtendedInfo -> PropertyFilter.NPC_UNUSED_FIELDS
                is NpcMask ->
                    when (info.key) {
                        Rs3NpcUpdateMaskKey.SAY -> PropertyFilter.NPC_SAY
                        Rs3NpcUpdateMaskKey.HEAD_CUSTOMISATION -> PropertyFilter.NPC_HEAD_CUSTOMISATION
                        Rs3NpcUpdateMaskKey.TINTING -> PropertyFilter.NPC_TINTING
                        Rs3NpcUpdateMaskKey.TRANSFORMATION -> PropertyFilter.NPC_TRANSFORMATION
                        Rs3NpcUpdateMaskKey.EXACT_MOVE -> PropertyFilter.NPC_EXACTMOVE
                        Rs3NpcUpdateMaskKey.NAME_CHANGE -> PropertyFilter.NPC_NAME_CHANGE
                        Rs3NpcUpdateMaskKey.DISABLED_OPS -> PropertyFilter.NPC_ENABLED_OPS
                        Rs3NpcUpdateMaskKey.FACE_ENTITY, Rs3NpcUpdateMaskKey.FACE_TILE -> PropertyFilter.NPC_FACING
                        Rs3NpcUpdateMaskKey.BAS_OVERRIDE -> PropertyFilter.NPC_BAS
                        Rs3NpcUpdateMaskKey.BODY_CUSTOMISATION -> PropertyFilter.NPC_BODY_CUSTOMISATION
                        Rs3NpcUpdateMaskKey.SPOTANIM -> PropertyFilter.NPC_SPOTANIMS
                        Rs3NpcUpdateMaskKey.HITMARKS_AND_HEADBARS_V1,
                        Rs3NpcUpdateMaskKey.HITMARKS_AND_HEADBARS_V2,
                        -> PropertyFilter.NPC_HITS
                        Rs3NpcUpdateMaskKey.COMBAT_LEVEL_CHANGE -> PropertyFilter.NPC_LEVEL_CHANGE
                        Rs3NpcUpdateMaskKey.SEQUENCE -> PropertyFilter.NPC_SEQUENCE
                        Rs3NpcUpdateMaskKey.HEADICON_CUSTOMISATION -> PropertyFilter.NPC_HEADICON_CUSTOMISATION
                        Rs3NpcUpdateMaskKey.PRIORITY_OFFSET -> PropertyFilter.NPC_PRIORITY_OFFSET
                        Rs3NpcUpdateMaskKey.OVERLAP_CULLING -> PropertyFilter.NPC_OVERLAP_CULLING
                        Rs3NpcUpdateMaskKey.VARNPC_FULL -> PropertyFilter.NPC_VARNPC_FULL
                        Rs3NpcUpdateMaskKey.VARNPC_DELTA -> PropertyFilter.NPC_VARNPC_DELTA
                        Rs3NpcUpdateMaskKey.NPC_STATS -> PropertyFilter.NPC_STATS
                        Rs3NpcUpdateMaskKey.ATTACHMENTS -> PropertyFilter.NPC_ATTACHMENTS
                        Rs3NpcUpdateMaskKey.UNUSED_MASK_0 -> PropertyFilter.NPC_UNUSED_MASK_0
                        Rs3NpcUpdateMaskKey.UNUSED_MASK_8 -> PropertyFilter.NPC_UNUSED_MASK_8
                        Rs3NpcUpdateMaskKey.UNUSED_MASK_11 -> PropertyFilter.NPC_UNUSED_MASK_11
                        Rs3NpcUpdateMaskKey.UNUSED_MASK_15 -> PropertyFilter.NPC_UNUSED_MASK_15
                        Rs3NpcUpdateMaskKey.UNUSED_MASK_29 -> PropertyFilter.NPC_UNUSED_MASK_29
                        Rs3NpcUpdateMaskKey.UNUSED_MASK_30 -> PropertyFilter.NPC_UNUSED_MASK_30
                        Rs3NpcUpdateMaskKey.UNUSED_MASK_31 -> PropertyFilter.NPC_UNUSED_MASK_31
                    }
                else -> PropertyFilter.NPC_UNKNOWN_EXT_INFO
            }
        return filter
    }

    private fun Property.extBlock(
        info: NpcExtendedInfo,
        baseCoord: CoordGrid,
    ) {
        when (info) {
            is UnusedExtendedInfo ->
                group("UNUSED_MASK_${info.bit}") {
                    for ((index, value) in info.fields.withIndex()) int("field$index", value)
                }
            is NpcMask ->
                appendNpcMask(
                    info,
                    entities,
                    coordinates,
                    baseCoord,
                    settings[Setting.EXACTMOVE_SUBTRACT_FIRST_DELAY],
                )
            is AnimationExtendedInfo -> {
                group("ANIMATION") {
                    scriptVarType("anim", ScriptVarType.SEQ, info.animId)
                    child(AnyProperty("speed", info.speed, Int::class.java))
                }
            }
            is OpaqueExtendedInfo -> {
                val rendered = info.rendered
                val labelEnd =
                    rendered.indexOfFirst { it == '(' || it == '[' }.let {
                        if (it ==
                            -1
                        ) {
                            rendered.length
                        } else {
                            it
                        }
                    }
                val label = rendered.substring(0, labelEnd).ifBlank { "EXT" }
                group(label) {
                    // This is a pre-rendered diagnostic block, not a decoded text field.
                    any("value", rendered)
                }
            }
        }
    }

    override fun npcInfo(message: NpcInfo) {
        if (!includePacket(PropertyFilter.NPC_INFO)) return omit()
        val retention = sessionState.retainedTranscript
        val retaining = retention.enabled
        retention.hideEmpty = Setting.NPC_INFO_HIDE_EMPTY
        val group =
            root.group {
                for ((index, update) in message.updates) {
                    when (update) {
                        NpcUpdateType.Idle -> {
                        }
                        is NpcUpdateType.Active -> {
                            val hasMovement = update.movementType != NpcUpdateType.MovementType.EXT_ONLY
                            val showMovement = hasMovement && (retaining || filters[PropertyFilter.NPC_MOVEMENT])
                            val extendedInfo = update.extendedInfo.map { it to filterFor(it) }
                            val extendedFilters = extendedInfo.map { it.second }.distinct()
                            val showExtendedInfo =
                                if (retaining) {
                                    extendedInfo.isNotEmpty()
                                } else {
                                    filters[PropertyFilter.NPC_EXT_INFO] && extendedFilters.any { filters[it] }
                                }
                            if (!showMovement && !showExtendedInfo) {
                                continue
                            }
                            val label =
                                when (update.movementType) {
                                    NpcUpdateType.MovementType.WALK -> "WALK"
                                    NpcUpdateType.MovementType.RUN -> "RUN"
                                    NpcUpdateType.MovementType.CRAWL -> "CRAWL"
                                    NpcUpdateType.MovementType.EXT_ONLY -> "IDLE"
                                }
                            val movement =
                                group(label) {
                                    npc(index)
                                    if (hasMovement) {
                                        appendWhen(PropertyFilter.NPC_MOVEMENT) {
                                            coordGrid(update.level, update.x, update.z, "newcoord")
                                            update.direction1?.let { first ->
                                                val second = update.direction2
                                                if (second == null) {
                                                    namedEnum("step", Rs3NpcStep.entries[first])
                                                } else {
                                                    namedEnum("step1", Rs3NpcStep.entries[first])
                                                    namedEnum("step2", Rs3NpcStep.entries[second])
                                                }
                                            }
                                        }
                                    }
                                    appendWhen(PropertyFilter.NPC_EXT_INFO) {
                                        val baseCoord = CoordGrid(update.level, update.x, update.z)
                                        for ((info, filter) in extendedInfo) {
                                            appendWhen(filter) { extBlock(info, baseCoord) }
                                        }
                                    }
                                }
                            retention.require(movement) { active ->
                                (hasMovement && active[PropertyFilter.NPC_MOVEMENT]) ||
                                    (active[PropertyFilter.NPC_EXT_INFO] && extendedFilters.any { active[it] })
                            }
                        }
                        is NpcUpdateType.Add -> {
                            val extendedInfo = update.extendedInfo.map { it to filterFor(it) }
                            val extendedFilters = extendedInfo.map { it.second }.distinct()
                            val showExtendedInfo =
                                filters[PropertyFilter.NPC_EXT_INFO] && extendedFilters.any { filters[it] }
                            if (!retaining && !filters[PropertyFilter.NPC_ADD] && !showExtendedInfo) {
                                continue
                            }
                            val add =
                                group("ADD") {
                                    npc(index)
                                    appendWhen(PropertyFilter.NPC_ADD) {
                                        // Native spawn yaw is direction * pi/4, with the model's half-turn correction.
                                        namedEnum("spawnangle", Rs3NpcStep.entries[update.direction])
                                        filteredBoolean("teleport", update.teleport)
                                    }
                                    appendWhen(PropertyFilter.NPC_EXT_INFO) {
                                        val baseCoord = CoordGrid(update.level, update.x, update.z)
                                        for ((info, filter) in extendedInfo) {
                                            appendWhen(filter) { extBlock(info, baseCoord) }
                                        }
                                    }
                                }
                            retention.require(add) { active ->
                                active[PropertyFilter.NPC_ADD] ||
                                    (active[PropertyFilter.NPC_EXT_INFO] && extendedFilters.any { active[it] })
                            }
                        }
                        NpcUpdateType.Remove -> {
                            appendWhen(PropertyFilter.NPC_DEL) {
                                group("DEL") {
                                    npc(index)
                                }
                            }
                        }
                    }
                }
            }

        val children = group.children
        if (children.isEmpty()) {
            if (!retaining && settings[Setting.NPC_INFO_HIDE_EMPTY]) {
                return omit()
            }
            root.children.clear()
            return
        }
        root.children.clear()
        root.children.addAll(children)
    }

    private fun Property.appendWhen(
        filter: PropertyFilter,
        block: Property.() -> Unit,
    ) {
        with(sessionState.retainedTranscript) { this@appendWhen.appendWhen(filter, filters, block) }
    }
}
