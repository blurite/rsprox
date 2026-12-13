package net.rsprox.protocol.v243.game.outgoing.encoder.prot

import net.rsprot.compression.HuffmanCodec
import net.rsprox.protocol.PacketEncoderRepository
import net.rsprox.protocol.game.outgoing.encoder.codec.camera.CamModeEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.camera.CamResetEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.camera.CamRotateToEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.camera.CamShakeEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.camera.CamSmoothResetEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.camera.CamTargetV2Encoder
import net.rsprox.protocol.game.outgoing.encoder.codec.camera.OculusSyncEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.clan.ClanChannelDeltaEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.clan.ClanChannelFullEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.clan.ClanSettingsDeltaEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.clan.ClanSettingsFullEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.clan.MessageClanChannelEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.clan.MessageClanChannelSystemEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.clan.VarClanDisableEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.clan.VarClanEnableEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.clan.VarClanEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.friendchat.MessageFriendChannelEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.friendchat.UpdateFriendChatChannelFullV2Encoder
import net.rsprox.protocol.game.outgoing.encoder.codec.friendchat.UpdateFriendChatChannelSingleUserEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.group.GroupFullEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.group.GroupVarEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.group.GroupVarIntEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.group.GroupVarLongEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.info.SetNpcUpdateOriginEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.interfaces.IfCloseSubEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.interfaces.IfResyncV2Encoder
import net.rsprox.protocol.game.outgoing.encoder.codec.inv.UpdateInvPartialEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.logout.LogoutEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.logout.LogoutTransferEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.logout.LogoutWithReasonEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.map.RebuildWorldEntityV2Encoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.HideLocOpsEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.HideNpcOpsEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.HideObjOpsEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.HintArrowEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.HiscoreReplyEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.MinimapToggleEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.PacketGroupStartEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.ReflectionCheckerEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.ResetAnimsEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.ResetInteractionModeEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.SendPingEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.ServerTickEndEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.SetHeatmapEnabledEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.SetInteractionModeEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.SetWebsiteTokenEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.SiteSettingsEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.UpdateUid192Encoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.client.UrlOpenEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.AccountFlagsEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.ChatFilterSettingsPrivateChatEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.MessageGameEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.RunClientScriptEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.TriggerOnDialogAbortEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.UpdateRunEnergyV2Encoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.UpdateRunWeightEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.UpdateStockMarketSlotEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.UpdateStockMarketSlotV2Encoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.UpdateTradingPostEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.misc.player.UpdateTradingPostV2Encoder
import net.rsprox.protocol.game.outgoing.encoder.codec.social.FriendListLoadedEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.social.MessagePrivateEchoEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.social.MessagePrivateEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.social.UpdateFriendListEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.social.UpdateIgnoreListEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.sound.SynthSoundEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.unknown.UnknownStringEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.varp.VarpResetEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.varp.VarpSyncEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.worldentity.SetActiveWorldV2Encoder
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamLookAtCyclesEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamLookAtV3Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamMoveToArcV3Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamMoveToCyclesV3Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamMoveToV3Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamRotateByEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamRotateToCoordinateV3Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamSkyboxEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamTargetV3Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.camera.CamUnlockEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.info.NpcInfoLargeV6Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.info.NpcInfoSmallV6Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.info.PlayerInfoV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfClearInvEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfMoveSubEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfOpenSubEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfOpenTopEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetAngleEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetAnimEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetColourEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetEventsV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetHideEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetModelV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetNpcHeadActiveEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetNpcHeadEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetObjectEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetPlayerHeadEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetPlayerModelBaseColourEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetPlayerModelBodyTypeEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetPlayerModelObjEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetPlayerModelSelfEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetPositionEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetRotateSpeedEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetScrollPosEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces.IfSetTextEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.inv.UpdateInvFullEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.inv.UpdateInvStopTransmitEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.map.RebuildRegionV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.map.ReconnectEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.map.StaticRebuildV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.misc.client.ObjUnlockResetEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.misc.client.ObjUnlockUpdateEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.misc.client.UpdateRebootTimerV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.misc.player.ChatFilterSettingsEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.misc.player.SetMapFlagV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.misc.player.SetPlayerOpEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.misc.player.UpdateStatV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.sound.AmbientSoundStartEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.sound.AmbientSoundStopEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.sound.MidiJingleEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.sound.MidiSongStopEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.sound.MidiSongV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.sound.MidiSongWithSecondaryEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.sound.MidiSwapEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.AnimSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.LocAnimSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.MapAnimSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.NpcAnimSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.NpcHeadIconSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.NpcSpotAnimSpecificV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.ObjAddSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.ObjCountSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.ObjCustomiseSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.ObjCustomiseSpecificV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.ObjDelSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.ObjEnabledOpsSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.ObjUncustomiseSpecificEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.PlayerSpotAnimSpecificV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific.ProjAnimSpecificV5Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.varp.VarpLargeEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.varp.VarpLongEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.varp.VarpSmallEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.header.UpdateZoneFullFollowsV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.header.UpdateZonePartialEnclosedV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.header.UpdateZonePartialFollowsV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.LocAddChangeV3Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.LocAddChangeV4Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.LocAnimEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.LocDelEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.MapAnimEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.MapProjAnimV5Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.ObjAddV3Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.ObjCountV2Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.ObjCustomiseEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.ObjDelV3Encoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.ObjEnabledOpsEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.ObjUncustomiseEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.ScriptedProjAddEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.ScriptedProjChangeEncoder
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.zone.payload.SoundAreaV2Encoder

