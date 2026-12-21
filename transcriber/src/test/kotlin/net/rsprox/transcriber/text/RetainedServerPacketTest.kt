package net.rsprox.transcriber.text

import net.rsprox.cache.api.Cache
import net.rsprox.cache.api.CacheProvider
import net.rsprox.cache.api.rs3.Rs3Gameval
import net.rsprox.cache.api.type.ClientScriptArgument
import net.rsprox.cache.api.type.ClientScriptDefinition
import net.rsprox.cache.api.type.ClientScriptDefinitionProvider
import net.rsprox.cache.api.type.VarBitType
import net.rsprox.protocol.common.CoordFine
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.incoming.model.misc.user.ClickWorldMap
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.MoveSpeed
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ResetCustomisation
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.LegacyChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.OpaqueEntityInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityUpdateType
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.game.outgoing.model.map.RebuildRegionV2
import net.rsprox.protocol.game.outgoing.model.map.util.BuildArea
import net.rsprox.protocol.game.outgoing.model.map.util.RebuildRegionZone
import net.rsprox.protocol.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.game.outgoing.model.util.OpFlags
import net.rsprox.protocol.game.outgoing.model.varp.VarpLarge
import net.rsprox.protocol.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialEnclosedV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV4
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocDel
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapAnim
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV4
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjAddV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjUncustomise
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.map.RebuildRegion
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.SendPing
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddGroup
import net.rsprox.shared.ScriptVarType
import net.rsprox.shared.SessionMonitor
import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.filters.RegexFilter
import net.rsprox.shared.property.NopSymbolDictionary
import net.rsprox.shared.property.OmitFilteredPropertyTreeFormatter
import net.rsprox.shared.property.PropertyFormatterCollection
import net.rsprox.shared.property.PropertyTreeFormatter
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.SymbolDictionary
import net.rsprox.shared.property.regular.Rs3GamevalProperty
import net.rsprox.shared.settings.NopSettingSet
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.MessageConsumer
import net.rsprox.transcriber.prot.GameServerProt
import net.rsprox.transcriber.rs3.state.Rs3Npc
import net.rsprox.transcriber.rs3.state.Rs3Player
import net.rsprox.transcriber.rs3.state.Rs3SessionState
import net.rsprox.transcriber.rs3.text.Rs3PropertyFormatter
import net.rsprox.transcriber.rs3.text.TextRs3Transcriber
import net.rsprox.transcriber.state.Player
import net.rsprox.transcriber.state.SessionState
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType as OsrsPlayerUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.RunClientScript as Rs3RunClientScript

class RetainedServerPacketTest {
    @Test
    fun `world map clicks with an out-of-range level are transcribed instead of aborting`() {
        val fixture = Fixture()
        fixture.enabled += PropertyFilter.CLICKWORLDMAP
        fixture.state.currentProt = "CLICKWORLDMAP"
        val monitor = CaptureMonitor()
        val live = fixture.textTranscriber(monitor)

        for (packed in intArrayOf(-1, (15 shl 28) or (3200 shl 14) or 3201)) {
            assertTrue(live.onTranscribeStart())
            live.clickWorldMap(ClickWorldMap(CoordGrid(packed)))
            live.onTranscribeEnd()
        }

        assertEquals(
            listOf("[clickworldmap] coord=null", "[clickworldmap] coord=(3200, 3201, 15)"),
            monitor.captured.flatMap { fixture.format(fixture.project(it)) },
        )
    }

    @Test
    fun `retained UI can skip legacy rows while a text consumer still receives them`() {
        val fixture = Fixture()
        fixture.enabled += PropertyFilter.IF_SETTEXT
        fixture.state.currentProt = "IF_SETTEXT"
        val packet = IfSetText(162, 36, "Enter the Theatre")
        val expected = listOf("[if_settext] com=162:36, text=\"Enter the Theatre\"")
        val monitor = CaptureMonitor(needsLegacyTranscript = false)
        val live = fixture.textTranscriber(monitor)

        assertTrue(live.onTranscribeStart())
        live.ifSetText(packet)
        live.onTranscribeEnd()

        assertTrue(monitor.published.isEmpty())
        assertEquals(expected, fixture.format(fixture.project(monitor.captured.single())))

        val lines = mutableListOf<String>()
        val textConsumer =
            object : MessageConsumer {
                override fun consume(
                    formatter: PropertyTreeFormatter,
                    cycle: Int,
                    property: RootProperty,
                ) {
                    lines += formatter.format(property)
                }

                override fun close() {
                }
            }
        val withText = fixture.textTranscriber(monitor, listOf(textConsumer))
        assertTrue(withText.onTranscribeStart())
        withText.ifSetText(packet)
        withText.onTranscribeEnd()

        assertEquals(expected, lines)
    }

    @Test
    fun `osrs actor indicators can be toggled on captured extended info`() {
        val fixture = Fixture(cache = only<Cache>("getNpcType") { null })
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        val coordinate = CoordGrid(0, 3200, 3200)
        val world = fixture.state.createWorld(SessionState.ROOT_WORLD)
        world.createNpc(7, 100, "Npc", 0, 0, coordinate)
        fixture.state.overridePlayer(Player(3, "Player", coordinate))
        fixture.enabled +=
            listOf(
                PropertyFilter.PLAYER_INFO,
                PropertyFilter.PLAYER_EXT_INFO,
                PropertyFilter.PLAYER_SAY,
                PropertyFilter.NPC_INFO,
                PropertyFilter.NPC_EXT_INFO,
                PropertyFilter.NPC_SAY,
            )
        fixture.state.currentProt = "NPC_INFO_SMALL_V6"
        assertTrue(transcriber.onTranscribeStart())
        val npcUpdate =
            NpcUpdateType.Active(
                3200,
                3200,
                0,
                emptyList(),
                MoveSpeed.STATIONARY,
                listOf(SayExtendedInfo("Npc text")),
                false,
            )
        transcriber.npcInfoV6(NpcInfo(mapOf(7 to npcUpdate)))
        transcriber.onTranscribeEnd()
        fixture.state.currentProt = "PLAYER_INFO_V2"
        assertTrue(transcriber.onTranscribeStart())
        val playerUpdate = OsrsPlayerUpdateType.HighResolutionIdle(listOf(SayExtendedInfo("Player text")))
        transcriber.playerInfoV2(PlayerInfoV2(mapOf(3 to playerUpdate)))
        transcriber.onTranscribeEnd()
        val (npc, player) = monitor.captured

        fun say(entry: RetainedTranscriptEntry): String {
            return fixture.format(fixture.project(entry)).single { "[say]" in it }
        }

        assertTrue("npc=" !in say(npc) && "player=" !in say(player))
        fixture.settings += Setting.NPC_EXT_INFO_INDICATOR
        assertTrue("npc=(id=100)" in say(npc) && "player=" !in say(player))
        fixture.settings -= Setting.NPC_EXT_INFO_INDICATOR
        fixture.settings += Setting.PLAYER_EXT_INFO_INLINE
        assertTrue("npc=" !in say(npc) && "player=Player" in say(player))
    }

