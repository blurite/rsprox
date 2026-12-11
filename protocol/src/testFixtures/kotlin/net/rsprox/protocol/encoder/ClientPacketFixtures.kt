package net.rsprox.protocol.encoder

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.incoming.model.buttons.IfScriptTrigger
import net.rsprox.protocol.game.incoming.model.buttons.IfSubOp
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsAddBannedFromChannel
import net.rsprox.protocol.game.incoming.model.clan.AffinedClanSettingsSetMutedFromChannel
import net.rsprox.protocol.game.incoming.model.clan.ClanChannelFullRequest
import net.rsprox.protocol.game.incoming.model.clan.ClanChannelKickUser
import net.rsprox.protocol.game.incoming.model.clan.ClanSettingsFullRequest
import net.rsprox.protocol.game.incoming.model.events.EventAppletFocus
import net.rsprox.protocol.game.incoming.model.events.EventCameraPosition
import net.rsprox.protocol.game.incoming.model.events.EventKeyboard
import net.rsprox.protocol.game.incoming.model.events.EventMouseClick
import net.rsprox.protocol.game.incoming.model.events.EventMouseMove
import net.rsprox.protocol.game.incoming.model.events.EventMouseScroll
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseClick
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseClickV2
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseMove
import net.rsprox.protocol.game.incoming.model.events.util.MouseMovements
import net.rsprox.protocol.game.incoming.model.events.util.MouseMovements.MousePosChange
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatJoinLeave
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatKick
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatSetRank
import net.rsprox.protocol.game.incoming.model.messaging.MessagePrivate
import net.rsprox.protocol.game.incoming.model.messaging.MessagePublic
import net.rsprox.protocol.game.incoming.model.misc.client.ConnectionTelemetry
import net.rsprox.protocol.game.incoming.model.misc.client.DetectModifiedClient
import net.rsprox.protocol.game.incoming.model.misc.client.Idle
import net.rsprox.protocol.game.incoming.model.misc.client.MapBuildComplete
import net.rsprox.protocol.game.incoming.model.misc.client.MembershipPromotionEligibility
import net.rsprox.protocol.game.incoming.model.misc.client.NoTimeout
import net.rsprox.protocol.game.incoming.model.misc.client.RSevenStatus
import net.rsprox.protocol.game.incoming.model.misc.client.ReflectionCheckReply
import net.rsprox.protocol.game.incoming.model.misc.client.SendPingReply
import net.rsprox.protocol.game.incoming.model.misc.client.SoundJingleEnd
import net.rsprox.protocol.game.incoming.model.misc.client.WindowStatus
import net.rsprox.protocol.game.incoming.model.misc.user.BugReport
import net.rsprox.protocol.game.incoming.model.misc.user.ClickWorldMap
import net.rsprox.protocol.game.incoming.model.misc.user.ClientCheat
import net.rsprox.protocol.game.incoming.model.misc.user.CloseModal
import net.rsprox.protocol.game.incoming.model.misc.user.ExitFreecam
import net.rsprox.protocol.game.incoming.model.misc.user.HiscoreRequest
import net.rsprox.protocol.game.incoming.model.misc.user.IfCrmViewOp
import net.rsprox.protocol.game.incoming.model.misc.user.SendSnapshot
import net.rsprox.protocol.game.incoming.model.misc.user.SetChatFilterSettings
import net.rsprox.protocol.game.incoming.model.misc.user.SetHeading
import net.rsprox.protocol.game.incoming.model.misc.user.Teleport
import net.rsprox.protocol.game.incoming.model.misc.user.UpdatePlayerModel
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
import net.rsprox.protocol.reflection.ReflectionCheck
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal fun clientPacketFixtures(revision: Int): List<PacketFixture> {
    return fixtureCatalog(revision) {
        fixture(
            "AFFINEDCLANSETTINGS_ADDBANNED_FROMCHANNEL",
            AffinedClanSettingsAddBannedFromChannel("Synthetic", 13, 524),
        )
        fixture(
            "AFFINEDCLANSETTINGS_SETMUTED_FROMCHANNEL",
            AffinedClanSettingsSetMutedFromChannel("Entry", 13, 524, true),
        )
        fixture("BUG_REPORT", BugReport(0, "Desc", "Steps"))
        fixture("CLANCHANNEL_FULL_REQUEST", ClanChannelFullRequest(-13))
        fixture("CLANCHANNEL_KICKUSER", ClanChannelKickUser("Synthetic", 13, 524))
        fixture("CLANSETTINGS_FULL_REQUEST", ClanSettingsFullRequest(-13))
        fixture("CLICKWORLDMAP", ClickWorldMap(CoordGrid(0x11224340)))
        fixture("CLIENT_CHEAT", ClientCheat("test", null), revisions = "223-239")
        fixture("CLIENT_CHEAT", ClientCheat("test", true), revisions = "240-243")
        fixture("CLOSE_MODAL", CloseModal)
        fixture("CONNECTION_TELEMETRY", ConnectionTelemetry(291, 524, 990, 1456))
        fixture("DETECT_MODIFIED_CLIENT", DetectModifiedClient(19088743))
        fixture("EVENT_APPLET_FOCUS", EventAppletFocus(true))
        fixture("EVENT_CAMERA_POSITION", EventCameraPosition(291, 524))
        fixture(
            "EVENT_KEYBOARD",
            EventKeyboard(0x123456, EventKeyboard.KeySequence(byteArrayOf(48, 68))),
        ) { expected, actual ->
            assertIs<EventKeyboard>(expected)
            assertIs<EventKeyboard>(actual)
            assertEquals(expected.lastTransmittedKeyPress, actual.lastTransmittedKeyPress)
            assertContentEquals(expected.keysPressed.asByteArray(), actual.keysPressed.asByteArray())
        }
        fixture("EVENT_MOUSE_CLICK", EventMouseClick(30, true, 250, 400))
        fixture(
            "EVENT_MOUSE_MOVE",
            EventMouseMove(
                2,
                1,
                MouseMovements(
                    longArrayOf(MousePosChange.pack(5, 1, -3, true), MousePosChange.pack(63, 23, 45, false)),
                ),
            ),
        ) { expected, actual ->
            assertIs<EventMouseMove>(expected)
            assertIs<EventMouseMove>(actual)
            assertEquals(expected.stepExcess, actual.stepExcess)
            assertEquals(expected.endExcess, actual.endExcess)
            assertContentEquals(expected.movements.asLongArray(), actual.movements.asLongArray())
        }
        fixture("EVENT_MOUSE_SCROLL", EventMouseScroll(-291))
        fixture("EVENT_NATIVE_MOUSE_CLICK", EventNativeMouseClick(123, 17, 345, 567), revisions = "223-231")
        fixture("EVENT_NATIVE_MOUSE_CLICK_V2", EventNativeMouseClickV2(30, 8, true, 250, 400), revisions = "232-243")
        fixture(
            "EVENT_NATIVE_MOUSE_MOVE",
            EventNativeMouseMove(1, 3, MouseMovements(longArrayOf(MousePosChange.pack(4, -1, -1, false, 8)))),
        ) { expected, actual ->
            assertIs<EventNativeMouseMove>(expected)
            assertIs<EventNativeMouseMove>(actual)
            assertEquals(expected.stepExcess, actual.stepExcess)
            assertEquals(expected.endExcess, actual.endExcess)
            assertContentEquals(expected.movements.asLongArray(), actual.movements.asLongArray())
        }
        fixture("EXIT_FREECAM", ExitFreecam)
        fixture("FRIENDCHAT_JOIN_LEAVE", FriendChatJoinLeave("Test"))
        fixture("FRIENDCHAT_JOIN_LEAVE", FriendChatJoinLeave(null))
        fixture("FRIENDCHAT_KICK", FriendChatKick("Test name"))
        fixture("FRIENDCHAT_SETRANK", FriendChatSetRank("Test name", 18))
        fixture("FRIENDLIST_ADD", FriendListAdd("Test name"))
        fixture("FRIENDLIST_DEL", FriendListDel("Test name"))
        fixture("HISCORE_REQUEST", HiscoreRequest(18, 13, "Synthetic"))
        fixture("IDLE", Idle)
        fixture("IF_CRMVIEW_OP", IfCrmViewOp(103303788, CombinedId(4981206), 1223, 35931752, 52774761, 19088743))
        fixture(
            "IF_SCRIPT_TRIGGER",
            IfScriptTrigger(CombinedId(25, 4), -1, 21, 0x12345678, byteArrayOf(11, 12)),
            revisions = "231-243",
        ) { expected, actual ->
            assertIs<IfScriptTrigger>(expected)
            assertIs<IfScriptTrigger>(actual)
            assertEquals(expected.combinedId, actual.combinedId)
            assertEquals(expected.sub, actual.sub)
            assertEquals(expected.obj, actual.obj)
            assertEquals(expected.crc, actual.crc)
            assertContentEquals(expected.bytes, actual.bytes)
        }
        fixture("IF_SUBOP", IfSubOp(CombinedId(1638699), 524, 757, 28, 33), revisions = "224-243")
        fixture("IGNORELIST_ADD", IgnoreListAdd("Test name"))
        fixture("IGNORELIST_DEL", IgnoreListDel("Test name"))
        fixture("MAP_BUILD_COMPLETE", MapBuildComplete)
        fixture("MEMBERSHIP_PROMOTION_ELIGIBILITY", MembershipPromotionEligibility(13, 18))
        fixture("MESSAGE_PRIVATE", MessagePrivate("Test name", "Packet fixture"))
        fixture(
            "MESSAGE_PUBLIC",
            MessagePublic(3, 14, 2, "Hi", MessagePublic.MessageColourPattern(byteArrayOf(2, 3)), 1),
        ) { expected, actual ->
            assertIs<MessagePublic>(expected)
            assertIs<MessagePublic>(actual)
            assertEquals(expected.type, actual.type)
            assertEquals(expected.colour, actual.colour)
            assertEquals(expected.effect, actual.effect)
            assertEquals(expected.clanType, actual.clanType)
            assertEquals(expected.message, actual.message)
            assertContentEquals(expected.pattern?.asByteArray(), actual.pattern?.asByteArray())
        }
        fixture("MESSAGE_PUBLIC", MessagePublic(0, 0, 3, "Hi", null, -1))
        fixture("NO_TIMEOUT", NoTimeout)
        fixture(
            "REFLECTION_CHECK_REPLY",
            ReflectionCheckReply(
                0x12345678,
                listOf(
                    ReflectionCheckReply.GetFieldValueResult(
                        ReflectionCheck.GetFieldValue("Example", "fixture"),
                        0x11223344,
                    ),
                ),
            ),
        ) { expected, actual ->
            assertIs<ReflectionCheckReply>(expected)
            assertIs<ReflectionCheckReply>(actual)
            assertEquals(expected.id, actual.id)
            assertEquals(expected.result, actual.result)
        }
        fixture("RESUME_PAUSEBUTTON", ResumePauseButton(CombinedId(1638699), 524))
        fixture("RESUME_P_COUNTDIALOG", ResumePCountDialog(19088743))
        fixture("RESUME_P_LONGDIALOG", ResumePLongDialog(72623859790382856L), revisions = "237-243")
        fixture("RESUME_P_NAMEDIALOG", ResumePNameDialog("Test name"))
        fixture("RESUME_P_OBJDIALOG", ResumePObjDialog(291))
        fixture("RESUME_P_STRINGDIALOG", ResumePStringDialog("Test name"))
        fixture("RSEVEN_STATUS", RSevenStatus(13), revisions = "227-243")
        fixture("SEND_PING_REPLY", SendPingReply(23, 28, 19088743, 35931752))
        fixture("SEND_SNAPSHOT", SendSnapshot("Test name", 18, true))
        fixture("SET_CHATFILTERSETTINGS", SetChatFilterSettings(13, 18, 23))
        fixture("SET_HEADING", SetHeading(13), revisions = "226-243")
        fixture("SOUND_JINGLEEND", SoundJingleEnd(19088743))
        fixture("TELEPORT", Teleport(52774761, 291, 524, 28))
        fixture(
            "UPDATE_PLAYER_MODEL",
            UpdatePlayerModel(1, byteArrayOf(2, 3, 4, 5, 6, 7, 8), byteArrayOf(9, 10, 11, 12, 13)),
            revisions = "223-226",
        )
        fixture("WINDOW_STATUS", WindowStatus(13, 524, 757))
    }
}
