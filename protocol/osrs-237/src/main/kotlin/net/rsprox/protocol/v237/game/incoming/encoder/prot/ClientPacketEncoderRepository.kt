package net.rsprox.protocol.v237.game.incoming.encoder.prot

import net.rsprot.compression.HuffmanCodec
import net.rsprox.protocol.PacketEncoderRepository
import net.rsprox.protocol.game.incoming.encoder.codec.buttons.If1ButtonEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.buttons.IfButtonXEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.buttons.IfSubOpEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.clan.AffinedClanSettingsAddBannedFromChannelEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.clan.AffinedClanSettingsSetMutedFromChannelEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.clan.ClanChannelFullRequestEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.clan.ClanChannelKickUserEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.clan.ClanSettingsFullRequestEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.events.EventAppletFocusEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.events.EventMouseClickEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.events.EventMouseMoveEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.events.EventMouseScrollEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.events.EventNativeMouseMoveEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.friendchat.FriendChatJoinLeaveEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.friendchat.FriendChatKickEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.messaging.MessagePrivateEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.messaging.MessagePublicEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.ConnectionTelemetryEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.DetectModifiedClientEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.IdleEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.MapBuildCompleteEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.MembershipPromotionEligibilityEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.NoTimeoutEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.RSevenStatusEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.ReflectionCheckReplyEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.SoundJingleEndEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.client.WindowStatusEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.user.ClientCheatEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.user.CloseModalEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.user.ExitFreecamEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.user.HiscoreRequestEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.user.SendSnapshotEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.misc.user.SetChatFilterSettingsEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.resumed.ResumePCountDialogEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.resumed.ResumePLongDialogEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.resumed.ResumePNameDialogEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.resumed.ResumePObjDialogEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.resumed.ResumePStringDialogEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.social.FriendListAddEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.social.FriendListDelEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.social.IgnoreListAddEncoder
import net.rsprox.protocol.game.incoming.encoder.codec.social.IgnoreListDelEncoder
import net.rsprox.protocol.v237.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.v237.game.incoming.encoder.codec.buttons.IfButtonDEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.buttons.IfButtonTEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.buttons.IfScriptTriggerEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.events.EventCameraPositionEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.events.EventKeyboardEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.events.EventNativeMouseClickV2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.friendchat.FriendChatSetRankEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.ExamineLocEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc1Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc1V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc2V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc3Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc3V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc4Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc4V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc5Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLoc5V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.locs.OpLocTV2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.misc.client.SendPingReplyEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.misc.user.BugReportEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.misc.user.ClickWorldMapEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.misc.user.IfCrmViewOpEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.misc.user.MoveGameClickEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.misc.user.MoveMinimapClickEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.misc.user.SetHeadingEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.misc.user.TeleportEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.ExamineNpcEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc1Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc1V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc2V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc3Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc3V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc4Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc4V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc5Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpc5V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.npcs.OpNpcTV2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.ExamineObjV2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj1Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj1V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj2V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj3Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj3V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj4Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj4V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj5Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObj5V2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.objs.OpObjTV2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.players.OpPlayer1Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.players.OpPlayer2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.players.OpPlayer3Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.players.OpPlayer4Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.players.OpPlayer5Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.players.OpPlayer6Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.players.OpPlayer7Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.players.OpPlayer8Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.players.OpPlayerTV2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.resumed.ResumePauseButtonEncoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.worldentities.OpWorldEntity1Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.worldentities.OpWorldEntity2Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.worldentities.OpWorldEntity3Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.worldentities.OpWorldEntity4Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.worldentities.OpWorldEntity5Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.worldentities.OpWorldEntity6Encoder
import net.rsprox.protocol.v237.game.incoming.encoder.codec.worldentities.OpWorldEntityTEncoder