    @Test
    fun `extensions retained for encoding alone do not reveal actor rows`() {
        val fixture = Fixture(cache = only<Cache>("getNpcType") { null })
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        val coordinate = CoordGrid(0, 3200, 3200)
        fixture.state.createWorld(SessionState.ROOT_WORLD).createNpc(7, 100, "Npc", 0, 0, coordinate)
        fixture.state.overridePlayer(Player(3, "Player", coordinate))
        fixture.settings += listOf(Setting.PLAYER_INFO_HIDE_EMPTY, Setting.NPC_INFO_HIDE_EMPTY)
        fixture.enabled +=
            listOf(
                PropertyFilter.PLAYER_INFO,
                PropertyFilter.PLAYER_EXT_INFO,
                PropertyFilter.NPC_INFO,
                PropertyFilter.NPC_EXT_INFO,
            )
        val npcUpdate =
            NpcUpdateType.Active(
                3200,
                3200,
                0,
                emptyList(),
                MoveSpeed.STATIONARY,
                listOf(OpaqueEntityInfo(0x40, 0)),
                false,
            )
        val playerExtensions = listOf(LegacyChatExtendedInfo(0, byteArrayOf(1)), OpaqueEntityInfo(0x100000, 0))

        fixture.state.currentProt = "NPC_INFO_SMALL_V6"
        assertTrue(transcriber.onTranscribeStart())
        transcriber.npcInfoV6(NpcInfo(mapOf(7 to npcUpdate)))
        transcriber.onTranscribeEnd()

        fixture.state.currentProt = "PLAYER_INFO_V2"
        assertTrue(transcriber.onTranscribeStart())
        transcriber.playerInfoV2(PlayerInfoV2(mapOf(3 to OsrsPlayerUpdateType.HighResolutionIdle(playerExtensions))))
        transcriber.onTranscribeEnd()

        val (npc, player) = monitor.captured
        assertTrue(monitor.published.isEmpty())
        assertTrue(fixture.project(npc).isEmpty())
        assertTrue(fixture.project(player).isEmpty())
        fixture.enabled += PropertyFilter.NPC_MOVEMENT
        assertTrue(fixture.project(npc).isNotEmpty())
    }

    @Test
    fun `npc head resets use the head customisation transcript filter`() {
        val fixture = Fixture(cache = only<Cache>("getNpcType") { null })
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        val coordinate = CoordGrid(0, 3200, 3200)
        fixture.state.createWorld(SessionState.ROOT_WORLD).createNpc(7, 100, "Npc", 0, 0, coordinate)
        fixture.state.currentProt = "NPC_INFO_SMALL_V6"
        fixture.enabled +=
            listOf(
                PropertyFilter.NPC_INFO,
                PropertyFilter.NPC_EXT_INFO,
                PropertyFilter.NPC_HEAD_CUSTOMISATION,
            )
        val extensions = listOf(HeadCustomisationExtendedInfo(ResetCustomisation))
        val update = NpcUpdateType.Active(3200, 3200, 0, emptyList(), MoveSpeed.STATIONARY, extensions, false)

        assertTrue(transcriber.onTranscribeStart())
        transcriber.npcInfoV6(NpcInfo(mapOf(7 to update)))
        transcriber.onTranscribeEnd()

        val entry = monitor.captured.single()
        assertTrue(fixture.format(fixture.project(entry)).any { "[head_customisation]" in it })
        fixture.enabled -= PropertyFilter.NPC_HEAD_CUSTOMISATION
        fixture.enabled += PropertyFilter.NPC_BODY_CUSTOMISATION
        assertFalse(fixture.format(fixture.project(entry)).any { "customisation]" in it })
    }

    @Test
    fun `rs3 telemetry names and ids refresh after capture`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val transcriber =
            fixture.rs3Transcriber(
                monitor,
                Rs3SessionState().apply {
                    currentProt =
                        "TELEMETRY_GRID_ADD_GROUP"
                },
            )
        fixture.enabled += PropertyFilter.TELEMETRY_GRID
        fixture.settings += Setting.DISABLE_DICTIONARY_NAMES
        assertTrue(transcriber.onTranscribeStart())
        transcriber.telemetryGridAddGroup(TelemetryGridAddGroup(1, 0))
        transcriber.onTranscribeEnd()
        val entry = monitor.captured.single()
        assertTrue("id=1," in fixture.format(fixture.project(entry)).single())

