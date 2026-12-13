package net.rsprox.protocol.encoder

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.camera.OculusSync
import net.rsprox.protocol.game.outgoing.model.clan.VarClan
import net.rsprox.protocol.game.outgoing.model.clan.VarClanDisable
import net.rsprox.protocol.game.outgoing.model.clan.VarClanEnable
import net.rsprox.protocol.game.outgoing.model.logout.Logout
import net.rsprox.protocol.game.outgoing.model.logout.LogoutTransfer
import net.rsprox.protocol.game.outgoing.model.logout.LogoutWithReason
import net.rsprox.protocol.game.outgoing.model.map.Reconnect
import net.rsprox.protocol.game.outgoing.model.misc.client.HideLocOps
import net.rsprox.protocol.game.outgoing.model.misc.client.HideNpcOps
import net.rsprox.protocol.game.outgoing.model.misc.client.HideObjOps
import net.rsprox.protocol.game.outgoing.model.misc.client.HiscoreReply
import net.rsprox.protocol.game.outgoing.model.misc.client.MinimapToggle
import net.rsprox.protocol.game.outgoing.model.misc.client.ObjUnlockReset
import net.rsprox.protocol.game.outgoing.model.misc.client.ObjUnlockUpdate
import net.rsprox.protocol.game.outgoing.model.misc.client.PacketGroupStart
import net.rsprox.protocol.game.outgoing.model.misc.client.ReflectionChecker
import net.rsprox.protocol.game.outgoing.model.misc.client.ResetAnims
import net.rsprox.protocol.game.outgoing.model.misc.client.ResetInteractionMode
import net.rsprox.protocol.game.outgoing.model.misc.client.SendPing
import net.rsprox.protocol.game.outgoing.model.misc.client.ServerTickEnd
import net.rsprox.protocol.game.outgoing.model.misc.client.SetHeatmapEnabled
import net.rsprox.protocol.game.outgoing.model.misc.client.SetInteractionMode
import net.rsprox.protocol.game.outgoing.model.misc.client.SetWebsiteToken
import net.rsprox.protocol.game.outgoing.model.misc.client.SiteSettings
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateRebootTimer
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateRebootTimerV2
import net.rsprox.protocol.game.outgoing.model.misc.client.UpdateUid192
import net.rsprox.protocol.game.outgoing.model.misc.client.UrlOpen
import net.rsprox.protocol.game.outgoing.model.misc.client.ZBuf
import net.rsprox.protocol.game.outgoing.model.misc.player.AccountFlags
import net.rsprox.protocol.game.outgoing.model.misc.player.ChatFilterSettings
import net.rsprox.protocol.game.outgoing.model.misc.player.ChatFilterSettingsPrivateChat
import net.rsprox.protocol.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlag
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlagV2
import net.rsprox.protocol.game.outgoing.model.misc.player.TriggerOnDialogAbort
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateRunEnergyV2
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateRunWeight
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStat
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStatV2
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPost
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateTradingPostV2
import net.rsprox.protocol.game.outgoing.model.sound.AmbientSoundStart
import net.rsprox.protocol.game.outgoing.model.sound.AmbientSoundStop
import net.rsprox.protocol.game.outgoing.model.sound.MidiJingle
import net.rsprox.protocol.game.outgoing.model.sound.MidiSong
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongStop
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongV2
import net.rsprox.protocol.game.outgoing.model.sound.MidiSongWithSecondary
import net.rsprox.protocol.game.outgoing.model.sound.MidiSwap
import net.rsprox.protocol.game.outgoing.model.sound.SynthSound
import net.rsprox.protocol.game.outgoing.model.specific.AnimSpecific
import net.rsprox.protocol.game.outgoing.model.unknown.UnknownString
import net.rsprox.protocol.game.outgoing.model.worldentity.ClearEntities
import net.rsprox.protocol.game.outgoing.model.zone.payload.SoundAreaV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInZone
import net.rsprox.protocol.reflection.ReflectionCheck
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal fun serverPacketFixtures(revision: Int): List<PacketFixture> {
    val initialPositions = initialPlayerPositions()
    return fixtureCatalog(revision) {
        fixture("ACCOUNT_FLAGS", AccountFlags(72623859790382856L), revisions = "233-243")
        fixture("AMBIENTSOUND_START", AmbientSoundStart(291, false), revisions = "238-243")
        fixture("AMBIENTSOUND_STOP", AmbientSoundStop(true), revisions = "238-243")
        fixture("ANIM_SPECIFIC", AnimSpecific(291, 18))
        fixture("CHAT_FILTER_SETTINGS", ChatFilterSettings(13, 18))
        fixture("CHAT_FILTER_SETTINGS_PRIVATECHAT", ChatFilterSettingsPrivateChat(13))
        fixture("CLEAR_ENTITIES", ClearEntities, revisions = "223-229")
        fixture("HIDELOCOPS", HideLocOps(true))
        fixture("HIDENPCOPS", HideNpcOps(true))
        fixture("HIDEOBJOPS", HideObjOps(true))
        fixture("HISCORE_REPLY", HiscoreReply(5, HiscoreReply.FailedHiscoreReply("Unavailable")))
        fixture(
            "HISCORE_REPLY",
            HiscoreReply(
                5,
                HiscoreReply.SuccessfulHiscoreReply(
                    2,
                    listOf(HiscoreReply.HiscoreResult(7, 9, 11)),
                    13,
                    17L,
                    emptyList(),
                ),
            ),
        )
        fixture("LOGOUT", Logout)
        fixture("LOGOUT_TRANSFER", LogoutTransfer("Test name", 524, 52774761))
        fixture("LOGOUT_WITHREASON", LogoutWithReason(13))
        fixture("MIDI_JINGLE", MidiJingle(524, 74565))
        fixture("MIDI_SONG", MidiSong(291), revisions = "223-226")
        fixture("MIDI_SONG_STOP", MidiSongStop(524, 291))
        fixture("MIDI_SONG_V2", MidiSongV2(291, 1223, 524, 757, 990))
        fixture("MIDI_SONG_WITHSECONDARY", MidiSongWithSecondary(291, 990, 757, 1223, 1456, 524))
        fixture("MIDI_SWAP", MidiSwap(291, 524, 757, 990))
        fixture("MINIMAP_TOGGLE", MinimapToggle(13))
        fixture("OBJUNLOCK_RESET", ObjUnlockReset, revisions = "241-243")
        fixture(
            "OBJUNLOCK_UPDATE",
            ObjUnlockUpdate(listOf(ObjUnlockUpdate.Entry(2, 9L), ObjUnlockUpdate.Entry(131, 7L))),
            revisions = "241-243",
        )
        fixture("OCULUS_SYNC", OculusSync(19088743))
        fixture("PACKET_GROUP_START", PacketGroupStart(-291), revisions = "227-243")
        fixture("RECONNECT", Reconnect(initialPositions))
        fixture(
            "REFLECTION_CHECKER",
            ReflectionChecker(0x12345678, listOf(ReflectionCheck.GetFieldValue("Example", "fixture"))),
        )
        fixture("RESET_ANIMS", ResetAnims)
        fixture("RESET_INTERACTION_MODE", ResetInteractionMode(291), revisions = "226-243")
        fixture(
            "RUNCLIENTSCRIPT",
            RunClientScript(123, charArrayOf('i', 's'), listOf(456, "Legacy")),
            revisions = "223-236",
        )
        fixture(
            "RUNCLIENTSCRIPT",
            RunClientScript(
                63,
                charArrayOf('i', 's', 'Ï', 'W', 'X'),
                listOf(99, "A", 321L, intArrayOf(-3, 5), arrayOf("X", "Y")),
            ),
            revisions = "237-243",
        ) { expected, actual ->
            assertIs<RunClientScript>(expected)
            assertIs<RunClientScript>(actual)
            assertEquals(expected.id, actual.id)
            assertContentEquals(expected.types, actual.types)
            assertEquals(expected.values.take(3), actual.values.take(3))
            assertContentEquals(expected.values[3] as IntArray, actual.values[3] as IntArray)
            assertEquals((expected.values[4] as Array<*>).toList(), (actual.values[4] as Array<*>).toList())
        }
        fixture("SEND_PING", SendPing(19088743, 35931752))
        fixture("SERVER_TICK_END", ServerTickEnd)
        fixture("SET_HEATMAP_ENABLED", SetHeatmapEnabled(true))
        fixture("SET_INTERACTION_MODE", SetInteractionMode(291, 18, 23), revisions = "226-243")
        fixture("SET_MAP_FLAG", SetMapFlag(13, 18), revisions = "223-236")
        fixture("SET_MAP_FLAG_V2", SetMapFlagV2(CoordGrid(287458112)), revisions = "236-243")
        fixture("SET_WEBSITE_TOKEN", SetWebsiteToken("Test name"), revisions = "242-243")
        fixture("SITE_SETTINGS", SiteSettings("Test name"))
        fixture("SOUND_AREA_V2", SoundAreaV2(291, 38, 23, 28, 18, CoordInZone(19)))
        fixture("SYNTH_SOUND", SynthSound(291, 18, 757))
        fixture("TRIGGER_ONDIALOGABORT", TriggerOnDialogAbort)
        fixture("UNKNOWN_STRING", UnknownString("Test name"), revisions = "224-243")
        fixture("UPDATE_REBOOT_TIMER", UpdateRebootTimer(291), revisions = "223-236")
        fixture(
            "UPDATE_REBOOT_TIMER_V2",
            UpdateRebootTimerV2(60, UpdateRebootTimerV2.ClearUpdateMessage),
            revisions = "236-243",
        )
        fixture("UPDATE_RUNENERGY_V2", UpdateRunEnergyV2(291))
        fixture("UPDATE_RUNWEIGHT", UpdateRunWeight(-291))
        fixture("UPDATE_STAT", UpdateStat(23, 18, 19088743), revisions = "223, 225")
        fixture("UPDATE_STAT", UpdateStat(18, 23, 19088743), revisions = "224")
        fixture("UPDATE_STAT", UpdateStat(23, 13, 35931752), revisions = "226")
        fixture("UPDATE_STAT_V2", UpdateStatV2(13, 28, 23, 35931752))
        fixture(
            "UPDATE_TRADINGPOST",
            UpdateTradingPost(
                UpdateTradingPost.SetTradingPostOfferList(
                    11L,
                    321,
                    true,
                    listOf(UpdateTradingPost.TradingPostOffer("A", "B", 301, 13L, 17, 19)),
                ),
            ),
        )
        fixture(
            "UPDATE_TRADINGPOST_V2",
            UpdateTradingPostV2(
                UpdateTradingPostV2.OfferList(
                    11L,
                    321,
                    true,
                    listOf(UpdateTradingPostV2.Offer("A", "B", 301, 13L, 17, 19)),
                ),
            ),
            revisions = "241-243",
        )
        fixture("UPDATE_UID192", UpdateUid192(ByteArray(24)))
        fixture("URL_OPEN", UrlOpen("Test name"))
        fixture("VARCLAN", VarClan(321, VarClan.UnknownVarClanData(byteArrayOf(5, 6, 9))))
        fixture("VARCLAN_DISABLE", VarClanDisable)
        fixture("VARCLAN_ENABLE", VarClanEnable)
        fixture("ZBUF", ZBuf(true), revisions = "234-237")
    }
}