internal object ServerPacketEncoderRepository {
    fun build(huffmanCodec: HuffmanCodec): PacketEncoderRepository<GameServerProt> =
        PacketEncoderRepository<GameServerProt>().apply {
            bind(CamRotateToEncoder(GameServerProt.CAM_ROTATETO))
            bind(CamRotateByEncoder())
            bind(CamRotateToCoordinateV3Encoder())
            bind(CamLookAtV3Encoder())
            bind(CamLookAtCyclesEncoder())
            bind(CamModeEncoder(GameServerProt.CAM_MODE))
            bind(CamMoveToArcV3Encoder())
            bind(CamMoveToCyclesV3Encoder())
            bind(CamMoveToV3Encoder())
            bind(CamResetEncoder(GameServerProt.CAM_RESET))
            bind(CamShakeEncoder(GameServerProt.CAM_SHAKE))
            bind(CamSmoothResetEncoder(GameServerProt.CAM_SMOOTHRESET))
            bind(CamTargetV2Encoder(GameServerProt.CAM_TARGET_V2))
            bind(CamTargetV3Encoder())
            bind(OculusSyncEncoder(GameServerProt.OCULUS_SYNC))
            bind(CamSkyboxEncoder())
            bind(CamUnlockEncoder())
            bind(ClanChannelDeltaEncoder(GameServerProt.CLANCHANNEL_DELTA))
            bind(ClanChannelFullEncoder(GameServerProt.CLANCHANNEL_FULL))
            bind(ClanSettingsDeltaEncoder(GameServerProt.CLANSETTINGS_DELTA))
            bind(ClanSettingsFullEncoder(GameServerProt.CLANSETTINGS_FULL))
            bind(MessageClanChannelEncoder(GameServerProt.MESSAGE_CLANCHANNEL, huffmanCodec))
            bind(MessageClanChannelSystemEncoder(GameServerProt.MESSAGE_CLANCHANNEL_SYSTEM, huffmanCodec))
            bind(VarClanDisableEncoder(GameServerProt.VARCLAN_DISABLE))
            bind(VarClanEnableEncoder(GameServerProt.VARCLAN_ENABLE))
            bind(VarClanEncoder(GameServerProt.VARCLAN))
            bind(GroupFullEncoder(GameServerProt.GROUP_FULL))
            bind(GroupVarEncoder(GameServerProt.GROUP_VAR))
            bind(GroupVarIntEncoder(GameServerProt.GROUP_VAR_INT))
            bind(GroupVarLongEncoder(GameServerProt.GROUP_VAR_LONG))
            bind(MessageFriendChannelEncoder(GameServerProt.MESSAGE_FRIENDCHANNEL, huffmanCodec))
            bind(UpdateFriendChatChannelFullV2Encoder(GameServerProt.UPDATE_FRIENDCHAT_CHANNEL_FULL_V2))
            bind(UpdateFriendChatChannelSingleUserEncoder(GameServerProt.UPDATE_FRIENDCHAT_CHANNEL_SINGLEUSER))
            bind(SetNpcUpdateOriginEncoder(GameServerProt.SET_NPC_UPDATE_ORIGIN))
            bind(PlayerInfoV2Encoder(huffmanCodec))
            bind(NpcInfoSmallV6Encoder())
            bind(NpcInfoLargeV6Encoder())
            bind(IfClearInvEncoder())
            bind(IfCloseSubEncoder(GameServerProt.IF_CLOSESUB))
            bind(IfResyncV2Encoder(GameServerProt.IF_RESYNC_V2))
            bind(IfMoveSubEncoder())
            bind(IfOpenSubEncoder())
            bind(IfOpenTopEncoder())
            bind(IfSetAngleEncoder())
            bind(IfSetAnimEncoder())
            bind(IfSetColourEncoder())
            bind(IfSetEventsV2Encoder())
            bind(IfSetHideEncoder())
            bind(IfSetModelV2Encoder())
            bind(IfSetNpcHeadActiveEncoder())
            bind(IfSetNpcHeadEncoder())
            bind(IfSetObjectEncoder())
            bind(IfSetPlayerHeadEncoder())
            bind(IfSetPlayerModelBaseColourEncoder())
            bind(IfSetPlayerModelBodyTypeEncoder())
            bind(IfSetPlayerModelObjEncoder())
            bind(IfSetPlayerModelSelfEncoder())
            bind(IfSetPositionEncoder())
            bind(IfSetRotateSpeedEncoder())
            bind(IfSetScrollPosEncoder())
            bind(IfSetTextEncoder())
            bind(UpdateInvFullEncoder())
            bind(UpdateInvPartialEncoder(GameServerProt.UPDATE_INV_PARTIAL))
            bind(UpdateInvStopTransmitEncoder())
            bind(LogoutEncoder(GameServerProt.LOGOUT))
            bind(LogoutTransferEncoder(GameServerProt.LOGOUT_TRANSFER))
            bind(LogoutWithReasonEncoder(GameServerProt.LOGOUT_WITHREASON))
            bind(ReconnectEncoder())
            bind(StaticRebuildV2Encoder())
            bind(RebuildRegionV2Encoder())
            bind(RebuildWorldEntityV2Encoder(GameServerProt.REBUILD_WORLDENTITY_V2))
            bind(SetHeatmapEnabledEncoder(GameServerProt.SET_HEATMAP_ENABLED))
            bind(HideLocOpsEncoder(GameServerProt.HIDELOCOPS))
            bind(HideNpcOpsEncoder(GameServerProt.HIDENPCOPS))
            bind(HideObjOpsEncoder(GameServerProt.HIDEOBJOPS))
            bind(SetInteractionModeEncoder(GameServerProt.SET_INTERACTION_MODE))
            bind(ResetInteractionModeEncoder(GameServerProt.RESET_INTERACTION_MODE))
            bind(HintArrowEncoder(GameServerProt.HINT_ARROW))
            bind(HiscoreReplyEncoder(GameServerProt.HISCORE_REPLY))
            bind(MinimapToggleEncoder(GameServerProt.MINIMAP_TOGGLE))
            bind(ReflectionCheckerEncoder(GameServerProt.REFLECTION_CHECKER))
            bind(ResetAnimsEncoder(GameServerProt.RESET_ANIMS))
            bind(SendPingEncoder(GameServerProt.SEND_PING))
            bind(ServerTickEndEncoder(GameServerProt.SERVER_TICK_END))
            bind(UpdateRebootTimerV2Encoder())
            bind(SiteSettingsEncoder(GameServerProt.SITE_SETTINGS))
            bind(SetWebsiteTokenEncoder(GameServerProt.SET_WEBSITE_TOKEN))
            bind(UpdateUid192Encoder(GameServerProt.UPDATE_UID192))
            bind(UrlOpenEncoder(GameServerProt.URL_OPEN))
            bind(PacketGroupStartEncoder(GameServerProt.PACKET_GROUP_START))
            bind(ChatFilterSettingsEncoder())
            bind(ChatFilterSettingsPrivateChatEncoder(GameServerProt.CHAT_FILTER_SETTINGS_PRIVATECHAT))
            bind(MessageGameEncoder(GameServerProt.MESSAGE_GAME))
            bind(RunClientScriptEncoder(GameServerProt.RUNCLIENTSCRIPT))
            bind(SetMapFlagV2Encoder())
            bind(SetPlayerOpEncoder())
            bind(TriggerOnDialogAbortEncoder(GameServerProt.TRIGGER_ONDIALOGABORT))
            bind(UpdateRunEnergyV2Encoder(GameServerProt.UPDATE_RUNENERGY_V2))
            bind(UpdateRunWeightEncoder(GameServerProt.UPDATE_RUNWEIGHT))
            bind(UpdateStatV2Encoder())
            bind(UpdateStockMarketSlotEncoder(GameServerProt.UPDATE_STOCKMARKET_SLOT))
            bind(UpdateStockMarketSlotV2Encoder(GameServerProt.UPDATE_STOCKMARKET_SLOT_V2))
            bind(UpdateTradingPostEncoder(GameServerProt.UPDATE_TRADINGPOST))
            bind(UpdateTradingPostV2Encoder(GameServerProt.UPDATE_TRADINGPOST_V2))
            bind(AccountFlagsEncoder(GameServerProt.ACCOUNT_FLAGS))
            bind(FriendListLoadedEncoder(GameServerProt.FRIENDLIST_LOADED))
            bind(MessagePrivateEchoEncoder(GameServerProt.MESSAGE_PRIVATE_ECHO, huffmanCodec))
            bind(MessagePrivateEncoder(GameServerProt.MESSAGE_PRIVATE, huffmanCodec))
            bind(UpdateFriendListEncoder(GameServerProt.UPDATE_FRIENDLIST))
            bind(UpdateIgnoreListEncoder(GameServerProt.UPDATE_IGNORELIST))
            bind(MidiJingleEncoder())
            bind(MidiSongV2Encoder())
            bind(MidiSongStopEncoder())
            bind(MidiSongWithSecondaryEncoder())
            bind(MidiSwapEncoder())
            bind(SynthSoundEncoder(GameServerProt.SYNTH_SOUND))
            bind(AmbientSoundStartEncoder())
            bind(AmbientSoundStopEncoder())
            bind(LocAnimSpecificEncoder())
            bind(MapAnimSpecificEncoder())
            bind(NpcAnimSpecificEncoder())
            bind(NpcHeadIconSpecificEncoder())
            bind(NpcSpotAnimSpecificV2Encoder())
            bind(AnimSpecificEncoder())
            bind(PlayerSpotAnimSpecificV2Encoder())
            bind(ProjAnimSpecificV5Encoder())
            bind(ObjAddSpecificEncoder())
            bind(ObjDelSpecificEncoder())
            bind(ObjCountSpecificEncoder())
            bind(ObjEnabledOpsSpecificEncoder())
            bind(ObjCustomiseSpecificEncoder())
            bind(ObjCustomiseSpecificV2Encoder())
            bind(ObjUncustomiseSpecificEncoder())
            bind(VarpLargeEncoder())
            bind(VarpResetEncoder(GameServerProt.VARP_RESET))
            bind(VarpSmallEncoder())
            bind(VarpLongEncoder())
            bind(VarpSyncEncoder(GameServerProt.VARP_SYNC))
            bind(ObjUnlockResetEncoder())
            bind(ObjUnlockUpdateEncoder())
            bind(SetActiveWorldV2Encoder(GameServerProt.SET_ACTIVE_WORLD_V2))
            bind(UpdateZonePartialEnclosedV2Encoder(this))
            bind(UpdateZoneFullFollowsV2Encoder())
            bind(UpdateZonePartialFollowsV2Encoder())
            bind(LocAddChangeV3Encoder())
            bind(LocAddChangeV4Encoder())
            bind(LocAnimEncoder())
            bind(LocDelEncoder())
            bind(MapAnimEncoder())
            bind(SoundAreaV2Encoder())
            bind(UnknownStringEncoder(GameServerProt.UNKNOWN_STRING))
            bind(ObjUncustomiseEncoder())
            bind(ObjCustomiseEncoder())
            bind(ScriptedProjAddEncoder())
            bind(MapProjAnimV5Encoder())
            bind(ObjAddV3Encoder())
            bind(ObjCountV2Encoder())
            bind(ObjDelV3Encoder())
            bind(ObjEnabledOpsEncoder())
            bind(ScriptedProjChangeEncoder())
        }
}
