package net.rsprox.scrubber

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprox.cache.api.CacheProvider
import net.rsprox.protocol.game.incoming.model.social.FriendListAdd
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanChannelFull
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsDelta
import net.rsprox.protocol.game.outgoing.model.clan.ClanSettingsFull
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannel
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannelSystem
import net.rsprox.protocol.game.outgoing.model.friendchat.FriendChatChannelFullJoinUpdate.FriendChatEntry
import net.rsprox.protocol.game.outgoing.model.friendchat.MessageFriendChannel
import net.rsprox.protocol.game.outgoing.model.friendchat.UpdateFriendChatChannelFullV2
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.AppearanceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.ChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.LegacyChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.NameExtrasExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.game.outgoing.model.misc.client.UrlOpen
import net.rsprox.protocol.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.game.outgoing.model.social.UpdateFriendList
import net.rsprox.protocol.game.outgoing.model.social.UpdateIgnoreList
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v243.GamePacketEncoderV243
import net.rsprox.protocol.v243.ServerPacketDecoderServiceV243
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

internal class OldSchoolNameScrubberTest {
    @Test
    fun `appearance aliases also apply to packets before the appearance`() {
        val nameExtras = NameExtrasExtendedInfo("prefix", "suffix", "combat")
        val info =
            PlayerInfoV2(
                mapOf(
                    1 to update("Local Account"),
                    514 to update("Test Friend", nameExtras, ChatExtendedInfo(0, 0, 0, false, "example chat", null)),
                ),
            )
        val chat = MessageClanChannel(0, "TEST_FRIEND", 367, 7, 0, "example chat")
        val scrubber = OldSchoolNameScrubber.forRecording(1, sequenceOf(chat, info))
        val friend = UpdateFriendList.OfflineFriend(false, "TEST_FRIEND", "Old Name", 0, 0, "private note")
        val friendList = assertIs<UpdateFriendList>(scrubber.scrubServer(UpdateFriendList(listOf(friend))))
        val alias = friendList.friends.single().name
        assertTrue(Regex("[A-Z][a-z]+[A-Z][a-z]+").matches(alias))
        assertEquals(alias, assertIs<MessageClanChannel>(scrubber.scrubServer(chat)).name)
        assertEquals("", friendList.friends.single().notes)
        assertNotEquals("Old Name", friendList.friends.single().previousName)

        val ignored = UpdateIgnoreList.RemovedIgnoredEntry("local-account")
        val ignoreList = assertIs<UpdateIgnoreList>(scrubber.scrubServer(UpdateIgnoreList(listOf(ignored))))
        assertEquals("PlayerName", ignoreList.ignores.single().name)

        val result = assertIs<PlayerInfoV2>(scrubber.scrubServer(info))
        val localAppearance = blocks(result, 1).filterIsInstance<AppearanceExtendedInfo>().single()
        assertEquals("PlayerName", localAppearance.name)
        val remote = blocks(result, 514)
        val appearance = remote.filterIsInstance<AppearanceExtendedInfo>().single()
        val originalAppearance = blocks(info, 514).filterIsInstance<AppearanceExtendedInfo>().single()
        assertEquals(originalAppearance.copy(name = alias), appearance)
        assertEquals(nameExtras, remote.filterIsInstance<NameExtrasExtendedInfo>().single())
        assertEquals("[redacted]", remote.filterIsInstance<ChatExtendedInfo>().single().text)
        assertTrue(
            remote
                .filterIsInstance<LegacyChatExtendedInfo>()
                .single()
                .payload
                .isEmpty(),
        )
        assertEquals("Test Friend", originalAppearance.name)
    }

