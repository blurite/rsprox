package net.rsprox.protocol.v243.game.outgoing.decoder.prot

import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ProtRepository
import net.rsprox.cache.api.CacheProvider
import net.rsprox.protocol.MessageDecoderRepository
import net.rsprox.protocol.MessageDecoderRepositoryBuilder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamLookAtCyclesDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamLookAtV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamModeDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamMoveToArcV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamMoveToCyclesV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamMoveToV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamResetDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamRotateBy
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamRotateToCoordinateV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamRotateToDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamShakeDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamSkyboxDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamSmoothResetDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamTargetV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamTargetV4Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.CamUnlockDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.camera.OculusSyncDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.clan.ClanChannelDeltaDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.clan.ClanChannelFullDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.clan.ClanSettingsDeltaDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.clan.ClanSettingsFullDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.clan.MessageClanChannelDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.clan.MessageClanChannelSystemDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.clan.VarClanDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.clan.VarClanDisableDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.clan.VarClanEnableDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.friendchat.MessageFriendChannelDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.friendchat.UpdateFriendChatChannelFullV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.friendchat.UpdateFriendChatChannelSingleUserDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.group.GroupFullDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.group.GroupVarDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.group.GroupVarIntDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.group.GroupVarLongDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.info.NpcInfoLargeV6Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.info.NpcInfoSmallV6Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.info.PlayerInfoV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.info.SetNpcUpdateOriginDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.info.WorldEntityInfoV7Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.*
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfClearInvDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfCloseSubDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfMoveSubDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfOpenSubDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfOpenTopDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfResyncV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetAngleDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetAnimDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetColourDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetHideDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetNpcHeadActiveDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetNpcHeadDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetObjectDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetPlayerHeadDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetPlayerModelBaseColourDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetPlayerModelBodyTypeDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetPlayerModelObjDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetPlayerModelSelfDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetPositionDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetRotateSpeedDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetScrollPosDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.interfaces.IfSetTextDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.inv.UpdateInvFullDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.inv.UpdateInvPartialDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.inv.UpdateInvStopTransmitDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.logout.LogoutDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.logout.LogoutTransferDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.logout.LogoutWithReasonDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.map.RebuildRegionV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.map.RebuildWorldEntityV4Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.map.ReconnectDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.map.StaticRebuildV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.HideLocOpsDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.HideNpcOpsDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.HideObjOpsDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.HintArrowDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.HiscoreReplyDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.MinimapToggleDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.ObjUnlockResetDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.ObjUnlockUpdateDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.PacketGroupEndDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.PacketGroupStartDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.ReflectionCheckerDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.ResetAnimsDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.ResetInteractionModeDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.SendPingDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.ServerTickEndDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.SetHeatmapEnabledDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.SetInteractionModeDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.SetWebsiteTokenDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.SiteSettingsDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.UpdateRebootTimerV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.UpdateUid192Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.client.UrlOpenDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.AccountFlagsDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.ChatFilterSettingsDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.ChatFilterSettingsPrivateChatDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.MessageGameDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.RunClientScriptDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.SetMapFlagV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.SetPlayerOpDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.TriggerOnDialogAbortDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.UpdateRunEnergyV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.UpdateRunWeightDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.UpdateStatV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.UpdateStockMarketSlotV1Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.UpdateStockMarketSlotV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.UpdateTradingPostV1Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.misc.player.UpdateTradingPostV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.social.FriendListLoadedDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.social.MessagePrivateDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.social.MessagePrivateEchoDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.social.UpdateFriendListDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.social.UpdateIgnoreListDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.sound.AmbientSoundStartDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.sound.AmbientSoundStopDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.sound.MidiJingleDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.sound.MidiSongStopDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.sound.MidiSongV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.sound.MidiSongWithSecondaryDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.sound.MidiSwapDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.sound.SynthSoundDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.*
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.AnimSpecificDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.LocAnimSpecificDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.MapAnimSpecificDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.NpcAnimSpecificDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.NpcHeadIconSpecificDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.NpcSpotAnimSpecificV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.ObjAddSpecificDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.ObjCustomiseSpecificV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.PlayerSpotAnimSpecificV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.specific.ProjAnimSpecificV5Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.unknown.UnknownStringDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.varp.VarpLargeDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.varp.VarpLongDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.varp.VarpResetDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.varp.VarpSmallDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.varp.VarpSyncDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.worldentity.SetActiveWorldV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.header.UpdateZoneFullFollowsV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.header.UpdateZonePartialEnclosedV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.header.UpdateZonePartialFollowsV2Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocAddChangeV3Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocAddChangeV4Decoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocAnimDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocDelDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.LocMergeDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.MapAnimDecoder
import net.rsprox.protocol.v243.game.outgoing.decoder.codec.zone.payload.SoundAreaV2Decoder

