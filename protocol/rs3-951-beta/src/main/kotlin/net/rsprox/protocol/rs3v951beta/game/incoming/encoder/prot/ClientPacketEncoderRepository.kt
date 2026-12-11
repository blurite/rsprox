package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.prot

import net.rsprot.compression.HuffmanCodec
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.PacketEncoderRepository
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.account.AddNewEmailAddressEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.account.ChangeEmailAddressEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.account.CreateLogProgressEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.account.CreateSuggestNamesEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.account.SendEmailValidationCodeEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat.ChatSetModeEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat.MessagePrivateEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat.MessagePublicEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat.MessageQuickchatPrivateEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat.MessageQuickchatPublicEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.chat.SetChatFilterSettingsEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog.AbortPDialogEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog.ResumePClanForumQfcDialogEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog.ResumePCountDialogEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog.ResumePHslDialogEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog.ResumePLongDialogEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog.ResumePNameDialogEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog.ResumePObjDialogEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.dialog.ResumePStringDialogEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.events.ClientDetailOptionsStatusEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.events.EventAppletFocusEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.events.EventKeyboardEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.events.EventMouseMoveEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.events.EventNativeMouseMoveEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.events.PluginListEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.events.SoundSongEndEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.events.TransmitVarVerifyIdEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.events.WindowStatusEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.client.MapBuildCompleteEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.client.NoTimeoutEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.client.StoreServerPermVarcsEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.client.UidPassportResendRequestEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user.ClientCheatEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user.CloseModalEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user.SendSnapshotEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user.UrlRequestEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user.WorldListFetchEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.AffinedClanSettingsAddBannedFromChannelEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.AffinedClanSettingsSetMutedFromChannelEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.ClanChannelKickUserEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.ClanJoinChatLeaveChatEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.ClanKickUserEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.FriendListAddEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.FriendListDelEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.FriendSetNotesEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.IgnoreListAddEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.social.IgnoreListDelEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.buttons.If3ButtonEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.buttons.IfButtonDEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.buttons.IfButtonTEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.buttons.IfCrmViewOpEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.buttons.IfPlayerEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.buttons.IfTextChangeEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.buttons.IfValueChange32Encoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.dialog.ResumePauseButtonEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events.Cutscene2DFinishedEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events.EventCameraPositionEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events.EventMouseClickEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events.EventNativeMouseClickEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events.GameLogEventEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events.PingStatisticsEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events.PluginEventEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events.SendPingReplyEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.locs.OpLocEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.locs.OpLocTEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user.ApCoordTEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user.BugReportEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user.ClickWorldMapEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user.FaceSquareEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user.LocSelectSubmitEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user.MoveGameClickEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user.MoveMinimapClickEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user.MoveScriptedEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.npcs.OpNpcEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.npcs.OpNpcTEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.objs.OpObjEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.objs.OpObjTEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.players.OpPlayerEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.players.OpPlayerTEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.social.FriendSetRankEncoder
import net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.social.IgnoreSetNotesEncoder

