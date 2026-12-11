package net.rsprox.protocol.v237.game.incoming.decoder.prot

import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ProtRepository
import net.rsprox.protocol.MessageDecoderRepository
import net.rsprox.protocol.MessageDecoderRepositoryBuilder
import net.rsprox.protocol.game.incoming.decoder.codec.buttons.If1ButtonDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.buttons.IfButtonXDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.buttons.IfSubOpDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.clan.AffinedClanSettingsAddBannedFromChannelDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.clan.AffinedClanSettingsSetMutedFromChannelDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.clan.ClanChannelFullRequestDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.clan.ClanChannelKickUserDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.clan.ClanSettingsFullRequestDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.events.EventAppletFocusDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.events.EventMouseClickDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.events.EventMouseMoveDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.events.EventMouseScrollDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.events.EventNativeMouseMoveDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.friendchat.FriendChatJoinLeaveDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.friendchat.FriendChatKickDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.messaging.MessagePrivateDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.messaging.MessagePublicDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.ConnectionTelemetryDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.DetectModifiedClientDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.IdleDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.MapBuildCompleteDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.MembershipPromotionEligibilityDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.NoTimeoutDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.RSevenStatusDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.ReflectionCheckReplyDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.SoundJingleEndDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.client.WindowStatusDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.user.ClientCheatDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.user.CloseModalDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.user.ExitFreecamDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.user.HiscoreRequestDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.user.SendSnapshotDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.misc.user.SetChatFilterSettingsDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.resumed.ResumePCountDialogDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.resumed.ResumePLongDialogDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.resumed.ResumePNameDialogDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.resumed.ResumePObjDialogDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.resumed.ResumePStringDialogDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.social.FriendListAddDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.social.FriendListDelDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.social.IgnoreListAddDecoder
import net.rsprox.protocol.game.incoming.decoder.codec.social.IgnoreListDelDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.buttons.IfButtonDDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.buttons.IfButtonTDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.buttons.IfScriptTriggerDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.events.EventCameraPositionDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.events.EventKeyboardDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.events.EventNativeMouseClickV2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.friendchat.FriendChatSetRankDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.ExamineLocDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc1V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc2V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc3Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc3V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc4Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc4V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc5Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc5V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLocTV2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.client.SendPingReplyDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.BugReportDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.ClickWorldMapDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.IfCrmViewOpDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.MoveGameClickDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.MoveMinimapClickDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.SetHeadingDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.TeleportDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.ExamineNpcDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc1V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc2V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc3Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc3V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc4Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc4V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc5Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc5V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpcTV2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.ExamineObjV2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj1V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj2V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj3Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj3V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj4Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj4V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj5Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj5V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObjTV2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer3Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer4Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer5Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer6Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer7Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer8Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayerTV2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.resumed.ResumePauseButtonDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.worldentities.OpWorldEntity1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.worldentities.OpWorldEntity2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.worldentities.OpWorldEntity3Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.worldentities.OpWorldEntity4Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.worldentities.OpWorldEntity5Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.worldentities.OpWorldEntity6Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.worldentities.OpWorldEntityTDecoder