    @Test
    fun `reused slots and unknown names get distinct recording scoped aliases`() {
        val first = PlayerInfoV2(mapOf(514 to update("First Player"), 515 to update("Moved Player")))
        val second = PlayerInfoV2(mapOf(514 to update("Second Player"), 516 to update("Moved Player")))
        val scrubber = OldSchoolNameScrubber.forRecording(1, sequenceOf(first, second))

        fun alias(name: String): String {
            val result = scrubber.scrubClient(FriendListAdd(name))
            return assertIs<FriendListAdd>(result).name
        }

        val originalNames = listOf("First Player", "Second Player", "Moved Player", "Only In Chat")
        val names = originalNames.map(::alias)
        assertEquals(names.size, names.toSet().size)
        val aliasPattern = Regex("[A-Z][a-z]+[A-Z][a-z]+")
        assertTrue(names.all(aliasPattern::matches))
        assertEquals(names.last(), alias("Only\u00A0In_Chat"))
        val otherRecording = OldSchoolNameScrubber.forRecording(1, emptySequence())
        val otherAliases =
            originalNames.map { name ->
                assertIs<FriendListAdd>(otherRecording.scrubClient(FriendListAdd(name))).name
            }
        assertNotEquals(names, otherAliases)
    }

    @Test
    fun `word-pair aliases stay distinct and fit for twenty thousand names`() {
        val scrubber = OldSchoolNameScrubber.forRecording(1, emptySequence())
        val aliases =
            (1..20_000).map { index ->
                val message = scrubber.scrubClient(FriendListAdd("Name $index"))
                assertIs<FriendListAdd>(message).name
            }

        assertEquals(aliases.size, aliases.map(String::lowercase).toSet().size)
        assertTrue(aliases.any { alias -> alias.last().isDigit() })
        assertTrue(aliases.all { alias -> alias.length <= 12 })
        val first = scrubber.scrubClient(FriendListAdd("NAME_1"))
        assertEquals(aliases.first(), assertIs<FriendListAdd>(first).name)
    }

    @Test
    fun `friend chat rosters and messages share short channel labels after encoding`() {
        val info = PlayerInfoV2(mapOf(2047 to update("Test Friend")))
        val scrubber = OldSchoolNameScrubber.forRecording(1, sequenceOf(info))
        val join =
            UpdateFriendChatChannelFullV2.JoinUpdate(
                "Test Friend",
                "Test Room",
                0,
                listOf(FriendChatEntry("Test Friend", 301, 1, "")),
            )
        val scrubbedRoster = scrubber.scrubServer(UpdateFriendChatChannelFullV2(join))
        val scrubbedJoin = assertIs<UpdateFriendChatChannelFullV2>(scrubbedRoster).updateType
        val firstChannel = "Chat\u00a01"
        assertEquals(firstChannel, assertIs<UpdateFriendChatChannelFullV2.JoinUpdate>(scrubbedJoin).channelName)
        val rosterPacket = roundTrip(GameServerProt.UPDATE_FRIENDCHAT_CHANNEL_FULL_V2, scrubbedRoster)
        val roster = assertIs<UpdateFriendChatChannelFullV2>(rosterPacket)
        val chat = MessageFriendChannel("test_friend", "Test\u00a0Room", 301, 9, 0, "example chat")
        val scrubbedChat = assertIs<MessageFriendChannel>(scrubber.scrubServer(chat))
        assertEquals(firstChannel, scrubbedChat.channelName)
        val packet = roundTrip(GameServerProt.MESSAGE_FRIENDCHANNEL, scrubbedChat)
        val message = assertIs<MessageFriendChannel>(packet)
        val rosterUpdate = assertIs<UpdateFriendChatChannelFullV2.JoinUpdate>(roster.updateType)
        assertEquals(firstChannel, rosterUpdate.channelName)
        assertEquals(firstChannel, message.channelName)
        assertTrue(Regex("[A-Z][a-z]+[A-Z][a-z]+").matches(message.sender))
        val appearance = blocks(assertIs<PlayerInfoV2>(scrubber.scrubServer(info)), 2047)
        assertEquals(message.sender, appearance.filterIsInstance<AppearanceExtendedInfo>().single().name)
        assertEquals(message.sender, rosterUpdate.channelOwner)
        assertEquals(message.sender, rosterUpdate.entries.single().name)
        assertEquals("[redacted]", message.message)

        val secondChat = MessageFriendChannel("test_friend", "Other Room", 301, 10, 0, "another message")
        val secondPacket = roundTrip(GameServerProt.MESSAGE_FRIENDCHANNEL, scrubber.scrubServer(secondChat))
        assertEquals("Chat\u00a02", assertIs<MessageFriendChannel>(secondPacket).channelName)
        assertEquals(firstChannel, assertIs<MessageFriendChannel>(scrubber.scrubServer(chat)).channelName)
    }