internal object ClientPacketEncoderRepository {
    fun build(
        huffmanCodec: HuffmanCodec,
        definitions: Rs3PacketDefinitions?,
    ): PacketEncoderRepository<GameClientProt> {
        return PacketEncoderRepository<GameClientProt>().apply {
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON1_V2, 1))
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON2_V2, 2))
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON3_V2, 3))
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON4_V2, 4))
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON5_V2, 5))
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON6_V2, 6))
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON7_V2, 7))
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON8_V2, 8))
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON9_V2, 9))
            bind(If3ButtonEncoder(GameClientProt.IF_BUTTON10_V2, 10))
            bind(OpNpcEncoder(GameClientProt.OPNPC1, 1))
            bind(OpNpcEncoder(GameClientProt.OPNPC2, 2))
            bind(OpNpcEncoder(GameClientProt.OPNPC3, 3))
            bind(OpNpcEncoder(GameClientProt.OPNPC4, 4))
            bind(OpNpcEncoder(GameClientProt.OPNPC5, 5))
            bind(OpNpcEncoder(GameClientProt.OPNPC6, 6))
            bind(OpLocEncoder(GameClientProt.OPLOC1, 1))
            bind(OpLocEncoder(GameClientProt.OPLOC2, 2))
            bind(OpLocEncoder(GameClientProt.OPLOC3, 3))
            bind(OpLocEncoder(GameClientProt.OPLOC4, 4))
            bind(OpLocEncoder(GameClientProt.OPLOC5, 5))
            bind(OpLocEncoder(GameClientProt.OPLOC6, 6))
            bind(OpObjEncoder(GameClientProt.OPOBJ1_V2, 1))
            bind(OpObjEncoder(GameClientProt.OPOBJ2_V2, 2))
            bind(OpObjEncoder(GameClientProt.OPOBJ3_V2, 3))
            bind(OpObjEncoder(GameClientProt.OPOBJ4_V2, 4))
            bind(OpObjEncoder(GameClientProt.OPOBJ5_V2, 5))
            bind(OpObjEncoder(GameClientProt.OPOBJ6_V2, 6))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER1, 1))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER2, 2))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER3, 3))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER4, 4))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER5, 5))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER6, 6))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER7, 7))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER8, 8))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER9, 9))
            bind(OpPlayerEncoder(GameClientProt.OPPLAYER10, 10))
            bind(EventAppletFocusEncoder(GameClientProt.EVENT_APPLET_FOCUS))
            bind(EventNativeMouseClickEncoder(GameClientProt.EVENT_NATIVE_MOUSE_CLICK))
            bind(MoveGameClickEncoder(GameClientProt.MOVE_GAMECLICK))
            bind(MoveMinimapClickEncoder(GameClientProt.MOVE_MINIMAPCLICK))
            bind(MoveScriptedEncoder(GameClientProt.MOVE_SCRIPTED))
            bind(OpNpcTEncoder(GameClientProt.OPNPCT_V2))
            bind(OpPlayerTEncoder(GameClientProt.OPPLAYERT_V2))
            bind(OpLocTEncoder(GameClientProt.OPLOCT_V2))
            bind(OpObjTEncoder(GameClientProt.OPOBJT_V2))
            bind(ApCoordTEncoder(GameClientProt.APCOORDT_V2))
            bind(IfButtonTEncoder(GameClientProt.IF_BUTTONT_V2))
            bind(IfButtonDEncoder(GameClientProt.IF_BUTTOND_V2))
            bind(EventCameraPositionEncoder(GameClientProt.EVENT_CAMERA_POSITION))
            bind(WindowStatusEncoder(GameClientProt.WINDOW_STATUS))
            bind(ResumePauseButtonEncoder(GameClientProt.RESUME_PAUSEBUTTON))
            bind(ResumePCountDialogEncoder(GameClientProt.RESUME_P_COUNTDIALOG))
            bind(ResumePLongDialogEncoder(GameClientProt.RESUME_P_LONGDIALOG))
            bind(ResumePHslDialogEncoder(GameClientProt.RESUME_P_HSLDIALOG))
            bind(ResumePObjDialogEncoder(GameClientProt.RESUME_P_OBJDIALOG))
            bind(ResumePStringDialogEncoder(GameClientProt.RESUME_P_STRINGDIALOG))
            bind(ResumePNameDialogEncoder(GameClientProt.RESUME_P_NAMEDIALOG))
            bind(ResumePClanForumQfcDialogEncoder(GameClientProt.RESUME_P_CLANFORUMQFCDIALOG))
            bind(MessagePublicEncoder(GameClientProt.MESSAGE_PUBLIC, huffmanCodec))
            bind(MessagePrivateEncoder(GameClientProt.MESSAGE_PRIVATE, huffmanCodec))
            bind(ClientCheatEncoder(GameClientProt.CLIENT_CHEAT))
            bind(ChatSetModeEncoder(GameClientProt.CHAT_SETMODE))
            bind(SetChatFilterSettingsEncoder(GameClientProt.SET_CHATFILTERSETTINGS))
            bind(CloseModalEncoder(GameClientProt.CLOSE_MODAL))
            bind(AbortPDialogEncoder(GameClientProt.ABORT_P_DIALOG))
            bind(CreateSuggestNamesEncoder(GameClientProt.CREATE_SUGGEST_NAMES))
            bind(NoTimeoutEncoder(GameClientProt.NO_TIMEOUT))
            bind(MapBuildCompleteEncoder(GameClientProt.MAP_BUILD_COMPLETE))
            bind(IfPlayerEncoder(GameClientProt.IF_PLAYER))
            bind(IgnoreListDelEncoder(GameClientProt.IGNORELIST_DEL))
            bind(FriendListAddEncoder(GameClientProt.FRIENDLIST_ADD))
            bind(ClanChannelKickUserEncoder(GameClientProt.CLANCHANNEL_KICKUSER))
            bind(ClickWorldMapEncoder(GameClientProt.CLICKWORLDMAP))
            bind(BugReportEncoder(GameClientProt.BUG_REPORT))
            bind(IfCrmViewOpEncoder(GameClientProt.IF_CRMVIEW_OP))
            bind(Cutscene2DFinishedEncoder(GameClientProt.CUTSCENE2D_FINISHED))
            bind(TransmitVarVerifyIdEncoder(GameClientProt.TRANSMITVAR_VERIFYID))
            bind(PingStatisticsEncoder(GameClientProt.PING_STATISTICS))
            bind(GameLogEventEncoder(GameClientProt.GAMELOGEVENT, definitions))
            bind(PluginListEncoder(GameClientProt.PLUGIN_LIST))
            bind(PluginEventEncoder(GameClientProt.PLUGIN_EVENT))
            bind(SendEmailValidationCodeEncoder(GameClientProt.SEND_EMAIL_VALIDATION_CODE))
            bind(FriendListDelEncoder(GameClientProt.FRIENDLIST_DEL))
            bind(ClanKickUserEncoder(GameClientProt.CLAN_KICKUSER))
            bind(AffinedClanSettingsSetMutedFromChannelEncoder(GameClientProt.AFFINEDCLANSETTINGS_SETMUTED_FROMCHANNEL))
            bind(FaceSquareEncoder(GameClientProt.FACE_SQUARE))
            bind(UrlRequestEncoder(GameClientProt.URL_REQUEST))
            bind(EventMouseClickEncoder(GameClientProt.EVENT_MOUSE_CLICK))
            bind(ClanJoinChatLeaveChatEncoder(GameClientProt.CLAN_JOINCHAT_LEAVECHAT))
            bind(CreateLogProgressEncoder(GameClientProt.CREATE_LOG_PROGRESS))
            bind(IgnoreSetNotesEncoder(GameClientProt.IGNORE_SETNOTES))
            bind(
                AffinedClanSettingsAddBannedFromChannelEncoder(
                    GameClientProt.AFFINEDCLANSETTINGS_ADDBANNED_FROMCHANNEL,
                ),
            )
            bind(FriendSetNotesEncoder(GameClientProt.FRIEND_SETNOTES))
            bind(SendPingReplyEncoder(GameClientProt.SEND_PING_REPLY))
            bind(FriendSetRankEncoder(GameClientProt.FRIEND_SETRANK))
            bind(WorldListFetchEncoder(GameClientProt.WORLDLIST_FETCH))
            bind(SoundSongEndEncoder(GameClientProt.SOUND_SONGEND))
            bind(IgnoreListAddEncoder(GameClientProt.IGNORELIST_ADD))
            bind(IfTextChangeEncoder(GameClientProt.IF_TEXT_CHANGE))
            bind(IfValueChange32Encoder(GameClientProt.IF_VALUE_CHANGE_32))
            bind(LocSelectSubmitEncoder(GameClientProt.LOCSELECT_SUBMIT))
            bind(EventKeyboardEncoder(GameClientProt.EVENT_KEYBOARD))
            bind(EventMouseMoveEncoder(GameClientProt.EVENT_MOUSE_MOVE))
            bind(EventNativeMouseMoveEncoder(GameClientProt.EVENT_NATIVE_MOUSE_MOVE))
            bind(SendSnapshotEncoder(GameClientProt.SEND_SNAPSHOT))
            bind(AddNewEmailAddressEncoder(GameClientProt.ADD_NEW_EMAIL_ADDRESS))
            bind(ChangeEmailAddressEncoder(GameClientProt.CHANGE_EMAIL_ADDRESS))
            bind(UidPassportResendRequestEncoder(GameClientProt.UID_PASSPORT_RESEND_REQUEST))
            bind(MessageQuickchatPublicEncoder(GameClientProt.MESSAGE_QUICKCHAT_PUBLIC, definitions))
            bind(MessageQuickchatPrivateEncoder(GameClientProt.MESSAGE_QUICKCHAT_PRIVATE, definitions))
            bind(StoreServerPermVarcsEncoder(GameClientProt.STORE_SERVERPERM_VARCS, definitions))
            bind(ClientDetailOptionsStatusEncoder(GameClientProt.CLIENT_DETAILOPTIONS_STATUS))
        }
    }
}
