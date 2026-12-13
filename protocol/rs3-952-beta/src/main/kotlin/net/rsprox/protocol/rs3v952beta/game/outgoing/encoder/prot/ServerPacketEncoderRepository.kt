package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.prot

import net.rsprot.compression.HuffmanCodec
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.PacketEncoderRepository
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account.CreateAccountReplyEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account.CreateCheckEmailReplyEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account.CreateCheckNameReplyEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account.CreateSuggestNameErrorEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account.FriendlistLoadedEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account.UpdateDobEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.camera.Cam2EnableEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.camera.CamResetEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.camera.CamSmoothResetEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.camera.CameraUpdateEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.clan.ClanChannelDeltaEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.clan.ClanChannelFullEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.clan.ClanSettingsDeltaEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.clan.ClanSettingsFullEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.debug.DbFilterDebugEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.group.PlayerGroupDeltaEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.group.PlayerGroupFullEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.group.PlayerGroupVarpsEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.inv.UpdateInvFullEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.inv.UpdateInvPartialEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.map.EnvironmentOverrideEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.ConsoleFeedbackEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.DebugServerTriggersEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.DoCheatEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.ExecuteClientCheatEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.HintTrailEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.Js5ReloadEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.LogoutEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.LogoutFullEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.MinimapToggleEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.NoTimeoutEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.ResetAnimsEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.SendPingEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.SiteSettingsEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.StoreResetEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.StoreServerpermVarcsAckEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.SyncClockEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.TickEndEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.TriggerOnDialogAbortEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.UpdateRebootTimerEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client.UpdateUid192Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player.ChatFilterSettingsPrivateChatEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player.ClearPlayerSnapshotEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player.LastLoginInfoEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player.SetMoveActionEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player.UpdateRunEnergyEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.player.UpdateRunWeightEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.selection.LocSelectClearEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessageClanchannelEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessageClanchannelSystemEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessageFriendchannelEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessagePlayerGroupEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessagePrivateEchoEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessagePrivateEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessagePublicEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessageQuickchatClanchannelEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessageQuickchatFriendchatEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessageQuickchatPlayerGroupEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessageQuickchatPrivateEchoEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.MessageQuickchatPrivateEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.UpdateFriendchatChannelFullEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.UpdateFriendchatChannelSingleUserEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.UpdateFriendlistEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social.UpdateIgnorelistEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.MidiSongStopEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.SoundMixbussAddEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.SoundMixbussSetLevelEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.SoundStopEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.SynthSoundEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.VorbisPreloadSoundGroupEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.VorbisPreloadSoundsEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.VorbisSoundEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.VorbisSoundGroupEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.VorbisSoundGroupStartEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.VorbisSoundGroupStopEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.VorbisSpeechSoundEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound.VorbisSpeechStopEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.telemetry.TelemetryGridFullEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.telemetry.TelemetryGridValuesDeltaEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.varc.ResetClientVarcacheEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.varclan.VarclanDisableEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.varclan.VarclanEnableEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.varclan.VarclanEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.LocPrefetchEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapAnimV1Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapAnimV2Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapProjAnimEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapProjAnimHalfsqEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapProjAnimHalfsqV2Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.MapProjAnimV2Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.SoundAreaV1Encoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload.TextCoordEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.account.CreateSuggestNameReplyEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.appearance.LobbyAppearanceEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.appearance.PlayerSnapshotEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.camera.CamForceAngleEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.camera.CamLookAtEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.camera.CamMoveToEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.camera.CamRemoveRoofEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.camera.CamShakeEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.info.npcinfo.NpcInfoEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.info.playerinfo.PlayerInfoEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfCloseSubEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfMoveSubEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfOpenSubActiveLocEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfOpenSubActiveNpcEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfOpenSubActiveObjEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfOpenSubActivePlayerEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfOpenSubEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfOpenTopEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetAngleEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetAnimEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetClickMaskEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetColourEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetEventsEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetGraphicEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetHideEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetHttpImageEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetModelEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetNpcHeadEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetObjectEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetObjectLongV2Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetPlayerHeadEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetPlayerHeadIgnoreWornEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetPlayerHeadOtherEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetPlayerHeadSnapshotEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetPlayerModelOtherEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetPlayerModelSelfEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetPlayerModelSnapshotEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetPositionEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetRecolEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetRetexEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetScrollPosEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetTargetParamEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetTextAntiMacroEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetTextEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces.IfSetTextFontEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.inv.UpdateInvStopTransmitEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.RebuildNormalEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.RebuildRegionEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.ReconnectEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting.PointLightAttenuationFalloffEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting.PointLightColourEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting.PointLightEnabledEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting.PointLightExtendAboveEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting.PointLightExtendBelowEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting.PointLightIntensityScaleEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.map.lighting.PointLightShadowEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client.ChangeLobbyEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client.Cutscene2dPlayEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client.HintArrowEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client.LogoutTransferEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client.SetDrawOrderEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client.ShowFaceHereEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client.Unnamed1Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client.Unnamed2Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.ChatFilterSettingsEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.JcoinsUpdateEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.LoyaltyUpdateEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.MessageGameEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.RunClientScriptEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.SetMapFlagEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.SetNpcAttackPriorityEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.SetPlayerAttackPriorityEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.SetPlayerOpEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.SetTargetEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.UpdateStatEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player.UpdateStockmarketSlotV2Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.selection.LocSelectAddEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.selection.LocSelectConfigureEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.selection.SetLocOpOverrideEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.social.SocialNetworkLogoutEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.social.UrlOpenEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.sound.MidiJingleEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.sound.MidiSongEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.sound.SongPreloadEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific.LocAnimSpecificEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific.NpcAnimSpecificEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific.NpcHeadiconSpecificEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific.NpcSaySpecificEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific.PlayerAnimSpecificEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific.ProjAnimSpecificEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific.ProjAnimSpecificV2Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific.SpotanimSpecificEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific.SpotanimSpecificV2Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryClearGridValueEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryGridAddColumnEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryGridAddGroupEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryGridAddRowEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryGridMoveColumnEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryGridMoveRowEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryGridRemoveColumnEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryGridRemoveGroupEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryGridRemoveRowEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry.TelemetryGridSetRowPinnedEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varbit.VarbitEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varbit.VarbitLargeEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varbit.VarbitSmallEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc.VarcBitEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc.VarcBitLargeEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc.VarcBitSmallEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc.VarcLargeEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc.VarcLongEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc.VarcSmallEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc.VarcStrLargeEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc.VarcStrSmallEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varp.VarpLargeEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varp.VarpLongEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varp.VarpSmallEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.world.WorldlistFetchReplyEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.header.UpdateZoneFullFollowsEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.header.UpdateZonePartialEnclosedEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.header.UpdateZonePartialFollowsEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.LocAddChangeEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.LocAnimEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.LocCustomiseEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.LocDelEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.MidiSongLocationEncoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjAddV2Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjAddV3Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjCountV2Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjCountV3Encoder
import net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload.ObjDelEncoder