        fixture.settings -= Setting.DISABLE_DICTIONARY_NAMES
        assertTrue("id=skills," in fixture.format(fixture.project(entry)).single())
        fixture.settings += Setting.SHOW_IDS_AFTER_SYMBOLS
        assertTrue("id=skills (1)," in fixture.format(fixture.project(entry)).single())
        fixture.settings += Setting.DISABLE_DICTIONARY_NAMES
        assertEquals(fixture.format(monitor.published), fixture.format(fixture.project(entry)))
    }

    @Test
    fun `osrs captured instance coordinates and zone layouts survive a map rebuild`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        val world = fixture.state.createWorld(SessionState.ROOT_WORLD)
        val area = BuildArea()
        area[0, 6, 6] = RebuildRegionZone(400, 405, 0, 0)
        area[0, 7, 6] = RebuildRegionZone(401, 405, 0, 0)
        world.rebuild(CoordGrid(0, 6400, 6400))
        world.setBuildArea(area, allowApproximateTranslation = true)
        fixture.enabled +=
            listOf(
                PropertyFilter.REBUILD,
                PropertyFilter.PLAYER_INFO,
                PropertyFilter.PLAYER_EXT_INFO,
                PropertyFilter.PLAYER_SAY,
            )
        fixture.state.currentProt = "REBUILD_REGION_V2"
        assertTrue(transcriber.onTranscribeStart())
        transcriber.rebuildRegionV2(RebuildRegionV2(806, 806, false, area))
        transcriber.onTranscribeEnd()

        fixture.state.overridePlayer(Player(3, "Inside", CoordGrid(0, 6450, 6452)))
        fixture.state.overridePlayer(Player(8, "Outside", CoordGrid(0, 6504, 6452)))
        val idle = OsrsPlayerUpdateType.HighResolutionIdle(listOf(SayExtendedInfo("Hello")))
        fixture.state.currentProt = "PLAYER_INFO_V2"
        assertTrue(transcriber.onTranscribeStart())
        transcriber.playerInfoV2(PlayerInfoV2(mapOf(3 to idle, 8 to idle)))
        transcriber.onTranscribeEnd()
        val (rebuild, actors) = monitor.captured
        area[0, 6, 6] = RebuildRegionZone(-1)
        world.setBuildArea(null)

        fun text(entry: RetainedTranscriptEntry): String {
            return fixture.format(fixture.project(entry)).joinToString("\n")
        }

        val expanded = text(rebuild)
        assertTrue("source=(3200, 3240, 0)" in expanded && "source=(3208, 3240, 0)" in expanded)
        assertTrue("coord=(6450, 6452, 0)" in text(actors))
        fixture.settings += Setting.TRANSLATE_INSTANCED_COORDS
        assertTrue("coord=(3202, 3244, 0)" in text(actors))
        assertTrue("coord=(6504, 6452, 0)" in text(actors))
        fixture.settings += Setting.COLLAPSE_INSTANCE_ZONES
        assertTrue("widthinzones=2, lengthinzones=1" in text(rebuild))
        assertTrue("coord=(3256, 3244, 0)" in text(actors))
        fixture.settings -= Setting.COLLAPSE_INSTANCE_ZONES
        assertEquals(expanded, text(rebuild))
        assertTrue("coord=(6504, 6452, 0)" in text(actors))
    }

    @Test
    fun `rs3 captured zone layouts and actor coordinates survive a scene change`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val state = Rs3SessionState()
        val transcriber = fixture.rs3Transcriber(monitor, state)
        val world = state.getActiveWorld()
        val firstPlane =
            mutableListOf(RebuildRegionZone(400, 405, 0, 0).packed, RebuildRegionZone(400, 406, 0, 0).packed)
        val templates = List(4) { level -> listOf(if (level == 0) firstPlane else listOf(-1, -1)) }
        val rebuildMessage =
            RebuildRegion(
                centerZoneZ = 806,
                reserved = 255,
                npcCoordinateBits = 8,
                format = 0,
                mode = 1,
                centerZoneX = 806,
                regionOriginX = 800,
                regionOriginZ = 800,
                rows = 1,
                columns = 2,
                templates = templates,
                sceneSize = 104,
            )
        world.rebuild(rebuildMessage)
        fixture.enabled +=
            listOf(
                PropertyFilter.REBUILD,
                PropertyFilter.PLAYER_INFO,
                PropertyFilter.PLAYER_EXT_INFO,
                PropertyFilter.PLAYER_SAY,
            )
        state.currentProt = "REBUILD_REGION"
        assertTrue(transcriber.onTranscribeStart())
        transcriber.rebuildRegion(rebuildMessage)
        transcriber.onTranscribeEnd()
        state.overridePlayer(Rs3Player(3, "Player", 0, 6402, 6404))
        state.currentProt = "PLAYER_INFO"
        assertTrue(transcriber.onTranscribeStart())
        val idle = PlayerUpdateType.HighResolutionIdle(listOf(PlayerExtendedInfo.SayV1("Hello")))
        transcriber.playerInfo(PlayerInfo(mapOf(3 to idle)))
        transcriber.onTranscribeEnd()
        val (rebuild, actors) = monitor.captured
        firstPlane[0] = -1
        world.rebuild(0, 0)

        fun text(entry: RetainedTranscriptEntry): String {
            return fixture.format(fixture.project(entry)).joinToString("\n")
        }

        val expanded = text(rebuild)
        assertTrue("source=(3200, 3240, 0)" in expanded && "source=(3200, 3248, 0)" in expanded)
        assertTrue("coord=(6402, 6404, 0)" in text(actors))
        fixture.settings += Setting.TRANSLATE_INSTANCED_COORDS
        assertTrue("coord=(3202, 3244, 0)" in text(actors))
        fixture.settings += Setting.COLLAPSE_INSTANCE_ZONES
        assertTrue("widthinzones=1, lengthinzones=2" in text(rebuild))
        fixture.settings -= Setting.COLLAPSE_INSTANCE_ZONES
        assertEquals(expanded, text(rebuild))
    }

    @Test
    fun `rs3 applies all dictionary modes to the same retained values`() {
        val fixture = Fixture()
        val official =
            object : SymbolDictionary by NopSymbolDictionary {
                override fun getRs3GamevalName(
                    id: Int,
                    type: Rs3Gameval,
                ): String? {
                    return if (id == 1) "official" else null
                }
            }
        val custom =
            object : SymbolDictionary by NopSymbolDictionary {
                override fun getRs3GamevalName(
                    id: Int,
                    type: Rs3Gameval,
                ): String {
                    return "custom_$id"
                }
            }
        val formatter = fixture.rs3Formatter(official, custom)
        val row =
            transcriptRoot("TEST") {
                child(Rs3GamevalProperty("shared", Rs3Gameval.OBJ, 1))
                child(Rs3GamevalProperty("fallback", Rs3Gameval.OBJ, 2))
            }

        assertEquals(listOf("[test] shared=custom_1, fallback=custom_2"), formatter.format(row))
        fixture.settings += Setting.USE_OFFICIAL_DICTIONARY
        assertEquals(listOf("[test] shared=official, fallback=2"), formatter.format(row))
        fixture.settings += Setting.PREFER_OFFICIAL_DICTIONARY
        assertEquals(listOf("[test] shared=official, fallback=custom_2"), formatter.format(row))
        fixture.settings += Setting.DISABLE_DICTIONARY_NAMES
        assertEquals(listOf("[test] shared=1, fallback=2"), formatter.format(row))
    }

    @Test
    fun `same captured values produce filtered and restored rows`() {
        val fixture = Fixture()
        val text = IfSetText(162, 36, "Enter the Theatre")
        val small = VarpSmall(VARP, 2)
        val large = VarpLarge(3079, 680925)

        fixture.state.setVarp(VARP, 7)
        fixture.state.setVarp(3079, 680924)
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        fixture.state.currentProt = "IF_SETTEXT"
        assertTrue(transcriber.onTranscribeStart())
        transcriber.ifSetText(text)
        transcriber.onTranscribeEnd()
        val retainedText = monitor.captured.single()
        fixture.begin("VARP_SMALL")
        val retainedSmall = fixture.transcriber.retainVarp(small.id, small.value)
        fixture.begin("VARP_LARGE")
        val retainedLarge = fixture.transcriber.retainVarp(large.id, large.value)

        // Moving the session state forward must not affect old rows.
        fixture.state.setVarp(VARP, 99)
        fixture.state.setVarp(3079, 680999)

        val packets =
            listOf(retainedText, RetainedTranscriptEntry(retainedSmall), RetainedTranscriptEntry(retainedLarge))

        fun view(
            showText: Boolean,
            showVarps: Boolean,
        ): List<String> {
            fixture.enabled.clear()
            fixture.enabled += PropertyFilter.VARBITS
            if (showText) fixture.enabled += PropertyFilter.IF_SETTEXT
            if (showVarps) fixture.enabled += PropertyFilter.VARP
            return fixture.format(packets.flatMap(fixture::project))
        }

        val all = view(showText = true, showVarps = true)
        val filtered = view(showText = false, showVarps = false)
        assertEquals(
            listOf(
                "[if_settext] com=162:36, text=\"Enter the Theatre\"",
                "[varp_small] id=42, old=7, new=2",
                "    [varbit] id=400, old=1, new=0",
                "    [varbit] id=401, old=1, new=0",
                "[varp_large] id=3079, old=680924, new=680925",
            ),
            all,
        )
        assertEquals(listOf("[varbit] id=400, old=1, new=0", "[varbit] id=401, old=1, new=0"), filtered)
        assertEquals(all, view(showText = true, showVarps = true))
        assertEquals("VARP_SMALL", retainedSmall.protocol)
        assertEquals(listOf(400, 401), retainedSmall.varbits.map { it.id })

        val row = fixture.project(retainedText).single()
        row.children
            .first()
            .children
            .add(row.children.last())
        row.children.clear()
        assertEquals(all, view(showText = true, showVarps = true))
    }

    @Test
    fun `normal handlers preserve filter and same-value behavior`() {
        val fixture = Fixture()
        fixture.begin("IF_SETTEXT")
        fixture.transcriber.ifSetText(IfSetText(162, 36, "Enter the Theatre"))
        assertTrue(fixture.state.root.isEmpty())
        fixture.enabled += PropertyFilter.IF_SETTEXT
        fixture.begin("IF_SETTEXT")
        fixture.transcriber.ifSetText(IfSetText(162, 36, "Enter the Theatre"))
        assertEquals(listOf("[if_settext] com=162:36, text=\"Enter the Theatre\""), fixture.format(fixture.state.root))

        fixture.enabled += PropertyFilter.VARP
        fixture.settings += Setting.HIDE_SAME_VALUE_VARPS
        fixture.state.setVarp(VARP, 2)
        fixture.begin("VARP_SMALL")
        fixture.transcriber.varpSmall(VarpSmall(VARP, 2))
        assertEquals(listOf("[varp_small] id=42, old=2, new=2"), fixture.format(fixture.state.root))
        fixture.enabled += PropertyFilter.VARBITS
        fixture.begin("VARP_SMALL")
        fixture.transcriber.varpSmall(VarpSmall(VARP, 2))
        assertTrue(fixture.state.root.isEmpty())

        fixture.settings += Setting.HIDE_UNNECESSARY_VARPS
        fixture.state.setVarp(VARP, 7)
        fixture.begin("VARP_LARGE")
        fixture.transcriber.varpLarge(VarpLarge(VARP, 2))
        assertEquals(
            listOf("[varbit] id=400, old=1, new=0", "[varbit] id=401, old=1, new=0"),
            fixture.format(fixture.state.root),
        )
    }

    @Test
    fun `revealing varbits keeps an already visible varp`() {
        val fixture = Fixture()
        fixture.enabled += PropertyFilter.VARP
        fixture.settings += Setting.HIDE_UNNECESSARY_VARPS
        fixture.state.setVarp(VARP, 7)
        fixture.begin("VARP_LARGE")
        val entry = RetainedTranscriptEntry(fixture.transcriber.retainVarp(VARP, 2))
        val view = fixture.view(entry, reveal = true)
        val parent = view.rows.single()
        val varbits = parent.children.filter { it.propertyName == "VARBIT" }
        assertEquals("VARP_LARGE", parent.prot)
        assertEquals(false, view.wasFiltered(parent))
        assertEquals(2, varbits.size)
        assertTrue(varbits.all(view::wasFiltered))
    }

    @Test
    fun `reveal shows omitted fields on an otherwise visible packet`() {
        val fixture = Fixture()
        val world = fixture.state.createWorld(SessionState.ROOT_WORLD)
        world.rebuild(CoordGrid(0, 3200, 3200))
        world.setActiveZone(8, 16, 0)
        fixture.begin("UPDATE_ZONE_PARTIAL_ENCLOSED_V2")
        fixture.enabled += listOf(PropertyFilter.ZONE_HEADER, PropertyFilter.OBJ_ADD)
        fixture.regexFilters += RegexFilter("update_zone_partial_enclosed_v2", Regex("ownership=none"), perLine = true)
        val item = ObjAddV3(995, 12, 1, 1, OpFlags(31), 0, 0, 0, false)
        val message = UpdateZonePartialEnclosedV2(8, 16, 0, listOf(item))
        val entry = RetainedTranscriptEntry(fixture.transcriber.retainEnclosedZone(message))
        val normal = fixture.format(fixture.view(entry, reveal = false).rows)
        assertTrue(normal.any { "count=12" in it })
        assertTrue(normal.none { "opflags=" in it || "ownership=" in it || "reveal=" in it })

        val revealed = fixture.view(entry, reveal = true)
        val objAdd =
            revealed.rows
                .single()
                .children
                .single { it.propertyName == "OBJ_ADD_V3" }
        assertFalse(revealed.wasFiltered(objAdd))
        val text = fixture.format(revealed.rows)
        assertTrue(text.any { "opflags=0b11111, reveal=0, despawn=0, ownership=none" in it })
        assertEquals(text, fixture.format(fixture.project(entry, ignoreFilters = true)))
        assertEquals(normal, fixture.format(fixture.view(entry, reveal = false).rows))
    }

    @Test
    fun `enclosed zone submessages keep capture order and coordinates across views`() {
        val fixture = Fixture()
        val world = fixture.state.createWorld(-1)
        world.rebuild(CoordGrid(0, 3200, 3200))
        world.setActiveZone(8, 16, 0)
        val message =
            UpdateZonePartialEnclosedV2(
                8,
                16,
                0,
                listOf(
                    LocDel(1, 2, 0, 3),
                    MapAnim(416, 0, 2, 3, 4),
                    LocAddChangeV4(5, 5, 6, 0, 1, OpFlags(31), null),
                    ObjAddV3(995, 12, 1, 1, OpFlags(31), 0, 0, 1, false),
                    ObjUncustomise(995, 12, 1, 1),
                    MapProjAnimV4(12, 1, 2, 3, 4, 5, 6, 8, -4, 1, 2, 3, 4),
                ),
            )
        fixture.begin("UPDATE_ZONE_PARTIAL_ENCLOSED_V2")
        val retained = fixture.transcriber.retainEnclosedZone(message)
        fixture.enabled +=
            setOf(
                PropertyFilter.ZONE_HEADER,
                PropertyFilter.LOC_DEL,
                PropertyFilter.MAP_ANIM,
                PropertyFilter.LOC_ADD_CHANGE,
                PropertyFilter.OBJ_ADD,
                PropertyFilter.OBJ_CUSTOMISE,
                PropertyFilter.MAP_PROJANIM,
            )
        val grouped = fixture.projection.project(retained)
        val groupedText = fixture.format(grouped)
        assertEquals("UPDATE_ZONE_PARTIAL_ENCLOSED_V2", retained.protocol)
        assertEquals((0..5).toList(), retained.submessages.map { it.ordinal })
        assertEquals(GameServerProt.LOC_ADD_CHANGE_V4.name, retained.submessages[2].protocol)
        assertEquals(GameServerProt.OBJ_UNCUSTOMISE.name, retained.submessages[4].protocol)
        assertEquals("[update_zone_partial_enclosed_v2] coord=(3208, 3216, 0)", groupedText.first())
        assertTrue(groupedText.any { it.startsWith("    [loc_add_change_v4] ") && "opflags" !in it })
        assertTrue(groupedText.any { it.startsWith("    [map_anim] ") && "delay" !in it })
        assertTrue(groupedText.any { "count=12" in it && "ownership=self" in it })
        assertTrue(groupedText.any { "[source]" in it && "(index=7)" in it })

        fixture.transcriber.updateZonePartialEnclosedV2(message)
        assertEquals(groupedText, fixture.format(fixture.state.root))

        fixture.enabled -= PropertyFilter.ZONE_HEADER
        fixture.enabled -= PropertyFilter.LOC_DEL
        val promoted = fixture.projection.project(retained)
        assertEquals(
            listOf("MAP_ANIM", "LOC_ADD_CHANGE_V4", "OBJ_ADD_V3", "OBJ_UNCUSTOMISE", "MAP_PROJANIM_V4"),
            promoted.map { it.prot },
        )
        fixture.begin("UPDATE_ZONE_PARTIAL_ENCLOSED_V2")
        fixture.transcriber.updateZonePartialEnclosedV2(message)
        assertEquals(fixture.format(promoted), fixture.format(fixture.state.root))
        assertEquals(listOf("[map_anim] id=416, height=2, coord=(3211, 3220, 0)"), fixture.format(promoted.take(1)))
        val entry = RetainedTranscriptEntry(retained)
        val normalView = fixture.view(entry, reveal = false)
        val revealView = fixture.view(entry, reveal = true)
        val revealZone = revealView.rows.single()
        val hiddenLoc = revealZone.children.first { it.propertyName == "LOC_DEL" }
        val visibleAnim = revealZone.children.first { it.propertyName == "MAP_ANIM" }
        assertTrue(revealView.wasFiltered(revealZone))
        assertTrue(revealView.wasFiltered(hiddenLoc))
        assertEquals(false, revealView.wasFiltered(visibleAnim))
        assertEquals(normalView.rowKey(normalView.rows.first()), revealView.rowKey(visibleAnim))

        // The captured fields and provenance survive both view mutations and moves to another zone.
        promoted
            .last()
            .children
            .first { it.propertyName == "SOURCE" }
            .children
            .clear()
        world.rebuild(CoordGrid(1, 6400, 6400))
        world.setActiveZone(24, 32, 1)
        fixture.enabled += PropertyFilter.ZONE_HEADER
        fixture.enabled += PropertyFilter.LOC_DEL
        assertEquals(groupedText, fixture.format(fixture.projection.project(retained)))
    }

    @Test
    fun `enclosed zone preserves an enabled header with no visible children`() {
        val fixture = Fixture()
        fixture.state.createWorld(-1).rebuild(CoordGrid(0, 3200, 3200))
        val message = UpdateZonePartialEnclosedV2(8, 16, 0, emptyList())
        fixture.begin("UPDATE_ZONE_PARTIAL_ENCLOSED_V2")
        val retained = fixture.transcriber.retainEnclosedZone(message)
        assertTrue(fixture.projection.project(retained).isEmpty())
        fixture.enabled += PropertyFilter.ZONE_HEADER
        assertEquals(
            listOf("[update_zone_partial_enclosed_v2] coord=(3208, 3216, 0)"),
            fixture.format(fixture.projection.project(retained)),
        )
    }

    @Test
    fun `opted in monitor can reveal a packet received while its filter was disabled`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        fixture.state.currentProt = "IF_OPENTOP"
        assertTrue(transcriber.onTranscribeStart())
        transcriber.ifOpenTop(IfOpenTop(162))
        transcriber.onTranscribeEnd()

        val packet = monitor.captured.single()
        assertEquals("IF_OPENTOP", packet.protocol)
        assertTrue(monitor.published.isEmpty())
        assertTrue(fixture.project(packet).isEmpty())
        val unfiltered = fixture.format(fixture.project(packet, ignoreFilters = true))
        assertEquals(1, unfiltered.size)
        assertTrue("162" in unfiltered.single())
        fixture.enabled += PropertyFilter.IF_OPENTOP
        val expected = fixture.format(fixture.project(packet))
        assertEquals(1, expected.size)
        assertTrue("162" in expected.single())
        fixture.regexFilters += RegexFilter("if_opentop", Regex("162"), perLine = false)
        assertTrue(fixture.project(packet).isEmpty())
        assertEquals(unfiltered, fixture.format(fixture.project(packet, ignoreFilters = true)))
        val reveal = fixture.view(packet, reveal = true)
        assertTrue(reveal.wasFiltered(reveal.rows.single()))
        fixture.regexFilters.clear()
        assertEquals(expected, fixture.format(fixture.project(packet)))
    }

    @Test
    fun `regex uses the current formatting when projecting an older packet`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        fixture.enabled += PropertyFilter.IF_SETTEXT
        fixture.regexFilters += RegexFilter("if_settext", Regex("'Welcome'"), perLine = true)
        fixture.state.currentProt = "IF_SETTEXT"
        assertTrue(transcriber.onTranscribeStart())
        transcriber.ifSetText(IfSetText(162, 36, "Welcome"))
        transcriber.onTranscribeEnd()
        val packet = monitor.captured.single()
        assertEquals(1, fixture.view(packet, reveal = false).rows.size)

        fixture.settings += Setting.PREFER_SINGLE_QUOTE_ON_STRINGS
        assertTrue(fixture.view(packet, reveal = false).rows.isEmpty())
        val revealed = fixture.view(packet, reveal = true)
        assertTrue(revealed.wasFiltered(revealed.rows.single()))
    }

    @Test
    fun `osrs clientscript arguments refresh types layout and formatting after capture`() {
        val fixture = Fixture(clientScriptDefinition("obj", "string"))
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        fixture.state.currentProt = "RUNCLIENTSCRIPT"
        fixture.enabled += PropertyFilter.RUNCLIENTSCRIPT
        fixture.settings += Setting.COLLAPSE_CLIENTSCRIPT_PARAMS
        val message = RunClientScript(12, listOf(4151, "hello"))
        assertTrue(transcriber.onTranscribeStart())
        transcriber.runClientScript(message)
        transcriber.onTranscribeEnd()
        val entry = monitor.captured.single()

        fun text(): String {
            return fixture.format(fixture.project(entry)).joinToString("\n")
        }

        val initial = """[runclientscript] id=12, types=[int, string], values=[4151, "hello"]"""
        assertEquals(initial, fixture.format(monitor.published).single())
        assertEquals(initial, text())
        fixture.settings += Setting.INFER_CLIENTSCRIPT_TYPES
        assertTrue("types=[obj, string]" in text())
        fixture.dictionary =
            object : SymbolDictionary by NopSymbolDictionary {
                override fun getScriptVarTypeName(
                    id: Int,
                    type: ScriptVarType,
                ): String? {
                    return if (id == 4151 && type == ScriptVarType.OBJ) "whip" else null
                }
            }
        fixture.settings += listOf(Setting.SHOW_IDS_AFTER_SYMBOLS, Setting.PREFER_SINGLE_QUOTE_ON_STRINGS)
        assertTrue("values=[whip (4151), 'hello']" in text())
        fixture.regexFilters += RegexFilter("runclientscript", Regex("whip"), perLine = true)
        assertTrue(fixture.project(entry).isEmpty())
        val reveal = fixture.view(entry, reveal = true)
        assertTrue(reveal.wasFiltered(reveal.rows.single()))
        fixture.regexFilters.clear()

        fixture.settings -= Setting.SHOW_IDS_AFTER_SYMBOLS
        assertTrue("values=[whip, 'hello']" in text())
        fixture.settings -= Setting.COLLAPSE_CLIENTSCRIPT_PARAMS
        val expanded = text()
        assertTrue("[params]" in expanded && "type=obj, value=whip" in expanded && "value='hello'" in expanded)
        val classic = CaptureMonitor(retainsTranscript = false)
        val classicTranscriber = fixture.textTranscriber(classic)
        assertTrue(classicTranscriber.onTranscribeStart())
        classicTranscriber.runClientScript(message)
        classicTranscriber.onTranscribeEnd()
        assertEquals(expanded, fixture.format(classic.published).joinToString("\n"))
    }

    @Test
    fun `retained osrs clientscript arrays use captured values and refresh quotes in both layouts`() {
        val fixture = Fixture(clientScriptDefinition("intarray", "stringarray", "long"))
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        fixture.state.currentProt = "RUNCLIENTSCRIPT"
        fixture.enabled += PropertyFilter.RUNCLIENTSCRIPT
        fixture.settings += Setting.COLLAPSE_CLIENTSCRIPT_PARAMS
        val integers = intArrayOf(1, -2)
        val longText = "text".repeat(20)
        val strings = arrayOf(longText)
        val types = charArrayOf('W', 'X', 'Ï')
        assertTrue(transcriber.onTranscribeStart())
        transcriber.runClientScript(RunClientScript(12, types, listOf(integers, strings, 20000000000L)))
        transcriber.onTranscribeEnd()
        val entry = monitor.captured.single()
        integers[0] = 9
        strings[0] = "changed"
        types[0] = 'i'

        fun text(): String {
            return fixture.format(fixture.project(entry)).joinToString("\n")
        }

        assertTrue("values=[int[1, -2], string[\"$longText\"], 20000000000]" in text())
        fixture.settings += Setting.PREFER_SINGLE_QUOTE_ON_STRINGS
        assertTrue("values=[int[1, -2], string['$longText'], 20000000000]" in text())
        fixture.settings -= Setting.COLLAPSE_CLIENTSCRIPT_PARAMS
        assertTrue("stringarray, string['$longText']" in text())
    }

    @Test
    fun `rs3 clientscript inference refreshes retained skill arguments`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val state = Rs3SessionState(ClientScriptDefinitionProvider { clientScriptDefinition("stat") })
        state.currentProt = "RUNCLIENTSCRIPT"
        val transcriber = fixture.rs3Transcriber(monitor, state)
        fixture.enabled += PropertyFilter.RUNCLIENTSCRIPT
        assertTrue(transcriber.onTranscribeStart())
        transcriber.runClientScript(Rs3RunClientScript(12, charArrayOf('i'), listOf(1)))
        transcriber.onTranscribeEnd()
        val entry = monitor.captured.single()
        val initial = fixture.view(entry, reveal = false)
        val initialArgs =
            initial.rows
                .single()
                .children
                .last()
        assertTrue(fixture.format(initial.rows).any { "type=int, value=1" in it })

        fixture.settings += listOf(Setting.INFER_CLIENTSCRIPT_TYPES, Setting.COLLAPSE_CLIENTSCRIPT_PARAMS)
        val updated = fixture.view(entry, reveal = false)
        assertTrue(fixture.format(updated.rows).any { "type=stat, value=defence" in it })
        assertEquals(
            initial.rowKey(initialArgs),
            updated.rowKey(
                updated.rows
                    .single()
                    .children
                    .last(),
            ),
        )
        fixture.settings -= Setting.INFER_CLIENTSCRIPT_TYPES
        assertEquals(fixture.format(initial.rows), fixture.format(fixture.project(entry)))
    }

    @Test
    fun `empty world entity updates respond to settings after capture`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        fixture.enabled += PropertyFilter.WORLDENTITY_INFO
        fixture.settings += Setting.WORLDENTITY_INFO_HIDE_EMPTY
        fixture.state.currentProt = "WORLDENTITY_INFO"
        assertTrue(transcriber.onTranscribeStart())
        transcriber.worldEntityInfo(WorldEntityInfo(mapOf(3 to WorldEntityUpdateType.Idle)))
        transcriber.onTranscribeEnd()
        val entry = monitor.captured.single()
        assertTrue(monitor.published.isEmpty())
        assertTrue(fixture.view(entry, reveal = false).rows.isEmpty())

        fixture.settings -= Setting.WORLDENTITY_INFO_HIDE_EMPTY
        assertTrue(
            fixture
                .view(entry, reveal = false)
                .rows
                .single()
                .children
                .isEmpty(),
        )
        fixture.settings += Setting.WORLDENTITY_INFO_HIDE_EMPTY
        assertTrue(fixture.view(entry, reveal = false).rows.isEmpty())
    }

    @Test
    fun `world entity movement and add offsets use current coordinate settings`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        fixture.state.currentProt = "WORLDENTITY_INFO"
        fixture.state.createWorld(SessionState.ROOT_WORLD)
        fixture.state.createWorld(5).apply {
            level = 1
            coord = CoordGrid(1, 3200, 3200)
            coordFine = CoordFine(3200 * 128, 0, 3200 * 128)
        }
        fixture.enabled += PropertyFilter.WORLDENTITY_INFO
        fixture.settings += Setting.WORLDENTITY_INFO_DECIMAL_COORDS
        val position = CoordFine(3200 * 128 + 96, 25, 3201 * 128 + 32)
        val spawn = CoordFine(3200 * 128 + 64, 0, 3200 * 128)
        val message =
            WorldEntityInfo(
                mapOf(
                    5 to WorldEntityUpdateType.ActiveV2(512, position, false),
                    9 to WorldEntityUpdateType.LowResolutionToHighResolutionV3(100, 8, 8, 512, 0, spawn),
                ),
            )
        assertTrue(transcriber.onTranscribeStart())
        transcriber.worldEntityInfo(message)
        transcriber.onTranscribeEnd()
        val entry = monitor.captured.single()

        fun text(): String {
            return fixture.format(fixture.project(entry)).joinToString("\n")
        }

        val initial = text()
        assertEquals(fixture.format(monitor.published).joinToString("\n"), initial)
        assertTrue("newcoord=(3200.75, 3201.25, 1), finey=25" in initial)
        assertTrue("finex=" !in initial && "finez=" !in initial)

        fixture.settings -= Setting.WORLDENTITY_INFO_DECIMAL_COORDS
        val grid = text()
        assertTrue("newcoord=(3200, 3201, 1), finex=96, finey=25, finez=32" in grid)
        assertTrue("finex=64, finez=0" in grid)
        assertTrue("finey=0" !in grid)
        assertTrue(fixture.format(fixture.view(entry, reveal = true).rows).any { "finex=64, finey=0, finez=0" in it })

        fixture.settings += listOf(Setting.WORLDENTITY_INFO_DECIMAL_COORDS, Setting.CONVERT_COORD_TO_JAGCOORD)
        val jag = text()
        assertTrue("newcoord=(1_50_50_0_1), finex=96, finey=25, finez=32" in jag)
        val classic = CaptureMonitor(retainsTranscript = false)
        val classicTranscriber = fixture.textTranscriber(classic)
        assertTrue(classicTranscriber.onTranscribeStart())
        classicTranscriber.worldEntityInfo(message)
        classicTranscriber.onTranscribeEnd()
        assertEquals(jag, fixture.format(classic.published).joinToString("\n"))

        fixture.settings -= Setting.CONVERT_COORD_TO_JAGCOORD
        assertEquals(initial, text())
    }

    @Test
    fun `osrs skip first tick hides and restores even dedicated retained packets`() {
        val fixture = Fixture()
        fixture.settings += Setting.SKIP_FIRST_TICK
        fixture.enabled += PropertyFilter.VARP
        fixture.state.currentProt = "VARP_LARGE"
        val classic = fixture.textTranscriber(CaptureMonitor(retainsTranscript = false))
        assertFalse(classic.onTranscribeStart())
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)

        assertTrue(transcriber.onTranscribeStart())
        transcriber.varpLarge(VarpLarge(VARP, 2))
        transcriber.onTranscribeEnd()
        assertTrue(monitor.published.isEmpty())
        fixture.state.incrementCycle()
        assertTrue(transcriber.onTranscribeStart())
        transcriber.varpLarge(VarpLarge(VARP, 3))
        transcriber.onTranscribeEnd()
        val (first, later) = monitor.captured
        assertEquals(1, monitor.published.size)
        assertTrue(fixture.project(later).isNotEmpty())
        assertTrue(fixture.view(first, reveal = true).rows.isEmpty())

        fixture.settings -= Setting.SKIP_FIRST_TICK
        assertTrue(fixture.format(fixture.project(first)).any { "new=2" in it })
        fixture.settings += Setting.SKIP_FIRST_TICK
        assertTrue(fixture.project(first, ignoreFilters = true).isEmpty())
        assertTrue(fixture.project(later).isNotEmpty())
    }

    @Test
    fun `rs3 lobby and first world tick respond independently to settings after capture`() {
        val fixture = Fixture()
        fixture.settings += listOf(Setting.SKIP_FIRST_TICK, Setting.HIDE_RS3_LOBBY)
        fixture.enabled += PropertyFilter.SEND_PING
        val monitor = CaptureMonitor()
        val lobbyState = Rs3SessionState(isLobby = true).apply { currentProt = "SEND_PING" }
        val worldState = Rs3SessionState().apply { currentProt = "SEND_PING" }
        val classic = CaptureMonitor(retainsTranscript = false)
        assertFalse(fixture.rs3Transcriber(classic, lobbyState).onTranscribeStart())
        assertFalse(fixture.rs3Transcriber(classic, worldState).onTranscribeStart())
        val lobby = fixture.rs3Transcriber(monitor, lobbyState)
        val world = fixture.rs3Transcriber(monitor, worldState)

        assertTrue(lobby.onTranscribeStart())
        lobby.sendPing(SendPing(1, 2))
        lobby.onTranscribeEnd()
        assertTrue(world.onTranscribeStart())
        world.sendPing(SendPing(3, 4))
        world.onTranscribeEnd()
        val (fromLobby, fromWorld) = monitor.captured
        assertTrue(monitor.published.isEmpty())
        assertTrue(fromLobby.isRs3Lobby)
        assertFalse(fromWorld.isRs3Lobby)
        assertTrue(fixture.view(fromLobby, reveal = true).rows.isNotEmpty())
        assertTrue(fixture.project(fromLobby, ignoreFilters = true).isNotEmpty())
        assertTrue(fixture.view(fromWorld, reveal = true).rows.isEmpty())

        fixture.settings -= Setting.HIDE_RS3_LOBBY
        assertTrue(fixture.project(fromLobby).isNotEmpty())
        assertTrue(fixture.project(fromWorld).isEmpty())
        fixture.settings += Setting.HIDE_RS3_LOBBY
        fixture.settings -= Setting.SKIP_FIRST_TICK
        assertTrue(fixture.project(fromLobby).isEmpty())
        assertTrue(fixture.project(fromWorld).isNotEmpty())
    }

    @Test
    fun `actor indices and exactmove delays respond to settings after capture`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val state = Rs3SessionState().apply { currentProt = "PLAYER_INFO" }
        state.overridePlayer(Rs3Player(3, "Player", 0, 3200, 3201))
        state.getActiveWorld().updateNpc(17, Rs3Npc(17, 100, "Npc", CoordGrid(0, 3202, 3203)))
        val transcriber = fixture.rs3Transcriber(monitor, state)
        fixture.enabled +=
            listOf(
                PropertyFilter.PLAYER_INFO,
                PropertyFilter.PLAYER_EXT_INFO,
                PropertyFilter.PLAYER_FACING,
                PropertyFilter.PLAYER_EXACTMOVE,
            )
        fixture.settings +=
            listOf(Setting.PLAYER_HIDE_INDEX, Setting.HIDE_NPC_INDICES, Setting.EXACTMOVE_SUBTRACT_FIRST_DELAY)
        val move = PlayerExtendedInfo.ExactMove(0, 0, 1, 0, 0, 0, delay1 = 2, delay2 = 9, angle = 512)
        val facing = PlayerExtendedInfo.FaceEntity((1 shl 16) or 17)
        assertTrue(transcriber.onTranscribeStart())
        transcriber.playerInfo(PlayerInfo(mapOf(3 to PlayerUpdateType.HighResolutionIdle(listOf(facing, move)))))
        transcriber.onTranscribeEnd()
        val entry = monitor.captured.single()

        fun formattedEntry(): String {
            return fixture.format(fixture.view(entry, reveal = false).rows).joinToString("\n")
        }

        val initial = formattedEntry()
        assertEquals(fixture.format(monitor.published).joinToString("\n"), initial)
        assertTrue("index=" !in initial)
        assertTrue("delay=2" in initial && "duration=7" in initial)

        fixture.settings -= Setting.PLAYER_HIDE_INDEX
        assertTrue("index=3" in formattedEntry() && "index=17" !in formattedEntry())
        fixture.settings -= Setting.HIDE_NPC_INDICES
        assertTrue("index=3" in formattedEntry() && "index=17" in formattedEntry())

        fixture.settings -= Setting.EXACTMOVE_SUBTRACT_FIRST_DELAY
        val raw = formattedEntry()
        assertTrue("duration=" !in raw)
        assertTrue("delay1=2" in raw && "delay2=9" in raw)
        assertTrue(raw.indexOf("to1=") < raw.indexOf("delay1="))
        assertTrue(raw.indexOf("delay1=") < raw.indexOf("to2="))
        assertTrue(raw.indexOf("to2=") < raw.indexOf("delay2="))
        fixture.settings +=
            listOf(Setting.PLAYER_HIDE_INDEX, Setting.HIDE_NPC_INDICES, Setting.EXACTMOVE_SUBTRACT_FIRST_DELAY)
        assertEquals(initial, formattedEntry())
    }

    @Test
    fun `rs3 player movement and masks can be restored independently`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val transcriber = fixture.rs3Transcriber(monitor)
        val message =
            PlayerInfo(
                mapOf(
                    3 to
                        PlayerUpdateType.HighResolutionMovement(
                            teleport = false,
                            level = 0,
                            x = 3200,
                            z = 3201,
                            movementMode = 2,
                            steps = emptyList(),
                            extendedInfo = listOf(PlayerExtendedInfo.SayV1("Hello")),
                        ),
                ),
            )
        fixture.settings += Setting.PLAYER_INFO_HIDE_EMPTY
        assertTrue(transcriber.onTranscribeStart())
        transcriber.playerInfo(message)
        transcriber.onTranscribeEnd()
        val entry = monitor.captured.single()
        assertTrue(monitor.published.isEmpty())

        fixture.enabled += PropertyFilter.PLAYER_INFO
        assertTrue(fixture.project(entry).isEmpty())
        fixture.enabled += PropertyFilter.PLAYER_MOVEMENT
        val movement = fixture.format(fixture.project(entry))
        assertTrue(movement.any { "newcoord" in it })
        assertTrue(movement.none { "Hello" in it })

        fixture.enabled -= PropertyFilter.PLAYER_MOVEMENT
        fixture.enabled += PropertyFilter.PLAYER_EXT_INFO
        assertTrue(fixture.project(entry).isEmpty())
        fixture.enabled += PropertyFilter.PLAYER_SAY
        val mask = fixture.format(fixture.project(entry))
        assertTrue(mask.any { "Hello" in it })
        assertTrue(mask.none { "newcoord" in it })

        fixture.enabled += PropertyFilter.PLAYER_MOVEMENT
        val all = fixture.format(fixture.project(entry))
        assertTrue(all.any { "newcoord" in it })
        assertTrue(all.any { "Hello" in it })
    }

    @Test
    fun `osrs local player only can restore another player's update after capture`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val transcriber = fixture.textTranscriber(monitor)
        fixture.state.currentProt = "PLAYER_INFO_V2"
        fixture.state.createWorld(SessionState.ROOT_WORLD)
        fixture.state.localPlayerIndex = 3
        fixture.state.overridePlayer(Player(3, "Local", CoordGrid(0, 3200, 3201)))
        fixture.state.overridePlayer(Player(8, "Other", CoordGrid(0, 3202, 3203)))
        fixture.settings += Setting.PLAYER_INFO_LOCAL_PLAYER_ONLY
        fixture.enabled += listOf(PropertyFilter.PLAYER_INFO, PropertyFilter.PLAYER_EXT_INFO, PropertyFilter.PLAYER_SAY)
        val message =
            PlayerInfoV2(
                mapOf(
                    3 to OsrsPlayerUpdateType.HighResolutionIdle(listOf(SayExtendedInfo("Local text"))),
                    8 to OsrsPlayerUpdateType.HighResolutionIdle(listOf(SayExtendedInfo("Other text"))),
                ),
            )
        assertTrue(transcriber.onTranscribeStart())
        transcriber.playerInfoV2(message)
        transcriber.onTranscribeEnd()

        fixture.state.localPlayerIndex = 8
        assertLocalPlayerOnlyUpdates(fixture, monitor)
    }

    @Test
    fun `rs3 local player only refreshes retained updates and respects hide empty`() {
        val fixture = Fixture()
        val monitor = CaptureMonitor()
        val state =
            Rs3SessionState().apply {
                currentProt = "PLAYER_INFO"
                localPlayerIndex = 3
            }
        val transcriber = fixture.rs3Transcriber(monitor, state)
        fixture.settings += listOf(Setting.PLAYER_INFO_LOCAL_PLAYER_ONLY, Setting.PLAYER_INFO_HIDE_EMPTY)
        fixture.enabled += listOf(PropertyFilter.PLAYER_INFO, PropertyFilter.PLAYER_EXT_INFO, PropertyFilter.PLAYER_SAY)
        val local = PlayerUpdateType.HighResolutionIdle(listOf(PlayerExtendedInfo.SayV1("Local text")))
        val other = PlayerUpdateType.HighResolutionIdle(listOf(PlayerExtendedInfo.SayV1("Other text")))
        assertTrue(transcriber.onTranscribeStart())
        transcriber.playerInfo(PlayerInfo(mapOf(3 to local, 8 to other)))
        transcriber.onTranscribeEnd()

        assertLocalPlayerOnlyUpdates(fixture, monitor)

        assertTrue(transcriber.onTranscribeStart())
        transcriber.playerInfo(PlayerInfo(mapOf(8 to other)))
        transcriber.onTranscribeEnd()
        val otherOnly = monitor.captured.last()
        assertEquals(1, monitor.published.size)
        assertTrue(fixture.project(otherOnly).isEmpty())
        fixture.settings -= Setting.PLAYER_INFO_LOCAL_PLAYER_ONLY
        assertTrue(fixture.format(fixture.project(otherOnly)).any { "Other text" in it })
    }

    private fun assertLocalPlayerOnlyUpdates(
        fixture: Fixture,
        monitor: CaptureMonitor,
    ) {
        val entry = monitor.captured.single()
        val local = fixture.format(fixture.project(entry))
        assertEquals(local, fixture.format(monitor.published))
        assertTrue(local.any { "Local text" in it })
        assertTrue(local.none { "Other text" in it })
        assertTrue(fixture.format(fixture.view(entry, reveal = true).rows).none { "Other text" in it })

        fixture.settings -= Setting.PLAYER_INFO_LOCAL_PLAYER_ONLY
        val all = fixture.format(fixture.project(entry))
        assertTrue(all.any { "Local text" in it })
        assertTrue(all.any { "Other text" in it })
        fixture.settings += Setting.PLAYER_INFO_LOCAL_PLAYER_ONLY
        assertEquals(local, fixture.format(fixture.project(entry)))
    }

    private class CaptureMonitor(
        override val retainsTranscript: Boolean = true,
        override val needsLegacyTranscript: Boolean = true,
    ) : SessionMonitor<Unit> by only<SessionMonitor<Unit>>("unused", { error("Unexpected monitor event") }),
        RetainedTranscriptMonitor {
        val captured = mutableListOf<RetainedTranscriptEntry>()
        val published = mutableListOf<RootProperty>()

        override fun onRetainedTranscript(
            cycle: Int,
            entry: RetainedTranscriptEntry,
        ) {
            captured += entry
        }

        override fun onTranscribe(
            cycle: Int,
            property: RootProperty,
        ) {
            published += property
        }
    }

    private class Fixture(
        clientScriptDefinition: ClientScriptDefinition? = null,
        private val cache: Cache = only<Cache>("getClientScriptDefinition") { checkNotNull(clientScriptDefinition) },
    ) {
        val enabled = mutableSetOf<PropertyFilter>()
        val settings = mutableSetOf<Setting>()
        val regexFilters = mutableListOf<RegexFilter>()
        private val filterSet =
            object : PropertyFilterSet by only<PropertyFilterSet>("unused", { error("Unexpected filter call") }) {
                override fun get(filter: PropertyFilter): Boolean {
                    return filter in enabled
                }

                override fun getRegexFilters(): List<RegexFilter> {
                    return regexFilters.toList()
                }
            }
        private val settingSet =
            object : SettingSet by NopSettingSet {
                override fun get(setting: Setting): Boolean {
                    return setting in settings
                }
            }
        private val settingStore = only<SettingSetStore>("getActive") { settingSet }
        private val filterStore = only<PropertyFilterSetStore>("getActive") { filterSet }
        val projection = ServerTranscriptProjection(filterSet, settingStore::getActive)
        var dictionary: SymbolDictionary = NopSymbolDictionary
        private val formatters = PropertyFormatterCollection.withDictionary(settingSet) { dictionary }
        private val formatter = OmitFilteredPropertyTreeFormatter(formatters)
        val state = SessionState(243, settingStore)
        val transcriber =
            TextServerPacketTranscriber(
                state,
                cache,
                filterStore,
                settingStore,
                formatters,
            )

        init {
            state.associateVarbits(listOf(bit(400, 0), bit(401, 2)))
        }

        fun begin(protocol: String) {
            state.deleteRoot()
            state.currentProt = protocol
            state.setRoot()
        }

        fun format(rows: List<RootProperty>): List<String> {
            return rows.flatMap(formatter::format)
        }

        fun project(
            entry: RetainedTranscriptEntry,
            ignoreFilters: Boolean = false,
        ): List<RootProperty> {
            return entry.project(filterSet, settingSet, formatter, ignoreFilters)
        }

        fun view(
            entry: RetainedTranscriptEntry,
            reveal: Boolean,
        ): RetainedTranscriptView {
            return entry.view(filterSet, settingSet, formatter, reveal)
        }

        fun textTranscriber(
            monitor: CaptureMonitor,
            consumers: List<MessageConsumer> = emptyList(),
        ): TextTranscriber {
            return TextTranscriber(
                CacheProvider { cache },
                state,
                MonitoredMessageConsumerContainer(TextMessageConsumerContainer(consumers), monitor),
                formatter,
                filterStore,
                settingStore,
            )
        }

        fun rs3Transcriber(
            monitor: CaptureMonitor,
            state: Rs3SessionState = Rs3SessionState().apply { currentProt = "PLAYER_INFO" },
        ): TextRs3Transcriber {
            return TextRs3Transcriber(
                state,
                MonitoredMessageConsumerContainer(TextMessageConsumerContainer(emptyList()), monitor),
                formatter,
                filterStore,
                settingStore,
            )
        }

        fun rs3Formatter(
            official: SymbolDictionary,
            custom: SymbolDictionary,
        ): OmitFilteredPropertyTreeFormatter {
            return Rs3PropertyFormatter.create(settingStore, official, ClientScriptDefinitionProvider.EMPTY) { custom }
        }
    }

    private companion object {
        const val VARP = 42

        fun clientScriptDefinition(vararg types: String): ClientScriptDefinition {
            return ClientScriptDefinition(
                "script",
                "test_script",
                types.map { ClientScriptArgument(it, "") },
                emptyList(),
            )
        }

        fun bit(
            id: Int,
            bit: Int,
        ): VarBitType {
            return object : VarBitType {
                override val id = id
                override val basevar = VARP
                override val startbit = bit
                override val endbit = bit
            }
        }

        inline fun <reified T> only(
            method: String,
            crossinline body: (Array<out Any?>) -> Any?,
        ): T {
            return T::class.java.cast(
                Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, invoked, args ->
                    check(invoked.name == method) { "Unexpected fixture call: ${invoked.name}" }
                    body(args ?: emptyArray())
                },
            )
        }
    }
}
