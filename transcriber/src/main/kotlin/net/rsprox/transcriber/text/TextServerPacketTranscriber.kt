package net.rsprox.transcriber.text

import net.rsprot.crypto.xtea.XteaKey
import net.rsprox.cache.api.Cache
import net.rsprox.cache.api.type.VarBitType
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAt
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtCycles
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtV2
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtV3
import net.rsprox.protocol.game.outgoing.model.camera.CamMode
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveTo
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToArc
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToArcV2
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToArcV3
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCycles
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCyclesV2
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCyclesV3
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToV2
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToV3
import net.rsprox.protocol.game.outgoing.model.camera.CamReset
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateBy
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateTo
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinate
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinateV2
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinateV3
import net.rsprox.protocol.game.outgoing.model.camera.CamShake
import net.rsprox.protocol.game.outgoing.model.camera.CamSkybox
import net.rsprox.protocol.game.outgoing.model.camera.CamSmoothReset
import net.rsprox.protocol.game.outgoing.model.camera.CamTarget
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV2
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV3
import net.rsprox.protocol.game.outgoing.model.camera.CamUnlock
import net.rsprox.protocol.game.outgoing.model.camera.OculusSync
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsFull
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannel
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannelSystem
import net.rsprox.protocol.game.outgoing.model.clan.VarClan
import net.rsprox.protocol.game.outgoing.model.clan.VarClanDisable
import net.rsprox.protocol.game.outgoing.model.clan.VarClanEnable
import net.rsprox.protocol.game.outgoing.model.friendchat.MessageFriendChannel
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFull
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFullV2
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelSingleUser
import net.rsprox.protocol.game.outgoing.model.group.GroupFull
import net.rsprox.protocol.game.outgoing.model.group.GroupVar
import net.rsprox.protocol.game.outgoing.model.group.GroupVarInt
import net.rsprox.protocol.game.outgoing.model.group.GroupVarLong
import net.rsprox.protocol.game.outgoing.model.group.util.GroupVarUpdate
import net.rsprox.protocol.game.outgoing.model.group.util.GroupVariable
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.SetNpcUpdateOrigin
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.util.PlayerInfoInitBlock
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.EnabledOpsExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoMessage
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV2
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV3
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV4
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV5
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV6
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV7
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityUpdateType
import net.rsprox.protocol.game.outgoing.model.interfaces.IfClearInv
import net.rsprox.protocol.game.outgoing.model.interfaces.IfCloseSub
import net.rsprox.protocol.game.outgoing.model.interfaces.IfMoveSub
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.game.outgoing.model.interfaces.IfResync
import net.rsprox.protocol.game.outgoing.model.interfaces.IfResyncV2
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetAngle
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetAnim
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetColour
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetEventsV2
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetHide
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetModel
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetModelV2
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetNpcHead
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetNpcHeadActive
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetObject
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerHead
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelBaseColour
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelBodyType
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelObj
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelSelf
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPosition
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetRotateSpeed
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetScrollPos
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvFull
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvPartial
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvStopTransmit
import net.rsprox.protocol.game.outgoing.model.logout.Logout
import net.rsprox.protocol.game.outgoing.model.logout.LogoutTransfer
import net.rsprox.protocol.game.outgoing.model.logout.LogoutWithReason
import net.rsprox.protocol.game.outgoing.model.map.RebuildLogin
import net.rsprox.protocol.game.outgoing.model.map.RebuildLoginV2
import net.rsprox.protocol.game.outgoing.model.map.RebuildNormalV2
import net.rsprox.protocol.game.outgoing.model.map.RebuildNormalV3
import net.rsprox.protocol.game.outgoing.model.map.RebuildRegion
import net.rsprox.protocol.game.outgoing.model.map.RebuildRegionV2
import net.rsprox.protocol.game.outgoing.model.map.RebuildWorldEntity
import net.rsprox.protocol.game.outgoing.model.map.RebuildWorldEntityV2
import net.rsprox.protocol.game.outgoing.model.map.Reconnect
import net.rsprox.protocol.game.outgoing.model.map.util.BuildArea
import net.rsprox.protocol.game.outgoing.model.misc.client.HideLocOps
import net.rsprox.protocol.game.outgoing.model.misc.client.HideNpcOps
import net.rsprox.protocol.game.outgoing.model.misc.client.HideObjOps
import net.rsprox.protocol.game.outgoing.model.misc.client.HintArrow
import net.rsprox.protocol.game.outgoing.model.misc.client.HiscoreReply
import net.rsprox.protocol.game.outgoing.model.misc.client.MinimapToggle
import net.rsprox.protocol.game.outgoing.model.misc.client.ObjUnlockReset
import net.rsprox.protocol.game.outgoing.model.misc.client.ObjUnlockUpdate
import net.rsprox.protocol.game.outgoing.model.misc.client.PacketGroupEnd
import net.rsprox.protocol.game.outgoing.model.misc.client.PacketGroupStart
import net.rsprox.protocol.game.outgoing.model.misc.client.ReflectionChecker
import net.rsprox.protocol.game.outgoing.model.misc.client.ResetAnims
import net.rsprox.protocol.game.outgoing.model.misc.client.ResetInteractionMode
import net.rsprox.protocol.game.outgoing.model.misc.client.SendPing
import net.rsprox.protocol.game.outgoing.model.misc.client.ServerTickEnd
import net.rsprox.protocol.game.outgoing.model.misc.client.SetHeatmapEnabled
import net.rsprox.protocol.game.outgoing.model.misc.client.SetInteractionMode
import net.rsprox.protocol.game.outgoing.model.misc.client.SetWebsiteToken
import net.rsprox.protocol.game.outgoing.model.misc.client.SiteSettings
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateRebootTimer
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateRebootTimerV2
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateUid192
import net.rsprox.protocol.game.outgoing.model.misc.client.UrlOpen
import net.rsprox.protocol.game.outgoing.model.misc.client.ZBuf
import net.rsprox.protocol.game.outgoing.model.misc.player.AccountFlags
import net.rsprox.protocol.game.outgoing.model.misc.player.ChatFilterSettings
import net.rsprox.protocol.game.outgoing.model.misc.player.ChatFilterSettingsPrivateChat
import net.rsprox.protocol.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlag
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlagV2
import net.rsprox.protocol.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.game.outgoing.model.misc.player.TriggerOnDialogAbort
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateRunEnergyV2
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateRunWeight
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStat
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStatV2
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlot
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlotV2
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPost
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPostV2
import net.rsprox.protocol.game.outgoing.model.social.FriendListLoaded
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivate
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivateEcho
import net.rsprox.protocol.game.outgoing.model.social.UpdateFriendList
import net.rsprox.protocol.game.outgoing.model.social.UpdateIgnoreList
import net.rsprox.protocol.game.outgoing.model.sound.AmbientSoundStart
import net.rsprox.protocol.game.outgoing.model.sound.AmbientSoundStop
import net.rsprox.protocol.game.outgoing.model.sound.MidiJingle
import net.rsprox.protocol.game.outgoing.model.sound.MidiSong
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongStop
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongV2
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongWithSecondary
import net.rsprox.protocol.game.outgoing.model.sound.MidiSwap
import net.rsprox.protocol.game.outgoing.model.sound.SynthSound
import net.rsprox.protocol.game.outgoing.model.specific.AnimSpecific
import net.rsprox.protocol.game.outgoing.model.specific.LocAnimSpecific
import net.rsprox.protocol.game.outgoing.model.specific.MapAnimSpecific
import net.rsprox.protocol.game.outgoing.model.specific.NpcAnimSpecific
import net.rsprox.protocol.game.outgoing.model.specific.NpcHeadIconSpecific
import net.rsprox.protocol.game.outgoing.model.specific.NpcSpotAnimSpecificV2
import net.rsprox.protocol.game.outgoing.model.specific.ObjAddSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjCountSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjCustomiseSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjCustomiseSpecificV2
import net.rsprox.protocol.game.outgoing.model.specific.ObjDelSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjEnabledOpsSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjUncustomiseSpecific
import net.rsprox.protocol.game.outgoing.model.specific.PlayerSpotAnimSpecificV2
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV3
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV4
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV5
import net.rsprox.protocol.game.outgoing.model.unknown.UnknownString
import net.rsprox.protocol.game.outgoing.model.varp.VarpLarge
import net.rsprox.protocol.game.outgoing.model.varp.VarpLong
import net.rsprox.protocol.game.outgoing.model.varp.VarpReset
import net.rsprox.protocol.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.game.outgoing.model.varp.VarpSync
import net.rsprox.protocol.game.outgoing.model.worldentity.ClearEntities
import net.rsprox.protocol.game.outgoing.model.worldentity.SetActiveWorld
import net.rsprox.protocol.game.outgoing.model.worldentity.SetActiveWorldV2
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZoneFullFollowsV2
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialEnclosedV2
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialFollowsV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV4
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAnim
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocDel
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocMerge
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapAnim
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV4
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV5
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjAddV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCountV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCustomise
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjDelV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjEnabledOps
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjUncustomise
import net.rsprox.protocol.game.outgoing.model.zone.payload.ScriptedProjAdd
import net.rsprox.protocol.game.outgoing.model.zone.payload.ScriptedProjChange
import net.rsprox.protocol.game.outgoing.model.zone.payload.SoundAreaV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInBuildArea
import net.rsprox.protocol.reflection.ReflectionCheck
import net.rsprox.shared.ScriptVarType
import net.rsprox.shared.clientscript.ClientScriptTypes
import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.NamedEnum
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.PropertyFormatterCollection
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.any
import net.rsprox.shared.property.boolean
import net.rsprox.shared.property.com
import net.rsprox.shared.property.coordGridProperty
import net.rsprox.shared.property.createScriptVarType
import net.rsprox.shared.property.decimalCoordGridProperty
import net.rsprox.shared.property.enum
import net.rsprox.shared.property.filteredAny
import net.rsprox.shared.property.filteredBoolean
import net.rsprox.shared.property.filteredInt
import net.rsprox.shared.property.filteredLong
import net.rsprox.shared.property.filteredNamedEnum
import net.rsprox.shared.property.filteredString
import net.rsprox.shared.property.formattedInt
import net.rsprox.shared.property.formattedLong
import net.rsprox.shared.property.group
import net.rsprox.shared.property.identifiedMultinpc
import net.rsprox.shared.property.identifiedNpc
import net.rsprox.shared.property.identifiedPlayer
import net.rsprox.shared.property.identifiedWorldEntity
import net.rsprox.shared.property.int
import net.rsprox.shared.property.inter
import net.rsprox.shared.property.list
import net.rsprox.shared.property.long
import net.rsprox.shared.property.namedEnum
import net.rsprox.shared.property.regular.DecimalCoordGridProperty
import net.rsprox.shared.property.regular.GroupProperty
import net.rsprox.shared.property.regular.ScriptVarTypeProperty
import net.rsprox.shared.property.regular.ZoneCoordProperty
import net.rsprox.shared.property.script
import net.rsprox.shared.property.scriptVarType
import net.rsprox.shared.property.string
import net.rsprox.shared.property.unidentifiedNpc
import net.rsprox.shared.property.unidentifiedPlayer
import net.rsprox.shared.property.unidentifiedWorldEntity
import net.rsprox.shared.property.varbit
import net.rsprox.shared.property.varp
import net.rsprox.shared.property.zoneCoordGrid
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.interfaces.ServerPacketTranscriber
import net.rsprox.transcriber.maxUShortToMinusOne
import net.rsprox.transcriber.prot.GameServerProt
import net.rsprox.transcriber.state.SessionState
import net.rsprox.transcriber.toFullBinaryString
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.concurrent.TimeUnit

