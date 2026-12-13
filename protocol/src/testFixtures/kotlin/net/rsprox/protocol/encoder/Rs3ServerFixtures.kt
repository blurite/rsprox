package net.rsprox.protocol.encoder

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.rs3.common.TypedVariable
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateAccountReply
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateCheckEmailReply
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateCheckNameReply
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateSuggestNameError
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateSuggestNameReply
import net.rsprox.protocol.rs3.game.outgoing.model.account.FriendlistLoaded
import net.rsprox.protocol.rs3.game.outgoing.model.account.UpdateDob
import net.rsprox.protocol.rs3.game.outgoing.model.appearance.LobbyAppearance
import net.rsprox.protocol.rs3.game.outgoing.model.appearance.PlayerSnapshot
import net.rsprox.protocol.rs3.game.outgoing.model.camera.Cam2Enable
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamForceAngle
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamLookAt
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamMoveTo
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamRemoveRoof
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamReset
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamShake
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamSmoothReset
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanSettingsFull
import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupDelta
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupFull
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupVarps
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfCloseSub
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfMoveSub
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveLoc
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveNpc
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveObj
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActivePlayer
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetAngle
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetAnim
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetClickMask
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetColour
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetGraphic
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetHide
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetHttpImage
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetModel
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetNpcHead
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetObject
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetObjectLongV2
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHead
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadIgnoreWorn
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadOther
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadSnapshot
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerModelOther
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerModelSelf
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerModelSnapshot
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPosition
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetRecol
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetRetex
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetScrollPos
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTargetParam
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTextAntiMacro
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTextFont
import net.rsprox.protocol.rs3.game.outgoing.model.inv.UpdateInvFull
import net.rsprox.protocol.rs3.game.outgoing.model.inv.UpdateInvPartial
import net.rsprox.protocol.rs3.game.outgoing.model.inv.UpdateInvStopTransmit
import net.rsprox.protocol.rs3.game.outgoing.model.map.EnvironmentOverride
import net.rsprox.protocol.rs3.game.outgoing.model.map.Reconnect
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightAttenuationFalloff
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightColour
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightEnabled
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightExtendAbove
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightExtendBelow
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightIntensityScale
import net.rsprox.protocol.rs3.game.outgoing.model.map.lighting.PointLightShadow
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ChangeLobby
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ConsoleFeedback
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Cutscene2dPlay
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.DebugServerTriggers
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.DoCheat
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ExecuteClientCheat
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.HintArrow
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.HintTrail
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Js5Reload
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Logout
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.LogoutFull
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.LogoutTransfer
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.MinimapToggle
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.NoTimeout
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ResetAnims
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SendPing
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SetDrawOrder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.ShowFaceHere
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SiteSettings
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.StoreReset
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.StoreServerpermVarcsAck
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SyncClock
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.TickEnd
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.TriggerOnDialogAbort
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Unnamed1
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Unnamed2
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.UpdateRebootTimer
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.UpdateUid192
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.ChatFilterSettings
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.ChatFilterSettingsPrivateChat
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.ClearPlayerSnapshot
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.JcoinsUpdate
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.LastLoginInfo
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.LoyaltyUpdate
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetMapFlag
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetMoveAction
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetNpcAttackPriority
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetPlayerAttackPriority
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetTarget
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateRunEnergy
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateRunWeight
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateStat
import net.rsprox.protocol.rs3.game.outgoing.model.selection.LocSelectAdd
import net.rsprox.protocol.rs3.game.outgoing.model.selection.LocSelectClear
import net.rsprox.protocol.rs3.game.outgoing.model.selection.LocSelectConfigure
import net.rsprox.protocol.rs3.game.outgoing.model.selection.SetLocOpOverride
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageClanchannel
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageClanchannelSystem
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageFriendchannel
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePlayerGroup
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePrivate
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePrivateEcho
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePublic
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatClanchannel
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatFriendchat
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPlayerGroup
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPrivate
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPrivateEcho
import net.rsprox.protocol.rs3.game.outgoing.model.social.SocialNetworkLogout
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendchatChannelFull
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendchatChannelSingleUser
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendlist
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateIgnorelist
import net.rsprox.protocol.rs3.game.outgoing.model.social.UrlOpen
import net.rsprox.protocol.rs3.game.outgoing.model.sound.MidiJingle
import net.rsprox.protocol.rs3.game.outgoing.model.sound.MidiSong
import net.rsprox.protocol.rs3.game.outgoing.model.sound.MidiSongStop
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SongPreload
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SoundMixbussAdd
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SoundMixbussSetLevel
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SoundStop
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SynthSound
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisPreloadSoundGroup
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisPreloadSounds
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSound
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSoundGroup
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSoundGroupStart
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSoundGroupStop
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSpeechSound
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSpeechStop
import net.rsprox.protocol.rs3.game.outgoing.model.specific.LocAnimSpecific
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcAnimSpecific
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcHeadiconSpecific
import net.rsprox.protocol.rs3.game.outgoing.model.specific.NpcSaySpecific
import net.rsprox.protocol.rs3.game.outgoing.model.specific.PlayerAnimSpecific
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecific
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecificV2
import net.rsprox.protocol.rs3.game.outgoing.model.specific.SpotanimSpecific
import net.rsprox.protocol.rs3.game.outgoing.model.specific.SpotanimSpecificV2
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryClearGridValue
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddColumn
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddGroup
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddRow
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridFull
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridMoveColumn
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridMoveRow
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridRemoveColumn
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridRemoveGroup
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridRemoveRow
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridSetRowPinned
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridValuesDelta
import net.rsprox.protocol.rs3.game.outgoing.model.varbit.Varbit
import net.rsprox.protocol.rs3.game.outgoing.model.varbit.VarbitLarge
import net.rsprox.protocol.rs3.game.outgoing.model.varbit.VarbitSmall
import net.rsprox.protocol.rs3.game.outgoing.model.varc.ResetClientVarcache
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcBit
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcBitLarge
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcBitSmall
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcLarge
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcLong
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcSmall
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcStrLarge
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcStrSmall
import net.rsprox.protocol.rs3.game.outgoing.model.varclan.Varclan
import net.rsprox.protocol.rs3.game.outgoing.model.varclan.VarclanDisable
import net.rsprox.protocol.rs3.game.outgoing.model.varclan.VarclanEnable
import net.rsprox.protocol.rs3.game.outgoing.model.varp.VarpLarge
import net.rsprox.protocol.rs3.game.outgoing.model.varp.VarpLong
import net.rsprox.protocol.rs3.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.rs3.game.outgoing.model.zone.header.UpdateZoneFullFollows
import net.rsprox.protocol.rs3.game.outgoing.model.zone.header.UpdateZonePartialFollows
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocAddChange
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocAnim
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocCustomise
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocDel
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocPrefetch
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapAnimV1
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapAnimV2
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapProjAnim
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapProjAnimHalfsq
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapProjAnimHalfsqV2
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapProjAnimV2
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MidiSongLocation
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjAdd
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjCount
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjDel
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ProjectileOffset
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.SoundAreaV1
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.TextCoord