    @Test
    fun `server forced speech replaces known names and preserves the surrounding text`() {
        val playerInfo =
            PlayerInfoV2(
                mapOf(
                    1 to update("Local Account"),
                    514 to update("Test Friend", SayExtendedInfo("Hello, <col=ffff00>TEST_FRIEND</col>!")),
                ),
            )
        val scrubber = OldSchoolNameScrubber.forRecording(1, sequenceOf(playerInfo))
        val scrubbed = assertIs<PlayerInfoV2>(scrubber.scrubServer(playerInfo))
        val say = blocks(scrubbed, 514).filterIsInstance<SayExtendedInfo>().single()
        val alias = blocks(scrubbed, 514).filterIsInstance<AppearanceExtendedInfo>().single().name
        assertEquals("Hello, <col=ffff00>$alias</col>!", say.text)

        val npc =
            NpcUpdateType.LowResolutionToHighResolution(
                id = 1,
                spawnCycle = 0,
                x = 1,
                z = 2,
                level = 0,
                angle = 0,
                jump = false,
                extendedInfo = listOf(SayExtendedInfo("Welcome, Local Account. Watch out!")),
            )
        val npcs = assertIs<NpcInfo>(scrubber.scrubServer(NpcInfo(mapOf(2 to npc))))
        val npcUpdate = assertIs<NpcUpdateType.LowResolutionToHighResolution>(npcs.updates.getValue(2))
        assertEquals(SayExtendedInfo("Welcome, PlayerName. Watch out!"), npcUpdate.extendedInfo.single())
    }

    @Test
    fun `game messages replace structured names and whole known mentions`() {
        val info = PlayerInfoV2(mapOf(514 to update("Test Friend")))
        val scrubber = OldSchoolNameScrubber.forRecording(1, sequenceOf(info), sequenceOf("Test"))
        val sender = MessageGame(2, "Other Friend", "Test-Friend traded with Other Friend. Testy found 10 coins.")
        val rewritten = scrubber.scrubServer(sender)
        val message = assertIs<MessageGame>(roundTrip(GameServerProt.MESSAGE_GAME, rewritten))
        val alias =
            blocks(assertIs<PlayerInfoV2>(scrubber.scrubServer(info)), 514)
                .filterIsInstance<AppearanceExtendedInfo>()
                .single()
                .name
        assertEquals("$alias traded with ${message.name}. Testy found 10 coins.", message.message)
        assertNotEquals(sender.name, message.name)
        assertEquals(2, message.type)

        val system = MessageGame(0, "You gain 10 coins.")
        assertEquals(system, scrubber.scrubServer(system))
    }

    @Test
    fun `clan system announcements retain the quest and wording`() {
        val info = PlayerInfoV2(mapOf(1 to update("Local Account")))
        val scrubber = OldSchoolNameScrubber.forRecording(1, sequenceOf(info))
        val text = "<str_quest_name_0=The Graveyard>Local\u00a0Account has completed a quest: <str_quest_name_0>"
        val message = MessageClanChannelSystem(0, 367, 27519, text)
        val expected = MessageClanChannelSystem(0, 367, 27519, text.replace("Local\u00a0Account", "PlayerName"))
        val scrubbed = scrubber.scrubServer(message)
        assertEquals(expected, roundTrip(GameServerProt.MESSAGE_CLANCHANNEL_SYSTEM, scrubbed))
    }