@Suppress("SpellCheckingInspection", "DuplicatedCode")
public class TextServerPacketTranscriber(
    private val sessionState: SessionState,
    private val cache: Cache,
    private val filterSetStore: PropertyFilterSetStore,
    private val settingSetStore: SettingSetStore,
    private val formatterCollection: PropertyFormatterCollection,
) : ServerPacketTranscriber {
    private val root: RootProperty
        get() = checkNotNull(sessionState.root.last())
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
        val world = sessionState.getActiveWorld()
        val npc = world.getNpcOrNull(index) ?: return unidentifiedNpc(index)
        val finalIndex =
            if (settings[Setting.HIDE_NPC_INDICES]) {
                Int.MIN_VALUE
            } else {
                index
            }
        val multinpc = sessionState.resolveMultinpc(npc.id, cache)
        val coord = sessionState.getActiveWorld().getInstancedCoordOrSelf(npc.coord)
        val angle = npc.angle
        return if (multinpc != null) {
            identifiedMultinpc(
                finalIndex,
                npc.id,
                multinpc.id,
                multinpc.name,
                coord.level,
                coord.x,
                coord.z,
                angle,
            )
        } else {
            identifiedNpc(
                finalIndex,
                npc.id,
                npc.name ?: "null",
                coord.level,
                coord.x,
                coord.z,
                angle,
            )
        }
    }

    private fun Property.player(
        index: Int,
        name: String = "player",
    ): ChildProperty<*> {
        val player = sessionState.getPlayerOrNull(index)
        val finalIndex =
            if (settings[Setting.PLAYER_HIDE_INDEX]) {
                Int.MIN_VALUE
            } else {
                index
            }
        return if (player != null) {
            val coord = sessionState.getActiveWorld().getInstancedCoordOrSelf(player.coord)
            identifiedPlayer(
                finalIndex,
                player.name,
                coord.level,
                coord.x,
                coord.z,
                name,
            )
        } else {
            unidentifiedPlayer(index, name)
        }
    }

    private fun Property.worldentity(
        index: Int,
        name: String = "worldentity",
    ): ChildProperty<*> {
        if (index == -1) {
            return string("worldentity", "root")
        }
        val world = sessionState.getWorldOrNull(index)
        return if (world != null) {
            identifiedWorldEntity(
                index,
                world.id,
                world.coord.level,
                world.coord.x,
                world.coord.z,
                world.sizeX,
                world.sizeZ,
                world.coordFine.x,
                world.coordFine.z,
                world.centerFineOffsetX,
                world.centerFineOffsetZ,
                name,
            )
        } else {
            unidentifiedWorldEntity(index, name)
        }
    }

    private fun buildAreaCoordGrid(
        xInBuildArea: Int,
        zInBuildArea: Int,
        level: Int = -1,
    ): CoordGrid {
        val world = sessionState.getActiveWorld()
        val coord =
            world.relativizeBuildAreaCoord(
                xInBuildArea,
                zInBuildArea,
                if (level == -1) sessionState.level() else level,
            )
        return world.getInstancedCoordOrSelf(coord)
    }

    private fun Property.coordGrid(coordGrid: CoordGrid): ScriptVarTypeProperty<*> {
        val coord = sessionState.getActiveWorld().getInstancedCoordOrSelf(coordGrid)
        return coordGridProperty(coord.level, coord.x, coord.z)
    }

    private fun Property.coordGrid(
        name: String,
        coordGrid: CoordGrid,
    ): ScriptVarTypeProperty<*> {
        val coord = sessionState.getActiveWorld().getInstancedCoordOrSelf(coordGrid)
        return coordGridProperty(coord.level, coord.x, coord.z, name)
    }

    private fun Property.decimalCoordGrid(
        name: String,
        coordGrid: CoordGrid,
        fineX: Int,
        fineZ: Int,
    ): DecimalCoordGridProperty {
        val coord = sessionState.getActiveWorld().getInstancedCoordOrSelf(coordGrid)
        return decimalCoordGridProperty(coord.level, coord.x, coord.z, fineX, fineZ, name)
    }

    private fun Property.coordGrid(
        level: Int,
        x: Int,
        z: Int,
        name: String = "coord",
    ): ScriptVarTypeProperty<*> {
        val coord = sessionState.getActiveWorld().getInstancedCoordOrSelf(CoordGrid(level, x, z))
        return coordGridProperty(coord.level, coord.x, coord.z, name)
    }

    private fun Property.zoneCoord(
        name: String,
        level: Int,
        zoneX: Int,
        zoneZ: Int,
    ): ZoneCoordProperty {
        return zoneCoordGrid(level, zoneX shl 3, zoneZ shl 3, name)
    }

    override fun camLookAt(message: CamLookAt) {
        if (!includePacket(PropertyFilter.CAM_LOOKAT)) return omit()
        val coordInBuildArea = CoordInBuildArea(message.destinationXInBuildArea, message.destinationZInBuildArea)
        if (coordInBuildArea.invalid()) {
            root.any(
                "outofboundsbuildareacoord",
                "[zoneX=${coordInBuildArea.zoneX}, xInZone=${coordInBuildArea.xInZone}, " +
                    "zoneZ=${coordInBuildArea.zoneZ}, zInZone=${coordInBuildArea.zInZone}]",
            )
        } else {
            root.coordGrid(buildAreaCoordGrid(coordInBuildArea.xInBuildArea, coordInBuildArea.zInBuildArea))
        }
        root.int("height", message.height)
        root.int("rate", message.speed)
        root.int("rate2", message.acceleration)
    }

    override fun camLookAtV2(message: CamLookAtV2) {
        if (!includePacket(PropertyFilter.CAM_LOOKAT)) return omit()
        val coord = CoordGrid(sessionState.getRootWorldActiveLevel(), message.x, message.z)
        root.coordGrid(coord)
        root.int("height", message.height)
        root.int("rate", message.rate)
        root.int("rate2", message.rate2)
    }

    override fun camLookAtV3(message: CamLookAtV3) {
        if (!includePacket(PropertyFilter.CAM_LOOKAT)) return omit()
        val coord = CoordGrid(sessionState.getRootWorldActiveLevel(), message.x, message.z)
        root.coordGrid(coord)
        root.int("height", message.height)
        root.int("rate", message.rate)
        root.int("rate2", message.rate2)
        root.boolean("heightrelative", message.heightRelative)
    }

    override fun camLookAtCycles(message: CamLookAtCycles) {
        if (!includePacket(PropertyFilter.CAM_LOOKAT)) return omit()
        val coord = CoordGrid(sessionState.getRootWorldActiveLevel(), message.x, message.z)
        root.coordGrid(coord)
        root.int("height", message.height)
        root.int("cycles", message.cycles)
        root.enum("easing", message.easing)
        root.boolean("heightrelative", message.heightRelative)
    }

    override fun camRotateToCoordinate(message: CamRotateToCoordinate) {
        if (!includePacket(PropertyFilter.CAM_LOOKAT)) return omit()
        val coordInBuildArea = CoordInBuildArea(message.destinationXInBuildArea, message.destinationZInBuildArea)
        if (coordInBuildArea.invalid()) {
            root.any(
                "outofboundsbuildareacoord",
                "[zoneX=${coordInBuildArea.zoneX}, xInZone=${coordInBuildArea.xInZone}, " +
                    "zoneZ=${coordInBuildArea.zoneZ}, zInZone=${coordInBuildArea.zInZone}]",
            )
        } else {
            root.coordGrid(buildAreaCoordGrid(coordInBuildArea.xInBuildArea, coordInBuildArea.zInBuildArea))
        }
        root.int("height", message.height)
        root.int("cycles", message.duration)
        root.enum("easing", message.function)
    }

    override fun camRotateToCoordinateV2(message: CamRotateToCoordinateV2) {
        if (!includePacket(PropertyFilter.CAM_LOOKAT)) return omit()
        val coord = CoordGrid(sessionState.getRootWorldActiveLevel(), message.x, message.z)
        root.coordGrid(coord)
        root.int("height", message.height)
        root.int("cycles", message.cycles)
        root.enum("easing", message.easing)
    }

    override fun camRotateToCoordinateV3(message: CamRotateToCoordinateV3) {
        if (!includePacket(PropertyFilter.CAM_LOOKAT)) return omit()
        val coord = CoordGrid(sessionState.getRootWorldActiveLevel(), message.x, message.z)
        root.coordGrid(coord)
        root.int("height", message.height)
        root.int("cycles", message.cycles)
        root.enum("easing", message.easing)
        root.boolean("heightrelative", message.heightRelative)
        root.boolean("tracktarget", message.trackTarget)
    }

    override fun camMode(message: CamMode) {
        if (!includePacket(PropertyFilter.CAM_MODE)) return omit()
        root.int("mode", message.mode)
    }

    override fun camMoveTo(message: CamMoveTo) {
        if (!includePacket(PropertyFilter.CAM_MOVETO)) return omit()
        val coordInBuildArea = CoordInBuildArea(message.destinationXInBuildArea, message.destinationZInBuildArea)
        if (coordInBuildArea.invalid()) {
            root.any(
                "outofboundsbuildareacoord",
                "[zoneX=${coordInBuildArea.zoneX}, xInZone=${coordInBuildArea.xInZone}, " +
                    "zoneZ=${coordInBuildArea.zoneZ}, zInZone=${coordInBuildArea.zInZone}]",
            )
        } else {
            root.coordGrid(buildAreaCoordGrid(coordInBuildArea.xInBuildArea, coordInBuildArea.zInBuildArea))
        }
        root.int("height", message.height)
        root.int("rate", message.speed)
        root.int("rate2", message.acceleration)
    }

    override fun camMoveToV2(message: CamMoveToV2) {
        if (!includePacket(PropertyFilter.CAM_MOVETO)) return omit()
        val coord = CoordGrid(sessionState.getRootWorldActiveLevel(), message.x, message.z)
        root.coordGrid(coord)
        root.int("height", message.height)
        root.int("rate", message.rate)
        root.int("rate2", message.rate2)
    }

    override fun camMoveToV3(message: CamMoveToV3) {
        if (!includePacket(PropertyFilter.CAM_MOVETO)) return omit()
        val coord = CoordGrid(sessionState.getRootWorldActiveLevel(), message.x, message.z)
        root.coordGrid(coord)
        root.int("height", message.height)
        root.int("rate", message.rate)
        root.int("rate2", message.rate2)
        root.boolean("heightrelative", message.heightRelative)
    }

    override fun camMoveToArc(message: CamMoveToArc) {
        if (!includePacket(PropertyFilter.CAM_MOVETO)) return omit()
        root.coordGrid("centercoord", buildAreaCoordGrid(message.centerXInBuildArea, message.centerZInBuildArea))
        val coordInBuildArea = CoordInBuildArea(message.destinationXInBuildArea, message.destinationZInBuildArea)
        if (coordInBuildArea.invalid()) {
            root.any(
                "outofboundsdestinationbuildareacoord",
                "[zoneX=${coordInBuildArea.zoneX}, xInZone=${coordInBuildArea.xInZone}, " +
                    "zoneZ=${coordInBuildArea.zoneZ}, zInZone=${coordInBuildArea.zInZone}]",
            )
        } else {
            root.coordGrid(
                "destinationcoord",
                buildAreaCoordGrid(coordInBuildArea.xInBuildArea, coordInBuildArea.zInBuildArea),
            )
        }
        root.int("height", message.height)
        root.int("cycles", message.duration)
        root.boolean("ignoreterrain", message.ignoreTerrain)
        root.enum("easing", message.function)
    }

    override fun camMoveToArcV2(message: CamMoveToArcV2) {
        if (!includePacket(PropertyFilter.CAM_MOVETO)) return omit()
        val center = CoordGrid(sessionState.getRootWorldActiveLevel(), message.centerX, message.centerZ)

        root.coordGrid("centercoord", center)
        val destination = CoordGrid(sessionState.getRootWorldActiveLevel(), message.destinationX, message.destinationZ)
        root.coordGrid("destinationcoord", destination)
        root.int("height", message.height)
        root.int("cycles", message.cycles)
        root.boolean("ignoreterrain", message.ignoreTerrain)
        root.enum("easing", message.easing)
    }

    override fun camMoveToArcV3(message: CamMoveToArcV3) {
        if (!includePacket(PropertyFilter.CAM_MOVETO)) return omit()
        val center = CoordGrid(sessionState.getRootWorldActiveLevel(), message.centerX, message.centerZ)

        root.coordGrid("centercoord", center)
        val destination = CoordGrid(sessionState.getRootWorldActiveLevel(), message.destinationX, message.destinationZ)
        root.coordGrid("destinationcoord", destination)
        root.int("height", message.height)
        root.int("cycles", message.cycles)
        root.boolean("ignoreterrain", message.ignoreTerrain)
        root.enum("easing", message.easing)
        root.boolean("heightrelative", message.heightRelative)
    }

    override fun camMoveToCycles(message: CamMoveToCycles) {
        if (!includePacket(PropertyFilter.CAM_MOVETO)) return omit()
        val coordInBuildArea = CoordInBuildArea(message.destinationXInBuildArea, message.destinationZInBuildArea)
        if (coordInBuildArea.invalid()) {
            root.any(
                "outofboundsbuildareacoord",
                "[zoneX=${coordInBuildArea.zoneX}, xInZone=${coordInBuildArea.xInZone}, " +
                    "zoneZ=${coordInBuildArea.zoneZ}, zInZone=${coordInBuildArea.zInZone}]",
            )
        } else {
            root.coordGrid(buildAreaCoordGrid(coordInBuildArea.xInBuildArea, coordInBuildArea.zInBuildArea))
        }
        root.int("height", message.height)
        root.int("cycles", message.duration)
        root.boolean("ignoreterrain", message.ignoreTerrain)
        root.enum("easing", message.function)
    }

    override fun camMoveToCyclesV2(message: CamMoveToCyclesV2) {
        if (!includePacket(PropertyFilter.CAM_MOVETO)) return omit()
        val coord = CoordGrid(sessionState.getRootWorldActiveLevel(), message.x, message.z)
        root.coordGrid(coord)
        root.int("height", message.height)
        root.int("cycles", message.cycles)
        root.boolean("ignoreterrain", message.ignoreTerrain)
        root.enum("easing", message.easing)
    }

    override fun camMoveToCyclesV3(message: CamMoveToCyclesV3) {
        if (!includePacket(PropertyFilter.CAM_MOVETO)) return omit()
        val coord = CoordGrid(sessionState.getRootWorldActiveLevel(), message.x, message.z)
        root.coordGrid(coord)
        root.int("height", message.height)
        root.int("cycles", message.cycles)
        root.boolean("ignoreterrain", message.ignoreTerrain)
        root.enum("easing", message.easing)
        root.boolean("heightrelative", message.heightRelative)
    }

    override fun camReset(message: CamReset) {
        if (!includePacket(PropertyFilter.CAM_RESET)) return omit()
    }

    override fun camRotateBy(message: CamRotateBy) {
        if (!includePacket(PropertyFilter.CAM_LOOKAT)) return omit()
        root.int("pitch", message.xAngle)
        root.int("yaw", message.yAngle)
        root.int("cycles", message.duration)
        root.enum("easing", message.function)
    }

    override fun camRotateTo(message: CamRotateTo) {
        if (!includePacket(PropertyFilter.CAM_LOOKAT)) return omit()
        root.int("pitch", message.xAngle)
        root.int("yaw", message.yAngle)
        root.int("cycles", message.duration)
        root.enum("easing", message.function)
    }

    override fun camShake(message: CamShake) {
        if (!includePacket(PropertyFilter.CAM_SHAKE)) return omit()
        root.int("axis", message.type)
        root.int("random", message.randomAmount)
        root.int("amplitude", message.sineAmount)
        root.int("rate", message.sineFrequency)
    }

    override fun camSmoothReset(message: CamSmoothReset) {
        if (!includePacket(PropertyFilter.CAM_RESET)) return omit()
        root.int("moveconstantspeed", message.cameraMoveConstantSpeed)
        root.int("moveproportionalspeed", message.cameraMoveProportionalSpeed)
        root.int("lookconstantspeed", message.cameraLookConstantSpeed)
        root.int("lookproportionalspeed", message.cameraLookProportionalSpeed)
    }

    override fun camTargetV3(message: CamTargetV3) {
        if (!includePacket(PropertyFilter.CAM_TARGET)) return omit()
        when (val type = message.type) {
            is CamTargetV3.NpcCamTarget -> {
                root.npc(type.index)
            }
            is CamTargetV3.PlayerCamTarget -> {
                root.player(type.index)
            }
            is CamTargetV3.WorldEntityTarget -> {
                root.worldentity(type.index)
            }
            is CamTargetV3.CoordGridTarget -> {
                root.coordGrid(type.coordGrid)
            }
        }
    }

    override fun camTargetV2(message: CamTargetV2) {
        if (!includePacket(PropertyFilter.CAM_TARGET)) return omit()
        when (val type = message.type) {
            is CamTargetV2.NpcCamTarget -> {
                type.worldEntityIndex?.let { root.worldentity(it) }
                root.npc(type.targetIndex)
            }
            is CamTargetV2.PlayerCamTarget -> {
                type.worldEntityIndex?.let { root.worldentity(it) }
                root.player(type.targetIndex)
            }
            is CamTargetV2.WorldEntityTarget -> {
                root.worldentity(type.worldEntityIndex)
                type.targetIndex?.let { root.worldentity(it) }
                val lockedPlayerIndex = type.cameraLockedPlayerIndex
                if (lockedPlayerIndex != null && lockedPlayerIndex != -1) {
                    root.player(type.worldEntityIndex, "cameralockedplayer")
                }
            }
        }
    }

    override fun camTarget(message: CamTarget) {
        if (!includePacket(PropertyFilter.CAM_TARGET)) return omit()
        when (val type = message.type) {
            is CamTarget.NpcCamTarget -> {
                root.npc(type.index)
            }
            is CamTarget.PlayerCamTarget -> {
                root.player(type.index)
            }
            is CamTarget.WorldEntityTarget -> {
                root.worldentity(type.index)
            }
        }
    }

    override fun oculusSync(message: OculusSync) {
        if (!includePacket(PropertyFilter.OCULUS_SYNC)) return omit()
        root.int("value", message.value)
    }

    override fun camSkybox(message: CamSkybox) {
        if (!includePacket(PropertyFilter.CAM_SKYBOX)) return omit()
        root.scriptVarType("model", ScriptVarType.MODEL, message.model)
    }

    override fun camUnlock(message: CamUnlock) {
        if (!includePacket(PropertyFilter.CAM_UNLOCK)) return omit()
        root.boolean("unlock", message.unlock)
    }

    override fun clanChannelDelta(message: ClanChannelDelta) {
        if (!includePacket(PropertyFilter.CLANCHANNEL)) return omit()
        root.int("clantype", message.clanType)
        root.long("clanhash", message.clanHash)
        root.long("updatenum", message.updateNum)
        for (event in message.events) {
            when (event) {
                is ClanChannelDelta.ClanChannelDeltaAddUserEvent -> {
                    root.group("ADD_USER") {
                        string("name", event.name)
                        int("world", event.world)
                        int("rank", event.rank)
                    }
                }
                is ClanChannelDelta.ClanChannelDeltaDeleteUserEvent -> {
                    root.group("DEL_USER") {
                        int("memberindex", event.index)
                    }
                }
                is ClanChannelDelta.ClanChannelDeltaUpdateBaseSettingsEvent -> {
                    root.group("UPDATE_BASE_SETTINGS") {
                        filteredString("clanname", event.clanName, null)
                        int("talkrank", event.talkRank)
                        int("kickrank", event.kickRank)
                    }
                }
                is ClanChannelDelta.ClanChannelDeltaUpdateUserDetailsEvent -> {
                    root.group("UPDATE_USER_DETAILS") {
                        int("memberindex", event.index)
                        string("name", event.name)
                        int("rank", event.rank)
                        int("world", event.world)
                    }
                }
                is ClanChannelDelta.ClanChannelDeltaUpdateUserDetailsV2Event -> {
                    root.group("UPDATE_USER_DETAILS") {
                        int("memberindex", event.index)
                        string("name", event.name)
                        int("rank", event.rank)
                        int("world", event.world)
                    }
                }
            }
        }
    }

    override fun clanChannelFull(message: ClanChannelFull) {
        if (!includePacket(PropertyFilter.CLANCHANNEL)) return omit()
        root.int("clantype", message.clanType)
        when (val update = message.update) {
            is ClanChannelFull.ClanChannelFullJoinUpdate -> {
                root.group("DETAILS") {
                    int("flags", update.flags)
                    int("version", update.version)
                    long("clanhash", update.clanHash)
                    long("updatenum", update.updateNum)
                    string("clanname", update.clanName)
                    boolean("discarded", update.discardedBoolean)
                    int("kickrank", update.kickRank)
                    int("talkrank", update.talkRank)
                }
                root.group("MEMBERS") {
                    for (member in update.members) {
                        group {
                            string("name", member.name)
                            int("rank", member.rank)
                            int("world", member.world)
                            boolean("discarded", member.discardedBoolean)
                        }
                    }
                }
            }
            ClanChannelFull.ClanChannelFullLeaveUpdate -> {
            }
        }
    }

    override fun clanSettingsDelta(message: ClanSettingsDelta) {
        if (!includePacket(PropertyFilter.CLANSETTINGS)) return omit()
        root.int("clantype", message.clanType)
        root.long("ownerhash", message.owner)
        root.int("updatenum", message.updateNum)
        root.group("UPDATES") {
            for (update in message.updates) {
                when (update) {
                    is ClanSettingsDelta.ClanSettingsDeltaSetClanOwnerUpdate -> {
                        group("SET_CLAN_OWNER") {
                            int("memberindex", update.index)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaAddBannedUpdate -> {
                        group("ADD_BANNED") {
                            filteredLong("hash", update.hash, 0)
                            filteredString("name", update.name, null)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaAddMemberUpdate -> {
                        group("ADD_MEMBER_V1") {
                            filteredLong("hash", update.hash, 0)
                            filteredString("name", update.name, null)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaAddMemberV2Update -> {
                        group("ADD_MEMBER_V2") {
                            filteredLong("hash", update.hash, 0)
                            filteredString("name", update.name, null)
                            int("joinruneday", update.joinRuneDay)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaBaseSettingsUpdate -> {
                        group("BASE_SETTINGS") {
                            boolean("allowunaffined", update.allowUnaffined)
                            int("talkrank", update.talkRank)
                            int("kickrank", update.kickRank)
                            int("lootsharerank", update.lootshareRank)
                            int("coinsharerank", update.coinshareRank)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaDeleteBannedUpdate -> {
                        group("DELETE_BANNED") {
                            int("memberindex", update.index)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaDeleteMemberUpdate -> {
                        group("DELETE_MEMBER") {
                            int("memberindex", update.index)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaSetClanNameUpdate -> {
                        group("SET_CLAN_NAME") {
                            string("clanname", update.clanName)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaSetIntSettingUpdate -> {
                        group("SET_INT_SETTING") {
                            int("id", update.setting)
                            int("value", update.value)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaSetLongSettingUpdate -> {
                        group("SET_LONG_SETTING") {
                            int("id", update.setting)
                            long("value", update.value)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaSetMemberExtraInfoUpdate -> {
                        group("SET_MEMBER_EXTRA_INFO") {
                            int("memberindex", update.index)
                            int("value", update.value)
                            int("startbit", update.startBit)
                            int("endbit", update.endBit)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaSetMemberMutedUpdate -> {
                        group("SET_MEMBER_MUTED") {
                            int("memberindex", update.index)
                            boolean("muted", update.muted)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaSetMemberRankUpdate -> {
                        group("SET_MEMBER_RANK") {
                            int("memberindex", update.index)
                            int("rank", update.rank)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaSetStringSettingUpdate -> {
                        group("SET_STRING_SETTING") {
                            int("id", update.setting)
                            string("value", update.value)
                        }
                    }
                    is ClanSettingsDelta.ClanSettingsDeltaSetVarbitSettingUpdate -> {
                        group("SET_VARBIT_SETTING") {
                            int("id", update.setting)
                            int("value", update.value)
                            int("startbit", update.startBit)
                            int("endbit", update.endBit)
                        }
                    }
                }
            }
        }
    }

    private fun formatEpochTimeMinute(num: Int): String {
        val epochTimeMillis = TimeUnit.MINUTES.toMillis(num.toLong())
        return SimpleDateFormat("yyyy-MM-dd HH:mm").format(Date(epochTimeMillis))
    }

    override fun clanSettingsFull(message: ClanSettingsFull) {
        if (!includePacket(PropertyFilter.CLANSETTINGS)) return omit()
        root.int("clantype", message.clanType)
        when (val update = message.update) {
            is ClanSettingsFull.ClanSettingsFullJoinUpdate -> {
                root.int("flags", update.flags)
                root.int("updatenum", update.updateNum)
                root.string("creationtime", formatEpochTimeMinute(update.creationTime))
                root.string("clanname", update.clanName)
                root.boolean("allowunaffined", update.allowUnaffined)
                root.int("talkrank", update.talkRank)
                root.int("kickrank", update.kickRank)
                root.filteredInt("lootsharerank", update.lootshareRank, 0)
                root.filteredInt("coinsharerank", update.coinshareRank, 0)
                if (update.affinedMembers.isNotEmpty()) {
                    root.group("AFFINED_MEMBERS") {
                        for (member in update.affinedMembers) {
                            group {
                                filteredLong("hash", member.hash, 0)
                                filteredString("name", member.name, null)
                                int("rank", member.rank)
                                int("extrainfo", member.extraInfo)
                                int("joinruneday", member.joinRuneDay)
                                filteredBoolean("muted", member.muted)
                            }
                        }
                    }
                }
                if (update.bannedMembers.isNotEmpty()) {
                    root.group("BANNED_MEMBERS") {
                        for (member in update.bannedMembers) {
                            group {
                                filteredLong("hash", member.hash, 0)
                                filteredString("name", member.name, null)
                            }
                        }
                    }
                }
                if (update.settings.isNotEmpty()) {
                    root.group("SETTINGS") {
                        for (setting in update.settings) {
                            group {
                                when (setting) {
                                    is ClanSettingsFull.IntClanSetting -> {
                                        int("id", setting.id)
                                        int("int", setting.value)
                                    }
                                    is ClanSettingsFull.LongClanSetting -> {
                                        int("id", setting.id)
                                        long("long", setting.value)
                                    }
                                    is ClanSettingsFull.StringClanSetting -> {
                                        int("id", setting.id)
                                        string("string", setting.value)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            ClanSettingsFull.ClanSettingsFullLeaveUpdate -> {}
        }
    }

    override fun messageClanChannel(message: MessageClanChannel) {
        if (!includePacket(PropertyFilter.MESSAGE_CLANCHANNEL)) return omit()
        root.int("clantype", message.clanType)
        root.string("name", message.name)
        root.int("world", message.worldId)
        root.int("mescount", message.worldMessageCounter)
        root.filteredInt("chatcrown", message.chatCrownType, 0)
        root.string("message", message.message)
    }

    override fun messageClanChannelSystem(message: MessageClanChannelSystem) {
        if (!includePacket(PropertyFilter.MESSAGE_CLANCHANNEL)) return omit()
        root.int("clantype", message.clanType)
        root.int("world", message.worldId)
        root.int("mescount", message.worldMessageCounter)
        root.string("message", message.message)
    }

    override fun varClan(message: VarClan) {
        if (!includePacket(PropertyFilter.VARCLAN)) return omit()
        root.int("id", message.id)
        when (val value = message.value) {
            is VarClan.UnknownVarClanData -> {
                root.string("unknown", value.data.contentToString())
            }
            is VarClan.VarClanIntData -> {
                root.int("int", value.value)
            }
            is VarClan.VarClanLongData -> {
                root.long("long", value.value)
            }
            is VarClan.VarClanStringData -> {
                root.string("string", value.value)
            }
        }
    }

    override fun varClanDisable(message: VarClanDisable) {
        if (!includePacket(PropertyFilter.VARCLAN)) return omit()
    }

    override fun varClanEnable(message: VarClanEnable) {
        if (!includePacket(PropertyFilter.VARCLAN)) return omit()
    }

    override fun groupFull(message: GroupFull) {
        if (!includePacket(PropertyFilter.GROUP)) return omit()
        root.group("UPDATES") {
            for (update in message.updates) {
                group {
                    when (update) {
                        is GroupFull.GroupDelete -> {
                            string("op", "delete")
                            int("index", update.index)
                        }
                        is GroupFull.GroupAddChange -> {
                            string("op", "addchange")
                            int("index", update.index)
                            int("id", update.id)
                            long("uid", update.uid)
                            string("variabledata", update.variableData.contentToString())
                        }
                    }
                }
            }
        }
    }

    override fun groupVar(message: GroupVar) {
        if (!includePacket(PropertyFilter.GROUP)) return omit()
        root.group("UPDATES") {
            for (update in message.updates) {
                group {
                    groupVarUpdate(update)
                }
            }
        }
    }

    override fun groupVarInt(message: GroupVarInt) {
        if (!includePacket(PropertyFilter.GROUP)) return omit()
        root.groupVarUpdate(message.update)
    }

    override fun groupVarLong(message: GroupVarLong) {
        if (!includePacket(PropertyFilter.GROUP)) return omit()
        root.groupVarUpdate(message.update)
    }

    private fun Property.groupVarUpdate(update: GroupVarUpdate<*>) {
        int("index", update.index)
        int("packedgroupvar", update.packedGroupVar)
        int("id", update.id)
        boolean("member", update.isMember)
        int("basevartype", update.baseVarType)
        int("varindex", update.varIndex)
        group("VARIABLE") {
            groupVariable(update.variable)
        }
    }

    private fun Property.groupVariable(variable: GroupVariable<*>) {
        when (variable) {
            is GroupVariable.IntGroupVariable -> {
                string("type", "int")
                int("value", variable.value)
            }
            is GroupVariable.LongGroupVariable -> {
                string("type", "long")
                long("value", variable.value)
            }
            is GroupVariable.StringGroupVariable -> {
                string("type", "string")
                string("value", variable.value)
            }
            is GroupVariable.UnknownGroupVariable -> {
                string("type", "unknown")
                int("basevartype", variable.baseVarType)
                string("data", variable.data.contentToString())
            }
        }
    }

    override fun messageFriendChannel(message: MessageFriendChannel) {
        if (!includePacket(PropertyFilter.MESSAGE_FRIENDCHANNEL)) return omit()
        root.string("name", message.sender)
        root.string("channelname", message.channelName)
        root.int("world", message.worldId)
        root.int("mescount", message.worldMessageCounter)
        root.int("chatcrown", message.chatCrownType)
        root.string("message", message.message)
    }

    override fun updateFriendChatChannelFull(message: UpdateFriendChatChannelFull) {
        if (!includePacket(PropertyFilter.UPDATE_FRIENDCHAT_CHANNEL_FULL)) return omit()
        when (val update = message.updateType) {
            is UpdateFriendChatChannelFull.JoinUpdate -> {
                root.string("owner", update.channelOwner)
                root.string("channelname", update.channelName)
                root.int("kickrank", update.kickRank)
                root.group("MEMBERS") {
                    for (member in update.entries) {
                        group {
                            string("name", member.name)
                            int("world", member.worldId)
                            string("worldname", member.worldName)
                            int("rank", member.rank)
                        }
                    }
                }
            }
            UpdateFriendChatChannelFull.LeaveUpdate -> {
            }
        }
    }

    override fun updateFriendChatChannelFullV2(message: UpdateFriendChatChannelFullV2) {
        if (!includePacket(PropertyFilter.UPDATE_FRIENDCHAT_CHANNEL_FULL)) return omit()
        when (val update = message.updateType) {
            is UpdateFriendChatChannelFullV2.JoinUpdate -> {
                root.string("owner", update.channelOwner)
                root.string("channelname", update.channelName)
                root.int("kickrank", update.kickRank)
                root.group("MEMBERS") {
                    for (member in update.entries) {
                        group {
                            string("name", member.name)
                            int("world", member.worldId)
                            string("worldname", member.worldName)
                            int("rank", member.rank)
                        }
                    }
                }
            }
            UpdateFriendChatChannelFullV2.LeaveUpdate -> {
            }
        }
    }

    override fun updateFriendChatChannelSingleUser(message: UpdateFriendChatChannelSingleUser) {
        if (!includePacket(PropertyFilter.UPDATE_FRIENDCHAT_CHANNEL_SINGLEUSER)) return omit()
        when (val user = message.user) {
            is UpdateFriendChatChannelSingleUser.AddedFriendChatUser -> {
                root.string("type", "add")
                root.string("name", user.name)
                root.int("world", user.worldId)
                root.string("worldname", user.worldName)
                root.int("rank", user.rank)
            }
            is UpdateFriendChatChannelSingleUser.RemovedFriendChatUser -> {
                root.string("type", "del")
                root.string("name", user.name)
                root.int("world", user.worldId)
                root.int("rank", user.rank)
            }
        }
    }

    override fun setNpcUpdateOrigin(message: SetNpcUpdateOrigin) {
        if (!includePacket(PropertyFilter.SET_NPC_UPDATE_ORIGIN)) return omit()
        root.coordGrid(buildAreaCoordGrid(message.originX, message.originZ))
    }

    override fun worldEntityInfo(message: WorldEntityInfo) {
        transcribeWorldEntityInfo(message)
    }

    override fun worldEntityInfoV2(message: WorldEntityInfoV2) {
        transcribeWorldEntityInfo(message)
    }

    override fun worldEntityInfoV3(message: WorldEntityInfoV3) {
        transcribeWorldEntityInfo(message)
    }

    override fun worldEntityInfoV4(message: WorldEntityInfoV4) {
        transcribeWorldEntityInfo(message)
    }

    override fun worldEntityInfoV5(message: WorldEntityInfoV5) {
        transcribeWorldEntityInfo(message)
    }

    override fun worldEntityInfoV6(message: WorldEntityInfoV6) {
        transcribeWorldEntityInfo(message)
    }

    override fun worldEntityInfoV7(message: WorldEntityInfoV7) {
        transcribeWorldEntityInfo(message)
    }

    private fun useDecimalWorldEntityCoords(): Boolean {
        return settings[Setting.WORLDENTITY_INFO_DECIMAL_COORDS] &&
            !settings[Setting.CONVERT_COORD_TO_JAGCOORD]
    }

    private fun transcribeWorldEntityInfo(message: WorldEntityInfoMessage) {
        if (!includePacket(PropertyFilter.WORLDENTITY_INFO)) return omit()
        if (settings[Setting.WORLDENTITY_INFO_HIDE_EMPTY]) {
            if (message.updates.all { it.value == WorldEntityUpdateType.Idle }) {
                return omit()
            }
        }
        val decimalCoords = useDecimalWorldEntityCoords()
        val group =
            root.group {
                for ((index, update) in message.updates) {
                    when (update) {
                        is WorldEntityUpdateType.ActiveV2 -> {
                            val label = if (update.teleport) "TELEPORT" else "ACTIVE"
                            group(label) {
                                worldentity(index)
                                int("angle", update.angle)
                                val world = sessionState.getWorld(index)
                                val coordGrid = update.coordFine.toCoordGrid(world.level)
                                val coordFine = update.coordFine
                                val coordFineX = coordFine.x and 0x7F
                                val coordFineY = coordFine.y
                                val coordFineZ = coordFine.z and 0x7F
                                if (decimalCoords) {
                                    decimalCoordGrid("newcoord", coordGrid, coordFineX, coordFineZ)
                                    filteredInt("finey", coordFineY, 0)
                                } else {
                                    coordGrid("newcoord", coordGrid)
                                    int("finex", coordFineX)
                                    filteredInt("finey", coordFineY, 0)
                                    int("finez", coordFineZ)
                                }
                            }
                        }
                        WorldEntityUpdateType.HighResolutionToLowResolution -> {
                            group("DEL") {
                                worldentity(index)
                            }
                        }
                        WorldEntityUpdateType.Idle -> {
                            // noop
                        }
                        is WorldEntityUpdateType.LowResolutionToHighResolutionV2 -> {
                            group("ADD") {
                                worldentity(index)
                                int("angle", update.angle)
                                val coordFine = update.coordFine
                                val coordFineX = coordFine.x and 0x7F
                                val coordFineY = coordFine.y
                                val coordFineZ = coordFine.z and 0x7F
                                if (decimalCoords) {
                                    filteredInt("finey", coordFineY, 0)
                                } else {
                                    int("finex", coordFineX)
                                    filteredInt("finey", coordFineY, 0)
                                    int("finez", coordFineZ)
                                }
                            }
                        }
                        is WorldEntityUpdateType.ActiveV1 -> {
                            group("ACTIVE") {
                                worldentity(index)
                                int("angle", update.angle)
                                string("movespeed", "${update.moveSpeed.id * 0.5} tiles/gamecycle")
                                coordGrid("newcoord", update.coordGrid)
                            }
                        }
                        is WorldEntityUpdateType.LowResolutionToHighResolutionV1 -> {
                            group("ADD") {
                                worldentity(index)
                                int("angle", update.angle)
                                int("unknown", update.unknownProperty)
                            }
                        }

                        is WorldEntityUpdateType.LowResolutionToHighResolutionV3 -> {
                            group("ADD") {
                                worldentity(index)
                                int("priority", update.priority)
                                int("angle", update.angle)
                                val coordFine = update.coordFine
                                val coordFineX = coordFine.x and 0x7F
                                val coordFineY = coordFine.y
                                val coordFineZ = coordFine.z and 0x7F
                                if (decimalCoords) {
                                    filteredInt("finey", coordFineY, 0)
                                } else {
                                    int("finex", coordFineX)
                                    filteredInt("finey", coordFineY, 0)
                                    int("finez", coordFineZ)
                                }
                            }
                        }

                        is WorldEntityUpdateType.ActiveV3 -> {
                            val label = if (update.teleport) "TELEPORT" else "ACTIVE"
                            group(label) {
                                worldentity(index)
                                int("angle", update.angle)
                                val world = sessionState.getWorld(index)
                                val coordGrid = update.coordFine.toCoordGrid(world.level)
                                val coordFine = update.coordFine
                                val coordFineX = coordFine.x and 0x7F
                                val coordFineY = coordFine.y
                                val coordFineZ = coordFine.z and 0x7F
                                if (decimalCoords) {
                                    decimalCoordGrid("newcoord", coordGrid, coordFineX, coordFineZ)
                                    filteredInt("finey", coordFineY, 0)
                                } else {
                                    coordGrid("newcoord", coordGrid)
                                    int("finex", coordFineX)
                                    filteredInt("finey", coordFineY, 0)
                                    int("finez", coordFineZ)
                                }
                                logWorldEntityExtendedInfo(update.extendedInfo)
                            }
                        }
                        is WorldEntityUpdateType.ExtendedInfoOnly -> {
                            group("EXTENDED_INFO") {
                                worldentity(index)
                                logWorldEntityExtendedInfo(update.extendedInfo)
                            }
                        }
                        is WorldEntityUpdateType.LowResolutionToHighResolutionV4 -> {
                            group("ADD") {
                                worldentity(index)
                                int("priority", update.priority)
                                int("angle", update.angle)
                                val coordFine = update.coordFine
                                val coordFineX = coordFine.x and 0x7F
                                val coordFineY = coordFine.y
                                val coordFineZ = coordFine.z and 0x7F
                                if (decimalCoords) {
                                    filteredInt("finey", coordFineY, 0)
                                } else {
                                    int("finex", coordFineX)
                                    filteredInt("finey", coordFineY, 0)
                                    int("finez", coordFineZ)
                                }
                                logWorldEntityExtendedInfo(update.extendedInfo)
                            }
                        }
                    }
                }
            }
        val children = group.children
        // If no children were added to the root group, it means no worldentities are being updated
        // In this case, remove the empty line that the group is generating
        if (children.isEmpty()) {
            root.children.clear()
            return
        }
        // Remove the empty line generated by the wrapper group
        root.children.clear()
        root.children.addAll(children)
    }

    private fun GroupProperty.logWorldEntityExtendedInfo(extendedInfo: List<ExtendedInfo>) {
        if (extendedInfo.isEmpty()) return
        group("EXTENDED_INFO") {
            for (info in extendedInfo) {
                when (info) {
                    is SequenceExtendedInfo -> {
                        scriptVarType("id", ScriptVarType.SEQ, info.id.maxUShortToMinusOne())
                        filteredInt("delay", info.delay, 0)
                    }
                    is EnabledOpsExtendedInfo -> {
                        any("opflags", info.value.toFullBinaryString(5))
                    }
                }
            }
        }
    }

    override fun ifClearInv(message: IfClearInv) {
        if (!includePacket(PropertyFilter.IF_CLEARINV)) return omit()
        root.com(message.interfaceId, message.componentId)
    }

    override fun ifCloseSub(message: IfCloseSub) {
        if (!includePacket(PropertyFilter.IF_CLOSESUB)) return omit()
        val interfaceId = sessionState.getOpenInterface(message.combinedId)
        root.com(message.interfaceId, message.componentId)
        if (interfaceId != null) {
            root.inter(interfaceId)
        }
    }

    override fun ifMoveSub(message: IfMoveSub) {
        if (!includePacket(PropertyFilter.IF_MOVESUB)) return omit()
        root.com("sourcecom", message.sourceInterfaceId, message.sourceComponentId)
        root.com("destcom", message.destinationInterfaceId, message.destinationComponentId)
        val interfaceId = sessionState.getOpenInterface(message.sourceCombinedId)
        if (interfaceId != null) {
            root.inter(interfaceId)
        }
    }

    private enum class IfType(
        override val prettyName: String,
    ) : NamedEnum {
        MODAL("modal"),
        OVERLAY("overlay"),
        CLIENT("client"),
    }

    private fun getIfType(id: Int): IfType {
        return when (id) {
            0 -> IfType.MODAL
            1 -> IfType.OVERLAY
            3 -> IfType.CLIENT
            else -> error("Unknown type: $id")
        }
    }

    override fun ifOpenSub(message: IfOpenSub) {
        if (!includePacket(PropertyFilter.IF_OPENSUB)) return omit()
        root.com(message.destinationInterfaceId, message.destinationComponentId)
        root.inter(message.interfaceId)
        root.namedEnum("type", getIfType(message.type))
    }

    override fun ifOpenTop(message: IfOpenTop) {
        if (!includePacket(PropertyFilter.IF_OPENTOP)) return omit()
        val existing = sessionState.toplevelInterface
        if (existing != -1) {
            root.inter("previousid", existing)
        }
        root.inter(message.interfaceId)
    }

    private enum class EventMask(
        val mask: Int,
    ) {
        PAUSEBUTTON(1 shl 0),
        OP1(1 shl 1),
        OP2(1 shl 2),
        OP3(1 shl 3),
        OP4(1 shl 4),
        OP5(1 shl 5),
        OP6(1 shl 6),
        OP7(1 shl 7),
        OP8(1 shl 8),
        OP9(1 shl 9),
        OP10(1 shl 10),
        TGTOBJ(1 shl 11),
        TGTNPC(1 shl 12),
        TGTLOC(1 shl 13),
        TGTPLAYER(1 shl 14),
        TGTINV(1 shl 15),
        TGTCOM(1 shl 16),
        DEPTH1(1 shl 17),
        DEPTH2(2 shl 17),
        DEPTH3(3 shl 17),
        DEPTH4(4 shl 17),
        DEPTH5(5 shl 17),
        DEPTH6(6 shl 17),
        DEPTH7(7 shl 17),
        DRAGTARGET(1 shl 20),
        TARGET(1 shl 21),
        CRMTARGET(1 shl 22),
        IF_SCRIPT_TRIGGER(1 shl 23),
        BIT24(1 shl 24),
        BIT25(1 shl 25),
        BIT26(1 shl 26),
        BIT27(1 shl 27),
        BIT28(1 shl 28),
        BIT29(1 shl 29),
        BIT30(1 shl 30),
        BIT31(1 shl 31),
        ;

        companion object {
            private val firstBlockEntries = entries.filter { it < DEPTH1 }
            private val depthEntries = entries.filter { it in DEPTH1..DEPTH7 }.reversed()
            private val lastBlockEntries = entries.filter { it > DEPTH7 }

            fun list(mask: Int): List<String> {
                return buildList {
                    for (entry in firstBlockEntries) {
                        if (mask and entry.mask != entry.mask) {
                            continue
                        }
                        add(entry.name)
                    }
                    // Depth entries get checked in reverse
                    // Only a single depth entry can be flagged as the bits are overlapping
                    // If we just allow the normal 0..31 bits logic to take place,
                    // we would flag depths 1, 4 and 5 when in reality only depth 5 is flagged
                    for (entry in depthEntries) {
                        if (mask and entry.mask != entry.mask) {
                            continue
                        }
                        add(entry.name)
                        break
                    }
                    for (entry in lastBlockEntries) {
                        if (mask and entry.mask != entry.mask) {
                            continue
                        }
                        add(entry.name)
                    }
                }
            }

            fun list(
                mask1: Int,
                mask2: Int,
            ): List<String> {
                return buildList {
                    // For consistency's sake with older revisions, we build it identically to how it was
                    // in the past - other than ops 11..32 being possible too.
                    if (mask1 and PAUSEBUTTON.mask != 0) {
                        add(PAUSEBUTTON.name)
                    }

                    for (i in 0..<32) {
                        if (mask2 and (1 shl i) != 0) {
                            add("OP${i.inc()}")
                        }
                    }
                    for (entry in firstBlockEntries) {
                        // Skip anything before op10 as that's handled separately
                        if (entry in PAUSEBUTTON..OP10) continue

                        if (mask1 and entry.mask != entry.mask) {
                            continue
                        }
                        add(entry.name)
                    }
                    // Depth entries get checked in reverse
                    // Only a single depth entry can be flagged as the bits are overlapping
                    // If we just allow the normal 0..31 bits logic to take place,
                    // we would flag depths 1, 4 and 5 when in reality only depth 5 is flagged
                    for (entry in depthEntries) {
                        if (mask1 and entry.mask != entry.mask) {
                            continue
                        }
                        add(entry.name)
                        break
                    }
                    for (entry in lastBlockEntries) {
                        if (mask1 and entry.mask != entry.mask) {
                            continue
                        }
                        add(entry.name)
                    }
                }
            }
        }
    }

    override fun ifResync(message: IfResync) {
        if (!includePacket(PropertyFilter.IF_RESYNC)) return omit()
        root.inter(message.topLevelInterface)
        root.group("SUB_INTERFACES") {
            for (sub in message.subInterfaces) {
                sessionState.openInterface(sub.interfaceId, sub.destinationCombinedId)
                group {
                    com(sub.destinationInterfaceId, sub.destinationComponentId)
                    inter(sub.interfaceId)
                    namedEnum("type", getIfType(sub.type))
                }
            }
        }
        root.group("EVENTS") {
            for (event in message.events) {
                group {
                    com(event.interfaceId, event.componentId)
                    int("start", event.start.maxUShortToMinusOne())
                    int("end", event.end.maxUShortToMinusOne())
                    any("events", EventMask.list(event.events).toString())
                }
            }
        }
    }

    override fun ifResyncV2(message: IfResyncV2) {
        if (!includePacket(PropertyFilter.IF_RESYNC)) return omit()
        root.inter(message.topLevelInterface)
        root.group("SUB_INTERFACES") {
            for (sub in message.subInterfaces) {
                sessionState.openInterface(sub.interfaceId, sub.destinationCombinedId)
                group {
                    com(sub.destinationInterfaceId, sub.destinationComponentId)
                    inter(sub.interfaceId)
                    namedEnum("type", getIfType(sub.type))
                }
            }
        }
        root.group("EVENTS") {
            for (event in message.events) {
                group {
                    com(event.interfaceId, event.componentId)
                    int("start", event.start.maxUShortToMinusOne())
                    int("end", event.end.maxUShortToMinusOne())
                    any("events", EventMask.list(event.events1, event.events2).toString())
                }
            }
        }
    }

    override fun ifSetAngle(message: IfSetAngle) {
        if (!includePacket(PropertyFilter.IF_SETANGLE)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.int("anglex", message.angleX)
        root.int("angley", message.angleY)
        root.int("zoom", message.zoom)
    }

    override fun ifSetAnim(message: IfSetAnim) {
        if (!includePacket(PropertyFilter.IF_SETANIM)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.scriptVarType("id", ScriptVarType.SEQ, message.anim)
    }

    override fun ifSetColour(message: IfSetColour) {
        if (!includePacket(PropertyFilter.IF_SETCOLOUR)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.scriptVarType("colour", ScriptVarType.COLOUR, message.colour15BitPacked)
    }

    override fun ifSetEvents(message: IfSetEvents) {
        if (!includePacket(PropertyFilter.IF_SETEVENTS)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.int("start", message.start.maxUShortToMinusOne())
        root.int("end", message.end.maxUShortToMinusOne())
        root.any("events", EventMask.list(message.events).toString())
    }

    override fun ifSetEventsV2(message: IfSetEventsV2) {
        if (!includePacket(PropertyFilter.IF_SETEVENTS)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.int("start", message.start.maxUShortToMinusOne())
        root.int("end", message.end.maxUShortToMinusOne())
        root.any("events", EventMask.list(message.events1, message.events2).toString())
    }

    override fun ifSetHide(message: IfSetHide) {
        if (!includePacket(PropertyFilter.IF_SETHIDE)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.boolean("hide", message.hidden)
    }

    override fun ifSetModel(message: IfSetModel) {
        if (!includePacket(PropertyFilter.IF_SETMODEL)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.scriptVarType("id", ScriptVarType.MODEL, message.model)
    }

    override fun ifSetModelV2(message: IfSetModelV2) {
        if (!includePacket(PropertyFilter.IF_SETMODEL)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.scriptVarType("id", ScriptVarType.MODEL, message.model)
    }

    override fun ifSetNpcHead(message: IfSetNpcHead) {
        if (!includePacket(PropertyFilter.IF_SETNPCHEAD)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.scriptVarType("id", ScriptVarType.NPC, message.npc)
    }

    override fun ifSetNpcHeadActive(message: IfSetNpcHeadActive) {
        if (!includePacket(PropertyFilter.IF_SETNPCHEAD_ACTIVE)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.npc(message.index)
    }

    override fun ifSetObject(message: IfSetObject) {
        if (!includePacket(PropertyFilter.IF_SETOBJECT)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.scriptVarType("id", ScriptVarType.OBJ, message.obj)
        root.int("zoomorcount", message.count)
    }

    override fun ifSetPlayerHead(message: IfSetPlayerHead) {
        if (!includePacket(PropertyFilter.IF_SETPLAYERHEAD)) return omit()
        root.com(message.interfaceId, message.componentId)
    }

    override fun ifSetPlayerModelBaseColour(message: IfSetPlayerModelBaseColour) {
        if (!includePacket(PropertyFilter.IF_SETPLAYERMODEL)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.int("index", message.index)
        root.scriptVarType("colour", ScriptVarType.COLOUR, message.colour)
    }

    override fun ifSetPlayerModelBodyType(message: IfSetPlayerModelBodyType) {
        if (!includePacket(PropertyFilter.IF_SETPLAYERMODEL)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.int("bodytype", message.bodyType)
    }

    override fun ifSetPlayerModelObj(message: IfSetPlayerModelObj) {
        if (!includePacket(PropertyFilter.IF_SETPLAYERMODEL)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.scriptVarType("id", ScriptVarType.OBJ, message.obj)
    }

    override fun ifSetPlayerModelSelf(message: IfSetPlayerModelSelf) {
        if (!includePacket(PropertyFilter.IF_SETPLAYERMODEL)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.boolean("copyobjs", message.copyObjs)
    }

    override fun ifSetPosition(message: IfSetPosition) {
        if (!includePacket(PropertyFilter.IF_SETPOSITION)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.int("x", message.x)
        root.int("y", message.y)
    }

    override fun ifSetRotateSpeed(message: IfSetRotateSpeed) {
        if (!includePacket(PropertyFilter.IF_SETROTATESPEED)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.int("xspeed", message.xSpeed)
        root.int("yspeed", message.ySpeed)
    }

    override fun ifSetScrollPos(message: IfSetScrollPos) {
        if (!includePacket(PropertyFilter.IF_SETSCROLLPOS)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.int("scrollpos", message.scrollPos)
    }

    override fun ifSetText(message: IfSetText) {
        if (!includePacket(PropertyFilter.IF_SETTEXT)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.string("text", message.text)
    }

    private fun transcriptProjection(): ServerTranscriptProjection {
        return ServerTranscriptProjection(filters, settingSetStore::getActive)
    }

    private fun replaceRows(rows: List<RootProperty>) {
        sessionState.deleteRoot()
        sessionState.root.addAll(rows)
    }

    override fun updateInvFull(message: UpdateInvFull) {
        if (!includePacket(PropertyFilter.UPDATE_INV)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.scriptVarType("id", ScriptVarType.INV, message.inventoryId)
        root.group("OBJS") {
            for (obj in message.objs) {
                group {
                    scriptVarType("id", ScriptVarType.OBJ, obj.id)
                    formattedInt("count", obj.count)
                }
            }
        }
    }

    override fun updateInvPartial(message: UpdateInvPartial) {
        if (!includePacket(PropertyFilter.UPDATE_INV)) return omit()
        root.com(message.interfaceId, message.componentId)
        root.scriptVarType("id", ScriptVarType.INV, message.inventoryId)
        root.group("OBJS") {
            for (obj in message.objs) {
                group {
                    int("slot", obj.slot)
                    scriptVarType("id", ScriptVarType.OBJ, obj.id)
                    formattedInt("count", obj.count)
                }
            }
        }
    }

    override fun updateInvStopTransmit(message: UpdateInvStopTransmit) {
        if (!includePacket(PropertyFilter.UPDATE_INV)) return omit()
        root.scriptVarType("id", ScriptVarType.INV, message.inventoryId)
    }

    override fun logout(message: Logout) {
        if (!includePacket(PropertyFilter.LOGOUT)) return omit()
    }

    private enum class WorldFlag(
        val mask: Int,
    ) {
        MEMBERS(0x1),
        QUICKCHAT(0x2),
        PVPWORLD(0x4),
        LOOTSHARE(0x8),
        DEDICATEDACTIVITY(0x10),
        BOUNTYWORLD(0x20),
        PVPARENA(0x40),
        HIGHLEVELONLY_1500(0x80),
        SPEEDRUN(0x100),
        EXISTINGPLAYERSONLY(0x200),
        EXTRAHARDWILDERNESS(0x400),
        DUNGEONEERING(0x800),
        INSTANCE_SHARD(0x1000),
        RENTABLE(0x2000),
        LASTMANSTANDING(0x4000),
        NEW_PLAYERS(0x8000),
        BETA_WORLD(0x10000),
        STAFF_IP_ONLY(0x20000),
        HIGHLEVELONLY_2000(0x40000),
        HIGHLEVELONLY_2400(0x80000),
        VIPS_ONLY(0x100000),
        HIDDEN_WORLD(0x200000),
        LEGACY_ONLY(0x400000),
        EOC_ONLY(0x800000),
        BEHIND_PROXY(0x1000000),
        NOSAVE_MODE(0x2000000),
        TOURNAMENT_WORLD(0x4000000),
        FRESHSTART(0x8000000),
        HIGHLEVELONLY_1750(0x10000000),
        DEADMAN(0x20000000),
        SEASONAL(0x40000000),
        EXTERNAL_PARTNER_ONLY(-0x80000000),
        ;

        companion object {
            fun list(mask: Int): List<WorldFlag> {
                return buildList {
                    for (entry in WorldFlag.entries) {
                        if (mask and entry.mask != entry.mask) {
                            continue
                        }
                        add(entry)
                    }
                }
            }
        }
    }

    override fun logoutTransfer(message: LogoutTransfer) {
        if (!includePacket(PropertyFilter.LOGOUT)) return omit()
        root.string("host", message.host)
        root.int("id", message.id)
        root.string("properties", WorldFlag.list(message.properties).toString())
    }

    private enum class LogoutReason(
        override val prettyName: String,
    ) : NamedEnum {
        REQUESTED("requested"),
        KICKED("kicked"),
        UPDATING("updating"),
    }

    private fun getLogoutReason(id: Int): LogoutReason {
        return when (id) {
            0 -> LogoutReason.REQUESTED
            1 -> LogoutReason.KICKED
            2 -> LogoutReason.UPDATING
            else -> error("Unknown logout reason: $id")
        }
    }

    override fun logoutWithReason(message: LogoutWithReason) {
        if (!includePacket(PropertyFilter.LOGOUT)) return omit()
        root.namedEnum("reason", getLogoutReason(message.reason))
    }

    override fun reconnect(message: Reconnect) {
        root.coordGrid("localplayercoord", message.playerInfoInitBlock.localPlayerCoord)
    }

    override fun rebuildLogin(message: RebuildLogin) {
        if (!includePacket(PropertyFilter.REBUILD)) return omit()
        root.int("zonex", message.zoneX)
        root.int("zonez", message.zoneZ)
        root.int("worldarea", message.worldArea)
        root.coordGrid("localplayercoord", message.playerInfoInitBlock.localPlayerCoord)
        val minMapsquareX = (message.zoneX - 6) ushr 3
        val maxMapsquareX = (message.zoneX + 6) ushr 3
        val minMapsquareZ = (message.zoneZ - 6) ushr 3
        val maxMapsquareZ = (message.zoneZ + 6) ushr 3
        val iterator = message.keys.listIterator()
        root.group("KEYS") {
            for (mapsquareX in minMapsquareX..maxMapsquareX) {
                for (mapsquareZ in minMapsquareZ..maxMapsquareZ) {
                    val mapsquareId = (mapsquareX shl 8) or mapsquareZ
                    val key = iterator.next()
                    group {
                        int("mapsquareid", mapsquareId)
                        any("key", key.key.contentToString())
                    }
                }
            }
        }
        check(!iterator.hasNext()) {
            "Xtea keys leftover"
        }
    }

    override fun rebuildLoginV2(message: RebuildLoginV2) {
        if (!includePacket(PropertyFilter.REBUILD)) return omit()
        root.int("zonex", message.zoneX)
        root.int("zonez", message.zoneZ)
        root.int("worldarea", message.worldArea)
        root.coordGrid("localplayercoord", message.playerInfoInitBlock.localPlayerCoord)
    }

    override fun rebuildNormalV2(message: RebuildNormalV2) {
        if (!includePacket(PropertyFilter.REBUILD)) return omit()
        root.int("zonex", message.zoneX)
        root.int("zonez", message.zoneZ)
        root.int("worldarea", message.worldArea)
        val minMapsquareX = (message.zoneX - 6) ushr 3
        val maxMapsquareX = (message.zoneX + 6) ushr 3
        val minMapsquareZ = (message.zoneZ - 6) ushr 3
        val maxMapsquareZ = (message.zoneZ + 6) ushr 3
        val iterator = message.keys.listIterator()
        root.group("KEYS") {
            for (mapsquareX in minMapsquareX..maxMapsquareX) {
                for (mapsquareZ in minMapsquareZ..maxMapsquareZ) {
                    val mapsquareId = (mapsquareX shl 8) or mapsquareZ
                    val key = iterator.next()
                    group {
                        int("mapsquareid", mapsquareId)
                        any("key", key.key.contentToString())
                    }
                }
            }
        }
        check(!iterator.hasNext()) {
            "Xtea keys leftover"
        }
    }

    override fun rebuildNormalV3(message: RebuildNormalV3) {
        if (!includePacket(PropertyFilter.REBUILD)) return omit()
        root.int("zonex", message.zoneX)
        root.int("zonez", message.zoneZ)
        root.int("worldarea", message.worldArea)
    }

    override fun rebuildRegion(message: RebuildRegion) {
        if (!includePacket(PropertyFilter.REBUILD)) return omit()
        root.int("zonex", message.zoneX)
        root.int("zonez", message.zoneZ)
        root.boolean("reload", message.reload)
        val world = sessionState.getWorld(-1)
        world.consistentRegion = false
        val mapsquares = mutableSetOf<Int>()
        root.group("BUILD_AREA") {
            val startZoneX = message.zoneX - 6
            val startZoneZ = message.zoneZ - 6
            for (level in 0..<4) {
                val simpleBlock = message.buildArea.calculateSimpleBlockOrNull(level)
                if (simpleBlock != null && settings[Setting.COLLAPSE_INSTANCE_ZONES]) {
                    world.consistentRegion = true
                    // Collect xteas anyway
                    for (level in 0..<4) {
                        for (zoneX in startZoneX..(message.zoneX + 6)) {
                            for (zoneZ in startZoneZ..(message.zoneZ + 6)) {
                                val block = message.buildArea[level, zoneX - startZoneX, zoneZ - startZoneZ]
                                // Invalid zone
                                if (block.mapsquareId == 32767) continue
                                mapsquares += block.mapsquareId
                            }
                        }
                    }

                    group {
                        val sw = message.buildArea[simpleBlock.level, simpleBlock.minX, simpleBlock.minZ]
                        val widthInZones = (simpleBlock.maxX - simpleBlock.minX) + 1
                        val lengthInZones = (simpleBlock.maxZ - simpleBlock.minZ) + 1
                        zoneCoord("minsource", sw.level, sw.zoneX, sw.zoneZ)
                        zoneCoord(
                            "mindest",
                            simpleBlock.level,
                            simpleBlock.minX + startZoneX,
                            simpleBlock.minZ + startZoneZ,
                        )
                        int("widthinzones", widthInZones)
                        int("lengthinzones", lengthInZones)
                        // Always consistent rotation 0 here
                        int("rotation", sw.rotation)
                        filteredInt("firstbit", sw.packed and 0x1, 0)
                    }
                } else {
                    for (zoneX in startZoneX..(message.zoneX + 6)) {
                        for (zoneZ in startZoneZ..(message.zoneZ + 6)) {
                            val block = message.buildArea[level, zoneX - startZoneX, zoneZ - startZoneZ]
                            // Invalid zone
                            if (block.mapsquareId == 32767) continue
                            mapsquares += block.mapsquareId
                            group {
                                zoneCoord("source", block.level, block.zoneX, block.zoneZ)
                                zoneCoord("dest", level, zoneX, zoneZ)
                                int("rotation", block.rotation)
                                filteredInt("firstbit", block.packed and 0x1, 0)
                            }
                        }
                    }
                }
            }
        }
        val iterator = message.keys.listIterator()
        root.group("KEYS") {
            for (mapsquareId in mapsquares) {
                val key = iterator.next()
                group {
                    int("mapsquareid", mapsquareId)
                    any("key", key.key.contentToString())
                }
            }
        }
        check(!iterator.hasNext()) {
            "Xtea keys leftover"
        }
    }

    override fun rebuildRegionV2(message: RebuildRegionV2) {
        if (!includePacket(PropertyFilter.REBUILD)) return omit()
        root.int("zonex", message.zoneX)
        root.int("zonez", message.zoneZ)
        root.boolean("reload", message.reload)
        val world = sessionState.getWorld(-1)
        world.consistentRegion = false
        root.group("BUILD_AREA") {
            val startZoneX = message.zoneX - 6
            val startZoneZ = message.zoneZ - 6
            for (level in 0..<4) {
                val simpleBlock = message.buildArea.calculateSimpleBlockOrNull(level)
                if (simpleBlock != null && settings[Setting.COLLAPSE_INSTANCE_ZONES]) {
                    world.consistentRegion = true
                    group {
                        val sw = message.buildArea[simpleBlock.level, simpleBlock.minX, simpleBlock.minZ]
                        val widthInZones = (simpleBlock.maxX - simpleBlock.minX) + 1
                        val lengthInZones = (simpleBlock.maxZ - simpleBlock.minZ) + 1
                        zoneCoord("minsource", sw.level, sw.zoneX, sw.zoneZ)
                        zoneCoord(
                            "mindest",
                            simpleBlock.level,
                            simpleBlock.minX + startZoneX,
                            simpleBlock.minZ + startZoneZ,
                        )
                        int("widthinzones", widthInZones)
                        int("lengthinzones", lengthInZones)
                        // Always consistent rotation 0 here
                        int("rotation", sw.rotation)
                        filteredInt("firstbit", sw.packed and 0x1, 0)
                    }
                } else {
                    for (zoneX in startZoneX..(message.zoneX + 6)) {
                        for (zoneZ in startZoneZ..(message.zoneZ + 6)) {
                            val block = message.buildArea[level, zoneX - startZoneX, zoneZ - startZoneZ]
                            // Invalid zone
                            if (block.mapsquareId == 32767) continue
                            group {
                                zoneCoord("source", block.level, block.zoneX, block.zoneZ)
                                zoneCoord("dest", level, zoneX, zoneZ)
                                int("rotation", block.rotation)
                                filteredInt("firstbit", block.packed and 0x1, 0)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun rebuildWorldEntity(
        index: Int,
        baseX: Int,
        baseZ: Int,
        sizeX: Int,
        sizeZ: Int,
        buildArea: BuildArea,
        keys: List<XteaKey>,
        playerInfoInitBlock: PlayerInfoInitBlock?,
    ) {
        if (!includePacket(PropertyFilter.REBUILD)) return omit()
        root.worldentity(index)
        val baseZoneX = baseX ushr 3
        val baseZoneZ = baseZ ushr 3
        root.int("zonex", baseZoneX)
        root.int("zonez", baseZoneZ)
        if (playerInfoInitBlock != null) {
            root.coordGrid("localplayercoord", playerInfoInitBlock.localPlayerCoord)
        }
        val mapsquares = mutableSetOf<Int>()
        root.group("BUILD_AREA") {
            for (level in 0..<4) {
                val simpleBlock = buildArea.calculateSimpleBlockOrNull(level)
                if (simpleBlock != null && settings[Setting.COLLAPSE_INSTANCE_ZONES]) {
                    // Collect xteas anyway
                    for (x in 0..<(sizeX / 8)) {
                        for (z in 0..<(sizeZ / 8)) {
                            val block = buildArea[level, x, z]
                            // Invalid zone
                            if (block.mapsquareId == 32767) continue
                            mapsquares += block.mapsquareId
                        }
                    }
                    group {
                        val sw = buildArea[simpleBlock.level, simpleBlock.minX, simpleBlock.minZ]
                        val widthInZones = (simpleBlock.maxX - simpleBlock.minX) + 1
                        val lengthInZones = (simpleBlock.maxZ - simpleBlock.minZ) + 1
                        zoneCoord("minsource", sw.level, sw.zoneX, sw.zoneZ)
                        zoneCoord(
                            "mindest",
                            simpleBlock.level,
                            simpleBlock.minX + baseZoneX,
                            simpleBlock.minZ + baseZoneZ,
                        )
                        int("widthinzones", widthInZones)
                        int("lengthinzones", lengthInZones)
                        // Always consistent rotation 0 here
                        int("rotation", sw.rotation)
                        filteredInt("firstbit", sw.packed and 0x1, 0)
                    }
                } else {
                    for (x in 0..<(sizeX / 8)) {
                        for (z in 0..<(sizeZ / 8)) {
                            val block = buildArea[level, x, z]
                            // Invalid zone
                            if (block.mapsquareId == 32767) continue
                            mapsquares += block.mapsquareId
                            group {
                                zoneCoord("source", block.level, block.zoneX, block.zoneZ)
                                zoneCoord("dest", level, baseZoneX + x, baseZoneZ + z)
                                int("rotation", block.rotation)
                            }
                        }
                    }
                }
            }
        }
        if (keys.isNotEmpty()) {
            val iterator = keys.listIterator()
            root.group("KEYS") {
                for (mapsquareId in mapsquares) {
                    val key = iterator.next()
                    group {
                        int("mapsquareid", mapsquareId)
                        any("key", key.key.contentToString())
                    }
                }
            }
            check(!iterator.hasNext()) {
                "Xtea keys leftover"
            }
        }
    }

    override fun rebuildWorldEntity(message: RebuildWorldEntity) {
        val index = message.index ?: sessionState.getActiveWorld().index
        val world = sessionState.getWorld(index)
        rebuildWorldEntity(
            index,
            message.baseX,
            message.baseZ,
            world.sizeX,
            world.sizeZ,
            message.buildArea,
            message.keys,
            message.playerInfoInitBlock,
        )
    }

    override fun rebuildWorldEntityV2(message: RebuildWorldEntityV2) {
        rebuildWorldEntity(
            sessionState.getActiveWorld().index,
            message.baseX,
            message.baseZ,
            sessionState.getActiveWorld().sizeX,
            sessionState.getActiveWorld().sizeZ,
            message.buildArea,
            emptyList(),
            null,
        )
    }

    override fun hideLocOps(message: HideLocOps) {
        if (!includePacket(PropertyFilter.HIDEOPS)) return omit()
        root.boolean("hide", message.hidden)
    }

    override fun hideNpcOps(message: HideNpcOps) {
        if (!includePacket(PropertyFilter.HIDEOPS)) return omit()
        root.boolean("hide", message.hidden)
    }

    override fun hideObjOps(message: HideObjOps) {
        if (!includePacket(PropertyFilter.HIDEOPS)) return omit()
        root.boolean("hide", message.hidden)
    }

    override fun hintArrow(message: HintArrow) {
        if (!includePacket(PropertyFilter.HINT_ARROW)) return omit()
        when (val type = message.type) {
            is HintArrow.NpcHintArrow -> {
                root.npc(type.index)
            }
            is HintArrow.PlayerHintArrow -> {
                root.player(type.index)
            }
            is HintArrow.WorldEntityHintArrow -> {
                root.worldentity(type.index)
                root.int("height", type.height)
            }
            HintArrow.ResetHintArrow -> {
                root.string("type", "reset")
            }
            is HintArrow.TileHintArrow -> {
                root.coordGrid(sessionState.level(), type.x, type.z)
                root.int("height", type.height)
                root.string(
                    "position",
                    type.position.name
                        .lowercase()
                        .replaceFirstChar { it.uppercaseChar() },
                )
            }
        }
    }

    override fun hiscoreReply(message: HiscoreReply) {
        if (!includePacket(PropertyFilter.HISCORE_REPLY)) return omit()
        root.int("requestid", message.requestId)
        when (val type = message.response) {
            is HiscoreReply.FailedHiscoreReply -> {
                root.any("type", "failure")
                root.string("reason", type.reason)
            }
            is HiscoreReply.SuccessfulHiscoreReply -> {
                root.any("type", "success")
                root.int("version", type.version)
                root.group("OVERALL") {
                    group {
                        int("rank", type.overallRank)
                        long("experience", type.overallExperience)
                    }
                }
                root.group("STATS") {
                    for (stat in type.statResults) {
                        group {
                            namedEnum("stat", Stat.entries.first { it.id == stat.id })
                            int("experience", stat.result)
                            int("rank", stat.rank)
                        }
                    }
                }
                root.group("ACTIVITIES") {
                    for (activity in type.statResults) {
                        group {
                            int("id", activity.id)
                            int("result", activity.result)
                            int("rank", activity.rank)
                        }
                    }
                }
            }
        }
    }

    override fun minimapToggle(message: MinimapToggle) {
        if (!includePacket(PropertyFilter.MINIMAP_TOGGLE)) return omit()
        root.int("state", message.minimapState)
    }

    override fun reflectionChecker(message: ReflectionChecker) {
        if (!includePacket(PropertyFilter.REFLECTION_CHECKER)) return omit()
        root.formattedInt("id", message.id)
        root.group("CHECKS") {
            for (check in message.checks) {
                when (check) {
                    is ReflectionCheck.GetFieldModifiers -> {
                        group("GET_FIELD_MODIFIERS") {
                            string("classname", check.className)
                            string("fieldname", check.fieldName)
                        }
                    }
                    is ReflectionCheck.GetFieldValue -> {
                        group("GET_FIELD_VALUE") {
                            string("classname", check.className)
                            string("fieldname", check.fieldName)
                        }
                    }
                    is ReflectionCheck.GetMethodModifiers -> {
                        group("GET_METHOD_MODIFIERS") {
                            string("classname", check.className)
                            string("methodname", check.methodName)
                            string("returnclass", check.returnClass)
                            any("parameterclasses", check.parameterClasses.toString())
                        }
                    }
                    is ReflectionCheck.InvokeMethod -> {
                        group("INVOKE_METHOD") {
                            string("classname", check.className)
                            string("methodname", check.methodName)
                            string("returnclass", check.returnClass)
                            any("parameterclasses", check.parameterClasses.toString())
                            any(
                                "parametervalues",
                                check.parameterValues
                                    .map { it.contentToString() }
                                    .toString(),
                            )
                        }
                    }
                    is ReflectionCheck.SetFieldValue -> {
                        group("SET_FIELD_VALUE") {
                            string("classname", check.className)
                            string("fieldname", check.fieldName)
                            int("value", check.value)
                        }
                    }
                }
            }
        }
    }

    override fun resetAnims(message: ResetAnims) {
        if (!includePacket(PropertyFilter.RESET_ANIMS)) return omit()
    }

    override fun sendPing(message: SendPing) {
        if (!includePacket(PropertyFilter.SEND_PING)) return omit()
        root.int("value1", message.value1)
        root.int("value2", message.value2)
    }

    override fun serverTickEnd(message: ServerTickEnd) {
        if (!includePacket(PropertyFilter.SERVER_TICK_END)) return omit()
    }

    override fun setHeatmapEnabled(message: SetHeatmapEnabled) {
        if (!includePacket(PropertyFilter.SET_HEATMAP_ENABLED)) return omit()
        root.boolean("enabled", message.enabled)
    }

    override fun siteSettings(message: SiteSettings) {
        if (!includePacket(PropertyFilter.SITE_SETTINGS)) return omit()
        root.string("settings", message.settings)
    }

    override fun setWebsiteToken(message: SetWebsiteToken) {
        if (!includePacket(PropertyFilter.SET_WEBSITE_TOKEN)) return omit()
        root.string("token", message.token)
    }

    override fun updateRebootTimer(message: UpdateRebootTimer) {
        if (!includePacket(PropertyFilter.UPDATE_REBOOT_TIMER)) return omit()
        root.formattedInt("gamecycles", message.gameCycles)
    }

    override fun updateRebootTimerV2(message: UpdateRebootTimerV2) {
        if (!includePacket(PropertyFilter.UPDATE_REBOOT_TIMER)) return omit()
        root.formattedInt("gamecycles", message.gameCycles)
        when (val mes = message.messageType) {
            UpdateRebootTimerV2.ClearUpdateMessage -> {
                root.any("clear_message", "true")
            }
            UpdateRebootTimerV2.IgnoreUpdateMessage -> {
                root.any("ignore_message", true)
            }
            is UpdateRebootTimerV2.SetUpdateMessage -> {
                root.string("message", mes.message)
            }
        }
    }

    override fun updateUid192(message: UpdateUid192) {
        if (!includePacket(PropertyFilter.UPDATE_UID192)) return omit()
        root.string("uid", message.uid.toString(Charsets.UTF_8))
    }

    override fun urlOpen(message: UrlOpen) {
        if (!includePacket(PropertyFilter.URL_OPEN)) return omit()
        root.string("url", message.url)
    }

    override fun packetGroupStart(message: PacketGroupStart) {
        if (!includePacket(PropertyFilter.PACKET_GROUP)) return omit()
        root.int("length", message.length)
    }

    override fun packetGroupEnd(message: PacketGroupEnd) {
        if (!includePacket(PropertyFilter.PACKET_GROUP)) return omit()
        root.int("bytesconsumed", message.bytesRead)
    }

    override fun zbuf(message: ZBuf) {
        if (!includePacket(PropertyFilter.ZBUF)) return omit()
        root.boolean("enabled", message.enabled)
    }

    private enum class ChatFilter(
        override val prettyName: String,
    ) : NamedEnum {
        ON("on"),
        FRIENDS("friends"),
        OFF("off"),
        HIDE("hide"),
        AUTOCHAT("autochat"),
    }

    private fun getChatFilter(id: Int): ChatFilter {
        return when (id) {
            0 -> ChatFilter.ON
            1 -> ChatFilter.FRIENDS
            2 -> ChatFilter.OFF
            3 -> ChatFilter.HIDE
            4 -> ChatFilter.AUTOCHAT
            else -> error("Unknown chatfilter id: $id")
        }
    }

    override fun chatFilterSettings(message: ChatFilterSettings) {
        if (!includePacket(PropertyFilter.CHAT_FILTER_SETTINGS)) return omit()
        root.namedEnum("public", getChatFilter(message.publicChatFilter))
        root.namedEnum("trade", getChatFilter(message.tradeChatFilter))
    }

    override fun chatFilterSettingsPrivateChat(message: ChatFilterSettingsPrivateChat) {
        if (!includePacket(PropertyFilter.CHAT_FILTER_SETTINGS)) return omit()
        root.namedEnum("private", getChatFilter(message.privateChatFilter))
    }

    private enum class MessageType(
        val id: Int,
    ) : NamedEnum {
        GAMEMESSAGE(0),
        MODCHAT(1),
        PUBLICCHAT(2),
        PRIVATECHAT(3),
        ENGINE(4),
        LOGINLOGOUTNOTIFICATION(5),
        PRIVATECHATOUT(6),
        MODPRIVATECHAT(7),
        FRIENDSCHAT(9),
        FRIENDSCHATNOTIFICATION(11),
        BROADCAST(14),
        SNAPSHOTFEEDBACK(26),
        OBJ_EXAMINE(27),
        NPC_EXAMINE(28),
        LOC_EXAMINE(29),
        FRIENDNOTIFICATION(30),
        IGNORENOTIFICATION(31),
        CLANCHAT(41),
        CLANMESSAGE(43),
        CLANGUESTCHAT(44),
        CLANGUESTMESSAGE(46),
        WORLDENTITY_EXAMINE(47),
        AUTOTYPER(90),
        MODAUTOTYPER(91),
        CONSOLE(99),
        TRADEREQ(101),
        TRADE(102),
        CHALREQ_TRADE(103),
        CHALREQ_FRIENDSCHAT(104),
        SPAM(105),
        PLAYERRELATED(106),
        TENSECTIMEOUT(107),
        CLANCREATIONINVITATION(109),
        CLANREQ_CLANCHAT(110),
        DIALOGUE(114),
        MESBOX(115),
        NPC_SAY(116),
        ;

        override val prettyName: String = name.lowercase()
    }

    override fun messageGame(message: MessageGame) {
        if (!includePacket(PropertyFilter.MESSAGE_GAME)) return omit()
        val type = MessageType.entries.firstOrNull { it.id == message.type }
        if (type != null) {
            root.namedEnum("type", type)
        } else {
            root.int("type", message.type)
        }
        root.filteredString("name", message.name, null)
        root.string("message", message.message)
    }

    private fun String.quote(quoteChar: Char): String {
        return "${quoteChar}$this$quoteChar"
    }

    private fun inferClientScriptTypes(message: RunClientScript): CharArray {
        if (!settings[Setting.INFER_CLIENTSCRIPT_TYPES]) return message.types
        return ClientScriptTypes.infer(cache.getClientScriptDefinition(message.id), message.types, message.values)
    }

    override fun runClientScript(message: RunClientScript) {
        if (!includePacket(PropertyFilter.RUNCLIENTSCRIPT)) return omit()
        root.script("id", message.id)
        val parameterTypes = inferClientScriptTypes(message)
        if (parameterTypes.isEmpty() || message.values.isEmpty()) {
            return
        }
        val quoteChar =
            if (settings[Setting.PREFER_SINGLE_QUOTE_ON_STRINGS]) {
                '\''
            } else {
                '"'
            }
        if (settings[Setting.COLLAPSE_CLIENTSCRIPT_PARAMS]) {
            val types =
                parameterTypes.joinToString { char ->
                    when (char) {
                        'X' -> "stringarray"
                        'W' -> "intarray"
                        else -> {
                            val type =
                                ScriptVarType.entries.first { type ->
                                    type.char == char
                                }
                            type.fullName
                        }
                    }
                }
            val values = mutableListOf<String>()
            for (i in parameterTypes.indices) {
                val char = parameterTypes[i]
                if (char == 'W') {
                    val array = message.values[i] as IntArray
                    values += "int${array.contentToString()}"
                    continue
                }
                if (char == 'X') {
                    @Suppress("UNCHECKED_CAST")
                    val array = message.values[i] as Array<String>
                    val joined = array.joinToString(prefix = "[", postfix = "]") { it.quote(quoteChar) }
                    values += "string$joined"
                    continue
                }
                val value = message.values[i].toString()
                val type =
                    if (char == 'Ï') {
                        ScriptVarType.LONG
                    } else {
                        ScriptVarType.entries.first { type ->
                            type.char == char
                        }
                    }
                val property =
                    createScriptVarType(
                        "",
                        type,
                        when (type) {
                            ScriptVarType.STRING -> value
                            ScriptVarType.LONG -> value.toLong()
                            else -> value.toInt()
                        },
                    )
                val formatter = formatterCollection.getTypedFormatter(property.javaClass)
                val result = formatter?.format(property) ?: property.value
                values += result.toString()
            }
            val valuesString = values.toString()
            val length = types.length + valuesString.length
            if (length <= 75) {
                root.any("types", "[$types]")
                root.any("values", valuesString)
                return
            }
            root.list("types") {
                for (i in parameterTypes.indices) {
                    when (val char = parameterTypes[i]) {
                        'W' -> {
                            any("", "intarray")
                        }
                        'X' -> {
                            any("", "stringarray")
                        }
                        else -> {
                            val type =
                                if (char == 'Ï') {
                                    ScriptVarType.LONG
                                } else {
                                    ScriptVarType.entries.first { type ->
                                        type.char == char
                                    }
                                }
                            enum("", type)
                        }
                    }
                }
            }
            root.list("values") {
                for (i in parameterTypes.indices) {
                    val char = parameterTypes[i]
                    val value = message.values[i]
                    when (char) {
                        'W' -> {
                            val array = value as IntArray
                            any("", "int${array.contentToString()}")
                        }
                        'X' -> {
                            @Suppress("UNCHECKED_CAST")
                            val array = value as Array<String>
                            val joined = array.joinToString(prefix = "[", postfix = "]") { it.quote(quoteChar) }
                            any("", "string$joined")
                        }
                        else -> {
                            val type =
                                if (char == 'Ï') {
                                    ScriptVarType.LONG
                                } else {
                                    ScriptVarType.entries.first { type ->
                                        type.char == char
                                    }
                                }
                            val valueString = value.toString()
                            scriptVarType(
                                "",
                                type,
                                when (type) {
                                    ScriptVarType.STRING -> valueString
                                    ScriptVarType.LONG -> valueString.toLong()
                                    else -> valueString.toInt()
                                },
                            )
                        }
                    }
                }
            }
            return
        }
        root.group("PARAMS") {
            for (i in parameterTypes.indices) {
                val char = parameterTypes[i]
                val value = message.values[i]
                when (char) {
                    'W' -> {
                        val array = value as IntArray
                        group {
                            any("", "intarray")
                            any("", "int${array.contentToString()}")
                        }
                    }

                    'X' -> {
                        @Suppress("UNCHECKED_CAST")
                        val array = value as Array<String>
                        group {
                            any("", "stringarray")
                            val joined = array.joinToString(prefix = "[", postfix = "]") { it.quote(quoteChar) }
                            any("", "string$joined")
                        }
                    }
                    else -> {
                        val type =
                            if (char == 'Ï') {
                                ScriptVarType.LONG
                            } else {
                                ScriptVarType.entries.first { type ->
                                    type.char == char
                                }
                            }
                        val valueString = value.toString()
                        group {
                            enum("type", type)
                            scriptVarType(
                                "value",
                                type,
                                when (type) {
                                    ScriptVarType.STRING -> valueString
                                    ScriptVarType.LONG -> valueString.toLong()
                                    else -> valueString.toInt()
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    override fun setMapFlag(message: SetMapFlag) {
        if (!includePacket(PropertyFilter.SET_MAP_FLAG)) return omit()
        if (message.xInBuildArea == 0xFF && message.zInBuildArea == 0xFF) {
            root.any<Any>("coord", null)
        } else {
            root.coordGrid(buildAreaCoordGrid(message.xInBuildArea, message.zInBuildArea))
        }
    }

    override fun setMapFlagV2(message: SetMapFlagV2) {
        if (!includePacket(PropertyFilter.SET_MAP_FLAG)) return omit()
        if (message.coordGrid.packed == -1) {
            root.any<Any>("coord", null)
        } else {
            root.coordGrid(message.coordGrid)
        }
    }

    override fun setPlayerOp(message: SetPlayerOp) {
        if (!includePacket(PropertyFilter.SET_PLAYER_OP)) return omit()
        root.int("id", message.id)
        val op = message.op
        if (op != null) {
            root.string("op", op)
        } else {
            root.any<Any>("op", null)
        }
        root.filteredBoolean("priority", message.priority)
    }

    override fun triggerOnDialogAbort(message: TriggerOnDialogAbort) {
        if (!includePacket(PropertyFilter.TRIGGER_ONDIALOGABORT)) return omit()
    }

    override fun updateRunEnergyV2(message: UpdateRunEnergyV2) {
        if (!includePacket(PropertyFilter.UPDATE_RUNENERGY)) return omit()
        root.int("energy", message.runenergy)
    }

    override fun updateRunWeight(message: UpdateRunWeight) {
        if (!includePacket(PropertyFilter.UPDATE_RUNWEIGHT)) return omit()
        root.formattedInt("weight", message.runweight, KG_NUMBER_FORMAT)
    }

    private enum class Stat(
        val id: Int,
    ) : NamedEnum {
        ATTACK(0),
        DEFENCE(1),
        STRENGTH(2),
        HITPOINTS(3),
        RANGED(4),
        PRAYER(5),
        MAGIC(6),
        COOKING(7),
        WOODCUTTING(8),
        FLETCHING(9),
        FISHING(10),
        FIREMAKING(11),
        CRAFTING(12),
        SMITHING(13),
        MINING(14),
        HERBLORE(15),
        AGILITY(16),
        THIEVING(17),
        SLAYER(18),
        FARMING(19),
        RUNECRAFTING(20),
        HUNTER(21),
        CONSTRUCTION(22),
        SAILING(23),
        UNRELEASED(24),
        ;

        override val prettyName: String = name.lowercase()
    }

    override fun updateStatV2(message: UpdateStatV2) {
        if (!includePacket(PropertyFilter.UPDATE_STAT)) return omit()
        val oldXp = sessionState.getExperience(message.stat)
        root.namedEnum("stat", Stat.entries.first { it.id == message.stat })
        root.int("level", message.currentLevel)
        root.filteredInt("invisiblelevel", message.invisibleBoostedLevel, message.currentLevel)
        root.formattedInt("experience", message.experience - (oldXp ?: 0))
    }

    override fun updateStat(message: UpdateStat) {
        if (!includePacket(PropertyFilter.UPDATE_STAT)) return omit()
        val oldXp = sessionState.getExperience(message.stat)
        root.namedEnum("stat", Stat.entries.first { it.id == message.stat })
        root.int("level", message.currentLevel)
        root.formattedInt("experience", message.experience - (oldXp ?: 0))
    }

    override fun updateStockMarketSlot(message: UpdateStockMarketSlot) {
        if (!includePacket(PropertyFilter.UPDATE_STOCKMARKET_SLOT)) return omit()
        root.int("slot", message.slot)
        when (val update = message.update) {
            UpdateStockMarketSlot.ResetStockMarketSlot -> {}
            is UpdateStockMarketSlot.SetStockMarketSlot -> {
                root.int("status", update.status)
                root.scriptVarType("id", ScriptVarType.OBJ, update.obj)
                root.formattedInt("price", update.price)
                root.formattedInt("count", update.count)
                root.formattedInt("completedcount", update.completedCount)
                root.formattedInt("completedgold", update.completedGold)
            }
        }
    }

    override fun accountFlags(message: AccountFlags) {
        if (!includePacket(PropertyFilter.ACCOUNT_FLAGS)) return omit()
        root.long("flags", message.flags)
    }

    override fun updateTradingPost(message: UpdateTradingPost) {
        if (!includePacket(PropertyFilter.DEPRECATED_SERVER)) return omit()
        when (val update = message.updateType) {
            UpdateTradingPost.ResetTradingPost -> {}
            is UpdateTradingPost.SetTradingPostOfferList -> {
                root.long("age", update.age)
                root.scriptVarType("id", ScriptVarType.OBJ, update.obj)
                root.boolean("status", update.status)
                root.group("OFFERS") {
                    for (offer in update.offers) {
                        group {
                            string("name", offer.name)
                            string("previousname", offer.previousName)
                            int("world", offer.world)
                            long("time", offer.time)
                            formattedInt("price", offer.price)
                            formattedInt("count", offer.count)
                        }
                    }
                }
            }
        }
    }

    override fun friendListLoaded(message: FriendListLoaded) {
        if (!includePacket(PropertyFilter.FRIENDLIST_LOADED)) return omit()
    }

    override fun messagePrivate(message: MessagePrivate) {
        if (!includePacket(PropertyFilter.MESSAGE_PRIVATE)) return omit()
        root.string("from", message.sender)
        root.int("world", message.worldId)
        root.int("mescount", message.worldMessageCounter)
        root.filteredInt("chatcrown", message.chatCrownType, 0)
        root.string("message", message.message)
    }

    override fun messagePrivateEcho(message: MessagePrivateEcho) {
        if (!includePacket(PropertyFilter.MESSAGE_PRIVATE)) return omit()
        root.string("to", message.recipient)
        root.string("message", message.message)
    }

    private fun formatPlatform(id: Int): String {
        return when (id) {
            0 -> "RuneScape"
            4 -> "RuneScape Lobby"
            8 -> "Old School RuneScape"
            else -> id.toString()
        }
    }

    override fun updateFriendList(message: UpdateFriendList) {
        if (!includePacket(PropertyFilter.UPDATE_FRIENDLIST)) return omit()
        for (friend in message.friends) {
            when (friend) {
                is UpdateFriendList.OfflineFriend -> {
                    root.group("OFFLINE_FRIEND") {
                        string("name", friend.name)
                        filteredString("previousname", friend.previousName, "")
                        filteredInt("rank", friend.rank, 0)
                        filteredInt("properties", friend.properties, 0)
                        filteredString("notes", friend.notes, "")
                        filteredBoolean("added", friend.added)
                    }
                }
                is UpdateFriendList.OnlineFriend -> {
                    root.group("ONLINE_FRIEND") {
                        string("name", friend.name)
                        filteredString("previousname", friend.previousName, "")
                        int("world", friend.worldId)
                        filteredInt("rank", friend.rank, 0)
                        filteredInt("properties", friend.properties, 0)
                        filteredString("notes", friend.notes, "")
                        string("worldname", friend.worldName)
                        string("platform", formatPlatform(friend.platform))
                        filteredInt("worldflags", friend.worldFlags, 0)
                        filteredBoolean("added", friend.added)
                    }
                }
            }
        }
    }

    override fun updateIgnoreList(message: UpdateIgnoreList) {
        if (!includePacket(PropertyFilter.UPDATE_IGNORELIST)) return omit()
        for (ignore in message.ignores) {
            when (ignore) {
                is UpdateIgnoreList.AddedIgnoredEntry -> {
                    root.group("ADDED_IGNORE") {
                        string("name", ignore.name)
                        filteredString("previousname", ignore.previousName, "")
                        filteredString("notes", ignore.note, "")
                        filteredBoolean("added", ignore.added)
                    }
                }
                is UpdateIgnoreList.RemovedIgnoredEntry -> {
                    root.group("REMOVED_IGNORE") {
                        string("name", ignore.name)
                    }
                }
            }
        }
    }

    override fun midiJingle(message: MidiJingle) {
        if (!includePacket(PropertyFilter.MIDI_JINGLE)) return omit()
        root.scriptVarType("id", ScriptVarType.JINGLE, message.id)
        if (message.lengthInMillis != 0) {
            root.formattedInt("length", message.lengthInMillis, MS_NUMBER_FORMAT)
        }
    }

    override fun midiSongV2(message: MidiSongV2) {
        if (!includePacket(PropertyFilter.MIDI_SONG)) return omit()
        root.scriptVarType("id", ScriptVarType.MIDI, message.id)
        root.int("fadeoutdelay", message.fadeOutDelay)
        root.int("fadeoutspeed", message.fadeOutSpeed)
        root.int("fadeindelay", message.fadeInDelay)
        root.int("fadeinspeed", message.fadeInSpeed)
    }

    override fun midiSong(message: MidiSong) {
        if (!includePacket(PropertyFilter.MIDI_SONG)) return omit()
        root.scriptVarType("id", ScriptVarType.MIDI, message.id)
    }

    override fun midiSongStop(message: MidiSongStop) {
        if (!includePacket(PropertyFilter.MIDI_SONG_STOP)) return omit()
        root.int("fadeoutdelay", message.fadeOutDelay)
        root.int("fadeoutspeed", message.fadeOutSpeed)
    }

    override fun midiSongWithSecondary(message: MidiSongWithSecondary) {
        if (!includePacket(PropertyFilter.MIDI_SONG)) return omit()
        root.scriptVarType("primaryid", ScriptVarType.MIDI, message.primaryId)
        root.scriptVarType("secondaryid", ScriptVarType.MIDI, message.secondaryId)
        root.int("fadeoutdelay", message.fadeOutDelay)
        root.int("fadeoutspeed", message.fadeOutSpeed)
        root.int("fadeindelay", message.fadeInDelay)
        root.int("fadeinspeed", message.fadeInSpeed)
    }

    override fun midiSwap(message: MidiSwap) {
        if (!includePacket(PropertyFilter.MIDI_SWAP)) return omit()
        root.int("fadeoutdelay", message.fadeOutDelay)
        root.int("fadeoutspeed", message.fadeOutSpeed)
        root.int("fadeindelay", message.fadeInDelay)
        root.int("fadeinspeed", message.fadeInSpeed)
    }

    override fun synthSound(message: SynthSound) {
        if (!includePacket(PropertyFilter.SYNTH_SOUND)) return omit()
        root.scriptVarType("id", ScriptVarType.SYNTH, message.id.maxUShortToMinusOne())
        root.filteredInt("loops", message.loops, 1)
        root.filteredInt("delay", message.delay, 0)
    }

    override fun ambientSoundStart(message: AmbientSoundStart) {
        if (!includePacket(PropertyFilter.AMBIENCE)) return omit()
        root.scriptVarType("id", ScriptVarType.AMBIENCE, message.id.maxUShortToMinusOne())
        root.boolean("fade", message.fade)
    }

    override fun ambientSoundStop(message: AmbientSoundStop) {
        if (!includePacket(PropertyFilter.AMBIENCE)) return omit()
        root.boolean("fade", message.fade)
    }

    override fun locAnimSpecific(message: LocAnimSpecific) {
        if (!includePacket(PropertyFilter.LOC_ANIM_SPECIFIC)) return omit()
        root.scriptVarType("id", ScriptVarType.SEQ, message.id)
        if (message.coordInBuildArea.invalid()) {
            root.any(
                "outofboundsbuildareacoord",
                "[zoneX=${message.coordInBuildArea.zoneX}, xInZone=${message.coordInBuildArea.xInZone}, " +
                    "zoneZ=${message.coordInBuildArea.zoneZ}, zInZone=${message.coordInBuildArea.zInZone}]",
            )
        } else {
            root.coordGrid(
                buildAreaCoordGrid(message.coordInBuildArea.xInBuildArea, message.coordInBuildArea.zInBuildArea),
            )
        }
        root.scriptVarType("shape", ScriptVarType.LOC_SHAPE, message.shape)
        root.int("rotation", message.rotation)
    }

    override fun mapAnimSpecific(message: MapAnimSpecific) {
        if (!includePacket(PropertyFilter.MAP_ANIM_SPECIFIC)) return omit()
        root.scriptVarType("id", ScriptVarType.SPOTANIM, message.id)
        root.filteredInt("delay", message.delay, 0)
        root.filteredInt("height", message.height, 0)
        if (message.coordInBuildArea.invalid()) {
            root.any(
                "outofboundsbuildareacoord",
                "[zoneX=${message.coordInBuildArea.zoneX}, xInZone=${message.coordInBuildArea.xInZone}, " +
                    "zoneZ=${message.coordInBuildArea.zoneZ}, zInZone=${message.coordInBuildArea.zInZone}]",
            )
        } else {
            root.coordGrid(
                buildAreaCoordGrid(message.coordInBuildArea.xInBuildArea, message.coordInBuildArea.zInBuildArea),
            )
        }
    }

    override fun npcAnimSpecific(message: NpcAnimSpecific) {
        if (!includePacket(PropertyFilter.NPC_ANIM_SPECIFIC)) return omit()
        root.npc(message.index)
        root.scriptVarType("anim", ScriptVarType.SEQ, message.id)
        root.filteredInt("delay", message.delay, 0)
    }

    override fun npcHeadIconSpecific(message: NpcHeadIconSpecific) {
        if (!includePacket(PropertyFilter.NPC_HEADICON_SPECIFIC)) return omit()
        root.npc(message.index)
        root.int("slot", message.headIconSlot)
        root.scriptVarType("graphic", ScriptVarType.GRAPHIC, message.spriteGroup)
        root.filteredInt("graphicindex", message.spriteIndex, 0)
    }

    override fun npcSpotAnimSpecificV2(message: NpcSpotAnimSpecificV2) {
        if (!includePacket(PropertyFilter.NPC_SPOTANIM_SPECIFIC)) return omit()
        root.npc(message.index)
        root.int("slot", message.slot)
        root.scriptVarType("spotanim", ScriptVarType.SPOTANIM, message.id)
        root.filteredInt("height", message.height, 0)
        root.filteredInt("delay", message.delay, 0)
    }

    override fun animSpecific(message: AnimSpecific) {
        if (!includePacket(PropertyFilter.ANIM_SPECIFIC)) return omit()
        root.scriptVarType("anim", ScriptVarType.SEQ, message.id)
        root.filteredInt("delay", message.delay, 0)
    }

    override fun playerSpotAnimSpecificV2(message: PlayerSpotAnimSpecificV2) {
        if (!includePacket(PropertyFilter.PLAYER_SPOTANIM_SPECIFIC)) return omit()
        root.player(message.index)
        root.int("slot", message.slot)
        root.scriptVarType("spotanim", ScriptVarType.SPOTANIM, message.id)
        root.filteredInt("height", message.height, 0)
        root.filteredInt("delay", message.delay, 0)
    }

    override fun projAnimSpecificV3(message: ProjAnimSpecificV3) {
        if (!includePacket(PropertyFilter.PROJANIM_SPECIFIC)) return omit()
        root.scriptVarType("id", ScriptVarType.SPOTANIM, message.id)
        root.int("starttime", message.startTime)
        root.int("endtime", message.endTime)
        root.int("angle", message.angle)
        root.int("progress", message.progress)
        root.int("startheight", message.startHeight)
        root.int("endheight", message.endHeight)
        root.group("SOURCE") {
            if (message.coordInBuildArea.invalid()) {
                any(
                    "outofboundsbuildareacoord",
                    "[zoneX=${message.coordInBuildArea.zoneX}, xInZone=${message.coordInBuildArea.xInZone}, " +
                        "zoneZ=${message.coordInBuildArea.zoneZ}, zInZone=${message.coordInBuildArea.zInZone}]",
                )
            } else {
                coordGrid(
                    buildAreaCoordGrid(message.coordInBuildArea.xInBuildArea, message.coordInBuildArea.zInBuildArea),
                )
            }
        }
        root.group("TARGET") {
            if (message.coordInBuildArea.invalid()) {
                any(
                    "outofboundsbuildareacoord",
                    "[zoneX=${message.coordInBuildArea.zoneX}, xInZone=${message.coordInBuildArea.xInZone}, " +
                        "zoneZ=${message.coordInBuildArea.zoneZ}, zInZone=${message.coordInBuildArea.zInZone}]",
                )
            } else {
                coordGrid(
                    buildAreaCoordGrid(
                        message.coordInBuildArea.xInBuildArea + message.deltaX,
                        message.coordInBuildArea.zInBuildArea + message.deltaZ,
                    ),
                )
            }
            val ambiguousIndex = message.targetIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
    }

    override fun projAnimSpecificV4(message: ProjAnimSpecificV4) {
        if (!includePacket(PropertyFilter.PROJANIM_SPECIFIC)) return omit()
        root.scriptVarType("id", ScriptVarType.SPOTANIM, message.id)
        root.int("starttime", message.startTime)
        root.int("endtime", message.endTime)
        root.int("angle", message.angle)
        root.int("progress", message.progress)
        root.int("startheight", message.startHeight)
        root.int("endheight", message.endHeight)
        root.group("SOURCE") {
            if (message.coordInBuildArea.invalid()) {
                any(
                    "outofboundsbuildareacoord",
                    "[zoneX=${message.coordInBuildArea.zoneX}, xInZone=${message.coordInBuildArea.xInZone}, " +
                        "zoneZ=${message.coordInBuildArea.zoneZ}, zInZone=${message.coordInBuildArea.zInZone}]",
                )
            } else {
                coordGrid(
                    buildAreaCoordGrid(message.coordInBuildArea.xInBuildArea, message.coordInBuildArea.zInBuildArea),
                )
            }
            val ambiguousIndex = message.sourceIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
        root.group("TARGET") {
            if (message.coordInBuildArea.invalid()) {
                any(
                    "outofboundsbuildareacoord",
                    "[zoneX=${message.coordInBuildArea.zoneX}, xInZone=${message.coordInBuildArea.xInZone}, " +
                        "zoneZ=${message.coordInBuildArea.zoneZ}, zInZone=${message.coordInBuildArea.zInZone}]",
                )
            } else {
                coordGrid(
                    buildAreaCoordGrid(
                        message.coordInBuildArea.xInBuildArea + message.deltaX,
                        message.coordInBuildArea.zInBuildArea + message.deltaZ,
                    ),
                )
            }
            val ambiguousIndex = message.targetIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
    }

    override fun projAnimSpecificV5(message: ProjAnimSpecificV5) {
        if (!includePacket(PropertyFilter.PROJANIM_SPECIFIC)) return omit()
        root.scriptVarType("id", ScriptVarType.SPOTANIM, message.id)
        root.int("starttime", message.startTime)
        root.int("endtime", message.endTime)
        root.int("angle", message.angle)
        root.int("progress", message.progress)
        root.int("startheight", message.startHeight)
        root.int("endheight", message.endHeight)
        root.group("SOURCE") {
            coordGrid(message.start)
            val ambiguousIndex = message.sourceIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
        root.group("TARGET") {
            coordGrid(message.end)
            val ambiguousIndex = message.targetIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
    }

    private fun getImpactedVarbits(
        basevar: Int,
        oldValue: Int,
        newValue: Int,
    ): List<VarBitType> {
        return sessionState.getAssociatedVarbits(basevar).filter { it.extract(oldValue) != it.extract(newValue) }
    }

    private fun remainingImpactedBits(
        oldValue: Int,
        newValue: Int,
        impactedVarbits: List<VarBitType>,
    ): Int {
        return impactedVarbits.fold(oldValue and newValue.inv()) { remaining, varbit ->
            val bitcount = (varbit.endbit - varbit.startbit) + 1
            val bitmask = varbit.bitmask(bitcount) shl varbit.startbit
            remaining and bitmask.inv()
        }
    }

    override fun varpLarge(message: VarpLarge) {
        logVarp(message.id, message.value)
    }

    override fun varpReset(message: VarpReset) {
        if (!includePacket(PropertyFilter.VARP_RESET)) return omit()
    }

    override fun varpSmall(message: VarpSmall) {
        logVarp(message.id, message.value)
    }

    private fun logVarp(
        id: Int,
        newValue: Int,
    ) {
        if (sessionState.retainedTranscript.enabled) {
            sessionState.retainedTranscript.capture(retainVarp(id, newValue))
            return
        }
        val rows = transcriptProjection().projectVarp { includeVarbits -> retainVarp(id, newValue, includeVarbits) }
        replaceRows(rows)
    }

    internal fun retainVarp(
        id: Int,
        newValue: Int,
        includeVarbits: Boolean = true,
    ): RetainedVarpChange {
        val oldValue = sessionState.getVarp(id)
        val impactedVarbits = if (includeVarbits) getImpactedVarbits(id, oldValue, newValue) else emptyList()
        val changes =
            impactedVarbits.map { type ->
                VarbitChange(type.id, type.extract(oldValue), type.extract(newValue))
            }
        return RetainedVarpChange(
            root.prot,
            id,
            oldValue,
            newValue,
            changes,
            remainingImpactedBits(oldValue, newValue, impactedVarbits),
        )
    }

    override fun varpSync(message: VarpSync) {
        if (!includePacket(PropertyFilter.VARP_SYNC)) return omit()
    }

    override fun clearEntities(message: ClearEntities) {
        if (!includePacket(PropertyFilter.CLEAR_ENTITIES)) return omit()
    }

    override fun setActiveWorld(message: SetActiveWorld) {
        if (!includePacket(PropertyFilter.SET_ACTIVE_WORLD)) return omit()
        when (val type = message.worldType) {
            is SetActiveWorld.DynamicWorldType -> {
                root.worldentity(type.index)
                root.int("level", type.activeLevel)
            }
            is SetActiveWorld.RootWorldType -> {
                root.worldentity(-1)
                root.int("level", type.activeLevel)
            }
        }
    }

    override fun setActiveWorldV2(message: SetActiveWorldV2) {
        if (!includePacket(PropertyFilter.SET_ACTIVE_WORLD)) return omit()
        when (val type = message.worldType) {
            is SetActiveWorldV2.DynamicWorldType -> {
                root.worldentity(type.index)
                root.int("level", type.activeLevel)
            }
            is SetActiveWorldV2.RootWorldType -> {
                root.worldentity(-1)
                root.int("level", type.activeLevel)
            }
        }
    }

    override fun updateZoneFullFollowsV2(message: UpdateZoneFullFollowsV2) {
        if (!includePacket(PropertyFilter.ZONE_HEADER)) return omit()
        root.coordGrid(buildAreaCoordGrid(message.zoneX, message.zoneZ, message.level))
    }

    override fun updateZonePartialEnclosedV2(message: UpdateZonePartialEnclosedV2) {
        if (sessionState.retainedTranscript.enabled) {
            sessionState.retainedTranscript.capture(retainEnclosedZone(message))
        } else {
            replaceRows(transcriptProjection().projectZone { include -> retainEnclosedZone(message, include) })
        }
    }

    internal fun retainEnclosedZone(
        message: UpdateZonePartialEnclosedV2,
        include: (PropertyFilter) -> Boolean = { true },
    ): RetainedZoneUpdate {
        val header =
            RetainedPropertyFields {
                coordGrid(buildAreaCoordGrid(message.zoneX, message.zoneZ, message.level))
            }
        val submessages =
            message.packets.mapIndexedNotNull { ordinal, event ->
                fun retain(
                    protocol: GameServerProt,
                    filter: PropertyFilter,
                    build: Property.() -> Unit,
                ): EnclosedZoneSubmessage? {
                    return if (include(filter)) EnclosedZoneSubmessage(protocol.name, ordinal, filter, build) else null
                }

                when (event) {
                    is LocAddChangeV2 ->
                        retain(GameServerProt.LOC_ADD_CHANGE_V2, PropertyFilter.LOC_ADD_CHANGE) {
                            buildLocAddChangeV2(event)
                        }
                    is LocAddChangeV3 ->
                        retain(GameServerProt.LOC_ADD_CHANGE_V3, PropertyFilter.LOC_ADD_CHANGE) {
                            buildLocAddChangeV3(event)
                        }
                    is LocAddChangeV4 ->
                        retain(GameServerProt.LOC_ADD_CHANGE_V4, PropertyFilter.LOC_ADD_CHANGE) {
                            buildLocAddChangeV4(event)
                        }
                    is LocAnim -> retain(GameServerProt.LOC_ANIM, PropertyFilter.LOC_ANIM) { buildLocAnim(event) }
                    is LocDel -> retain(GameServerProt.LOC_DEL, PropertyFilter.LOC_DEL) { buildLocDel(event) }
                    is LocMerge -> retain(GameServerProt.LOC_MERGE, PropertyFilter.LOC_MERGE) { buildLocMerge(event) }
                    is MapAnim -> retain(GameServerProt.MAP_ANIM, PropertyFilter.MAP_ANIM) { buildMapAnim(event) }
                    is MapProjAnimV4 ->
                        retain(
                            GameServerProt.MAP_PROJANIM_V4,
                            PropertyFilter.MAP_PROJANIM,
                        ) { buildMapProjAnimV4(event) }
                    is MapProjAnimV5 ->
                        retain(
                            GameServerProt.MAP_PROJANIM_V5,
                            PropertyFilter.MAP_PROJANIM,
                        ) { buildMapProjAnimV5(event) }
                    is ScriptedProjAdd ->
                        retain(GameServerProt.SCRIPTEDPROJ_ADD, PropertyFilter.MAP_PROJANIM) {
                            buildScriptedProjAdd(event)
                        }
                    is ScriptedProjChange ->
                        retain(
                            GameServerProt.SCRIPTEDPROJ_CHANGE,
                            PropertyFilter.MAP_PROJANIM,
                        ) { buildScriptedProjChange(event) }
                    is ObjAddV3 -> retain(GameServerProt.OBJ_ADD_V3, PropertyFilter.OBJ_ADD) { buildObjAddV3(event) }
                    is ObjCountV2 ->
                        retain(
                            GameServerProt.OBJ_COUNT_V2,
                            PropertyFilter.OBJ_COUNT,
                        ) { buildObjCountV2(event) }
                    is ObjDelV3 -> retain(GameServerProt.OBJ_DEL_V3, PropertyFilter.OBJ_DEL) { buildObjDelV3(event) }
                    is ObjEnabledOps ->
                        retain(
                            GameServerProt.OBJ_ENABLED_OPS,
                            PropertyFilter.OBJ_ENABLED_OPS,
                        ) { buildObjEnabledOps(event) }
                    is ObjCustomise ->
                        retain(
                            GameServerProt.OBJ_CUSTOMISE,
                            PropertyFilter.OBJ_CUSTOMISE,
                        ) { buildObjCustomise(event) }
                    is ObjUncustomise ->
                        retain(
                            GameServerProt.OBJ_UNCUSTOMISE,
                            PropertyFilter.OBJ_CUSTOMISE,
                        ) { buildObjUncustomise(event) }
                    is SoundAreaV2 ->
                        retain(
                            GameServerProt.SOUND_AREA_V2,
                            PropertyFilter.SOUND_AREA,
                        ) { buildSoundAreaV2(event) }
                    else -> null
                }
            }
        return RetainedZoneUpdate(root.prot, header, submessages)
    }

    override fun updateZonePartialFollowsV2(message: UpdateZonePartialFollowsV2) {
        if (!includePacket(PropertyFilter.ZONE_HEADER)) return omit()
        root.coordGrid(buildAreaCoordGrid(message.zoneX, message.zoneZ, message.level))
    }

    override fun locAddChangeV2(message: LocAddChangeV2) {
        if (!includePacket(PropertyFilter.LOC_ADD_CHANGE)) return omit()
        root.buildLocAddChangeV2(message)
    }

    override fun locAddChangeV3(message: LocAddChangeV3) {
        if (!includePacket(PropertyFilter.LOC_ADD_CHANGE)) return omit()
        root.buildLocAddChangeV3(message)
    }

    override fun locAddChangeV4(message: LocAddChangeV4) {
        if (!includePacket(PropertyFilter.LOC_ADD_CHANGE)) return omit()
        root.buildLocAddChangeV4(message)
    }

    override fun locAnim(message: LocAnim) {
        if (!includePacket(PropertyFilter.LOC_ANIM)) return omit()
        root.buildLocAnim(message)
    }

    override fun locDel(message: LocDel) {
        if (!includePacket(PropertyFilter.LOC_DEL)) return omit()
        root.buildLocDel(message)
    }

    override fun locMerge(message: LocMerge) {
        if (!includePacket(PropertyFilter.LOC_MERGE)) return omit()
        root.buildLocMerge(message)
    }

    override fun mapAnim(message: MapAnim) {
        if (!includePacket(PropertyFilter.MAP_ANIM)) return omit()
        root.buildMapAnim(message)
    }

    override fun mapProjAnimV4(message: MapProjAnimV4) {
        if (!includePacket(PropertyFilter.MAP_PROJANIM)) return omit()
        root.buildMapProjAnimV4(message)
    }

    override fun mapProjAnimV5(message: MapProjAnimV5) {
        if (!includePacket(PropertyFilter.MAP_PROJANIM)) return omit()
        root.buildMapProjAnimV5(message)
    }

    override fun scriptedProjAdd(message: ScriptedProjAdd) {
        if (!includePacket(PropertyFilter.MAP_PROJANIM)) return omit()
        root.buildScriptedProjAdd(message)
    }

    override fun scriptedProjChange(message: ScriptedProjChange) {
        if (!includePacket(PropertyFilter.MAP_PROJANIM)) return omit()
        root.buildScriptedProjChange(message)
    }

    override fun objAddV3(message: ObjAddV3) {
        if (!includePacket(PropertyFilter.OBJ_ADD)) return omit()
        root.buildObjAddV3(message)
    }

    override fun objCountV2(message: ObjCountV2) {
        if (!includePacket(PropertyFilter.OBJ_COUNT)) return omit()
        root.buildObjCountV2(message)
    }

    override fun objDelV3(message: ObjDelV3) {
        if (!includePacket(PropertyFilter.OBJ_DEL)) return omit()
        root.buildObjDelV3(message)
    }

    override fun objEnabledOps(message: ObjEnabledOps) {
        if (!includePacket(PropertyFilter.OBJ_ENABLED_OPS)) return omit()
        root.buildObjEnabledOps(message)
    }

    override fun soundAreaV2(message: SoundAreaV2) {
        if (!includePacket(PropertyFilter.SOUND_AREA)) return omit()
        root.buildSoundAreaV2(message)
    }

    private fun coordInZone(
        xInZone: Int,
        zInZone: Int,
    ): CoordGrid {
        return sessionState.getActiveWorld().relativizeZoneCoord(xInZone, zInZone)
    }

    private fun Property.buildLocAddChangeV2(message: LocAddChangeV2) {
        scriptVarType("id", ScriptVarType.LOC, message.id)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
        scriptVarType("shape", ScriptVarType.LOC_SHAPE, message.shape)
        int("rotation", message.rotation)
        filteredAny("opflags", "0b" + message.opFlags.value.toString(2), "0b11111")
    }

    private fun Property.buildLocAddChangeV3(message: LocAddChangeV3) {
        scriptVarType("id", ScriptVarType.LOC, message.id)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
        scriptVarType("shape", ScriptVarType.LOC_SHAPE, message.shape)
        int("rotation", message.rotation)
        filteredAny("opflags", "0b" + message.opFlags.value.toString(2), "0b11111")
        val ops = message.ops
        if (ops != null) {
            for ((k, v) in ops) {
                string("op${k.inc()}", v)
            }
        }
    }

    private fun Property.buildLocAddChangeV4(message: LocAddChangeV4) {
        scriptVarType("id", ScriptVarType.LOC, message.id)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
        scriptVarType("shape", ScriptVarType.LOC_SHAPE, message.shape)
        int("rotation", message.rotation)
        filteredAny("opflags", "0b" + message.opFlags.value.toString(2), "0b11111")
        val ops = message.ops
        if (ops != null) {
            for ((k, v) in ops) {
                string("op${k.inc()}", v)
            }
        }
    }

    private fun Property.buildLocAnim(message: LocAnim) {
        coordGrid(coordInZone(message.xInZone, message.zInZone))
        scriptVarType("shape", ScriptVarType.LOC_SHAPE, message.shape)
        int("rotation", message.rotation)
        scriptVarType("anim", ScriptVarType.SEQ, message.id)
    }

    private fun Property.buildLocDel(message: LocDel) {
        coordGrid(coordInZone(message.xInZone, message.zInZone))
        scriptVarType("shape", ScriptVarType.LOC_SHAPE, message.shape)
        int("rotation", message.rotation)
    }

    private fun Property.buildLocMerge(message: LocMerge) {
        scriptVarType("id", ScriptVarType.LOC, message.id)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
        scriptVarType("shape", ScriptVarType.LOC_SHAPE, message.shape)
        int("rotation", message.rotation)
        int("start", message.start)
        int("end", message.end)
        int("minx", message.minX)
        int("maxx", message.maxX)
        int("minz", message.minZ)
        int("maxz", message.maxZ)
    }

    private fun Property.buildMapAnim(message: MapAnim) {
        scriptVarType("id", ScriptVarType.SPOTANIM, message.id)
        filteredInt("delay", message.delay, 0)
        filteredInt("height", message.height, 0)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
    }

    private fun Property.buildMapProjAnimV4(message: MapProjAnimV4) {
        scriptVarType("id", ScriptVarType.SPOTANIM, message.id)
        int("starttime", message.startTime)
        int("endtime", message.endTime)
        int("angle", message.angle)
        int("progress", message.progress)
        int("startheight", message.startHeight)
        int("endheight", message.endHeight)
        group("SOURCE") {
            coordGrid(coordInZone(message.xInZone, message.zInZone))
            val ambiguousIndex = message.sourceIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
        group("TARGET") {
            coordGrid(coordInZone(message.xInZone + message.deltaX, message.zInZone + message.deltaZ))
            val ambiguousIndex = message.targetIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
    }

    private fun Property.buildMapProjAnimV5(message: MapProjAnimV5) {
        scriptVarType("id", ScriptVarType.SPOTANIM, message.id)
        int("starttime", message.startTime)
        int("endtime", message.endTime)
        int("angle", message.angle)
        int("progress", message.progress)
        int("startheight", message.startHeight)
        int("endheight", message.endHeight)
        group("SOURCE") {
            coordGrid(coordInZone(message.xInZone, message.zInZone))
            val ambiguousIndex = message.sourceIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
        group("TARGET") {
            coordGrid(message.end)
            val ambiguousIndex = message.targetIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
    }

    private fun Property.buildScriptedProjAdd(message: ScriptedProjAdd) {
        scriptVarType("id", ScriptVarType.SPOTANIM, message.id)
        int("slot", message.slot)
        int("starttime", message.startTime)
        int("endtime", message.endTime)
        int("curvescripth", message.curveScriptH)
        int("curvescripta", message.curveScriptA)
        int("curvescriptt", message.curveScriptT)
        group("SOURCE") {
            coordGrid(coordInZone(message.xInZone, message.zInZone))
            int("offsetx", message.sourceOffsetX)
            int("offsetz", message.sourceOffsetZ)
            int("height", message.sourceHeight)
            val ambiguousIndex = message.sourceIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
        group("TARGET") {
            coordGrid(message.targetCoord)
            int("offsetx", message.targetOffsetX)
            int("offsetz", message.targetOffsetZ)
            int("height", message.targetHeight)
            val ambiguousIndex = message.targetIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
    }

    private fun Property.buildScriptedProjChange(message: ScriptedProjChange) {
        int("slot", message.slot)
        int("freeze", message.freezeDuration)
        boolean("deleteonfreezeend", message.deleteOnFreezeEnd)
        group("TARGET") {
            coordGrid(message.targetCoord)
            int("offsetx", message.targetOffsetX)
            int("offsetz", message.targetOffsetZ)
            int("height", message.targetHeight)
            val ambiguousIndex = message.targetIndex
            if (ambiguousIndex != 0) {
                if (ambiguousIndex > 0) {
                    npc(ambiguousIndex - 1)
                } else {
                    player(-ambiguousIndex - 1)
                }
            }
        }
    }

    private enum class ObjOwnership(
        override val prettyName: String,
    ) : NamedEnum {
        None("none"),
        Self("self"),
        Other("other"),
        GroupIronman("gim"),
    }

    private fun getObjOwnership(id: Int): ObjOwnership {
        return when (id) {
            0 -> ObjOwnership.None
            1 -> ObjOwnership.Self
            2 -> ObjOwnership.Other
            3 -> ObjOwnership.GroupIronman
            else -> error("Unknown obj ownership type: $id")
        }
    }

    private fun Property.buildObjAddV3(message: ObjAddV3) {
        scriptVarType("id", ScriptVarType.OBJ, message.id)
        formattedInt("count", message.quantity)
        filteredAny("opflags", "0b" + message.opFlags.value.toString(2), "0b11111")
        filteredInt("reveal", message.timeUntilPublic, 0)
        filteredInt("despawn", message.timeUntilDespawn, 0)
        filteredNamedEnum("ownership", getObjOwnership(message.ownershipType), ObjOwnership.None)
        boolean("neverturnpublic", message.neverBecomesPublic)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
    }

    private fun Property.buildObjCountV2(message: ObjCountV2) {
        scriptVarType("id", ScriptVarType.OBJ, message.id)
        formattedInt("oldcount", message.oldQuantity)
        formattedInt("newcount", message.newQuantity)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
    }

    private fun Property.buildObjDelV3(message: ObjDelV3) {
        scriptVarType("id", ScriptVarType.OBJ, message.id)
        formattedInt("count", message.quantity)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
    }

    private fun Property.buildObjEnabledOps(message: ObjEnabledOps) {
        scriptVarType("id", ScriptVarType.OBJ, message.id)
        any("opflags", "0b" + message.opFlags.value.toString(2))
        coordGrid(coordInZone(message.xInZone, message.zInZone))
    }

    private fun Property.buildObjCustomise(message: ObjCustomise) {
        scriptVarType("id", ScriptVarType.OBJ, message.id.maxUShortToMinusOne())
        int("count", message.quantity)
        int("recolindex", message.recolIndex)
        int("recol", message.recol)
        int("retexindex", message.retexIndex)
        int("retex", message.retex)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
    }

    private fun Property.buildObjUncustomise(message: ObjUncustomise) {
        scriptVarType("id", ScriptVarType.OBJ, message.id.maxUShortToMinusOne())
        int("count", message.quantity)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
    }

    private fun Property.buildSoundAreaV2(message: SoundAreaV2) {
        scriptVarType("id", ScriptVarType.SYNTH, message.id.maxUShortToMinusOne())
        filteredInt("loops", message.loops, 0)
        filteredInt("delay", message.delay, 0)
        int("range", message.radius)
        filteredInt("size", message.size, 0)
        coordGrid(coordInZone(message.xInZone, message.zInZone))
    }

    override fun unknownString(message: UnknownString) {
        if (!includePacket(PropertyFilter.DEPRECATED_SERVER)) return omit()
        root.string("string", message.string)
    }

    override fun objCustomise(message: ObjCustomise) {
        if (!includePacket(PropertyFilter.OBJ_CUSTOMISE)) return omit()
        root.buildObjCustomise(message)
    }

    override fun objUncustomise(message: ObjUncustomise) {
        if (!includePacket(PropertyFilter.OBJ_CUSTOMISE)) return omit()
        root.buildObjUncustomise(message)
    }

    override fun setInteractionMode(message: SetInteractionMode) {
        if (!includePacket(PropertyFilter.SET_INTERACTION_MODE)) return omit()
        if (message.worldId == -2) {
            root.any("type", "default")
        } else {
            root.worldentity(message.worldId)
        }
        val tileInteractionMode =
            when (message.tileInteractionMode) {
                0 -> "disabled"
                1 -> "walk"
                2 -> "heading"
                else -> "unknown (id: ${message.tileInteractionMode})"
            }
        val entityInteractionMode =
            if (sessionState.revision >= 229) {
                when (message.entityInteractionMode) {
                    0 -> "disabled"
                    1 -> "all" // unclear as of 229 what it is, constant boolean passed in, presumably worldentities
                    2 -> "examine"
                    3 -> "default"
                    else -> "unknown (id: ${message.entityInteractionMode})"
                }
            } else {
                when (message.entityInteractionMode) {
                    0 -> "disabled"
                    1 -> "enabled"
                    2 -> "examine"
                    else -> "unknown (id: ${message.entityInteractionMode})"
                }
            }
        root.any("tileinteractionmode", tileInteractionMode)
        root.any("entityinteractionmode", entityInteractionMode)
    }

    override fun resetInteractionMode(message: ResetInteractionMode) {
        if (!includePacket(PropertyFilter.SET_INTERACTION_MODE)) return omit()
        if (message.worldId == -2) {
            root.any("type", "default")
        } else {
            root.worldentity(message.worldId)
        }
    }

    override fun objAddSpecific(message: ObjAddSpecific) {
        if (!includePacket(PropertyFilter.OBJ_ADD)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id)
        root.formattedInt("count", message.quantity)
        root.filteredAny("opflags", "0b" + message.opFlags.value.toString(2), "0b11111")
        root.filteredInt("reveal", message.timeUntilPublic, 0)
        root.filteredInt("despawn", message.timeUntilDespawn, 0)
        root.filteredNamedEnum("ownership", getObjOwnership(message.ownershipType), ObjOwnership.None)
        root.boolean("neverturnpublic", message.neverBecomesPublic)
        root.coordGrid(message.coordGrid)
    }

    override fun objCountSpecific(message: ObjCountSpecific) {
        if (!includePacket(PropertyFilter.OBJ_COUNT)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id)
        root.formattedInt("oldcount", message.oldQuantity)
        root.formattedInt("newcount", message.newQuantity)
        root.coordGrid(message.coordGrid)
    }

    override fun objDelSpecific(message: ObjDelSpecific) {
        if (!includePacket(PropertyFilter.OBJ_DEL)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id)
        root.formattedInt("count", message.quantity)
        root.coordGrid(message.coordGrid)
    }

    override fun objEnabledOpsSpecific(message: ObjEnabledOpsSpecific) {
        if (!includePacket(PropertyFilter.OBJ_ENABLED_OPS)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id)
        root.any("opflags", "0b" + message.opFlags.value.toString(2))
        root.coordGrid(message.coordGrid)
    }

    override fun objCustomiseSpecific(message: ObjCustomiseSpecific) {
        if (!includePacket(PropertyFilter.OBJ_CUSTOMISE)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id.maxUShortToMinusOne())
        root.int("count", message.quantity)
        root.int("recolindex", message.recolIndex)
        root.int("recol", message.recol)
        root.int("retexindex", message.retexIndex)
        root.int("retex", message.retex)
        root.coordGrid(message.coordGrid)
    }

    override fun objUncustomiseSpecific(message: ObjUncustomiseSpecific) {
        if (!includePacket(PropertyFilter.OBJ_CUSTOMISE)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id.maxUShortToMinusOne())
        root.int("count", message.quantity)
        root.coordGrid(message.coordGrid)
    }

    public companion object {
        private val MS_NUMBER_FORMAT: NumberFormat = DecimalFormat("###,###,###ms")
        private val KG_NUMBER_FORMAT: NumberFormat = DecimalFormat("###,###,###kg")
        public val worldentityInstanceSwCoords: MutableSet<CoordGrid> = mutableSetOf()
    }

    override fun varpLong(message: VarpLong) {
        if (!includePacket(PropertyFilter.VARP)) return omit()
        root.varp("id", message.id)
        root.long("value", message.value)
    }

    override fun updateTradingPostV2(message: UpdateTradingPostV2) {
        if (!includePacket(PropertyFilter.DEPRECATED_SERVER)) return omit()
        val update = message.update ?: return
        root.long("age", update.age)
        root.scriptVarType("id", ScriptVarType.OBJ, update.obj)
        root.boolean("status", update.status)
        root.group("OFFERS") {
            for ((name, previousName, world, time, price, count) in update.offers) {
                group {
                    string("name", name)
                    string("previousname", previousName)
                    int("world", world)
                    long("time", time)
                    formattedLong("price", price)
                    formattedInt("count", count)
                }
            }
        }
    }

    override fun updateStockMarketSlotV2(message: UpdateStockMarketSlotV2) {
        if (!includePacket(PropertyFilter.UPDATE_STOCKMARKET_SLOT)) return omit()
        root.int("slot", message.slot)
        root.int("version", message.version)
        val isReset =
            message.status == 0 &&
                message.obj == 0 &&
                message.price == 0L &&
                message.count == 0 &&
                message.completedCount == 0 &&
                message.completedGold == 0L &&
                message.extension.isEmpty()
        if (isReset) return
        root.int("status", message.status)
        root.scriptVarType("id", ScriptVarType.OBJ, message.obj)
        root.formattedLong("price", message.price)
        root.formattedInt("count", message.count)
        root.formattedInt("completedcount", message.completedCount)
        root.formattedLong("completedgold", message.completedGold)
        if (message.extension.isNotEmpty()) {
            root.group("EXTENSION") {
                for (value in message.extension) group { int("byte", value) }
            }
        }
    }

    override fun objUnlockReset(message: ObjUnlockReset) {
    }

    override fun objUnlockUpdate(message: ObjUnlockUpdate) {
        root.group("OBJS") {
            for ((wordIndex, flags) in message.entries) {
                for (bit in 0 until Long.SIZE_BITS) {
                    if (flags and (1L shl bit) == 0L) continue
                    group {
                        scriptVarType("id", ScriptVarType.OBJ, wordIndex * Long.SIZE_BITS + bit)
                    }
                }
            }
        }
    }

    override fun objCustomiseSpecificV2(message: ObjCustomiseSpecificV2) {
        if (!includePacket(PropertyFilter.OBJ_CUSTOMISE)) return omit()
        root.scriptVarType("id", ScriptVarType.OBJ, message.id)
        root.int("count", message.quantity)
        root.scriptVarType("model", ScriptVarType.MODEL, message.model)
        root.coordGrid(message.coordGrid)
        message.colour?.let { root.int("colour", it) }
        if (message.recolours.isNotEmpty()) {
            root.group("RECOLOURS") {
                for ((index, col) in message.recolours) {
                    group {
                        int("index", index)
                        int("colour", col)
                    }
                }
            }
        }
        if (message.retextures.isNotEmpty()) {
            root.group("RETEXTURES") {
                for ((index, tex) in message.retextures) {
                    group {
                        int("index", index)
                        int("texture", tex)
                    }
                }
            }
        }
    }
}
