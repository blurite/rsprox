package net.rsprox.transcriber.interfaces

import net.rsprox.protocol.game.incoming.model.buttons.*
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsAddBannedFromChannel
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsSetMutedFromChannel
import net.rsprox.protocol.game.incoming.model.clan.ClanChannelFullRequest
import net.rsprox.protocol.game.incoming.model.clan.ClanChannelKickUser
import net.rsprox.protocol.game.incoming.model.clan.ClanSettingsFullRequest
import net.rsprox.protocol.game.incoming.model.events.*
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatJoinLeave
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatKick
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatSetRank
import net.rsprox.protocol.game.incoming.model.locs.ExamineLoc
import net.rsprox.protocol.game.incoming.model.locs.ExamineLocV2
import net.rsprox.protocol.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV2
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV3
import net.rsprox.protocol.game.incoming.model.locs.OpLocV2
import net.rsprox.protocol.game.incoming.model.locs.OpLocV3
import net.rsprox.protocol.game.incoming.model.messaging.MessagePrivate
import net.rsprox.protocol.game.incoming.model.messaging.MessagePublic
import net.rsprox.protocol.game.incoming.model.misc.client.*
import net.rsprox.protocol.game.incoming.model.misc.user.BugReport
import net.rsprox.protocol.game.incoming.model.misc.user.ClickWorldMap
import net.rsprox.protocol.game.incoming.model.misc.user.ClientCheat
import net.rsprox.protocol.game.incoming.model.misc.user.CloseModal
import net.rsprox.protocol.game.incoming.model.misc.user.ExitFreecam
import net.rsprox.protocol.game.incoming.model.misc.user.HiscoreRequest
import net.rsprox.protocol.game.incoming.model.misc.user.IfCrmViewOp
import net.rsprox.protocol.game.incoming.model.misc.user.MoveGameClick
import net.rsprox.protocol.game.incoming.model.misc.user.MoveMinimapClick
import net.rsprox.protocol.game.incoming.model.misc.user.SendSnapshot
import net.rsprox.protocol.game.incoming.model.misc.user.SetChatFilterSettings
import net.rsprox.protocol.game.incoming.model.misc.user.SetHeading
import net.rsprox.protocol.game.incoming.model.misc.user.Teleport
import net.rsprox.protocol.game.incoming.model.misc.user.UpdatePlayerModel
import net.rsprox.protocol.game.incoming.model.npcs.ExamineNpc
import net.rsprox.protocol.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcTV2
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcV2
import net.rsprox.protocol.game.incoming.model.objs.ExamineObjV2
import net.rsprox.protocol.game.incoming.model.objs.OpObj
import net.rsprox.protocol.game.incoming.model.objs.OpObjTV2
import net.rsprox.protocol.game.incoming.model.objs.OpObjV2
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.game.incoming.model.players.OpPlayerTV2
import net.rsprox.protocol.game.incoming.model.resumed.ResumePCountDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePLongDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePNameDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePObjDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePStringDialog
import net.rsprox.protocol.game.incoming.model.resumed.ResumePauseButton
import net.rsprox.protocol.game.incoming.model.social.FriendListAdd
import net.rsprox.protocol.game.incoming.model.social.FriendListDel
import net.rsprox.protocol.game.incoming.model.social.IgnoreListAdd
import net.rsprox.protocol.game.incoming.model.social.IgnoreListDel
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity6
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntityT

public interface ClientPacketTranscriber {
    public fun if1Button(message: If1Button)

    public fun if3Button(message: If3Button)

    public fun ifButtonX(message: If3Button)

    public fun ifSubOp(message: IfSubOp)

    public fun ifButtonD(message: IfButtonD)

    public fun ifButtonT(message: IfButtonT)

    public fun ifScriptTrigger(message: IfScriptTrigger)

    public fun affinedClanSettingsAddBannedFromChannel(message: AffinedClanSettingsAddBannedFromChannel)

    public fun affinedClanSettingsSetMutedFromChannel(message: AffinedClanSettingsSetMutedFromChannel)

    public fun clanChannelFullRequest(message: ClanChannelFullRequest)

    public fun clanChannelKickUser(message: ClanChannelKickUser)