internal object ClientMessageDecoderRepository {
    @ExperimentalStdlibApi
    fun build(huffmanCodec: HuffmanCodec): MessageDecoderRepository<GameClientProt> {
        val protRepository = ProtRepository.of<GameClientProt>()
        val builder =
            MessageDecoderRepositoryBuilder(
                protRepository,
            ).apply {
                bind(If1ButtonDecoder(GameClientProt.IF_BUTTON))
                bind(IfButtonXDecoder(GameClientProt.IF_BUTTONX))
                bind(IfSubOpDecoder(GameClientProt.IF_SUBOP))
                bind(IfButtonDDecoder())
                bind(IfButtonTDecoder())
                bind(IfScriptTriggerDecoder())

                bind(OpNpc1Decoder())
                bind(OpNpc2Decoder())
                bind(OpNpc3Decoder())
                bind(OpNpc4Decoder())
                bind(OpNpc5Decoder())
                bind(OpNpc1V2Decoder())
                bind(OpNpc2V2Decoder())
                bind(OpNpc3V2Decoder())
                bind(OpNpc4V2Decoder())
                bind(OpNpc5V2Decoder())
                bind(ExamineNpcDecoder())
                bind(OpNpcTV2Decoder())

                bind(OpLoc1Decoder())
                bind(OpLoc2Decoder())
                bind(OpLoc3Decoder())
                bind(OpLoc4Decoder())
                bind(OpLoc5Decoder())
                bind(OpLoc1V2Decoder())
                bind(OpLoc2V2Decoder())
                bind(OpLoc3V2Decoder())
                bind(OpLoc4V2Decoder())
                bind(OpLoc5V2Decoder())
                bind(ExamineLocDecoder())
                bind(OpLocTV2Decoder())

                bind(OpObj1Decoder())
                bind(OpObj2Decoder())
                bind(OpObj3Decoder())
                bind(OpObj4Decoder())
                bind(OpObj5Decoder())
                bind(OpObj1V2Decoder())
                bind(OpObj2V2Decoder())
                bind(OpObj3V2Decoder())
                bind(OpObj4V2Decoder())
                bind(OpObj5V2Decoder())
                bind(ExamineObjV2Decoder())
                bind(OpObjTV2Decoder())

                bind(OpPlayer1Decoder())
                bind(OpPlayer2Decoder())
                bind(OpPlayer3Decoder())
                bind(OpPlayer4Decoder())
                bind(OpPlayer5Decoder())
                bind(OpPlayer6Decoder())
                bind(OpPlayer7Decoder())
                bind(OpPlayer8Decoder())
                bind(OpPlayerTV2Decoder())

                bind(OpWorldEntity1Decoder())
                bind(OpWorldEntity2Decoder())
                bind(OpWorldEntity3Decoder())
                bind(OpWorldEntity4Decoder())
                bind(OpWorldEntity5Decoder())
                bind(OpWorldEntity6Decoder())
                bind(OpWorldEntityTDecoder())

                bind(EventAppletFocusDecoder(GameClientProt.EVENT_APPLET_FOCUS))
                bind(EventCameraPositionDecoder())
                bind(EventKeyboardDecoder())
                bind(EventMouseScrollDecoder(GameClientProt.EVENT_MOUSE_SCROLL))
                bind(EventMouseMoveDecoder(GameClientProt.EVENT_MOUSE_MOVE))
                bind(EventNativeMouseMoveDecoder(GameClientProt.EVENT_NATIVE_MOUSE_MOVE))
                bind(EventMouseClickDecoder(GameClientProt.EVENT_MOUSE_CLICK))
                bind(EventNativeMouseClickV2Decoder())

                bind(ResumePauseButtonDecoder())
                bind(ResumePNameDialogDecoder(GameClientProt.RESUME_P_NAMEDIALOG))
                bind(ResumePStringDialogDecoder(GameClientProt.RESUME_P_STRINGDIALOG))
                bind(ResumePCountDialogDecoder(GameClientProt.RESUME_P_COUNTDIALOG))
                bind(ResumePLongDialogDecoder(GameClientProt.RESUME_P_LONGDIALOG))
                bind(ResumePObjDialogDecoder(GameClientProt.RESUME_P_OBJDIALOG))

                bind(FriendChatKickDecoder(GameClientProt.FRIENDCHAT_KICK))
                bind(FriendChatSetRankDecoder())
                bind(FriendChatJoinLeaveDecoder(GameClientProt.FRIENDCHAT_JOIN_LEAVE))

                bind(ClanChannelFullRequestDecoder(GameClientProt.CLANCHANNEL_FULL_REQUEST))
                bind(ClanSettingsFullRequestDecoder(GameClientProt.CLANSETTINGS_FULL_REQUEST))
                bind(ClanChannelKickUserDecoder(GameClientProt.CLANCHANNEL_KICKUSER))
                bind(
                    AffinedClanSettingsAddBannedFromChannelDecoder(
                        GameClientProt.AFFINEDCLANSETTINGS_ADDBANNED_FROMCHANNEL,
                    ),
                )
                bind(
                    AffinedClanSettingsSetMutedFromChannelDecoder(
                        GameClientProt.AFFINEDCLANSETTINGS_SETMUTED_FROMCHANNEL,
                    ),
                )

                bind(FriendListAddDecoder(GameClientProt.FRIENDLIST_ADD))
                bind(FriendListDelDecoder(GameClientProt.FRIENDLIST_DEL))
                bind(IgnoreListAddDecoder(GameClientProt.IGNORELIST_ADD))
                bind(IgnoreListDelDecoder(GameClientProt.IGNORELIST_DEL))

                bind(MessagePublicDecoder(GameClientProt.MESSAGE_PUBLIC, huffmanCodec))
                bind(MessagePrivateDecoder(GameClientProt.MESSAGE_PRIVATE, huffmanCodec))

                bind(MoveGameClickDecoder())
                bind(MoveMinimapClickDecoder())
                bind(ClientCheatDecoder(GameClientProt.CLIENT_CHEAT))
                bind(SetChatFilterSettingsDecoder(GameClientProt.SET_CHATFILTERSETTINGS))
                bind(SetHeadingDecoder())
                bind(ClickWorldMapDecoder())
                bind(ExitFreecamDecoder(GameClientProt.EXIT_FREECAM))
                bind(CloseModalDecoder(GameClientProt.CLOSE_MODAL))
                bind(TeleportDecoder())
                bind(BugReportDecoder())
                bind(SendSnapshotDecoder(GameClientProt.SEND_SNAPSHOT))
                bind(HiscoreRequestDecoder(GameClientProt.HISCORE_REQUEST))
                bind(IfCrmViewOpDecoder())

                bind(ConnectionTelemetryDecoder(GameClientProt.CONNECTION_TELEMETRY))
                bind(SendPingReplyDecoder())
                bind(DetectModifiedClientDecoder(GameClientProt.DETECT_MODIFIED_CLIENT))
                bind(ReflectionCheckReplyDecoder(GameClientProt.REFLECTION_CHECK_REPLY))
                bind(NoTimeoutDecoder(GameClientProt.NO_TIMEOUT))
                bind(IdleDecoder(GameClientProt.IDLE))
                bind(MapBuildCompleteDecoder(GameClientProt.MAP_BUILD_COMPLETE))
                bind(MembershipPromotionEligibilityDecoder(GameClientProt.MEMBERSHIP_PROMOTION_ELIGIBILITY))
                bind(SoundJingleEndDecoder(GameClientProt.SOUND_JINGLEEND))
                bind(WindowStatusDecoder(GameClientProt.WINDOW_STATUS))
                bind(RSevenStatusDecoder(GameClientProt.RSEVEN_STATUS))
            }
        return builder.build()
    }
}