internal object ServerPacketEncoderRepository {
    fun build(
        huffmanCodec: HuffmanCodec,
        definitions: Rs3PacketDefinitions?,
    ): PacketEncoderRepository<GameServerProt> {
        return PacketEncoderRepository<GameServerProt>().apply {
            bind(ChatFilterSettingsPrivateChatEncoder(GameServerProt.CHAT_FILTER_SETTINGS_PRIVATECHAT))
            bind(UpdateUid192Encoder(GameServerProt.UPDATE_UID192))
            bind(SiteSettingsEncoder(GameServerProt.UPDATE_SITESETTINGS))
            bind(Cutscene2dPlayEncoder(GameServerProt.CUTSCENE2D_PLAY))
            bind(CamShakeEncoder(GameServerProt.CAM_SHAKE))
            bind(CamLookAtEncoder(GameServerProt.CAM_LOOKAT))
            bind(SoundMixbussSetLevelEncoder(GameServerProt.SOUND_MIXBUSS_SETLEVEL))
            bind(CamMoveToEncoder(GameServerProt.CAM_MOVETO))
            bind(TriggerOnDialogAbortEncoder(GameServerProt.TRIGGER_ONDIALOGABORT))
            bind(CamSmoothResetEncoder(GameServerProt.CAM_SMOOTHRESET))
            bind(CamForceAngleEncoder(GameServerProt.CAM_FORCEANGLE))
            bind(FriendlistLoadedEncoder(GameServerProt.FRIENDLIST_LOADED))
            bind(MidiJingleEncoder(GameServerProt.MIDI_JINGLE))
            bind(MidiSongEncoder(GameServerProt.MIDI_SONG))
            bind(MidiSongStopEncoder(GameServerProt.MIDI_SONG_STOP))
            bind(SongPreloadEncoder(GameServerProt.SONG_PRELOAD))
            bind(SoundMixbussAddEncoder(GameServerProt.SOUND_MIXBUSS_ADD))
            bind(VorbisPreloadSoundGroupEncoder(GameServerProt.VORBIS_PRELOAD_SOUND_GROUP))
            bind(VorbisPreloadSoundsEncoder(GameServerProt.VORBIS_PRELOAD_SOUNDS))
            bind(VorbisSoundGroupEncoder(GameServerProt.VORBIS_SOUND_GROUP))
            bind(VorbisSoundGroupStartEncoder(GameServerProt.VORBIS_SOUND_GROUP_START))
            bind(VorbisSoundGroupStopEncoder(GameServerProt.VORBIS_SOUND_GROUP_STOP))
            bind(VorbisSpeechSoundEncoder(GameServerProt.VORBIS_SPEECH_SOUND))
            bind(VorbisSpeechStopEncoder(GameServerProt.VORBIS_SPEECH_STOP))
            bind(ObjAddV3Encoder(GameServerProt.OBJ_ADD_V3))
            bind(ObjCountV2Encoder(GameServerProt.OBJ_COUNT_V2))
            bind(ObjDelEncoder(GameServerProt.OBJ_DEL_V2))
            bind(LocPrefetchEncoder(GameServerProt.LOC_PREFETCH))
            bind(LocAnimEncoder(GameServerProt.LOC_ANIM))
            bind(LocAddChangeEncoder(GameServerProt.LOC_ADD_CHANGE))
            bind(LocCustomiseEncoder(GameServerProt.LOC_CUSTOMISE))
            bind(LocDelEncoder(GameServerProt.LOC_DEL))
            bind(MapAnimV1Encoder(GameServerProt.MAP_ANIM_V1))
            bind(MapAnimV2Encoder(GameServerProt.MAP_ANIM_V2))
            bind(MapProjAnimEncoder(GameServerProt.MAP_PROJANIM))
            bind(MapProjAnimV2Encoder(GameServerProt.MAP_PROJANIM_V2))
            bind(MapProjAnimHalfsqEncoder(GameServerProt.MAP_PROJANIM_HALFSQ))
            bind(MapProjAnimHalfsqV2Encoder(GameServerProt.MAP_PROJANIM_HALFSQ_V2))
            bind(SoundAreaV1Encoder(GameServerProt.SOUND_AREA_V1))
            bind(ObjCountV3Encoder(GameServerProt.OBJ_COUNT_V3))
            bind(UpdateZonePartialEnclosedEncoder(GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED))
            bind(UpdateZonePartialFollowsEncoder(GameServerProt.UPDATE_ZONE_PARTIAL_FOLLOWS))
            bind(SetPlayerAttackPriorityEncoder(GameServerProt.SET_PLAYER_ATTACK_PRIORITY))
            bind(SetNpcAttackPriorityEncoder(GameServerProt.SET_NPC_ATTACK_PRIORITY))
            bind(SetTargetEncoder(GameServerProt.SET_TARGET))
            bind(UpdateRunEnergyEncoder(GameServerProt.UPDATE_RUNENERGY))
            bind(UpdateRunWeightEncoder(GameServerProt.UPDATE_RUNWEIGHT))
            bind(ChatFilterSettingsEncoder(GameServerProt.CHAT_FILTER_SETTINGS))
            bind(UpdateRebootTimerEncoder(GameServerProt.UPDATE_REBOOT_TIMER))
            bind(CamResetEncoder(GameServerProt.CAM_RESET))
            bind(Cam2EnableEncoder(GameServerProt.CAM2_ENABLE))
            bind(MinimapToggleEncoder(GameServerProt.MINIMAP_TOGGLE))
            bind(SetDrawOrderEncoder(GameServerProt.SETDRAWORDER))
            bind(ShowFaceHereEncoder(GameServerProt.SHOW_FACE_HERE))
            bind(IfSetPlayerHeadSnapshotEncoder(GameServerProt.IF_SETPLAYERHEAD_SNAPSHOT))
            bind(IfSetPlayerModelSnapshotEncoder(GameServerProt.IF_SETPLAYERMODEL_SNAPSHOT))
            bind(IfSetPlayerHeadIgnoreWornEncoder(GameServerProt.IF_SETPLAYERHEAD_IGNOREWORN))
            bind(IfSetPlayerHeadOtherEncoder(GameServerProt.IF_SETPLAYERHEAD_OTHER))
            bind(IfSetPlayerHeadEncoder(GameServerProt.IF_SETPLAYERHEAD))
            bind(IfSetNpcHeadEncoder(GameServerProt.IF_SETNPCHEAD))
            bind(IfSetModelEncoder(GameServerProt.IF_SETMODEL))
            bind(IfSetPlayerModelSelfEncoder(GameServerProt.IF_SETPLAYERMODEL_SELF))
            bind(IfSetPlayerModelOtherEncoder(GameServerProt.IF_SETPLAYERMODEL_OTHER))
            bind(IfSetAngleEncoder(GameServerProt.IF_SETANGLE))
            bind(IfSetTextAntiMacroEncoder(GameServerProt.IF_SETTEXTANTIMACRO))
            bind(IfSetClickMaskEncoder(GameServerProt.IF_SETCLICKMASK))
            bind(IfSetColourEncoder(GameServerProt.IF_SETCOLOUR))
            bind(IfSetTextFontEncoder(GameServerProt.IF_SETTEXTFONT))
            bind(IfSetAnimEncoder(GameServerProt.IF_SETANIM))
            bind(IfSetGraphicEncoder(GameServerProt.IF_SETGRAPHIC))
            bind(IfSetHideEncoder(GameServerProt.IF_SETHIDE))
            bind(IfSetScrollPosEncoder(GameServerProt.IF_SETSCROLLPOS))
            bind(IfSetPositionEncoder(GameServerProt.IF_SETPOSITION))
            bind(IfSetEventsEncoder(GameServerProt.IF_SETEVENTS))
            bind(IfSetTargetParamEncoder(GameServerProt.IF_SETTARGETPARAM))
            bind(IfSetRecolEncoder(GameServerProt.IF_SETRECOL))
            bind(IfSetRetexEncoder(GameServerProt.IF_SETRETEX))
            bind(VarpSmallEncoder(GameServerProt.VARP_SMALL))
            bind(VarpLargeEncoder(GameServerProt.VARP_LARGE))
            bind(VarpLongEncoder(GameServerProt.VARP_LONG))
            bind(VarcSmallEncoder(GameServerProt.CLIENT_SETVARC_SMALL))
            bind(VarcLargeEncoder(GameServerProt.CLIENT_SETVARC_LARGE))
            bind(VarcLongEncoder(GameServerProt.CLIENT_SETVARC_LONG))
            bind(VarbitSmallEncoder(GameServerProt.VARBIT_SMALL))
            bind(VarbitLargeEncoder(GameServerProt.VARBIT_LARGE))
            bind(VarcBitSmallEncoder(GameServerProt.CLIENT_SETVARCBIT_SMALL))
            bind(VarcBitLargeEncoder(GameServerProt.CLIENT_SETVARCBIT_LARGE))
            bind(UpdateDobEncoder(GameServerProt.UPDATE_DOB))
            bind(CreateSuggestNameErrorEncoder(GameServerProt.CREATE_SUGGEST_NAME_ERROR))
            bind(CreateCheckNameReplyEncoder(GameServerProt.CREATE_CHECK_NAME_REPLY))
            bind(CreateCheckEmailReplyEncoder(GameServerProt.CREATE_CHECK_EMAIL_REPLY))
            bind(CreateAccountReplyEncoder(GameServerProt.CREATE_ACCOUNT_REPLY))
            bind(VarclanEnableEncoder(GameServerProt.VARCLAN_ENABLE))
            bind(VarclanDisableEncoder(GameServerProt.VARCLAN_DISABLE))
            bind(LogoutEncoder(GameServerProt.LOGOUT))
            bind(LogoutFullEncoder(GameServerProt.LOGOUT_FULL))
            bind(LoyaltyUpdateEncoder(GameServerProt.LOYALTY_UPDATE))
            bind(LastLoginInfoEncoder(GameServerProt.LAST_LOGIN_INFO))
            bind(JcoinsUpdateEncoder(GameServerProt.JCOINS_UPDATE))
            bind(SyncClockEncoder(GameServerProt.SYNC_CLOCK))
            bind(StoreServerpermVarcsAckEncoder(GameServerProt.STORE_SERVERPERM_VARCS_ACK))
            bind(StoreResetEncoder(GameServerProt.STORE_RESET))
            bind(CamRemoveRoofEncoder(GameServerProt.CAM_REMOVEROOF))
            bind(UpdateInvStopTransmitEncoder(GameServerProt.UPDATE_INV_STOP_TRANSMIT))
            bind(ResetClientVarcacheEncoder(GameServerProt.RESET_CLIENT_VARCACHE))
            bind(SetMapFlagEncoder(GameServerProt.SET_MAP_FLAG))
            bind(ResetAnimsEncoder(GameServerProt.RESET_ANIMS))
            bind(SetMoveActionEncoder(GameServerProt.SET_MOVEACTION))
            bind(TelemetryClearGridValueEncoder(GameServerProt.TELEMETRY_CLEAR_GRID_VALUE))
            bind(TelemetryGridMoveColumnEncoder(GameServerProt.TELEMETRY_GRID_MOVE_COLUMN))
            bind(TelemetryGridMoveRowEncoder(GameServerProt.TELEMETRY_GRID_MOVE_ROW))
            bind(TelemetryGridSetRowPinnedEncoder(GameServerProt.TELEMETRY_GRID_SET_ROW_PINNED))
            bind(TelemetryGridAddColumnEncoder(GameServerProt.TELEMETRY_GRID_ADD_COLUMN))
            bind(TelemetryGridAddGroupEncoder(GameServerProt.TELEMETRY_GRID_ADD_GROUP))
            bind(TelemetryGridAddRowEncoder(GameServerProt.TELEMETRY_GRID_ADD_ROW))
            bind(TelemetryGridRemoveColumnEncoder(GameServerProt.TELEMETRY_GRID_REMOVE_COLUMN))
            bind(TelemetryGridRemoveGroupEncoder(GameServerProt.TELEMETRY_GRID_REMOVE_GROUP))
            bind(TelemetryGridRemoveRowEncoder(GameServerProt.TELEMETRY_GRID_REMOVE_ROW))
            bind(TelemetryGridValuesDeltaEncoder(GameServerProt.TELEMETRY_GRID_VALUES_DELTA))
            bind(TelemetryGridFullEncoder(GameServerProt.TELEMETRY_GRID_FULL))
            bind(SetPlayerOpEncoder(GameServerProt.SET_PLAYER_OP))
            bind(SetLocOpOverrideEncoder(GameServerProt.SET_LOC_OP_OVERRIDE))
            bind(IfSetTextEncoder(GameServerProt.IF_SETTEXT))
            bind(VarcStrSmallEncoder(GameServerProt.CLIENT_SETVARCSTR_SMALL))
            bind(VarcStrLargeEncoder(GameServerProt.CLIENT_SETVARCSTR_LARGE))
            bind(CreateSuggestNameReplyEncoder(GameServerProt.CREATE_SUGGEST_NAME_REPLY))
            bind(ChangeLobbyEncoder(GameServerProt.CHANGE_LOBBY))
            bind(LogoutTransferEncoder(GameServerProt.LOGOUT_TRANSFER))
            bind(NpcSaySpecificEncoder(GameServerProt.NPC_SAY_SPECIFIC))
            bind(NpcAnimSpecificEncoder(GameServerProt.NPC_ANIM_SPECIFIC))
            bind(IfCloseSubEncoder(GameServerProt.IF_CLOSESUB))
            bind(IfSetObjectEncoder(GameServerProt.IF_SETOBJECT_V2))
            bind(IfMoveSubEncoder(GameServerProt.IF_MOVESUB))
            bind(VarbitEncoder(GameServerProt.VARBIT))
            bind(VarcBitEncoder(GameServerProt.CLIENT_SETVARCBIT))
            bind(IfSetHttpImageEncoder(GameServerProt.IF_SET_HTTP_IMAGE))
            bind(NpcHeadiconSpecificEncoder(GameServerProt.NPC_HEADICON_SPECIFIC))
            bind(IfSetObjectLongV2Encoder(GameServerProt.IF_SETOBJECT_LONG_V2))
            bind(PlayerAnimSpecificEncoder(GameServerProt.PLAYER_ANIM_SPECIFIC))
            bind(IfOpenTopEncoder(GameServerProt.IF_OPENTOP))
            bind(IfOpenSubEncoder(GameServerProt.IF_OPENSUB))
            bind(IfOpenSubActiveNpcEncoder(GameServerProt.IF_OPENSUB_ACTIVE_NPC))
            bind(IfOpenSubActivePlayerEncoder(GameServerProt.IF_OPENSUB_ACTIVE_PLAYER))
            bind(IfOpenSubActiveObjEncoder(GameServerProt.IF_OPENSUB_ACTIVE_OBJ_V2))
            bind(PointLightExtendAboveEncoder(GameServerProt.POINTLIGHT_EXTEND_ABOVE))
            bind(PointLightExtendBelowEncoder(GameServerProt.POINTLIGHT_EXTEND_BELOW))
            bind(PointLightAttenuationFalloffEncoder(GameServerProt.POINTLIGHT_ATTENUATION_FALLOFF))
            bind(PointLightIntensityScaleEncoder(GameServerProt.POINTLIGHT_INTENSITYSCALE))
            bind(PointLightColourEncoder(GameServerProt.POINTLIGHT_COLOUR))
            bind(PointLightEnabledEncoder(GameServerProt.POINTLIGHT_ENABLED))
            bind(PointLightShadowEncoder(GameServerProt.POINTLIGHT_SHADOW))
            bind(ClearPlayerSnapshotEncoder(GameServerProt.CLEAR_PLAYER_SNAPSHOT))
            bind(ProjAnimSpecificEncoder(GameServerProt.PROJANIM_SPECIFIC))
            bind(ProjAnimSpecificV2Encoder(GameServerProt.PROJANIM_SPECIFIC_V2))
            bind(MidiSongLocationEncoder(GameServerProt.MIDI_SONG_LOCATION))
            bind(SpotanimSpecificEncoder(GameServerProt.SPOTANIM_SPECIFIC))
            bind(SpotanimSpecificV2Encoder(GameServerProt.SPOTANIM_SPECIFIC_V2))
            bind(DebugServerTriggersEncoder(GameServerProt.DEBUG_SERVER_TRIGGERS))
            bind(LocSelectClearEncoder(GameServerProt.LOCSELECT_CLEAR))
            bind(MessagePrivateEchoEncoder(GameServerProt.MESSAGE_PRIVATE_ECHO, huffmanCodec))
            bind(MessageQuickchatPrivateEchoEncoder(GameServerProt.MESSAGE_QUICKCHAT_PRIVATE_ECHO, definitions))
            bind(Unnamed1Encoder(GameServerProt.UNNAMED_1))
            bind(Unnamed2Encoder(GameServerProt.UNNAMED_2))
            bind(Js5ReloadEncoder(GameServerProt.JS5_RELOAD))
            bind(IfOpenSubActiveLocEncoder(GameServerProt.IF_OPENSUB_ACTIVE_LOC))
            bind(MessagePrivateEncoder(GameServerProt.MESSAGE_PRIVATE, huffmanCodec))
            bind(MessageQuickchatPrivateEncoder(GameServerProt.MESSAGE_QUICKCHAT_PRIVATE, definitions))
            bind(MessagePlayerGroupEncoder(GameServerProt.MESSAGE_PLAYER_GROUP, huffmanCodec))
            bind(MessageFriendchannelEncoder(GameServerProt.MESSAGE_FRIENDCHANNEL, huffmanCodec))
            bind(SendPingEncoder(GameServerProt.SEND_PING))
            bind(MessageQuickchatFriendchatEncoder(GameServerProt.MESSAGE_QUICKCHAT_FRIENDCHAT, definitions))
            bind(MessageQuickchatPlayerGroupEncoder(GameServerProt.MESSAGE_QUICKCHAT_PLAYER_GROUP, definitions))
            bind(MessageQuickchatClanchannelEncoder(GameServerProt.MESSAGE_QUICKCHAT_CLANCHANNEL, definitions))
            bind(MessageClanchannelEncoder(GameServerProt.MESSAGE_CLANCHANNEL, huffmanCodec))
            bind(MessageClanchannelSystemEncoder(GameServerProt.MESSAGE_CLANCHANNEL_SYSTEM, huffmanCodec))
            bind(UpdateZoneFullFollowsEncoder(GameServerProt.UPDATE_ZONE_FULL_FOLLOWS))
            bind(UpdateInvFullEncoder(GameServerProt.UPDATE_INV_FULL))
            bind(UpdateInvPartialEncoder(GameServerProt.UPDATE_INV_PARTIAL))
            bind(UpdateFriendchatChannelFullEncoder(GameServerProt.UPDATE_FRIENDCHAT_CHANNEL_FULL))
            bind(LocAnimSpecificEncoder(GameServerProt.LOC_ANIM_SPECIFIC))
            bind(LocSelectAddEncoder(GameServerProt.LOCSELECT_ADD))
            bind(UpdateFriendchatChannelSingleUserEncoder(GameServerProt.UPDATE_FRIENDCHAT_CHANNEL_SINGLEUSER))
            bind(ClanChannelFullEncoder(GameServerProt.CLANCHANNEL_FULL))
            bind(ExecuteClientCheatEncoder(GameServerProt.EXECUTE_CLIENT_CHEAT))
            bind(MessageGameEncoder(GameServerProt.MESSAGE_GAME))
            bind(UpdateStatEncoder(GameServerProt.UPDATE_STAT))
            bind(UpdateStockmarketSlotV2Encoder(GameServerProt.UPDATE_STOCKMARKET_SLOT_V2))
            bind(LocSelectConfigureEncoder(GameServerProt.LOCSELECT_CONFIGURE))
            bind(SoundStopEncoder(GameServerProt.SOUND_STOP))
            bind(WorldlistFetchReplyEncoder(GameServerProt.WORLDLIST_FETCH_REPLY))
            bind(TickEndEncoder(GameServerProt.SERVER_TICK_END))
            bind(ClanChannelDeltaEncoder(GameServerProt.CLANCHANNEL_DELTA))
            bind(PlayerGroupVarpsEncoder(GameServerProt.PLAYER_GROUP_VARPS, definitions))
            bind(DoCheatEncoder(GameServerProt.DO_CHEAT))
            bind(HintTrailEncoder(GameServerProt.HINT_TRAIL))
            bind(RunClientScriptEncoder(GameServerProt.RUNCLIENTSCRIPT))
            bind(MessagePublicEncoder(GameServerProt.MESSAGE_PUBLIC, huffmanCodec, definitions))
            bind(SocialNetworkLogoutEncoder(GameServerProt.SOCIAL_NETWORK_LOGOUT))
            bind(UpdateFriendlistEncoder(GameServerProt.UPDATE_FRIENDLIST))
            bind(UpdateIgnorelistEncoder(GameServerProt.UPDATE_IGNORELIST))
            bind(UrlOpenEncoder(GameServerProt.URL_OPEN))
            bind(VarclanEncoder(GameServerProt.VARCLAN, definitions))
            bind(HintArrowEncoder(GameServerProt.HINT_ARROW))
            bind(ObjAddV2Encoder(GameServerProt.OBJ_ADD_V2))
            bind(ClanSettingsFullEncoder(GameServerProt.CLANSETTINGS_FULL, definitions))
            bind(ConsoleFeedbackEncoder(GameServerProt.CONSOLE_FEEDBACK))
            bind(DbFilterDebugEncoder(GameServerProt.DBFILTER_DEBUG))
            bind(LobbyAppearanceEncoder(GameServerProt.LOBBY_APPEARANCE, definitions))
            bind(PlayerSnapshotEncoder(GameServerProt.PLAYER_SNAPSHOT, definitions))
            bind(PlayerGroupDeltaEncoder(GameServerProt.PLAYER_GROUP_DELTA, definitions))
            bind(PlayerGroupFullEncoder(GameServerProt.PLAYER_GROUP_FULL, definitions))
            bind(ClanSettingsDeltaEncoder(GameServerProt.CLANSETTINGS_DELTA, definitions))
            bind(EnvironmentOverrideEncoder(GameServerProt.ENVIRONMENT_OVERRIDE))
            bind(TextCoordEncoder(GameServerProt.TEXT_COORD))
            bind(CameraUpdateEncoder(GameServerProt.CAMERA_UPDATE))
            bind(PlayerInfoEncoder(GameServerProt.PLAYER_INFO, definitions))
            bind(NpcInfoEncoder(GameServerProt.NPC_INFO_V2))
            bind(RebuildNormalEncoder(GameServerProt.REBUILD_NORMAL))
            bind(RebuildRegionEncoder(GameServerProt.REBUILD_REGION))
            bind(SynthSoundEncoder(GameServerProt.SYNTH_SOUND))
            bind(VorbisSoundEncoder(GameServerProt.VORBIS_SOUND))
            bind(NoTimeoutEncoder(GameServerProt.NO_TIMEOUT))
            bind(ReconnectEncoder(GameServerProt.RECONNECT))
        }
    }
}