    public fun clanSettingsFullRequest(message: ClanSettingsFullRequest)

    public fun eventAppletFocus(message: EventAppletFocus)

    public fun eventCameraPosition(message: EventCameraPosition)

    public fun eventKeyboard(message: EventKeyboard)

    public fun eventMouseClick(message: EventMouseClick)

    public fun eventNativeMouseClickV2(message: EventNativeMouseClickV2)

    public fun eventMouseMove(message: EventMouseMove)

    public fun eventMouseScroll(message: EventMouseScroll)

    public fun eventNativeMouseClick(message: EventNativeMouseClick)

    public fun eventNativeMouseMove(message: EventNativeMouseMove)

    public fun friendChatJoinLeave(message: FriendChatJoinLeave)

    public fun friendChatKick(message: FriendChatKick)

    public fun friendChatSetRank(message: FriendChatSetRank)

    public fun opLoc(message: OpLoc)

    public fun opLocV2(message: OpLocV2)
    public fun opLocV3(message: OpLocV3)

    public fun examineLoc(message: ExamineLoc)
    public fun examineLocV2(message: ExamineLocV2)

    public fun opLocTV2(message: OpLocTV2)
    public fun opLocTV3(message: OpLocTV3)

    public fun messagePrivateClient(message: MessagePrivate)

    public fun messagePublic(message: MessagePublic)

    public fun detectModifiedClient(message: DetectModifiedClient)

    public fun idle(message: Idle)

    public fun mapBuildComplete(message: MapBuildComplete)

    public fun membershipPromotionEligibility(message: MembershipPromotionEligibility)

    public fun noTimeout(message: NoTimeout)

    public fun reflectionCheckReply(message: ReflectionCheckReply)

    public fun sendPingReply(message: SendPingReply)

    public fun soundJingleEnd(message: SoundJingleEnd)

    public fun connectionTelemetry(message: ConnectionTelemetry)

    public fun windowStatus(message: WindowStatus)

    public fun bugReport(message: BugReport)

    public fun clickWorldMap(message: ClickWorldMap)

    public fun clientCheat(message: ClientCheat)

    public fun closeModal(message: CloseModal)

    public fun hiscoreRequest(message: HiscoreRequest)

    public fun ifCrmViewOp(message: IfCrmViewOp)

    public fun moveGameClick(message: MoveGameClick)

    public fun moveMinimapClick(message: MoveMinimapClick)

    public fun exitFreecam(message: ExitFreecam)

    public fun sendSnapshot(message: SendSnapshot)

    public fun setChatFilterSettings(message: SetChatFilterSettings)

    public fun teleport(message: Teleport)

    public fun updatePlayerModel(message: UpdatePlayerModel)

    public fun opNpc(message: OpNpc)

    public fun opNpcV2(message: OpNpcV2)

    public fun examineNpc(message: ExamineNpc)

    public fun opNpcTV2(message: OpNpcTV2)

    public fun opObj(message: OpObj)

    public fun opObjV2(message: OpObjV2)

    public fun examineObjV2(message: ExamineObjV2)

    public fun opObjTV2(message: OpObjTV2)

    public fun opPlayer(message: OpPlayer)

    public fun opPlayerTV2(message: OpPlayerTV2)

    public fun opWorldEntity(message: OpWorldEntity)

    public fun opWorldEntity6(message: OpWorldEntity6)

    public fun opWorldEntityT(message: OpWorldEntityT)

    public fun resumePauseButton(message: ResumePauseButton)

    public fun resumePCountDialog(message: ResumePCountDialog)

    public fun resumePLongDialog(message: ResumePLongDialog)

    public fun resumePNameDialog(message: ResumePNameDialog)

    public fun resumePObjDialog(message: ResumePObjDialog)

    public fun resumePStringDialog(message: ResumePStringDialog)

    public fun friendListAdd(message: FriendListAdd)

    public fun friendListDel(message: FriendListDel)

    public fun ignoreListAdd(message: IgnoreListAdd)

    public fun ignoreListDel(message: IgnoreListDel)

    public fun setHeading(message: SetHeading)

    public fun rsevenStatus(message: RSevenStatus)
}
