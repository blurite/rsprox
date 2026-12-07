package net.rsprox.transcriber.text

import net.rsprox.cache.api.Cache
import net.rsprox.cache.api.CacheProvider
import net.rsprox.cache.api.rs3.Rs3Gameval
import net.rsprox.cache.api.type.ClientScriptDefinitionProvider
import net.rsprox.cache.api.type.VarBitType
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetText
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
import net.rsprox.shared.SessionMonitor
import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.filters.RegexFilter
import net.rsprox.shared.property.NopSymbolDictionary
import net.rsprox.shared.property.OmitFilteredPropertyTreeFormatter
import net.rsprox.shared.property.PropertyFormatterCollection
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.SymbolDictionary
import net.rsprox.shared.property.regular.Rs3GamevalProperty
import net.rsprox.shared.settings.NopSettingSet
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.prot.GameServerProt
import net.rsprox.transcriber.rs3.state.Rs3SessionState
import net.rsprox.transcriber.rs3.text.Rs3PropertyFormatter
import net.rsprox.transcriber.rs3.text.TextRs3Transcriber
import net.rsprox.transcriber.state.SessionState
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RetainedServerPacketTest {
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

    private class CaptureMonitor :
        SessionMonitor<Unit> by only<SessionMonitor<Unit>>("unused", { error("Unexpected monitor event") }),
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

    private class Fixture {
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
        private val cache = only<Cache>("unused") { error("Cache lookup in preview fixture") }
        val projection = ServerTranscriptProjection(filterSet, settingStore::getActive)
        private val formatters = PropertyFormatterCollection.withDictionary(settingSet) { NopSymbolDictionary }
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

        fun textTranscriber(monitor: CaptureMonitor): TextTranscriber {
            return TextTranscriber(
                CacheProvider { cache },
                state,
                MonitoredMessageConsumerContainer(TextMessageConsumerContainer(emptyList()), monitor),
                formatter,
                filterStore,
                settingStore,
            )
        }

        fun rs3Transcriber(monitor: CaptureMonitor): TextRs3Transcriber {
            val state = Rs3SessionState().apply { currentProt = "PLAYER_INFO" }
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