internal object ServerMessageDecoderRepository {
    @ExperimentalStdlibApi
    fun build(
        huffmanCodec: HuffmanCodec,
        cache: CacheProvider,
    ): MessageDecoderRepository<GameServerProt> {
        val protRepository = ProtRepository.of<GameServerProt>()
        val builder =
            MessageDecoderRepositoryBuilder(
                protRepository,
            ).apply {
                bind(CamRotateToDecoder())
                bind(CamRotateBy())
                bind(CamRotateToCoordinateV3Decoder())
                bind(CamLookAtV3Decoder())
                bind(CamLookAtCyclesDecoder())
                bind(CamModeDecoder())
                bind(CamMoveToArcV3Decoder())
                bind(CamMoveToCyclesV3Decoder())
                bind(CamMoveToV3Decoder())
                bind(CamResetDecoder())
                bind(CamShakeDecoder())
                bind(CamSmoothResetDecoder())
                bind(CamTargetV3Decoder())
                bind(CamTargetV4Decoder())
                bind(OculusSyncDecoder())
                bind(CamSkyboxDecoder())
                bind(CamUnlockDecoder())

                bind(ClanChannelDeltaDecoder())
                bind(ClanChannelFullDecoder())
                bind(ClanSettingsDeltaDecoder())
                bind(ClanSettingsFullDecoder())
                bind(MessageClanChannelDecoder(huffmanCodec))
                bind(MessageClanChannelSystemDecoder(huffmanCodec))
                bind(VarClanDisableDecoder())
                bind(VarClanEnableDecoder())
                bind(VarClanDecoder())
                bind(GroupFullDecoder(cache))
                bind(GroupVarDecoder())
                bind(GroupVarIntDecoder())
                bind(GroupVarLongDecoder())

                bind(MessageFriendChannelDecoder(huffmanCodec))
                bind(UpdateFriendChatChannelFullV2Decoder())
                bind(UpdateFriendChatChannelSingleUserDecoder())

                bind(PlayerInfoV2Decoder())
                bind(NpcInfoSmallV6Decoder())
                bind(NpcInfoLargeV6Decoder())
                bind(SetNpcUpdateOriginDecoder())
                bind(WorldEntityInfoV7Decoder(huffmanCodec, cache))

                bind(IfClearInvDecoder())
                bind(IfCloseSubDecoder())
                bind(IfResyncV2Decoder())
                bind(IfMoveSubDecoder())
                bind(IfOpenSubDecoder())
                bind(IfOpenTopDecoder())
                bind(IfSetAngleDecoder())
                bind(IfSetAnimDecoder())
                bind(IfSetColourDecoder())
                bind(IfSetEventsV2Decoder())
                bind(IfSetHideDecoder())
                bind(IfSetModelV2Decoder())
                bind(IfSetNpcHeadActiveDecoder())
                bind(IfSetNpcHeadDecoder())
                bind(IfSetObjectDecoder())
                bind(IfSetPlayerHeadDecoder())
                bind(IfSetPlayerModelBaseColourDecoder())
                bind(IfSetPlayerModelBodyTypeDecoder())
                bind(IfSetPlayerModelObjDecoder())
                bind(IfSetPlayerModelSelfDecoder())
                bind(IfSetPositionDecoder())
                bind(IfSetRotateSpeedDecoder())
                bind(IfSetScrollPosDecoder())
                bind(IfSetTextDecoder())

                bind(UpdateInvFullDecoder())
                bind(UpdateInvPartialDecoder())
                bind(UpdateInvStopTransmitDecoder())

                bind(LogoutDecoder())
                bind(LogoutTransferDecoder())
                bind(LogoutWithReasonDecoder())

                bind(ReconnectDecoder())
                bind(StaticRebuildV2Decoder(huffmanCodec, cache))
                bind(RebuildRegionV2Decoder())
                bind(RebuildWorldEntityV4Decoder())

                bind(SetHeatmapEnabledDecoder())
                bind(HideLocOpsDecoder())
                bind(HideNpcOpsDecoder())
                bind(HideObjOpsDecoder())
                bind(SetInteractionModeDecoder())
                bind(ResetInteractionModeDecoder())
                bind(HintArrowDecoder())
                bind(HiscoreReplyDecoder())
                bind(MinimapToggleDecoder())
                bind(ReflectionCheckerDecoder())
                bind(ResetAnimsDecoder())
                bind(SendPingDecoder())
                bind(ServerTickEndDecoder())
                bind(UpdateRebootTimerV2Decoder())
                bind(SiteSettingsDecoder())
                bind(SetWebsiteTokenDecoder())
                bind(UpdateUid192Decoder())
                bind(UrlOpenDecoder())
                bind(PacketGroupStartDecoder())
                bind(PacketGroupEndDecoder())

                bind(ChatFilterSettingsDecoder())
                bind(ChatFilterSettingsPrivateChatDecoder())
                bind(MessageGameDecoder())
                bind(RunClientScriptDecoder())
                bind(SetMapFlagV2Decoder())
                bind(SetPlayerOpDecoder())
                bind(TriggerOnDialogAbortDecoder())
                bind(UpdateRunEnergyV2Decoder())
                bind(UpdateRunWeightDecoder())
                bind(UpdateStatV2Decoder())
                bind(UpdateStockMarketSlotV1Decoder())
                bind(UpdateStockMarketSlotV2Decoder())
                bind(UpdateTradingPostV1Decoder())
                bind(UpdateTradingPostV2Decoder())
                bind(AccountFlagsDecoder())

                bind(FriendListLoadedDecoder())
                bind(MessagePrivateEchoDecoder(huffmanCodec))
                bind(MessagePrivateDecoder(huffmanCodec))
                bind(UpdateFriendListDecoder())
                bind(UpdateIgnoreListDecoder())

                bind(MidiJingleDecoder())
                bind(MidiSongV2Decoder())
                bind(MidiSongStopDecoder())
                bind(MidiSongWithSecondaryDecoder())
                bind(MidiSwapDecoder())
                bind(SynthSoundDecoder())
                bind(AmbientSoundStartDecoder())
                bind(AmbientSoundStopDecoder())

                bind(LocAnimSpecificDecoder())
                bind(MapAnimSpecificDecoder())
                bind(NpcAnimSpecificDecoder())
                bind(NpcHeadIconSpecificDecoder())
                bind(NpcSpotAnimSpecificV2Decoder())
                bind(AnimSpecificDecoder())
                bind(PlayerSpotAnimSpecificV2Decoder())
                bind(ProjAnimSpecificV5Decoder())
                bind(ObjAddSpecificDecoder())
                bind(ObjDelSpecificDecoder())
                bind(ObjCountSpecificDecoder())
                bind(ObjEnabledOpsSpecificDecoder())
                bind(ObjCustomiseSpecificV1Decoder())
                bind(ObjCustomiseSpecificV2Decoder())
                bind(ObjUncustomiseSpecificDecoder())

                bind(VarpLargeDecoder())
                bind(VarpResetDecoder())
                bind(VarpSmallDecoder())
                bind(VarpLongDecoder())
                bind(VarpSyncDecoder())

                bind(ObjUnlockResetDecoder())
                bind(ObjUnlockUpdateDecoder())

                bind(SetActiveWorldV2Decoder())

                bind(UpdateZonePartialEnclosedV2Decoder())
                bind(UpdateZoneFullFollowsV2Decoder())
                bind(UpdateZonePartialFollowsV2Decoder())

                bind(LocAddChangeV3Decoder())
                bind(LocAddChangeV4Decoder())
                bind(LocAnimDecoder())
                bind(LocDelDecoder())
                bind(LocMergeDecoder())
                bind(MapAnimDecoder())
                bind(SoundAreaV2Decoder())

                bind(UnknownStringDecoder())
            }
        return builder.build()
    }
}