internal fun rs3ServerFixtures(
    revision: Int,
    isBeta: Boolean,
): List<PacketFixture> {
    val live950 = revision == 950 && !isBeta
    val topReserved = if (live950) emptyList() else List(17) { it * 3 }
    val subReserved = if (live950) emptyList() else List(16) { it * 3 }
    val telemetryRow = TelemetryGridValuesDelta.Row(2, listOf(TelemetryGridValuesDelta.Cell(3, 43)))
    return serverFixtureCatalog {
        fixture("CAM2_ENABLE", Cam2Enable(true))
        fixture("CAMERA_UPDATE", rs3CameraFixture())
        fixture("CAM_FORCEANGLE", CamForceAngle(6, 9))
        fixture("CAM_LOOKAT", CamLookAt(6, 9, 12, 15, 18))
        fixture("CAM_MOVETO", CamMoveTo(6, 9, 12, 15, 18))
        fixture("CAM_REMOVEROOF", CamRemoveRoof(6))
        fixture("CAM_RESET", CamReset)
        fixture("CAM_SHAKE", CamShake(6, 9, 12, 15, 18))
        fixture("CAM_SMOOTHRESET", CamSmoothReset)
        fixture("CHANGE_LOBBY", ChangeLobby("Fixture host", 9, 12, 15))
        fixture("CHAT_FILTER_SETTINGS", ChatFilterSettings(6, 9))
        fixture("CHAT_FILTER_SETTINGS_PRIVATECHAT", ChatFilterSettingsPrivateChat(6))
        fixture(
            "CLANCHANNEL_DELTA",
            ClanChannelDelta(
                channelIndex = 6,
                discardedKey = 4328719366L,
                updateNumber = 4328719367L,
                records = listOf(ClanChannelDelta.Add("Member", 82, 4, 321L)),
                unrecognizedRecordType = null,
            ),
        )
        fixture("CLANCHANNEL_FULL", ClanChannelFull(6, null))
        fixture(
            "CLANSETTINGS_DELTA",
            ClanSettingsDelta(
                channelIndex = 6,
                discardedKey = 4328719366L,
                revision = 12,
                records = listOf(ClanSettingsDelta.Name("Clan", 42), ClanSettingsDelta.Mute(1, true)),
                unrecognizedRecordType = null,
            ),
        )
        fixture("CLANSETTINGS_FULL", ClanSettingsFull(6, null))
        fixture("CLEAR_PLAYER_SNAPSHOT", ClearPlayerSnapshot(1))
        fixture("CLIENT_SETVARCBIT", VarcBit(6, 9))
        fixture("CLIENT_SETVARCBIT_LARGE", VarcBitLarge(6, 9))
        fixture("CLIENT_SETVARCBIT_SMALL", VarcBitSmall(6, 9))
        fixture("CLIENT_SETVARCSTR_LARGE", VarcStrLarge(6, "Fixture value"))
        fixture("CLIENT_SETVARCSTR_SMALL", VarcStrSmall(6, "Fixture value"))
        fixture("CLIENT_SETVARC_LARGE", VarcLarge(6, 9))
        fixture("CLIENT_SETVARC_LONG", VarcLong(6, 4328719366L))
        fixture("CLIENT_SETVARC_SMALL", VarcSmall(6, 9))
        fixture("CONSOLE_FEEDBACK", ConsoleFeedback("Fixture unusedText", "Fixture prefix", 12, 1, listOf("Entry")))
        fixture("CREATE_ACCOUNT_REPLY", CreateAccountReply(6))
        fixture("CREATE_CHECK_EMAIL_REPLY", CreateCheckEmailReply(6))
        fixture("CREATE_CHECK_NAME_REPLY", CreateCheckNameReply(6))
        fixture("CREATE_SUGGEST_NAME_ERROR", CreateSuggestNameError(6))
        fixture("CREATE_SUGGEST_NAME_REPLY", CreateSuggestNameReply("Fixture name"))
        fixture("CUTSCENE2D_PLAY", Cutscene2dPlay(6))
        fixture("DBFILTER_DEBUG", DbFilterDebug(1, 0, "Test", DbFilterDebug.Filter.Text(1, 2, 3, 0, "Fixture")))
        fixture("DEBUG_SERVER_TRIGGERS", DebugServerTriggers(6, 11, 12, listOf(DebugServerTriggers.Record(3, 7, 11))))
        fixture("DO_CHEAT", DoCheat("Fixture command"))
        fixture(
            "ENVIRONMENT_OVERRIDE",
            EnvironmentOverride(
                flags = 1L,
                fields = listOf(EnvironmentOverride.IntegerValue(0, 0x112233)),
                duration = 12,
            ),
        )
        fixture("EXECUTE_CLIENT_CHEAT", ExecuteClientCheat(6))
        fixture("FRIENDLIST_LOADED", FriendlistLoaded)
        fixture("HINT_ARROW", HintArrow(2, 0, HintArrow.Clear(List(13) { it })))
        fixture("HINT_TRAIL", HintTrail(1, -1, null))
        fixture("IF_CLOSESUB", IfCloseSub(CombinedId(1193002)))
        fixture("IF_MOVESUB", IfMoveSub(CombinedId(1193002), CombinedId(1193003)))
        fixture(
            "IF_OPENSUB",
            IfOpenSub(
                destinationCombinedId = CombinedId(1193002),
                childId = 9,
                layer = 12,
                xtea0 = if (live950) 287454023 else null,
                xtea1 = if (live950) 287454024 else null,
                xtea2 = if (live950) 287454025 else null,
                xtea3 = if (live950) 287454026 else null,
                reserved = subReserved,
            ),
        )
        fixture(
            "IF_OPENSUB_ACTIVE_LOC",
            IfOpenSubActiveLoc(
                destinationCombinedId = CombinedId(1193002),
                locId = 9,
                interfaceId = 12,
                layer = 15,
                shape = 18,
                rotation = 2,
                coord = 24,
                xtea0 = if (live950) 287454027 else null,
                xtea1 = if (live950) 287454028 else null,
                xtea2 = if (live950) 287454029 else null,
                xtea3 = if (live950) 287454030 else null,
                reserved = subReserved,
            ),
        )
        fixture(
            "IF_OPENSUB_ACTIVE_NPC",
            IfOpenSubActiveNpc(
                xtea0 = if (live950) 287454020 else null,
                npcIndex = 9,
                interfaceId = 12,
                xtea1 = if (live950) 287454023 else null,
                destinationCombinedId = CombinedId(1193006),
                xtea2 = if (live950) 287454025 else null,
                xtea3 = if (live950) 287454026 else null,
                layer = 27,
                reserved = subReserved,
            ),
        )
        fixture(
            "IF_OPENSUB_ACTIVE_OBJ_V2",
            IfOpenSubActiveObj(
                destinationCombinedId = CombinedId(1193002),
                interfaceId = 9,
                objId = 12,
                layer = 15,
                coord = 18,
                xtea0 = if (live950) 287454025 else null,
                xtea1 = if (live950) 287454026 else null,
                xtea2 = if (live950) 287454027 else null,
                xtea3 = if (live950) 287454028 else null,
                reserved = subReserved,
            ),
        )
        fixture(
            "IF_OPENSUB_ACTIVE_PLAYER",
            IfOpenSubActivePlayer(
                xtea0 = if (live950) 287454020 else null,
                xtea1 = if (live950) 287454021 else null,
                playerIndex = 12,
                destinationCombinedId = CombinedId(1193005),
                xtea2 = if (live950) 287454024 else null,
                xtea3 = if (live950) 287454025 else null,
                interfaceId = 24,
                layer = 27,
                reserved = subReserved,
            ),
        )
        fixture(
            "IF_OPENTOP",
            IfOpenTop(
                interfaceId = 6,
                xtea0 = if (live950) 287454021 else null,
                xtea1 = if (live950) 287454022 else null,
                xtea2 = if (live950) 287454023 else null,
                unused = if (live950) 13 else null,
                xtea3 = if (live950) 287454025 else null,
                reserved = topReserved,
            ),
        )
        fixture("IF_SETANGLE", IfSetAngle(6, 9, 12, CombinedId(1193005)))
        fixture("IF_SETANIM", IfSetAnim(CombinedId(1193002), 9))
        fixture("IF_SETCLICKMASK", IfSetClickMask(true, CombinedId(1193003)))
        fixture("IF_SETCOLOUR", IfSetColour(CombinedId(1193002), 9))
        fixture("IF_SETEVENTS", IfSetEvents(CombinedId(1193002), 9, 12, 15))
        fixture("IF_SETGRAPHIC", IfSetGraphic(CombinedId(1193002), 9))
        fixture("IF_SETHIDE", IfSetHide(CombinedId(1193002), true))
        fixture("IF_SETMODEL", IfSetModel(CombinedId(1193002), 9))
        fixture("IF_SETNPCHEAD", IfSetNpcHead(CombinedId(1193002), 9))
        fixture("IF_SETOBJECT_LONG_V2", IfSetObjectLongV2(4328719365L, CombinedId(1193003), 12))
        fixture("IF_SETOBJECT_V2", IfSetObject(CombinedId(1193002), 9, 12))
        fixture("IF_SETPLAYERHEAD", IfSetPlayerHead(CombinedId(1193002)))
        fixture("IF_SETPLAYERHEAD_IGNOREWORN", IfSetPlayerHeadIgnoreWorn(6, 9, CombinedId(1193004)))
        fixture("IF_SETPLAYERHEAD_OTHER", IfSetPlayerHeadOther(6, CombinedId(1193003), 12))
        fixture("IF_SETPLAYERHEAD_SNAPSHOT", IfSetPlayerHeadSnapshot(CombinedId(1193002), 2))
        fixture("IF_SETPLAYERMODEL_OTHER", IfSetPlayerModelOther(6, 9, CombinedId(1193004)))
        fixture("IF_SETPLAYERMODEL_SELF", IfSetPlayerModelSelf(CombinedId(1193002)))
        fixture("IF_SETPLAYERMODEL_SNAPSHOT", IfSetPlayerModelSnapshot(CombinedId(1193002), 2))
        fixture("IF_SETPOSITION", IfSetPosition(CombinedId(1193002), 9, 12))
        fixture("IF_SETRECOL", IfSetRecol(6, CombinedId(1193003), 12, 15))
        fixture("IF_SETRETEX", IfSetRetex(6, 9, 12, CombinedId(1193005)))
        fixture("IF_SETSCROLLPOS", IfSetScrollPos(CombinedId(1193002), 9))
        fixture("IF_SETTARGETPARAM", IfSetTargetParam(CombinedId(1193002), 9, 12, 15))
        fixture("IF_SETTEXT", IfSetText(CombinedId(1193002), "Fixture text"))
        fixture("IF_SETTEXTANTIMACRO", IfSetTextAntiMacro(CombinedId(1193002), true))
        fixture("IF_SETTEXTFONT", IfSetTextFont(CombinedId(1193002), 9))
        fixture("IF_SET_HTTP_IMAGE", IfSetHttpImage(CombinedId(1193002), 9))
        fixture("JCOINS_UPDATE", JcoinsUpdate(6))
        fixture("JS5_RELOAD", Js5Reload)
        fixture("LAST_LOGIN_INFO", LastLoginInfo(6))
        fixture("LOBBY_APPEARANCE", LobbyAppearance(6, rs3AppearanceFixture()))
        fixture("LOCSELECT_ADD", LocSelectAdd(6, 9, 12, null))
        fixture("LOCSELECT_CLEAR", LocSelectClear)
        fixture("LOCSELECT_CONFIGURE", LocSelectConfigure(6, true, 12, 15, 18))
        fixture(
            "LOC_ADD_CHANGE",
            LocAddChange(6, 3, 0, 4, 1, true, 0f, 0f, 0f, 1f, 25f, 0f, 0f, 1f, 1f, 1f, reservedCoordinateBits = 0x80),
        )
        fixture("LOC_ANIM", LocAnim(6, 2, 3, 1, 2, 21, reservedCoordinateBits = 0x88))
        fixture("LOC_ANIM_SPECIFIC", LocAnimSpecific(6, 9, 12, 15))
        fixture(
            "LOC_CUSTOMISE",
            LocCustomise(
                6,
                2,
                3,
                1,
                2,
                true,
                0f,
                0f,
                0f,
                1f,
                25f,
                0f,
                0f,
                1f,
                1f,
                1f,
                intArrayOf(1234),
                null,
                null,
                0x2,
                reservedCoordinateBits = 0x08,
            ),
        )
        fixture("LOC_DEL", LocDel(1, 2, 0, 1, reservedCoordinateBits = 0x80))
        fixture("LOC_PREFETCH", LocPrefetch(6, 3))
        fixture("LOGOUT", Logout(6))
        fixture("LOGOUT_FULL", LogoutFull(6))
        fixture("LOGOUT_TRANSFER", LogoutTransfer(6, "Fixture host", 12, 15, 18))
        fixture("LOYALTY_UPDATE", LoyaltyUpdate(6))
        fixture("MAP_ANIM_V1", MapAnimV1(6, 2, 3, 15, 18, 21, 24, 27, 30))
        fixture("MAP_ANIM_V2", MapAnimV2(1, 2, 12, -123, 18, 21, 24, 12, 13, 14))
        fixture("MAP_PROJANIM", MapProjAnim(6, 9, 12, 15, 18, 21, 24, 27, 30, 33, 36, 39, 42, 45))
        fixture("MAP_PROJANIM_HALFSQ", MapProjAnimHalfsq(6, 9, 12, 15, 18, 21, 24, 27, 30, 33, 36, 39, 42))
        fixture(
            "MAP_PROJANIM_HALFSQ_V2",
            MapProjAnimHalfsqV2(
                coordinate = 6,
                flags = 9,
                deltaX = 12,
                deltaZ = 15,
                source = 18,
                target = 21,
                id = 24,
                startHeight = 27,
                endHeight = 30,
                startTime = 33,
                endTime = 36,
                angle = 39,
                progress = 42,
                startOffset = ProjectileOffset(10560338),
                endOffset = ProjectileOffset(10560339),
            ),
        )
        fixture(
            "MAP_PROJANIM_V2",
            MapProjAnimV2(
                coordinate = 6,
                deltaX = 9,
                deltaZ = 12,
                target = 15,
                id = 18,
                startHeight = 21,
                endHeight = 24,
                startTime = 27,
                endTime = 30,
                angle = 33,
                progress = 36,
                unused0 = 39,
                unused1 = 42,
                unused2 = 45,
                startOffset = ProjectileOffset(10560339),
                endOffset = ProjectileOffset(10560340),
            ),
        )
        fixture("MESSAGE_CLANCHANNEL", MessageClanchannel(6, "Fixture sender", 12, 15, 18, "Fixture message"))
        fixture("MESSAGE_CLANCHANNEL_SYSTEM", MessageClanchannelSystem(6, 9, 12, "Fixture message"))
        fixture(
            "MESSAGE_FRIENDCHANNEL",
            MessageFriendchannel(
                baseNameFlag = 1,
                sender = "Fixture sender",
                baseName = "Former name",
                channelName = "Fixture channelName",
                messageWorld = 18,
                messageCounter = 21,
                chatCrown = 24,
                message = "Fixture message",
            ),
        )
        fixture("MESSAGE_GAME", MessageGame(6, 9, 0, null, null, "Fixture message"))
        fixture("MESSAGE_PLAYER_GROUP", MessagePlayerGroup("Fixture sender", 9, 12, 15, 18, "Fixture message"))
        fixture("MESSAGE_PRIVATE", MessagePrivate(1, "Fixture sender", "Former name", 15, 18, 21, "Fixture message"))
        fixture("MESSAGE_PRIVATE_ECHO", MessagePrivateEcho("Fixture recipient", "Fixture message"))
        fixture("MESSAGE_PUBLIC", MessagePublic(6, 9, 12, "Round trip", null, null))
        fixture(
            "MESSAGE_QUICKCHAT_CLANCHANNEL",
            MessageQuickchatClanchannel(
                channel = 6,
                sender = "Fixture sender",
                messageWorld = 12,
                messageCounter = 15,
                chatCrown = 18,
                phraseId = QUICK_CHAT_PHRASE_ID,
                quickChat = rs3QuickChatFixture(),
            ),
        )
        fixture(
            "MESSAGE_QUICKCHAT_FRIENDCHAT",
            MessageQuickchatFriendchat(
                baseNameFlag = 1,
                sender = "Fixture sender",
                baseName = "Former name",
                channelName = "Fixture channelName",
                messageWorld = 18,
                messageCounter = 21,
                chatCrown = 24,
                phraseId = QUICK_CHAT_PHRASE_ID,
                quickChat = rs3QuickChatFixture(),
            ),
        )
        fixture(
            "MESSAGE_QUICKCHAT_PLAYER_GROUP",
            MessageQuickchatPlayerGroup(
                sender = "Fixture sender",
                messageWorld = 9,
                messageCounter = 12,
                chatCrown = 15,
                broadcast = 18,
                phraseId = QUICK_CHAT_PHRASE_ID,
                quickChat = rs3QuickChatFixture(),
            ),
        )
        fixture(
            "MESSAGE_QUICKCHAT_PRIVATE",
            MessageQuickchatPrivate(
                baseNameFlag = 1,
                sender = "Fixture sender",
                baseName = "Former name",
                messageWorld = 15,
                messageCounter = 18,
                chatCrown = 21,
                phraseId = QUICK_CHAT_PHRASE_ID,
                quickChat = rs3QuickChatFixture(),
            ),
        )
        fixture(
            "MESSAGE_QUICKCHAT_PRIVATE_ECHO",
            MessageQuickchatPrivateEcho(
                recipient = "Fixture recipient",
                phraseId = QUICK_CHAT_PHRASE_ID,
                quickChat = rs3QuickChatFixture(),
            ),
        )
        fixture("MIDI_JINGLE", MidiJingle(6, 9))
        fixture("MIDI_SONG", MidiSong(6, 9))
        fixture("MIDI_SONG_LOCATION", MidiSongLocation(6, 9, 12, 15, 18))
        fixture("MIDI_SONG_STOP", MidiSongStop)
        fixture("MINIMAP_TOGGLE", MinimapToggle(6))
        fixture("NO_TIMEOUT", NoTimeout)
        fixture("NPC_ANIM_SPECIFIC", NpcAnimSpecific(6, 9, 12, 15, 18, 21))
        fixture("NPC_HEADICON_SPECIFIC", NpcHeadiconSpecific(1, 9, 12, 15))
        fixture("NPC_INFO_V2", rs3NpcInfoFixture())
        fixture("NPC_SAY_SPECIFIC", NpcSaySpecific("Fixture text", 9, 12, 15))
        fixture(
            "OBJ_ADD_V2",
            ObjAdd(
                big = true,
                objId = 9,
                count = 12,
                xInZone = 4,
                zInZone = 1,
                version = 2,
                coordinateFlags = if (live950) null else 1,
                standaloneReserved = if (revision in 950..951 && isBeta) 107 else null,
            ),
        )
        if (!live950) {
            fixture("OBJ_ADD_V3", ObjAdd(true, 9, 12, 4, 1, 3, 1, null))
        }
        fixture("OBJ_COUNT_V2", ObjCount(true, 9, 12, 15, 1, 2, 2, if (live950) null else 1))
        if (!live950) {
            fixture("OBJ_COUNT_V3", ObjCount(true, 9, 12, 15, 1, 2, 3, 1))
        }
        fixture("OBJ_DEL_V2", ObjDel(true, 9, 3, 4, if (live950) null else 1))
        fixture("PLAYER_ANIM_SPECIFIC", PlayerAnimSpecific(6, 9, 12, 15, 18))
        fixture(
            "PLAYER_GROUP_DELTA",
            PlayerGroupDelta(
                discardedKey = 4328719365L,
                revision = 9,
                records = listOf(PlayerGroupDelta.AddBanned("Member"), PlayerGroupDelta.MemberWorld(2, 45)),
                unrecognizedRecordType = null,
            ),
        )
        fixture("PLAYER_GROUP_FULL", PlayerGroupFull(null, null))
        fixture("PLAYER_GROUP_VARPS", PlayerGroupVarps(6, 9, emptyList()))
        fixture("PLAYER_INFO", rs3PlayerInfoFixture())
        fixture("PLAYER_SNAPSHOT", PlayerSnapshot(6, 9, rs3AppearanceFixture()))
        fixture("POINTLIGHT_ATTENUATION_FALLOFF", PointLightAttenuationFalloff(6, 9))
        fixture("POINTLIGHT_COLOUR", PointLightColour(6, 9, 12))
        fixture("POINTLIGHT_ENABLED", PointLightEnabled(0x16, 9, if (live950) 10 else 6, !live950))
        fixture("POINTLIGHT_EXTEND_ABOVE", PointLightExtendAbove(6, 9))
        fixture("POINTLIGHT_EXTEND_BELOW", PointLightExtendBelow(6, 9))
        fixture("POINTLIGHT_INTENSITYSCALE", PointLightIntensityScale(6, 9, 12))
        fixture("POINTLIGHT_SHADOW", PointLightShadow(6, 0xB6, if (live950) 10 else 6))
        fixture("PROJANIM_SPECIFIC", ProjAnimSpecific(6, 9, 12, 15, 18, 21, 24, 27, 30, 33, 36, 39, 42, 45, 48))
        fixture(
            "PROJANIM_SPECIFIC_V2",
            ProjAnimSpecificV2(
                startX = 6,
                source = 9,
                endHeight = 12,
                startHeight = 15,
                deltaZ = 18,
                angle = 21,
                flags = 24,
                startZ = 27,
                progress = 30,
                endOffset = ProjectileOffset(10560334),
                id = 36,
                startTime = 39,
                startOffset = ProjectileOffset(10560337),
                endTime = 45,
                level = 48,
                target = 51,
                deltaX = 54,
            ),
        )
        fixture("REBUILD_NORMAL", rs3InitialRebuild().copy(playerInfoInit = null))
        fixture("REBUILD_REGION", rs3RegionRebuild())
        fixture("RECONNECT", Reconnect(rs3PlayerInit()))
        fixture("RESET_ANIMS", ResetAnims)
        fixture("RESET_CLIENT_VARCACHE", ResetClientVarcache)
        fixture("RUNCLIENTSCRIPT", RunClientScript(6, charArrayOf('s', 'i', 'l'), listOf("arg", 55, 12345678901L)))
        fixture("SEND_PING", SendPing(6, 9))
        fixture("SERVER_TICK_END", TickEnd)
        fixture("SETDRAWORDER", SetDrawOrder(6))
        fixture("SET_LOC_OP_OVERRIDE", SetLocOpOverride(6, 9, "Fixture op", 15, 18))
        fixture("SET_MAP_FLAG", SetMapFlag(17, -3, 12, 15, 18, 21, 17))
        fixture("SET_MOVEACTION", SetMoveAction("Move", 9))
        fixture("SET_NPC_ATTACK_PRIORITY", SetNpcAttackPriority(6))
        fixture("SET_PLAYER_ATTACK_PRIORITY", SetPlayerAttackPriority(6))
        fixture("SET_PLAYER_OP", SetPlayerOp(2, false, "Fixture text", 15, priorityByte = 0x7F))
        fixture("SET_TARGET", SetTarget(6))
        fixture("SHOW_FACE_HERE", ShowFaceHere(true))
        fixture("SOCIAL_NETWORK_LOGOUT", SocialNetworkLogout("Fixture url"))
        fixture("SONG_PRELOAD", SongPreload(6))
        fixture("SOUND_AREA_V1", SoundAreaV1(6, 9, 12, 15, 18, 21))
        fixture("SOUND_MIXBUSS_ADD", SoundMixbussAdd(6, 9, 12))
        fixture("SOUND_MIXBUSS_SETLEVEL", SoundMixbussSetLevel(6, 9))
        fixture("SOUND_STOP", SoundStop(6, 9))
        fixture("SPOTANIM_SPECIFIC", SpotanimSpecific(6, 9, 12, 15, 18, 2))
        fixture("SPOTANIM_SPECIFIC_V2", SpotanimSpecificV2(6, 9, ProjectileOffset(10560327), 4, 18, 21, 24))
        fixture("STORE_RESET", StoreReset)
        fixture("STORE_SERVERPERM_VARCS_ACK", StoreServerpermVarcsAck)
        fixture("SYNC_CLOCK", SyncClock(4328719365L))
        fixture("SYNTH_SOUND", SynthSound(6, 9, 12, 15, 18))
        fixture("TELEMETRY_CLEAR_GRID_VALUE", TelemetryClearGridValue(6, 9, 12))
        fixture("TELEMETRY_GRID_ADD_COLUMN", TelemetryGridAddColumn(6, 9, 12))
        fixture("TELEMETRY_GRID_ADD_GROUP", TelemetryGridAddGroup(6, 9))
        fixture("TELEMETRY_GRID_ADD_ROW", TelemetryGridAddRow(6, 9, 12))
        fixture("TELEMETRY_GRID_FULL", TelemetryGridFull(emptyList()))
        fixture("TELEMETRY_GRID_MOVE_COLUMN", TelemetryGridMoveColumn(6, 9, 12))
        fixture("TELEMETRY_GRID_MOVE_ROW", TelemetryGridMoveRow(6, 9, 12))
        fixture("TELEMETRY_GRID_REMOVE_COLUMN", TelemetryGridRemoveColumn(6, 9))
        fixture("TELEMETRY_GRID_REMOVE_GROUP", TelemetryGridRemoveGroup(6))
        fixture("TELEMETRY_GRID_REMOVE_ROW", TelemetryGridRemoveRow(6, 9))
        fixture("TELEMETRY_GRID_SET_ROW_PINNED", TelemetryGridSetRowPinned(6, 9, true))
        fixture(
            "TELEMETRY_GRID_VALUES_DELTA",
            TelemetryGridValuesDelta(
                groups = listOf(TelemetryGridValuesDelta.Group(1, listOf(telemetryRow))),
            ),
        )
        fixture("TEXT_COORD", TextCoord(6, 2, 3, 15, 18, "Fixture text", 11))
        fixture("TRIGGER_ONDIALOGABORT", TriggerOnDialogAbort)
        fixture("UNNAMED_1", Unnamed1(1, 513, null, 0, "Fixture"))
        fixture(
            "UNNAMED_2",
            Unnamed2(
                count = 1,
                records = listOf(Unnamed2.Record(1, 2, 3, 4)),
                discardedFooter = if (live950) 0x10203040 else null,
                reservedFooter = if (live950) emptyList() else listOf(0x10, 0x20, 0x30, 0x40),
            ),
        )
        fixture("UPDATE_DOB", UpdateDob(6, true))
        fixture("UPDATE_FRIENDCHAT_CHANNEL_FULL", UpdateFriendchatChannelFull(null))
        fixture(
            "UPDATE_FRIENDCHAT_CHANNEL_SINGLEUSER",
            UpdateFriendchatChannelSingleUser(
                name = "Fixture name",
                aliasFlag = 1,
                alias = "Alias",
                world = 15,
                rank = 18,
                worldName = "World fixture",
            ),
        )
        fixture("UPDATE_FRIENDLIST", UpdateFriendlist(emptyList()))
        fixture("UPDATE_IGNORELIST", UpdateIgnorelist(emptyList()))
        fixture("UPDATE_INV_FULL", UpdateInvFull(6, 0, emptyList()))
        fixture("UPDATE_INV_PARTIAL", UpdateInvPartial(6, 0, emptyList()))
        fixture("UPDATE_INV_STOP_TRANSMIT", UpdateInvStopTransmit(6, 9))
        fixture("UPDATE_REBOOT_TIMER", UpdateRebootTimer(6))
        fixture("UPDATE_RUNENERGY", UpdateRunEnergy(6))
        fixture("UPDATE_RUNWEIGHT", UpdateRunWeight(6))
        fixture("UPDATE_SITESETTINGS", SiteSettings("Fixture settings"))
        fixture("UPDATE_STAT", UpdateStat(6, 9, 12))
        fixture("UPDATE_STOCKMARKET_SLOT_V2", rs3OfferFixture())
        fixture("UPDATE_UID192", UpdateUid192(List(24) { it + 1 }, 9, false))
        fixture("UPDATE_ZONE_FULL_FOLLOWS", UpdateZoneFullFollows(6, 9, 12))
        fixture("UPDATE_ZONE_PARTIAL_ENCLOSED", rs3ZoneFixture(revision, isBeta))
        fixture("UPDATE_ZONE_PARTIAL_FOLLOWS", UpdateZonePartialFollows(6, 9, 12))
        fixture("URL_OPEN", UrlOpen(1, "Fixture url", "https://example.invalid/preferred"))
        fixture("VARBIT", Varbit(6, 9))
        fixture("VARBIT_LARGE", VarbitLarge(6, 9))
        fixture("VARBIT_SMALL", VarbitSmall(6, 9))
        fixture("VARCLAN", Varclan(10, TypedVariable(10, 0, TypedVariable.IntValue(34))))
        fixture("VARCLAN_DISABLE", VarclanDisable)
        fixture("VARCLAN_ENABLE", VarclanEnable)
        fixture("VARP_LARGE", VarpLarge(6, 9))
        fixture("VARP_LONG", VarpLong(6, 4328719366L))
        fixture("VARP_SMALL", VarpSmall(6, 9))
        fixture("VORBIS_PRELOAD_SOUNDS", VorbisPreloadSounds(6))
        fixture("VORBIS_PRELOAD_SOUND_GROUP", VorbisPreloadSoundGroup(6))
        fixture("VORBIS_SOUND", VorbisSound(6, 9, 12, 15, 18))
        fixture("VORBIS_SOUND_GROUP", VorbisSoundGroup(6, 9, 12, 15, 18, 21))
        fixture("VORBIS_SOUND_GROUP_START", VorbisSoundGroupStart(6))
        fixture("VORBIS_SOUND_GROUP_STOP", VorbisSoundGroupStop(6))
        fixture("VORBIS_SPEECH_SOUND", VorbisSpeechSound(6, 9, 12, 15))
        fixture("VORBIS_SPEECH_STOP", VorbisSpeechStop)
        fixture("WORLDLIST_FETCH_REPLY", rs3WorldListFixture())
    }
}