internal object ClientPacketEncoderRepository {
    fun build(huffmanCodec: HuffmanCodec): PacketEncoderRepository<GameClientProt> =
        PacketEncoderRepository<GameClientProt>().apply {
            bind(If1ButtonEncoder(GameClientProt.IF_BUTTON))
            bind(IfButtonDEncoder())
            bind(IfButtonTEncoder())
            bind(IfButtonXEncoder(GameClientProt.IF_BUTTONX))
            bind(IfScriptTriggerEncoder())
            bind(IfSubOpEncoder(GameClientProt.IF_SUBOP))
            bind(
                AffinedClanSettingsAddBannedFromChannelEncoder(
                    GameClientProt.AFFINEDCLANSETTINGS_ADDBANNED_FROMCHANNEL,
                ),
            )
            bind(AffinedClanSettingsSetMutedFromChannelEncoder(GameClientProt.AFFINEDCLANSETTINGS_SETMUTED_FROMCHANNEL))
            bind(ClanChannelFullRequestEncoder(GameClientProt.CLANCHANNEL_FULL_REQUEST))
            bind(ClanChannelKickUserEncoder(GameClientProt.CLANCHANNEL_KICKUSER))
            bind(ClanSettingsFullRequestEncoder(GameClientProt.CLANSETTINGS_FULL_REQUEST))
            bind(EventAppletFocusEncoder(GameClientProt.EVENT_APPLET_FOCUS))
            bind(EventCameraPositionEncoder())
            bind(EventKeyboardEncoder())
            bind(EventMouseClickEncoder(GameClientProt.EVENT_MOUSE_CLICK))
            bind(EventMouseMoveEncoder(GameClientProt.EVENT_MOUSE_MOVE))
            bind(EventMouseScrollEncoder(GameClientProt.EVENT_MOUSE_SCROLL))
            bind(EventNativeMouseClickV2Encoder())
            bind(EventNativeMouseMoveEncoder(GameClientProt.EVENT_NATIVE_MOUSE_MOVE))
            bind(FriendChatJoinLeaveEncoder(GameClientProt.FRIENDCHAT_JOIN_LEAVE))
            bind(FriendChatKickEncoder(GameClientProt.FRIENDCHAT_KICK))
            bind(FriendChatSetRankEncoder())
            bind(ExamineLocEncoder())
            bind(OpLoc1Encoder())
            bind(OpLoc1V2Encoder())
            bind(OpLoc2Encoder())
            bind(OpLoc2V2Encoder())
            bind(OpLoc3Encoder())
            bind(OpLoc3V2Encoder())
            bind(OpLoc4Encoder())
            bind(OpLoc4V2Encoder())
            bind(OpLoc5Encoder())
            bind(OpLoc5V2Encoder())
            bind(OpLocTV2Encoder())
            bind(MessagePrivateEncoder(GameClientProt.MESSAGE_PRIVATE, huffmanCodec))
            bind(MessagePublicEncoder(GameClientProt.MESSAGE_PUBLIC, huffmanCodec))
            bind(ConnectionTelemetryEncoder(GameClientProt.CONNECTION_TELEMETRY))
            bind(DetectModifiedClientEncoder(GameClientProt.DETECT_MODIFIED_CLIENT))
            bind(IdleEncoder(GameClientProt.IDLE))
            bind(MapBuildCompleteEncoder(GameClientProt.MAP_BUILD_COMPLETE))
            bind(MembershipPromotionEligibilityEncoder(GameClientProt.MEMBERSHIP_PROMOTION_ELIGIBILITY))
            bind(NoTimeoutEncoder(GameClientProt.NO_TIMEOUT))
            bind(RSevenStatusEncoder(GameClientProt.RSEVEN_STATUS))
            bind(ReflectionCheckReplyEncoder(GameClientProt.REFLECTION_CHECK_REPLY))
            bind(SendPingReplyEncoder())
            bind(SoundJingleEndEncoder(GameClientProt.SOUND_JINGLEEND))
            bind(WindowStatusEncoder(GameClientProt.WINDOW_STATUS))
            bind(BugReportEncoder())
            bind(ClickWorldMapEncoder())
            bind(ClientCheatEncoder(GameClientProt.CLIENT_CHEAT))
            bind(CloseModalEncoder(GameClientProt.CLOSE_MODAL))
            bind(ExitFreecamEncoder(GameClientProt.EXIT_FREECAM))
            bind(HiscoreRequestEncoder(GameClientProt.HISCORE_REQUEST))
            bind(IfCrmViewOpEncoder())
            bind(MoveGameClickEncoder())
            bind(MoveMinimapClickEncoder())
            bind(SendSnapshotEncoder(GameClientProt.SEND_SNAPSHOT))
            bind(SetChatFilterSettingsEncoder(GameClientProt.SET_CHATFILTERSETTINGS))
            bind(SetHeadingEncoder())
            bind(TeleportEncoder())
            bind(ExamineNpcEncoder())
            bind(OpNpc1Encoder())
            bind(OpNpc1V2Encoder())
            bind(OpNpc2Encoder())
            bind(OpNpc2V2Encoder())
            bind(OpNpc3Encoder())
            bind(OpNpc3V2Encoder())
            bind(OpNpc4Encoder())
            bind(OpNpc4V2Encoder())
            bind(OpNpc5Encoder())
            bind(OpNpc5V2Encoder())
            bind(OpNpcTV2Encoder())
            bind(ExamineObjV2Encoder())
            bind(OpObj1Encoder())
            bind(OpObj1V2Encoder())
            bind(OpObj2Encoder())
            bind(OpObj2V2Encoder())
            bind(OpObj3Encoder())
            bind(OpObj3V2Encoder())
            bind(OpObj4Encoder())
            bind(OpObj4V2Encoder())
            bind(OpObj5Encoder())
            bind(OpObj5V2Encoder())
            bind(OpObjTV2Encoder())
            bind(OpPlayer1Encoder())
            bind(OpPlayer2Encoder())
            bind(OpPlayer3Encoder())
            bind(OpPlayer4Encoder())
            bind(OpPlayer5Encoder())
            bind(OpPlayer6Encoder())
            bind(OpPlayer7Encoder())
            bind(OpPlayer8Encoder())
            bind(OpPlayerTV2Encoder())
            bind(ResumePCountDialogEncoder(GameClientProt.RESUME_P_COUNTDIALOG))
            bind(ResumePLongDialogEncoder(GameClientProt.RESUME_P_LONGDIALOG))
            bind(ResumePNameDialogEncoder(GameClientProt.RESUME_P_NAMEDIALOG))
            bind(ResumePObjDialogEncoder(GameClientProt.RESUME_P_OBJDIALOG))
            bind(ResumePStringDialogEncoder(GameClientProt.RESUME_P_STRINGDIALOG))
            bind(ResumePauseButtonEncoder())
            bind(FriendListAddEncoder(GameClientProt.FRIENDLIST_ADD))
            bind(FriendListDelEncoder(GameClientProt.FRIENDLIST_DEL))
            bind(IgnoreListAddEncoder(GameClientProt.IGNORELIST_ADD))
            bind(IgnoreListDelEncoder(GameClientProt.IGNORELIST_DEL))
            bind(OpWorldEntity1Encoder())
            bind(OpWorldEntity2Encoder())
            bind(OpWorldEntity3Encoder())
            bind(OpWorldEntity4Encoder())
            bind(OpWorldEntity5Encoder())
            bind(OpWorldEntity6Encoder())
            bind(OpWorldEntityTEncoder())
        }
}
