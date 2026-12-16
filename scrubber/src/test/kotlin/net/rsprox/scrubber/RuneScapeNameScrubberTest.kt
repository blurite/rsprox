package net.rsprox.scrubber

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.rs3.common.QuickChat
import net.rsprox.protocol.rs3.common.TypedVariable
import net.rsprox.protocol.rs3.game.incoming.model.account.ChangeEmailAddress
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfTextChange
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ClientCheat
import net.rsprox.protocol.rs3.game.incoming.model.social.FriendListAdd
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.rs3.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupDelta
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupFull
import net.rsprox.protocol.rs3.game.outgoing.model.group.PlayerGroupMember
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.UpdateUid192
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageClanchannel
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePrivate
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageQuickchatPrivate
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendchatChannelFull
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendlist
import net.rsprox.protocol.rs3.game.outgoing.model.social.UrlOpen
import java.util.zip.CRC32
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

internal class RuneScapeNameScrubberTest {
    @Test
    fun `names with punctuation are replaced as whole identities in fields and prose`() {
        val scrubber = RuneScapeNameScrubber.forRecording(1, emptySequence(), sequenceOf("*Local Account"))
        assertEquals("PlayerName", scrubber.scrubPlayerName("*Local Account"))
        assertEquals("Welcome, PlayerName!", scrubber.scrubText("Welcome, *Local Account!"))
        assertEquals("<col=ff0000>PlayerName</col>", scrubber.scrubText("<col=ff0000>*Local Account</col>"))
    }

    @Test
    fun `lobby identity supplies the local name before any player appearance`() {
        val scrubber = RuneScapeNameScrubber.forRecording(1, emptySequence(), sequenceOf("Local Account"))
        assertEquals(FriendListAdd("PlayerName"), scrubber.scrub(FriendListAdd("Local Account")))
        assertEquals("Welcome PlayerName", scrubber.scrubText("Welcome Local Account"))
    }

    @Test
    fun `appearance changes only the name and shares aliases with earlier packets`() {
        val local = appearance("Local Account")
        val remote = appearance("Test Friend")
        val info =
            PlayerInfo(
                mapOf(
                    1 to PlayerUpdateType.HighResolutionIdle(listOf(local)),
                    514 to PlayerUpdateType.HighResolutionIdle(listOf(remote)),
                ),
            )
        val chat = MessageClanchannel(0, "TEST_FRIEND", 367, 7, 2, "private prose")
        val scrubber = RuneScapeNameScrubber.forRecording(1, sequenceOf(chat, FriendListAdd("Test Friend"), info))
        val alias = scrubber.scrubPlayerName("Test Friend")
        assertTrue(Regex("[A-Z][a-z]+[A-Z][a-z]+").matches(alias))
        assertEquals(chat.copy(sender = alias, message = "[redacted]"), scrubber.scrub(chat))
        val scrubbed = assertIs<PlayerInfo>(scrubber.scrub(info))
        val localBlock =
            assertIs<PlayerUpdateType.HighResolutionIdle>(
                scrubbed.updates.getValue(1),
            ).extendedInfo.single()
        val remoteBlock =
            assertIs<PlayerUpdateType.HighResolutionIdle>(
                scrubbed.updates.getValue(514),
            ).extendedInfo.single()
        assertEquals(local.copy(name = "PlayerName"), localBlock)
        assertEquals(remote.copy(name = alias), remoteBlock)
        assertEquals(FriendListAdd(alias), scrubber.scrub(FriendListAdd("TEST_FRIEND")))
        assertEquals("Test Friend", remote.name)
    }

    @Test
    fun `ordinary chat is redacted while quick chat keeps its phrase and parameters`() {
        val scrubber = scrubber()
        val alias = scrubber.scrubPlayerName("Test Friend")
        val message = MessagePrivate(1, "Test Friend", "Test Friend", 367, 7, 2, "private prose")
        assertEquals(
            message.copy(sender = alias, baseName = alias, message = "[redacted]"),
            scrubber.scrub(message),
        )
        val phrase = QuickChat("I have < coins.", listOf(QuickChat.Parameter(2, emptyList(), 1234)))
        val quick = MessageQuickchatPrivate(1, "Test Friend", "TEST_FRIEND", 367, 7, 2, 42, phrase)
        val result = assertIs<MessageQuickchatPrivate>(scrubber.scrub(quick))
        assertEquals(quick.copy(sender = alias, baseName = alias), result)
        assertSame(phrase, result.quickChat)
    }

    @Test
    fun `game text and forced speech keep wording while replacing known names`() {
        val scrubber = scrubber()
        val alias = scrubber.scrubPlayerName("Test Friend")
        val game = MessageGame(0, 0, 0, null, null, "Welcome, <col=ffff00>Test Friend</col>!")
        assertEquals(game.copy(message = "Welcome, <col=ffff00>$alias</col>!"), scrubber.scrub(game))
        val info =
            PlayerInfo(
                mapOf(
                    514 to
                        PlayerUpdateType.HighResolutionIdle(
                            listOf(
                                PlayerExtendedInfo.SayV1("Follow Test Friend."),
                                PlayerExtendedInfo.SayV2("Welcome Test Friend!", 0xFF),
                            ),
                        ),
                ),
            )
        val result = assertIs<PlayerInfo>(scrubber.scrub(info))
        val blocks = assertIs<PlayerUpdateType.HighResolutionIdle>(result.updates.getValue(514)).extendedInfo
        assertEquals(
            listOf(
                PlayerExtendedInfo.SayV1("Follow $alias."),
                PlayerExtendedInfo.SayV2("Welcome $alias!", 0xFF),
            ),
            blocks,
        )
    }

