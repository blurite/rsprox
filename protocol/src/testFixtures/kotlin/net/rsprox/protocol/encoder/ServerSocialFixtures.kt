package net.rsprox.protocol.encoder

import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsFull
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannel
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannelSystem
import net.rsprox.protocol.game.outgoing.model.friendchat.FriendChatChannelFullJoinUpdate.FriendChatEntry
import net.rsprox.protocol.game.outgoing.model.friendchat.MessageFriendChannel
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFull
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFullV2
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelSingleUser
import net.rsprox.protocol.game.outgoing.model.group.GroupFull
import net.rsprox.protocol.game.outgoing.model.group.GroupVar
import net.rsprox.protocol.game.outgoing.model.group.GroupVarInt
import net.rsprox.protocol.game.outgoing.model.group.GroupVarLong
import net.rsprox.protocol.game.outgoing.model.group.util.GroupVarUpdate
import net.rsprox.protocol.game.outgoing.model.group.util.GroupVariable
import net.rsprox.protocol.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlot
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlotV2
import net.rsprox.protocol.game.outgoing.model.social.FriendListLoaded
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivate
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivateEcho
import net.rsprox.protocol.game.outgoing.model.social.UpdateFriendList
import net.rsprox.protocol.game.outgoing.model.social.UpdateIgnoreList
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal fun serverSocialFixtures(revision: Int): List<PacketFixture> {
    return fixtureCatalog(revision) {
        fixture(
            "CLANCHANNEL_DELTA",
            ClanChannelDelta(0, 1L, 2L, listOf(ClanChannelDelta.ClanChannelDeltaAddUserEvent("A", 321, 7))),
        ) { expected, actual ->
            assertIs<ClanChannelDelta>(expected)
            assertIs<ClanChannelDelta>(actual)
            assertEquals(expected.clanType, actual.clanType)
            assertEquals(expected.clanHash, actual.clanHash)
            assertEquals(expected.updateNum, actual.updateNum)
            val expectedEvent = assertIs<ClanChannelDelta.ClanChannelDeltaAddUserEvent>(expected.events.single())
            val actualEvent = assertIs<ClanChannelDelta.ClanChannelDeltaAddUserEvent>(actual.events.single())
            assertEquals(expectedEvent.name, actualEvent.name)
            assertEquals(expectedEvent.world, actualEvent.world)
            assertEquals(expectedEvent.rank, actualEvent.rank)
        }
        fixture(
            "CLANCHANNEL_FULL",
            ClanChannelFull(
                0,
                ClanChannelFull.ClanChannelFullJoinUpdate(
                    1L,
                    2L,
                    "C",
                    true,
                    5,
                    6,
                    listOf(ClanChannelFull.ClanMember("A", 7, 321, true)),
                    3,
                ),
            ),
        ) { expected, actual ->
            assertIs<ClanChannelFull>(expected)
            assertIs<ClanChannelFull>(actual)
            assertEquals(expected.clanType, actual.clanType)
            assertEquals(expected.update, actual.update)
        }
        fixture(
            "CLANSETTINGS_DELTA",
            ClanSettingsDelta(0, 1L, 2, listOf(ClanSettingsDelta.ClanSettingsDeltaAddMemberV2Update(-1L, "A", 21))),
        )
        fixture(
            "CLANSETTINGS_FULL",
            ClanSettingsFull(
                0,
                ClanSettingsFull.ClanSettingsFullJoinUpdate(
                    1,
                    2,
                    "C",
                    true,
                    5,
                    6,
                    7,
                    8,
                    listOf(ClanSettingsFull.AffinedClanMember("A", 9, 10, 11, true)),
                    listOf(ClanSettingsFull.BannedClanMember("B")),
                    listOf(ClanSettingsFull.StringClanSetting(13, "F")),
                ),
            ),
        ) { expected, actual ->
            assertIs<ClanSettingsFull>(expected)
            assertIs<ClanSettingsFull>(actual)
            assertEquals(expected.clanType, actual.clanType)
            assertEquals(expected.update, actual.update)
        }
        fixture("FRIENDLIST_LOADED", FriendListLoaded)
        fixture(
            "GROUP_FULL",
            GroupFull(listOf(GroupFull.GroupDelete(5), GroupFull.GroupAddChange(6, 9, 17L, byteArrayOf(21, 22)))),
            revisions = "239-243",
        )
        fixture(
            "GROUP_VAR",
            GroupVar(listOf(GroupVarUpdate(5, 0x20001, GroupVariable.StringGroupVariable("X")))),
            revisions = "239-243",
        )
        fixture(
            "GROUP_VAR_INT",
            GroupVarInt(GroupVarUpdate(5, 1, GroupVariable.IntGroupVariable(321))),
            revisions = "239-243",
        )
        fixture(
            "GROUP_VAR_LONG",
            GroupVarLong(GroupVarUpdate(5, 0x10001, GroupVariable.LongGroupVariable(321L))),
            revisions = "239-243",
        )
        fixture("MESSAGE_CLANCHANNEL", MessageClanChannel(13, "Text fixture", 757, 271944, 33, "Packet fixture"))
        fixture("MESSAGE_CLANCHANNEL_SYSTEM", MessageClanChannelSystem(13, 524, 206151, "Packet fixture"))
        fixture("MESSAGE_FRIENDCHANNEL", MessageFriendChannel("M", "X", 321, 0x123456, 2, "Hi"))
        fixture("MESSAGE_GAME", MessageGame(129, "F", "Hi"))
        fixture("MESSAGE_GAME", MessageGame(1, "Hi"))
        fixture("MESSAGE_PRIVATE", MessagePrivate("Test name", 524, 206151, 28, "Packet fixture"))
        fixture("MESSAGE_PRIVATE_ECHO", MessagePrivateEcho("Test name", "Packet fixture"))
        fixture(
            "UPDATE_FRIENDCHAT_CHANNEL_FULL",
            UpdateFriendChatChannelFull(
                UpdateFriendChatChannelFull.JoinUpdate(
                    "Owner",
                    "Test Channel".replace(" ", " "),
                    5,
                    listOf(FriendChatEntry("Player", 301, 1, "World 301")),
                ),
            ),
            revisions = "223-226",
        ) { expected, actual ->
            assertIs<UpdateFriendChatChannelFull>(expected)
            assertIs<UpdateFriendChatChannelFull>(actual)
            assertEquals(expected.updateType, actual.updateType)
        }
        fixture(
            "UPDATE_FRIENDCHAT_CHANNEL_FULL",
            UpdateFriendChatChannelFull(UpdateFriendChatChannelFull.LeaveUpdate),
            revisions = "223-226",
        ) { expected, actual ->
            assertIs<UpdateFriendChatChannelFull>(expected)
            assertIs<UpdateFriendChatChannelFull>(actual)
            assertEquals(expected.updateType, actual.updateType)
        }
        fixture(
            "UPDATE_FRIENDCHAT_CHANNEL_FULL_V2",
            UpdateFriendChatChannelFullV2(
                UpdateFriendChatChannelFullV2.JoinUpdate("A", "X", -1, listOf(FriendChatEntry("M", 321, 1, "W"))),
            ),
        ) { expected, actual ->
            assertIs<UpdateFriendChatChannelFullV2>(expected)
            assertIs<UpdateFriendChatChannelFullV2>(actual)
            assertEquals(expected.updateType, actual.updateType)
        }
        fixture(
            "UPDATE_FRIENDCHAT_CHANNEL_SINGLEUSER",
            UpdateFriendChatChannelSingleUser(UpdateFriendChatChannelSingleUser.RemovedFriendChatUser("M", 321)),
        )
        fixture(
            "UPDATE_FRIENDLIST",
            UpdateFriendList(listOf(UpdateFriendList.OnlineFriend(true, "A", "B", 321, 2, 3, "N", "W", 1, 0x12345678))),
        )
        fixture(
            "UPDATE_IGNORELIST",
            UpdateIgnoreList(
                listOf(
                    UpdateIgnoreList.RemovedIgnoredEntry("A"),
                    UpdateIgnoreList.AddedIgnoredEntry("B", "C", "N", true),
                ),
            ),
        )
        fixture(
            "UPDATE_STOCKMARKET_SLOT",
            UpdateStockMarketSlot(2, UpdateStockMarketSlot.SetStockMarketSlot(3, 321, 2, 4, 6, 8)),
        )
        fixture(
            "UPDATE_STOCKMARKET_SLOT_V2",
            UpdateStockMarketSlotV2(2, 2, 3, 321, 0x102030405L, 4, 6, 8, emptyList()),
            revisions = "241-243",
        )
    }
}