    @Test
    fun `interface labels and client scripts retain text around a known name`() {
        val info = PlayerInfoV2(mapOf(1 to update("Local Account")))
        val namePacket = UpdateFriendList.OfflineFriend(false, "Friend Account", null, 0, 0, "")
        val scrubber = OldSchoolNameScrubber.forRecording(1, sequenceOf(info, UpdateFriendList(listOf(namePacket))))
        val label = scrubber.scrubServer(IfSetText(1, 2, "<col=2897ff>Local Account</col> joined."))
        val text = assertIs<IfSetText>(roundTrip(GameServerProt.IF_SETTEXT, label))
        assertEquals(2, text.componentId)
        assertEquals("<col=2897ff>PlayerName</col> joined.", text.text)

        val types = charArrayOf('i', 's', 'X')
        val values = listOf(42, "Friend Account has logged in.", arrayOf("Local Account", "Retained label"))
        val result = scrubber.scrubServer(RunClientScript(10, types, values))
        val script = assertIs<RunClientScript>(roundTrip(GameServerProt.RUNCLIENTSCRIPT, result))
        val alias = assertIs<FriendListAdd>(scrubber.scrubClient(FriendListAdd("Friend Account"))).name
        assertEquals(10, script.id)
        assertContentEquals(types, script.types)
        assertEquals(42, script.values[0])
        assertEquals("$alias has logged in.", script.values[1])
        val labels = assertIs<Array<*>>(script.values[2]).toList()
        assertEquals(listOf<Any?>("PlayerName", "Retained label"), labels)
    }

    @Test
    fun `clan snapshots and deltas use matching names and replacement identifiers`() {
        val scrubber = OldSchoolNameScrubber.forRecording(1, emptySequence())
        val key = 123456L
        val join =
            ClanChannelFull.ClanChannelFullJoinUpdate(
                key = key,
                updateNum = 1,
                clanName = "Example Clan",
                discardedBoolean = false,
                kickRank = 1,
                talkRank = 2,
                members = emptyList(),
            )
        val full =
            assertIs<ClanChannelFull>(
                roundTrip(GameServerProt.CLANCHANNEL_FULL, scrubber.scrubServer(ClanChannelFull(0, join))),
            )
        val event = ClanChannelDelta.ClanChannelDeltaUpdateBaseSettingsEvent("Example Clan", 2, 1)
        val delta =
            assertIs<ClanChannelDelta>(
                roundTrip(
                    GameServerProt.CLANCHANNEL_DELTA,
                    scrubber.scrubServer(ClanChannelDelta(0, key, 1, listOf(event))),
                ),
            )
        val updated = assertIs<ClanChannelFull.ClanChannelFullJoinUpdate>(full.update)
        assertNotEquals(key, updated.clanHash)
        assertEquals(updated.clanHash, delta.clanHash)
        assertEquals("Clan 1", updated.clanName)
        val settingsEvent = delta.events.single()
        val changedSettings = assertIs<ClanChannelDelta.ClanChannelDeltaUpdateBaseSettingsEvent>(settingsEvent)
        assertEquals(updated.clanName, changedSettings.clanName)

        val member = ClanSettingsFull.AffinedClanMember(987654L, 1, 0, 0, false)
        val settings =
            ClanSettingsFull.ClanSettingsFullJoinUpdate(
                1,
                0,
                "Example Clan",
                false,
                0,
                0,
                0,
                0,
                listOf(member),
                emptyList(),
                emptyList(),
                true,
                false,
            )
        val fullSettings = assertIs<ClanSettingsFull>(scrubber.scrubServer(ClanSettingsFull(0, settings)))
        val add = ClanSettingsDelta.ClanSettingsDeltaAddMemberUpdate(member.hash, null)
        val deltaSettings =
            assertIs<ClanSettingsDelta>(
                roundTrip(
                    GameServerProt.CLANSETTINGS_DELTA,
                    scrubber.scrubServer(ClanSettingsDelta(0, key, 1, listOf(add))),
                ),
            )
        val updatedSettings = assertIs<ClanSettingsFull.ClanSettingsFullJoinUpdate>(fullSettings.update)
        assertEquals("Clan 1", updatedSettings.clanName)
        val memberHash = updatedSettings.affinedMembers.single().hash
        assertNotEquals(member.hash, memberHash)
        val memberUpdate = deltaSettings.updates.single()
        val addedMember = assertIs<ClanSettingsDelta.ClanSettingsDeltaAddMemberUpdate>(memberUpdate)
        assertEquals(memberHash, addedMember.hash)
    }