    @Test
    fun `social aliases and optional roster updates retain their flags and counts`() {
        val scrubber = scrubber()
        val alias = scrubber.scrubPlayerName("Test Friend")
        val friend =
            UpdateFriendlist.Friend(
                1,
                "Test Friend",
                "Previous Name",
                367,
                5,
                0x7F,
                "World",
                2,
                3,
                "personal note",
            )
        val output = assertIs<UpdateFriendlist>(scrubber.scrub(UpdateFriendlist(listOf(friend)))).friends.single()
        assertEquals(alias, output.name)
        assertNotEquals(friend.previousName, output.previousName)
        assertEquals(friend.copy(name = output.name, previousName = output.previousName, note = ""), output)
        val channel = UpdateFriendchatChannelFull.Channel("Test Friend", 1, "TEST_FRIEND", "Private Room", 3, -1, null)
        val result =
            assertIs<UpdateFriendchatChannelFull>(
                scrubber.scrub(UpdateFriendchatChannelFull(channel)),
            ).channel!!
        assertEquals(channel.copy(owner = alias, alias = alias, name = "Chat\u00a01"), result)
    }

    @Test
    fun `clan keys names and member identities are consistently remapped`() {
        val scrubber = scrubber()
        val alias = scrubber.scrubPlayerName("Test Friend")
        val channel =
            ClanChannelFull.Channel(
                2,
                2,
                123,
                99,
                "Private Clan",
                false,
                1,
                2,
                listOf(ClanChannelFull.Member("Test Friend", 3, 367, null)),
            )
        val full = assertIs<ClanChannelFull>(scrubber.scrub(ClanChannelFull(0, channel))).channel!!
        val records =
            listOf(
                ClanChannelDelta.Add("Test Friend", 367, 3, 456),
                ClanChannelDelta.Member(9, 0, 3, 367, 456, "Test Friend", true),
            )
        val delta = assertIs<ClanChannelDelta>(scrubber.scrub(ClanChannelDelta(0, 123, 100, records)))
        assertEquals("Clan 1", full.name)
        assertEquals(full.discardedKey, delta.discardedKey)
        assertNotEquals(123L, full.discardedKey)
        assertEquals(99L, full.updateNumber)
        val added = assertIs<ClanChannelDelta.Add>(delta.records[0])
        val member = assertIs<ClanChannelDelta.Member>(delta.records[1])
        assertEquals(alias, added.name)
        assertEquals(added.memberIdentity, member.memberIdentity)
        assertNotEquals(456L, member.memberIdentity)
    }

    @Test
    fun `player groups preserve gameplay numbers while scrubbing nested names and strings`() {
        val scrubber = scrubber()
        val alias = scrubber.scrubPlayerName("Test Friend")
        val variables =
            listOf(
                TypedVariable(1, 36, TypedVariable.StringValue("Follow Test Friend")),
                TypedVariable(2, 110, TypedVariable.LongValue(123456)),
            )
        val member = PlayerGroupMember("Test Friend", 0xFF, listOf(100, 200), variables, 367, 2, 3, 4)
        val group =
            PlayerGroupFull.Group(
                4,
                7,
                1234,
                "Private Group",
                5,
                6,
                789,
                listOf(member),
                listOf("Test Friend"),
                variables,
            )
        val result = assertIs<PlayerGroupFull>(scrubber.scrub(PlayerGroupFull(1, group))).group!!
        assertEquals("Group 1", result.displayName)
        assertEquals(alias, result.members.single().name)
        assertEquals(listOf(alias), result.bannedNames)
        val expected = variables[0].copy(value = TypedVariable.StringValue("Follow $alias"))
        assertEquals(listOf(expected, variables[1]), result.variables)
        assertEquals(result.variables, result.members.single().variables)
        assertEquals(
            group.copy(
                displayName = result.displayName,
                members = result.members,
                bannedNames = result.bannedNames,
                variables = result.variables,
            ),
            result,
        )
        val delta =
            PlayerGroupDelta(
                42,
                8,
                listOf(PlayerGroupDelta.AddMember(member), PlayerGroupDelta.AddBanned("Test Friend")),
            )
        val updated = assertIs<PlayerGroupDelta>(scrubber.scrub(delta))
        assertEquals(result.members.single(), assertIs<PlayerGroupDelta.AddMember>(updated.records[0]).member)
        assertEquals(PlayerGroupDelta.AddBanned(alias), updated.records[1])
    }

