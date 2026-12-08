package net.rsprox.transcriber.rs3.text

import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.shared.ScriptVarType
import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.any
import net.rsprox.shared.property.boolean
import net.rsprox.shared.property.group
import net.rsprox.shared.property.int
import net.rsprox.shared.property.long
import net.rsprox.shared.property.scriptVarType
import net.rsprox.shared.property.string
import net.rsprox.shared.property.varp
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.rs3.interfaces.Rs3PlayerInfoTranscriber
import net.rsprox.transcriber.rs3.state.Rs3SessionState
import net.rsprox.transcriber.text.appendExactMoveDelays

public class TextRs3PlayerInfoTranscriber(
    private val sessionState: Rs3SessionState,
    private val filterSetStore: PropertyFilterSetStore,
    private val settingSetStore: SettingSetStore,
) : Rs3PlayerInfoTranscriber {
    private val coordinates = Rs3CoordinateProperties(sessionState, settingSetStore)
    private val entities = Rs3EntityProperties(sessionState, settingSetStore)

    private fun Property.coordGrid(
        level: Int,
        x: Int,
        z: Int,
        name: String = "coord",
    ): ChildProperty<*> {
        return coordinates.append(this, level, x, z, name)
    }

    private val root: RootProperty
        get() = checkNotNull(sessionState.root.lastOrNull()) { "No active transcript root" }

    private fun Property.player(index: Int): ChildProperty<*> {
        return entities.player(this, index)
    }

    override fun playerInfo(message: PlayerInfo) {
        val filters = filterSetStore.getActive()
        val settings = settingSetStore.getActive()
        val retention = sessionState.retainedTranscript
        if (!retention.include(PropertyFilter.PLAYER_INFO, filters)) return sessionState.deleteRoot()
        val retaining = retention.enabled
        retention.hideEmpty = Setting.PLAYER_INFO_HIDE_EMPTY
        val localPlayerOnly = !retaining && settings[Setting.PLAYER_INFO_LOCAL_PLAYER_ONLY]
        val localPlayerIndex = sessionState.localPlayerIndex
        for ((index, update) in message.updates) {
            if (localPlayerOnly && index != localPlayerIndex) continue
            val extendedInfo =
                when (update) {
                    is PlayerUpdateType.HighResolutionIdle -> update.extendedInfo
                    is PlayerUpdateType.LowResolutionToHighResolution -> update.extendedInfo
                    is PlayerUpdateType.HighResolutionMovement -> update.extendedInfo
                    else -> emptyList()
                }
            val masks =
                extendedInfo.mapNotNull { info ->
                    maskFilter(info)?.let { info to it }
                }
            val maskFilters = masks.map { it.second }.distinct()
            val showMasks = filters[PropertyFilter.PLAYER_EXT_INFO] && maskFilters.any { filters[it] }
            val updateFilter =
                when (update) {
                    is PlayerUpdateType.LowResolutionToHighResolution -> PropertyFilter.PLAYER_ADD
                    is PlayerUpdateType.HighResolutionToLowResolution -> PropertyFilter.PLAYER_DEL
                    is PlayerUpdateType.HighResolutionMovement -> PropertyFilter.PLAYER_MOVEMENT
                    else -> null
                }
            if (retaining) {
                if (updateFilter == null && masks.isEmpty()) continue
            } else if (updateFilter?.let { filters[it] } != true && !showMasks) {
                continue
            }
            // Movement is committed after transcription; use this update's destination for mask offsets.
            val baseCoord =
                when (update) {
                    is PlayerUpdateType.HighResolutionMovement -> CoordGrid(update.level, update.x, update.z)
                    is PlayerUpdateType.LowResolutionToHighResolution -> CoordGrid(update.level, update.x, update.z)
                    else ->
                        sessionState.getPlayerOrNull(index)?.let { player ->
                            val level = player.level
                            val x = player.x
                            val z = player.z
                            if (level == null || x == null || z == null) null else CoordGrid(level, x, z)
                        }
                }
            val label =
                when (update) {
                    is PlayerUpdateType.LowResolutionToHighResolution -> "ADD"
                    is PlayerUpdateType.HighResolutionToLowResolution -> "DEL"
                    is PlayerUpdateType.HighResolutionMovement ->
                        if (update.teleport) "TELEPORT" else Rs3MovementMode.fromId(update.movementMode)?.name ?: "MOVE"
                    else -> "IDLE"
                }
            val row =
                root.group(label) {
                    player(index)
                    if (updateFilter != null) {
                        appendWhen(updateFilter, filters) {
                            when (update) {
                                is PlayerUpdateType.LowResolutionToHighResolution -> {
                                    coordGrid(update.level, update.x, update.z)
                                    appendMovementMode(update.movementMode)
                                }
                                is PlayerUpdateType.HighResolutionMovement -> {
                                    coordGrid(update.level, update.x, update.z, "newcoord")
                                    if (Rs3MovementMode.fromId(update.movementMode) == null) {
                                        appendMovementMode(update.movementMode)
                                    }
                                    if (update.steps.size > 1) {
                                        group("steps") {
                                            for (step in update.steps) group { coordGrid(update.level, step.x, step.z) }
                                        }
                                    }
                                }
                                else -> Unit
                            }
                        }
                    }
                    appendWhen(PropertyFilter.PLAYER_EXT_INFO, filters) {
                        for ((info, filter) in masks) appendWhen(filter, filters) { extendedInfo(info, baseCoord) }
                    }
                }
            retention.require(row) { active ->
                updateFilter?.let { active[it] } == true ||
                    (active[PropertyFilter.PLAYER_EXT_INFO] && maskFilters.any { active[it] })
            }
            if (retaining && index != localPlayerIndex) retention.markOtherPlayerUpdate(row)
        }
        if (!retaining && root.children.isEmpty() && settings[Setting.PLAYER_INFO_HIDE_EMPTY]) sessionState.deleteRoot()
    }

    private fun maskFilter(info: PlayerExtendedInfo): PropertyFilter? {
        return when (info) {
            is PlayerExtendedInfo.Hits ->
                if (info.hits.isEmpty() && info.headbars.isEmpty()) null else PropertyFilter.PLAYER_HITS
            is PlayerExtendedInfo.UndecodedAppearance,
            is PlayerExtendedInfo.Appearance,
            -> PropertyFilter.PLAYER_APPEARANCE
            is PlayerExtendedInfo.FaceEntity, is PlayerExtendedInfo.FaceAngle -> PropertyFilter.PLAYER_FACING
            is PlayerExtendedInfo.Tinting -> PropertyFilter.PLAYER_TINTING
            is PlayerExtendedInfo.Sequence -> PropertyFilter.PLAYER_SEQUENCE
            is PlayerExtendedInfo.Spotanims ->
                if (info.removals.isEmpty() && info.additions.isEmpty()) null else PropertyFilter.PLAYER_SPOTANIMS
            is PlayerExtendedInfo.ExactMove -> PropertyFilter.PLAYER_EXACTMOVE
            is PlayerExtendedInfo.SayV1, is PlayerExtendedInfo.SayV2 -> PropertyFilter.PLAYER_SAY
            is PlayerExtendedInfo.Variables ->
                if (info.full) PropertyFilter.PLAYER_VARP_FULL else PropertyFilter.PLAYER_VARP_DELTA
            is PlayerExtendedInfo.Attachments -> PropertyFilter.PLAYER_ATTACHMENTS
            is PlayerExtendedInfo.ClanMember -> PropertyFilter.PLAYER_CLAN_MEMBER
            is PlayerExtendedInfo.PlayerStatus -> PropertyFilter.PLAYER_STATUS
            is PlayerExtendedInfo.HeadIcons -> PropertyFilter.PLAYER_HEAD_ICONS
            is PlayerExtendedInfo.UnusedMask16 -> PropertyFilter.PLAYER_UNUSED_MASK_16
            is PlayerExtendedInfo.UnusedFields -> PropertyFilter.PLAYER_UNUSED_FIELDS
            is PlayerExtendedInfo.Unused ->
                when (info.kind) {
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_2 -> PropertyFilter.PLAYER_UNUSED_MASK_2
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_8 -> PropertyFilter.PLAYER_UNUSED_MASK_8
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_12 -> PropertyFilter.PLAYER_UNUSED_MASK_12
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_13 -> PropertyFilter.PLAYER_UNUSED_MASK_13
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_20 -> PropertyFilter.PLAYER_UNUSED_MASK_20
                    PlayerExtendedInfo.Unused.Kind.UNUSED_MASK_24 -> PropertyFilter.PLAYER_UNUSED_MASK_24
                }
        }
    }

    private fun Property.appendWhen(
        filter: PropertyFilter,
        active: PropertyFilterSet,
        block: Property.() -> Unit,
    ) {
        with(sessionState.retainedTranscript) { this@appendWhen.appendWhen(filter, active, block) }
    }

    private fun Property.appendExactMove(
        info: PlayerExtendedInfo.ExactMove,
        baseCoord: CoordGrid?,
    ) {
        if (baseCoord == null) {
            int("deltax1", info.deltaX1)
            int("deltaz1", info.deltaZ1)
            int("deltalevel1", info.deltaLevel1)
        } else {
            // Resolve each endpoint in instance space before translating it, including plane changes.
            coordGrid(
                baseCoord.level + info.deltaLevel1,
                baseCoord.x + info.deltaX1,
                baseCoord.z + info.deltaZ1,
                "to1",
            )
        }
        appendExactMoveDelays(
            info.delay1,
            info.delay2,
            settingSetStore.getActive(),
            sessionState.retainedTranscript.enabled,
        ) {
            if (baseCoord == null) {
                int("deltax2", info.deltaX2)
                int("deltaz2", info.deltaZ2)
                int("deltalevel2", info.deltaLevel2)
            } else {
                coordGrid(
                    baseCoord.level + info.deltaLevel2,
                    baseCoord.x + info.deltaX2,
                    baseCoord.z + info.deltaZ2,
                    "to2",
                )
            }
        }
        int("angle", info.angle)
    }

    private fun Property.extendedInfo(
        info: PlayerExtendedInfo,
        baseCoord: CoordGrid?,
    ) {
        when (info) {
            is PlayerExtendedInfo.UndecodedAppearance ->
                group("APPEARANCE") {
                    string("status", "undecoded: ${info.reason}")
                    int("length", info.payload.size)
                    string(
                        "payload",
                        info.payload.joinToString(" ") { (it.toInt() and 255).toString(16).padStart(2, '0') },
                    )
                }
            is PlayerExtendedInfo.Appearance ->
                appendAppearance(
                    info,
                    filterSetStore.getActive(),
                    sessionState.retainedTranscript,
                )
            is PlayerExtendedInfo.Hits -> appendHits(info)
            is PlayerExtendedInfo.Variables ->
                group(if (info.full) "VARP_FULL" else "VARP_DELTA") {
                    for (entry in info.entries) {
                        group {
                            varp("varp", entry.id)
                            when (val value = entry.value) {
                                is PlayerExtendedInfo.VariableValue.IntegerValue ->
                                    appendVariableInt(
                                        sessionState.packetDefinitions,
                                        Rs3VariableDomain.PLAYER,
                                        entry.id,
                                        value.value,
                                    )
                                is PlayerExtendedInfo.VariableValue.LongValue -> long("value", value.value)
                                is PlayerExtendedInfo.VariableValue.StringValue -> string("value", value.value)
                                is PlayerExtendedInfo.VariableValue.Coordinate ->
                                    group("value") {
                                        // This is a four-component fine coordinate, not a packed tile COORDGRID.
                                        int("level", value.level)
                                        int("x", value.x)
                                        int("y", value.y)
                                        int("z", value.z)
                                    }
                            }
                        }
                    }
                }
            is PlayerExtendedInfo.Attachments ->
                group("ATTACHMENTS") {
                    int("count", info.count)
                    if (info.count == 0) boolean("reset", true)
                    for (attachment in info.attachments) {
                        group {
                            int("slot", attachment.slot)
                            when {
                                attachment.flags and 0x400 != 0 ->
                                    scriptVarType("obj", ScriptVarType.OBJ, requireNotNull(attachment.id))
                                attachment.flags and 0x800 != 0 -> {
                                    val id = requireNotNull(attachment.id)
                                    // Native narrows only VFX IDs to 16 bits. Preserve unusual wire values too.
                                    int("vfx", id and 0xFFFF)
                                    if (id != (id and 0xFFFF)) int("rawid", id)
                                }
                                // No resource setter is invoked; listed slots are still retained.
                                else -> boolean("retain", true)
                            }
                            int("flags", attachment.flags)
                            boolean("rotateoffset", attachment.flags and 0x40 != 0)
                            axes("translation", attachment.translation)
                            axes("rotation", attachment.rotation)
                            axes("scale", attachment.scale)
                        }
                    }
                }
            is PlayerExtendedInfo.Sequence ->
                group("SEQUENCE") {
                    appendSequences(info.ids, info.delay)
                }
            is PlayerExtendedInfo.ClanMember ->
                group("CLAN_MEMBER") {
                    boolean("enabled", info.enabled)
                }
            is PlayerExtendedInfo.FaceEntity -> group("FACE_ENTITY") { entities.entity(this, info.target) }
            is PlayerExtendedInfo.UnusedFields ->
                group("UNUSED_MASK_${info.bit}") {
                    for ((index, value) in info.fields.withIndex()) int("field$index", value)
                }
            is PlayerExtendedInfo.Unused ->
                group(info.kind.name) {
                    int("field0", info.field0)
                    int("field1", info.field1)
                    int("field2", info.field2)
                }
            is PlayerExtendedInfo.SayV2 ->
                group("SAY_V2") {
                    string("text", info.text)
                    boolean("chatbox", info.chatbox)
                }
            is PlayerExtendedInfo.ExactMove -> group("EXACTMOVE") { appendExactMove(info, baseCoord) }
            is PlayerExtendedInfo.Tinting ->
                group("TINTING") {
                    appendTint(info.hue, info.saturation, info.lightness, info.weight, info.start, info.end)
                }
            is PlayerExtendedInfo.UnusedMask16 ->
                group("UNUSED_MASK_16") {
                    int("field0", info.field0)
                    int("field1", info.field1)
                    int("field2", info.field2)
                    int("field3", info.field3)
                }
            is PlayerExtendedInfo.PlayerStatus ->
                group("PLAYER_STATUS") {
                    when (info.value) {
                        0 -> any("status", "normal")
                        1 -> any("status", "group_member")
                        // Note: status 2 selects cyan minimap/alternate headbar sprites.
                        // Its exact role still needs confirmation.
                        else -> int("status", info.value)
                    }
                }
            is PlayerExtendedInfo.SayV1 -> group("SAY_V1") { string("text", info.text) }
            is PlayerExtendedInfo.FaceAngle -> group("FACE_ANGLE") { int("angle", info.angle) }
            is PlayerExtendedInfo.Spotanims -> {
                for (id in info.removals) appendSpotanimRemoval(id)
                for (spotanim in info.additions) {
                    appendSpotanim(
                        spotanim.slot,
                        spotanim.id,
                        spotanim.packedHeightDelay,
                        spotanim.rotationFlags,
                        spotanim.packedOffsets,
                    )
                }
            }
            is PlayerExtendedInfo.HeadIcons ->
                group("HEAD_ICONS") {
                    boolean("update", info.update)
                    // Removal can fade out using previously stored flags/duration; it is not an instant reset.
                    if (info.update && info.slots.isEmpty()) boolean("removeall", true)
                    for (slot in info.slots) {
                        group {
                            int("headiconslot", slot.slot)
                            scriptVarType("id", ScriptVarType.GRAPHIC, slot.id)
                            int("spriteindex", slot.spriteIndex)
                            int("flags", slot.flags)
                            boolean("fadein", slot.fadeIn)
                            boolean("fadeout", slot.fadeOut)
                            int("fadeinms", slot.fadeInDuration)
                            int("fadeoutms", slot.fadeOutDuration)
                            int("restartkey", slot.restartKey)
                        }
                    }
                }
        }
    }

    private fun Property.axes(
        name: String,
        axes: PlayerExtendedInfo.TransformAxes,
    ) {
        if (axes.x == null && axes.y == null && axes.z == null) return
        group(name) {
            axes.x?.let { int("x", it) }
            axes.y?.let { int("y", it) }
            axes.z?.let { int("z", it) }
        }
    }

    private fun Property.appendHits(info: PlayerExtendedInfo.Hits) {
        for (hit in info.hits) {
            appendHit(hit.type, hit.value, hit.secondaryType, hit.secondaryValue, hit.delay, info.wide)
        }
        for (headbar in info.headbars) {
            group(if (info.wide) "HEADBAR_V2" else "HEADBAR_V1") {
                scriptVarType("id", ScriptVarType.HEADBAR, headbar.type)
                when (headbar) {
                    is PlayerExtendedInfo.Headbar.Remove -> boolean("removed", true)
                    is PlayerExtendedInfo.Headbar.Update -> {
                        appendHeadbarFill(headbar.startFill, headbar.endFill, headbar.delay, headbar.duration)
                        headbar.secondary?.let { secondary ->
                            group("secondary") {
                                scriptVarType("id", ScriptVarType.HEADBAR, secondary.id)
                                int("startfill", secondary.startFill)
                                int("endfill", secondary.endFill)
                            }
                        }
                    }
                }
            }
        }
    }
}