    @Test
    fun `missing names use indices without inventing appearance blocks`() {
        val unnamed = update("")
        val absent = PlayerUpdateType.HighResolutionIdle(listOf(SayExtendedInfo("Walk on.")))
        val info = PlayerInfoV2(mapOf(1 to update(""), 514 to unnamed, 515 to absent))
        val scrubber = OldSchoolNameScrubber.forRecording(1, sequenceOf(info))
        val result = assertIs<PlayerInfoV2>(scrubber.scrubServer(info))
        assertEquals("PlayerName", blocks(result, 1).filterIsInstance<AppearanceExtendedInfo>().single().name)
        assertEquals("Player-514", blocks(result, 514).filterIsInstance<AppearanceExtendedInfo>().single().name)
        assertEquals(absent, result.updates.getValue(515))
    }

    @Test
    fun `URLs retain only their origin and reject unsafe or malformed values`() {
        val scrubber = OldSchoolNameScrubber.forRecording(1, emptySequence())
        val urls =
            mapOf(
                "https://secure.example.test/afterLogin?token=private-token&sig=private-signature#account" to
                    "https://secure.example.test",
                "http://example.test:8080/private/path?token=private-token" to "http://example.test:8080",
                "https://example.test" to "https://example.test",
                "https://user:password@example.test/private" to "",
                "https:///missing-host?token=private-token" to "",
                "//example.test/private?token=private-token" to "",
                "file:///private/account" to "",
                "javascript:alert('private-token')" to "",
                "not a URL" to "",
                "" to "",
            )
        for ((original, expected) in urls) {
            val result = scrubber.scrubServer(UrlOpen(original))
            assertEquals(UrlOpen(expected), roundTrip(GameServerProt.URL_OPEN, result))
            assertEquals(result, scrubber.scrubServer(result))
        }
    }

    private fun roundTrip(
        prot: GameServerProt,
        packet: IncomingServerGameMessage,
    ): IncomingServerGameMessage {
        val table = Unpooled.wrappedBuffer(ByteArray(256) { 8 })
        val huffman =
            try {
                HuffmanCodec.create(table)
            } finally {
                table.release()
            }
        val encoder = GamePacketEncoderV243(huffman)
        val cache = CacheProvider { error("Fixture does not use a game cache") }
        val decoder = ServerPacketDecoderServiceV243(huffman, cache)
        val bytes = Unpooled.wrappedBuffer(encoder.encode(prot, packet))
        return try {
            assertIs<IncomingServerGameMessage>(
                decoder.decode(prot.opcode, JagByteBuf(bytes), Session(1, AttributeMap())),
            )
        } finally {
            bytes.release()
        }
    }

    private fun blocks(
        info: PlayerInfoV2,
        player: Int,
    ): List<ExtendedInfo> {
        val update = info.updates.getValue(player)
        return assertIs<PlayerUpdateType.HighResolutionIdle>(update).extendedInfo
    }

    private fun update(
        name: String,
        vararg extensions: ExtendedInfo,
    ): PlayerUpdateType {
        return PlayerUpdateType.HighResolutionIdle(
            listOf(
                AppearanceExtendedInfo(
                    name,
                    42,
                    0,
                    false,
                    0,
                    0,
                    0,
                    0,
                    -1,
                    IntArray(12),
                    IntArray(12),
                    IntArray(5),
                    -1,
                    -1,
                    -1,
                    -1,
                    -1,
                    -1,
                    -1,
                    "private title",
                    "",
                    "",
                    false,
                    null,
                ),
                LegacyChatExtendedInfo(0, byteArrayOf(1, 2)),
            ) + extensions,
        )
    }
}