    @Test
    fun `UI script and player-variable strings use the same name replacement`() {
        val scrubber = scrubber()
        val alias = scrubber.scrubPlayerName("Test Friend")
        val label = IfSetText(CombinedId(1, 2), "Hello Test Friend")
        assertEquals(IfSetText(label.combinedId, "Hello $alias"), scrubber.scrub(label))
        val script = RunClientScript(1, charArrayOf('s', 'l', 'i'), listOf("Test Friend joined", 42L, 7))
        val result = assertIs<RunClientScript>(scrubber.scrub(script))
        assertEquals(listOf("$alias joined", 42L, 7), result.values)
        assertContentEquals(script.types, result.types)
        val block =
            PlayerExtendedInfo.Variables(
                false,
                listOf(
                    PlayerExtendedInfo.Variable(
                        1,
                        PlayerExtendedInfo.VariableValue.StringValue("Test Friend"),
                    ),
                ),
                0x1234,
            )
        val info = PlayerInfo(mapOf(514 to PlayerUpdateType.HighResolutionIdle(listOf(block))))
        val updated = assertIs<PlayerInfo>(scrubber.scrub(info))
        val update = assertIs<PlayerUpdateType.HighResolutionIdle>(updated.updates.getValue(514))
        assertEquals(
            block.copy(
                entries =
                    listOf(
                        block.entries.single().copy(value = PlayerExtendedInfo.VariableValue.StringValue(alias)),
                    ),
            ),
            update.extendedInfo.single(),
        )
    }

    @Test
    fun `account data user-entered text and URLs are redacted`() {
        val scrubber = scrubber()
        assertEquals(
            ChangeEmailAddress("[redacted]", "[redacted]"),
            scrubber.scrub(ChangeEmailAddress("new@example.test", "old@example.test")),
        )
        assertEquals(IfTextChange(123, 4, "[redacted]"), scrubber.scrub(IfTextChange(123, 4, "email@example.test")))
        assertEquals(ClientCheat(1, 2, "[redacted]"), scrubber.scrub(ClientCheat(1, 2, "name Test Friend")))
        val url = UrlOpen(1, "https://example.test/secret?token=private#identity", "https://example.test/other")
        assertEquals(UrlOpen(1, "https://example.test", "https://example.test"), scrubber.scrub(url))
        assertEquals("", scrubUrl("https://user:password@example.test/private"))
        assertEquals("", scrubUrl("file:///private"))
        val uid = assertIs<UpdateUid192>(scrubber.scrub(UpdateUid192(List(24) { 42 }, 0, false)))
        assertEquals(List(24) { 0 }, uid.uid)
        assertEquals(CRC32().apply { update(ByteArray(24)) }.value.toInt(), uid.crc)
        assertEquals(true, uid.valid)
    }

    @Test
    fun `an unexpected unread appearance fails instead of keeping the original name`() {
        val info =
            PlayerInfo(
                mapOf(
                    1 to
                        PlayerUpdateType.HighResolutionIdle(
                            listOf(
                                PlayerExtendedInfo.UndecodedAppearance(byteArrayOf(1, 2, 3)),
                            ),
                        ),
                ),
            )
        assertFailsWith<IllegalStateException> { RuneScapeNameScrubber.forRecording(1, sequenceOf(info)) }
    }

    @Test
    fun `missing names use indices without inventing appearance blocks`() {
        val unnamed = PlayerUpdateType.HighResolutionIdle(listOf(appearance("")))
        val absent = PlayerUpdateType.HighResolutionIdle(listOf(PlayerExtendedInfo.SayV1("Walk on.")))
        val info = PlayerInfo(mapOf(1 to unnamed, 514 to unnamed, 515 to absent))
        val scrubber = RuneScapeNameScrubber.forRecording(1, sequenceOf(info))
        val result = assertIs<PlayerInfo>(scrubber.scrub(info))
        val local = assertIs<PlayerUpdateType.HighResolutionIdle>(result.updates.getValue(1))
        val remote = assertIs<PlayerUpdateType.HighResolutionIdle>(result.updates.getValue(514))
        assertEquals("PlayerName", assertIs<PlayerExtendedInfo.Appearance>(local.extendedInfo.single()).name)
        assertEquals("Player-514", assertIs<PlayerExtendedInfo.Appearance>(remote.extendedInfo.single()).name)
        assertEquals(absent, result.updates.getValue(515))
    }

    private fun scrubber(): RuneScapeNameScrubber {
        val info = PlayerInfo(mapOf(514 to PlayerUpdateType.HighResolutionIdle(listOf(appearance("Test Friend")))))
        return RuneScapeNameScrubber.forRecording(1, sequenceOf(info))
    }

    private fun appearance(name: String): PlayerExtendedInfo.Appearance {
        return PlayerExtendedInfo.Appearance(
            0,
            1,
            null,
            emptyList(),
            0,
            null,
            null,
            listOf(PlayerExtendedInfo.Equipment(0, PlayerExtendedInfo.Equipment.Kind.ITEM, 123)),
            emptyList(),
            listOf(1, 2, 3, 4, 5),
            listOf(6, 7, 8, 9, 10),
            321,
            name,
            42,
            null,
            null,
            null,
            null,
        )
    }
}
