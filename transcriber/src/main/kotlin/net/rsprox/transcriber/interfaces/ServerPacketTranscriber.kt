package net.rsprox.transcriber.interfaces

import net.rsprox.protocol.game.outgoing.model.camera.*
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
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFullV1
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFullV2
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelSingleUser
import net.rsprox.protocol.game.outgoing.model.group.GroupFull
import net.rsprox.protocol.game.outgoing.model.group.GroupVar
import net.rsprox.protocol.game.outgoing.model.group.GroupVarInt
import net.rsprox.protocol.game.outgoing.model.group.GroupVarLong
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.SetNpcUpdateOrigin
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.*
import net.rsprox.protocol.game.outgoing.model.interfaces.*
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvFull
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvPartial
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvStopTransmit
import net.rsprox.protocol.game.outgoing.model.logout.Logout
import net.rsprox.protocol.game.outgoing.model.logout.LogoutTransfer
import net.rsprox.protocol.game.outgoing.model.logout.LogoutWithReason
import net.rsprox.protocol.game.outgoing.model.map.*
import net.rsprox.protocol.game.outgoing.model.misc.client.*
import net.rsprox.protocol.game.outgoing.model.misc.client.ObjUnlockReset
import net.rsprox.protocol.game.outgoing.model.misc.client.ObjUnlockUpdate
import net.rsprox.protocol.game.outgoing.model.misc.player.AccountFlags
import net.rsprox.protocol.game.outgoing.model.misc.player.ChatFilterSettings
import net.rsprox.protocol.game.outgoing.model.misc.player.ChatFilterSettingsPrivateChat
import net.rsprox.protocol.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlagV1
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlagV2
import net.rsprox.protocol.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.game.outgoing.model.misc.player.TriggerOnDialogAbort
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateRunEnergyV2
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateRunWeight
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStatV1
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStatV2
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlotV1
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlotV2
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPostV1
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPostV2
import net.rsprox.protocol.game.outgoing.model.social.FriendListLoaded
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivate
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivateEcho
import net.rsprox.protocol.game.outgoing.model.social.UpdateFriendList
import net.rsprox.protocol.game.outgoing.model.social.UpdateIgnoreList
import net.rsprox.protocol.game.outgoing.model.sound.AmbientSoundStart
import net.rsprox.protocol.game.outgoing.model.sound.AmbientSoundStop
import net.rsprox.protocol.game.outgoing.model.sound.MidiJingle
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongStop
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongV1
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongV2
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongWithSecondary
import net.rsprox.protocol.game.outgoing.model.sound.MidiSwap
import net.rsprox.protocol.game.outgoing.model.sound.SynthSound
import net.rsprox.protocol.game.outgoing.model.specific.*
import net.rsprox.protocol.game.outgoing.model.specific.ObjCustomiseSpecificV2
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
import net.rsprox.protocol.game.outgoing.model.zone.payload.*

public interface ServerPacketTranscriber {
    public fun camLookAtV1(message: CamLookAtV1)

    public fun camLookAtV2(message: CamLookAtV2)

    public fun camLookAtV3(message: CamLookAtV3)

    public fun camLookAtCycles(message: CamLookAtCycles)

    public fun camRotateToCoordinateV1(message: CamRotateToCoordinateV1)

    public fun camRotateToCoordinateV2(message: CamRotateToCoordinateV2)

    public fun camRotateToCoordinateV3(message: CamRotateToCoordinateV3)

    public fun camMode(message: CamMode)

    public fun camMoveToV1(message: CamMoveToV1)

    public fun camMoveToV2(message: CamMoveToV2)

    public fun camMoveToV3(message: CamMoveToV3)

    public fun camMoveToArcV1(message: CamMoveToArcV1)

    public fun camMoveToArcV2(message: CamMoveToArcV2)

    public fun camMoveToArcV3(message: CamMoveToArcV3)

    public fun camMoveToCyclesV1(message: CamMoveToCyclesV1)

