package net.rsprox.protocol.v237.game.incoming.decoder.prot

import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ProtRepository
import net.rsprox.protocol.MessageDecoderRepository
import net.rsprox.protocol.MessageDecoderRepositoryBuilder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.buttons.*
import net.rsprox.protocol.v237.game.incoming.decoder.codec.clan.AffinedClanSettingsAddBannedFromChannelDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.clan.AffinedClanSettingsSetMutedFromChannelDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.clan.ClanChannelFullRequestDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.clan.ClanChannelKickUserDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.clan.ClanSettingsFullRequestDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.events.*
import net.rsprox.protocol.v237.game.incoming.decoder.codec.friendchat.FriendChatJoinLeaveDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.friendchat.FriendChatKickDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.friendchat.FriendChatSetRankDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.ExamineLocDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc1V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc1V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc2V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc2V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc3V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc3V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc4V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc4V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc5V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLoc5V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.locs.OpLocTV1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.messaging.MessagePrivateDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.messaging.MessagePublicDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.client.*
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.client.ReflectionCheckReplyDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.BugReportDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.ClickWorldMapDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.ClientCheatDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.CloseModalDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.ExitFreecamDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.HiscoreRequestDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.IfCrmViewOpDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.MoveGameClickDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.MoveMinimapClickDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.SendSnapshotDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.SetChatFilterSettingsDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.SetHeadingDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.misc.user.TeleportDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc1V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc1V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc2V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc2V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc3V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc3V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc4V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc4V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc5V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc5V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpc6Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.npcs.OpNpcTDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.ExamineObjV2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj1V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj1V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj2V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj2V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj3V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj3V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj4V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj4V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj5V1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObj5V2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.objs.OpObjTDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer1Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer2Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer3Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer4Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer5Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer6Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer7Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayer8Decoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.players.OpPlayerTDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.resumed.ResumePCountDialogDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.resumed.ResumePLongDialogDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.resumed.ResumePNameDialogDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.resumed.ResumePObjDialogDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.resumed.ResumePStringDialogDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.resumed.ResumePauseButtonDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.social.FriendListAddDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.social.FriendListDelDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.social.IgnoreListAddDecoder
import net.rsprox.protocol.v237.game.incoming.decoder.codec.social.IgnoreListDelDecoder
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
                bind(If1ButtonDecoder())
                bind(IfButtonXDecoder())
                bind(IfSubOpDecoder())
                bind(IfButtonDDecoder())
                bind(IfButtonTDecoder())
                bind(IfScriptTriggerDecoder())

                bind(OpNpc1V1Decoder())
                bind(OpNpc2V1Decoder())
                bind(OpNpc3V1Decoder())
                bind(OpNpc4V1Decoder())
                bind(OpNpc5V1Decoder())
                bind(OpNpc1V2Decoder())
                bind(OpNpc2V2Decoder())
                bind(OpNpc3V2Decoder())
                bind(OpNpc4V2Decoder())
                bind(OpNpc5V2Decoder())
                bind(OpNpc6Decoder())
                bind(OpNpcTDecoder())

                bind(OpLoc1V1Decoder())
                bind(OpLoc2V1Decoder())
                bind(OpLoc3V1Decoder())
                bind(OpLoc4V1Decoder())
                bind(OpLoc5V1Decoder())
                bind(OpLoc1V2Decoder())
                bind(OpLoc2V2Decoder())
                bind(OpLoc3V2Decoder())
                bind(OpLoc4V2Decoder())
                bind(OpLoc5V2Decoder())
                bind(ExamineLocDecoder())
                bind(OpLocTV1Decoder())

                bind(OpObj1V1Decoder())
                bind(OpObj2V1Decoder())
                bind(OpObj3V1Decoder())
                bind(OpObj4V1Decoder())
                bind(OpObj5V1Decoder())
                bind(OpObj1V2Decoder())
                bind(OpObj2V2Decoder())
                bind(OpObj3V2Decoder())
                bind(OpObj4V2Decoder())
                bind(OpObj5V2Decoder())
                bind(ExamineObjV2Decoder())
                bind(OpObjTDecoder())

                bind(OpPlayer1Decoder())
                bind(OpPlayer2Decoder())
                bind(OpPlayer3Decoder())
                bind(OpPlayer4Decoder())
                bind(OpPlayer5Decoder())
                bind(OpPlayer6Decoder())
                bind(OpPlayer7Decoder())
                bind(OpPlayer8Decoder())
                bind(OpPlayerTDecoder())

                bind(OpWorldEntity1Decoder())
                bind(OpWorldEntity2Decoder())
                bind(OpWorldEntity3Decoder())
                bind(OpWorldEntity4Decoder())
                bind(OpWorldEntity5Decoder())
                bind(OpWorldEntity6Decoder())
                bind(OpWorldEntityTDecoder())

                bind(EventAppletFocusDecoder())
                bind(EventCameraPositionDecoder())
                bind(EventKeyboardDecoder())
                bind(EventMouseScrollDecoder())
                bind(EventMouseMoveDecoder())
                bind(EventNativeMouseMoveDecoder())
                bind(EventMouseClickV1Decoder())
                bind(EventMouseClickV2Decoder())

                bind(ResumePauseButtonDecoder())
                bind(ResumePNameDialogDecoder())
                bind(ResumePStringDialogDecoder())
                bind(ResumePCountDialogDecoder())
                bind(ResumePLongDialogDecoder())
                bind(ResumePObjDialogDecoder())

                bind(FriendChatKickDecoder())
                bind(FriendChatSetRankDecoder())
                bind(FriendChatJoinLeaveDecoder())

                bind(ClanChannelFullRequestDecoder())
                bind(ClanSettingsFullRequestDecoder())
                bind(ClanChannelKickUserDecoder())
                bind(AffinedClanSettingsAddBannedFromChannelDecoder())
                bind(AffinedClanSettingsSetMutedFromChannelDecoder())

                bind(FriendListAddDecoder())
                bind(FriendListDelDecoder())
                bind(IgnoreListAddDecoder())
                bind(IgnoreListDelDecoder())

                bind(MessagePublicDecoder(huffmanCodec))
                bind(MessagePrivateDecoder(huffmanCodec))

                bind(MoveGameClickDecoder())
                bind(MoveMinimapClickDecoder())
                bind(ClientCheatDecoder())
                bind(SetChatFilterSettingsDecoder())
                bind(SetHeadingDecoder())
                bind(ClickWorldMapDecoder())
                bind(ExitFreecamDecoder())
                bind(CloseModalDecoder())
                bind(TeleportDecoder())
                bind(BugReportDecoder())
                bind(SendSnapshotDecoder())
                bind(HiscoreRequestDecoder())
                bind(IfCrmViewOpDecoder())

                bind(ConnectionTelemetryDecoder())
                bind(SendPingReplyDecoder())
                bind(DetectModifiedClientDecoder())
                bind(ReflectionCheckReplyDecoder())
                bind(NoTimeoutDecoder())
                bind(IdleDecoder())
                bind(MapBuildCompleteDecoder())
                bind(MembershipPromotionEligibilityDecoder())
                bind(SoundJingleEndDecoder())
                bind(WindowStatusDecoder())
                bind(RSevenStatusDecoder())
            }
        return builder.build()
    }
}