    public fun camMoveToCyclesV2(message: CamMoveToCyclesV2)

    public fun camMoveToCyclesV3(message: CamMoveToCyclesV3)

    public fun camReset(message: CamReset)

    public fun camRotateBy(message: CamRotateBy)

    public fun camRotateTo(message: CamRotateTo)

    public fun camShake(message: CamShake)

    public fun camSmoothReset(message: CamSmoothReset)

    public fun camTargetV4(message: CamTargetV4)

    public fun camTargetV3(message: CamTargetV3)

    public fun camTargetV2(message: CamTargetV2)

    public fun camTargetV1(message: CamTargetV1)

    public fun oculusSync(message: OculusSync)

    public fun camSkybox(message: CamSkybox)

    public fun camUnlock(message: CamUnlock)

    public fun clanChannelDelta(message: ClanChannelDelta)

    public fun clanChannelFull(message: ClanChannelFull)

    public fun clanSettingsDelta(message: ClanSettingsDelta)

    public fun clanSettingsFull(message: ClanSettingsFull)

    public fun messageClanChannel(message: MessageClanChannel)

    public fun messageClanChannelSystem(message: MessageClanChannelSystem)

    public fun varClan(message: VarClan)

    public fun varClanDisable(message: VarClanDisable)

    public fun varClanEnable(message: VarClanEnable)

    public fun groupFull(message: GroupFull)

    public fun groupVar(message: GroupVar)

    public fun groupVarInt(message: GroupVarInt)

    public fun groupVarLong(message: GroupVarLong)

    public fun messageFriendChannel(message: MessageFriendChannel)

    public fun updateFriendChatChannelFullV1(message: UpdateFriendChatChannelFullV1)

    public fun updateFriendChatChannelFullV2(message: UpdateFriendChatChannelFullV2)

    public fun updateFriendChatChannelSingleUser(message: UpdateFriendChatChannelSingleUser)

    public fun setNpcUpdateOrigin(message: SetNpcUpdateOrigin)

    public fun worldEntityInfoV1(message: WorldEntityInfoV1)

    public fun worldEntityInfoV2(message: WorldEntityInfoV2)

    public fun worldEntityInfoV3(message: WorldEntityInfoV3)

    public fun worldEntityInfoV4(message: WorldEntityInfoV4)

    public fun worldEntityInfoV5(message: WorldEntityInfoV5)

    public fun worldEntityInfoV6(message: WorldEntityInfoV6)

    public fun worldEntityInfoV7(message: WorldEntityInfoV7)

    public fun ifClearInv(message: IfClearInv)

    public fun ifCloseSub(message: IfCloseSub)

    public fun ifMoveSub(message: IfMoveSub)

    public fun ifOpenSub(message: IfOpenSub)

    public fun ifOpenTop(message: IfOpenTop)

    public fun ifResyncV1(message: IfResyncV1)

    public fun ifResyncV2(message: IfResyncV2)

    public fun ifSetAngle(message: IfSetAngle)

    public fun ifSetAnim(message: IfSetAnim)

    public fun ifSetColour(message: IfSetColour)

    public fun ifSetEventsV1(message: IfSetEventsV1)

    public fun ifSetEventsV2(message: IfSetEventsV2)

    public fun ifSetHide(message: IfSetHide)

    public fun ifSetModelV1(message: IfSetModelV1)

    public fun ifSetModelV2(message: IfSetModelV2)

    public fun ifSetNpcHead(message: IfSetNpcHead)

    public fun ifSetNpcHeadActive(message: IfSetNpcHeadActive)

    public fun ifSetObject(message: IfSetObject)

    public fun ifSetPlayerHead(message: IfSetPlayerHead)

    public fun ifSetPlayerModelBaseColour(message: IfSetPlayerModelBaseColour)

    public fun ifSetPlayerModelBodyType(message: IfSetPlayerModelBodyType)

    public fun ifSetPlayerModelObj(message: IfSetPlayerModelObj)

    public fun ifSetPlayerModelSelf(message: IfSetPlayerModelSelf)

    public fun ifSetPosition(message: IfSetPosition)

    public fun ifSetRotateSpeed(message: IfSetRotateSpeed)

    public fun ifSetScrollPos(message: IfSetScrollPos)

    public fun ifSetText(message: IfSetText)

    public fun updateInvFull(message: UpdateInvFull)

    public fun updateInvPartial(message: UpdateInvPartial)

    public fun updateInvStopTransmit(message: UpdateInvStopTransmit)

    public fun logout(message: Logout)

    public fun logoutTransfer(message: LogoutTransfer)

    public fun logoutWithReason(message: LogoutWithReason)

    public fun reconnect(message: Reconnect)

    public fun rebuildLoginV1(message: RebuildLoginV1)

    public fun rebuildLoginV2(message: RebuildLoginV2)

    public fun rebuildNormalV2(message: RebuildNormalV2)

    public fun rebuildNormalV3(message: RebuildNormalV3)

    public fun rebuildRegion(message: RebuildRegion)

    public fun rebuildRegionV2(message: RebuildRegionV2)

    public fun rebuildWorldEntityV1(message: RebuildWorldEntityV1)

    public fun rebuildWorldEntityV2(message: RebuildWorldEntityV2)

    public fun rebuildWorldEntityV3(message: RebuildWorldEntityV3)

    public fun rebuildWorldEntityV4(message: RebuildWorldEntityV4)

    public fun hideLocOps(message: HideLocOps)

    public fun hideNpcOps(message: HideNpcOps)

    public fun hideObjOps(message: HideObjOps)

    public fun hintArrow(message: HintArrow)

    public fun hiscoreReply(message: HiscoreReply)

    public fun minimapToggle(message: MinimapToggle)

    public fun reflectionChecker(message: ReflectionChecker)

    public fun resetAnims(message: ResetAnims)

    public fun sendPing(message: SendPing)

    public fun serverTickEnd(message: ServerTickEnd)

    public fun setHeatmapEnabled(message: SetHeatmapEnabled)

    public fun siteSettings(message: SiteSettings)

    public fun setWebsiteToken(message: SetWebsiteToken)

    public fun updateRebootTimerV1(message: UpdateRebootTimerV1)

    public fun updateRebootTimerV2(message: UpdateRebootTimerV2)

    public fun updateUid192(message: UpdateUid192)

    public fun urlOpen(message: UrlOpen)

    public fun packetGroupStart(message: PacketGroupStart)

    public fun packetGroupEnd(message: PacketGroupEnd)

    public fun zbuf(message: ZBuf)

    public fun chatFilterSettings(message: ChatFilterSettings)

    public fun chatFilterSettingsPrivateChat(message: ChatFilterSettingsPrivateChat)

    public fun messageGame(message: MessageGame)

    public fun runClientScript(message: RunClientScript)

    public fun setMapFlagV1(message: SetMapFlagV1)

    public fun setMapFlagV2(message: SetMapFlagV2)

    public fun setPlayerOp(message: SetPlayerOp)

    public fun triggerOnDialogAbort(message: TriggerOnDialogAbort)

    public fun updateRunEnergyV2(message: UpdateRunEnergyV2)

    public fun updateRunWeight(message: UpdateRunWeight)

    public fun updateStatV2(message: UpdateStatV2)

    public fun updateStatV1(message: UpdateStatV1)

    public fun updateStockMarketSlotV1(message: UpdateStockMarketSlotV1)

    public fun accountFlags(message: AccountFlags)

    public fun updateTradingPostV1(message: UpdateTradingPostV1)

    public fun friendListLoaded(message: FriendListLoaded)

    public fun messagePrivate(message: MessagePrivate)

    public fun messagePrivateEcho(message: MessagePrivateEcho)

    public fun updateFriendList(message: UpdateFriendList)

    public fun updateIgnoreList(message: UpdateIgnoreList)

    public fun midiJingle(message: MidiJingle)

    public fun midiSongV2(message: MidiSongV2)

    public fun midiSongV1(message: MidiSongV1)

    public fun midiSongStop(message: MidiSongStop)

    public fun midiSongWithSecondary(message: MidiSongWithSecondary)

    public fun midiSwap(message: MidiSwap)

    public fun synthSound(message: SynthSound)

    public fun ambientSoundStart(message: AmbientSoundStart)

    public fun ambientSoundStop(message: AmbientSoundStop)

    public fun locAnimSpecific(message: LocAnimSpecific)

    public fun mapAnimSpecific(message: MapAnimSpecific)

    public fun npcAnimSpecific(message: NpcAnimSpecific)

    public fun npcHeadIconSpecific(message: NpcHeadIconSpecific)

    public fun npcSpotAnimSpecificV2(message: NpcSpotAnimSpecificV2)

    public fun animSpecific(message: AnimSpecific)

    public fun playerSpotAnimSpecificV2(message: PlayerSpotAnimSpecificV2)

    public fun objAddSpecific(message: ObjAddSpecific)

    public fun objDelSpecific(message: ObjDelSpecific)

    public fun objEnabledOpsSpecific(message: ObjEnabledOpsSpecific)

    public fun objUncustomiseSpecific(message: ObjUncustomiseSpecific)

    public fun objCountSpecific(message: ObjCountSpecific)

    public fun objCustomiseSpecificV1(message: ObjCustomiseSpecificV1)

    public fun projAnimSpecificV3(message: ProjAnimSpecificV3)

    public fun projAnimSpecificV4(message: ProjAnimSpecificV4)

    public fun projAnimSpecificV5(message: ProjAnimSpecificV5)

    public fun varpLarge(message: VarpLarge)

    public fun varpReset(message: VarpReset)

    public fun varpSmall(message: VarpSmall)

    public fun varpSync(message: VarpSync)

    public fun clearEntities(message: ClearEntities)

    public fun setActiveWorld(message: SetActiveWorld)

    public fun setActiveWorldV2(message: SetActiveWorldV2)

    public fun updateZoneFullFollowsV2(message: UpdateZoneFullFollowsV2)

    public fun updateZonePartialEnclosedV2(message: UpdateZonePartialEnclosedV2)

    public fun updateZonePartialFollowsV2(message: UpdateZonePartialFollowsV2)

    public fun locAddChangeV2(message: LocAddChangeV2)

    public fun locAddChangeV3(message: LocAddChangeV3)
    public fun locAddChangeV4(message: LocAddChangeV4)

    public fun locAnim(message: LocAnim)

    public fun locDel(message: LocDel)

    public fun locMerge(message: LocMerge)

    public fun mapAnim(message: MapAnim)

    public fun mapProjAnimV4(message: MapProjAnimV4)

    public fun mapProjAnimV5(message: MapProjAnimV5)

    public fun scriptedProjAdd(message: ScriptedProjAdd)

    public fun scriptedProjChange(message: ScriptedProjChange)

    public fun objAddV3(message: ObjAddV3)

    public fun objCountV2(message: ObjCountV2)

    public fun objDelV3(message: ObjDelV3)

    public fun objEnabledOps(message: ObjEnabledOps)

    public fun soundAreaV2(message: SoundAreaV2)

    public fun unknownString(message: UnknownString)

    public fun objCustomise(message: ObjCustomise)

    public fun objUncustomise(message: ObjUncustomise)

    public fun setInteractionMode(message: SetInteractionMode)

    public fun resetInteractionMode(message: ResetInteractionMode)

    public fun varpLong(message: VarpLong)

    public fun updateTradingPostV2(message: UpdateTradingPostV2)

    public fun updateStockMarketSlotV2(message: UpdateStockMarketSlotV2)

    public fun objUnlockReset(message: ObjUnlockReset)

    public fun objUnlockUpdate(message: ObjUnlockUpdate)

    public fun objCustomiseSpecificV2(message: ObjCustomiseSpecificV2)
}
