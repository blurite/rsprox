package net.rsprox.protocol.encoder

import net.rsprot.crypto.xtea.XteaKey
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.map.RebuildLoginV2
import net.rsprox.protocol.game.outgoing.model.map.RebuildNormalV2
import net.rsprox.protocol.game.outgoing.model.map.RebuildNormalV3
import net.rsprox.protocol.game.outgoing.model.map.RebuildRegion
import net.rsprox.protocol.game.outgoing.model.map.RebuildRegionV2
import net.rsprox.protocol.game.outgoing.model.map.RebuildWorldEntity
import net.rsprox.protocol.game.outgoing.model.map.RebuildWorldEntityV2
import net.rsprox.protocol.game.outgoing.model.map.util.BuildArea
import net.rsprox.protocol.game.outgoing.model.map.util.RebuildRegionZone
import net.rsprox.protocol.game.outgoing.model.specific.LocAnimSpecific
import net.rsprox.protocol.game.outgoing.model.specific.MapAnimSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjAddSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjCountSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjCustomiseSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjCustomiseSpecificV2
import net.rsprox.protocol.game.outgoing.model.specific.ObjDelSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjEnabledOpsSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ObjUncustomiseSpecific
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV3
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV4
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV5
import net.rsprox.protocol.game.outgoing.model.util.OpFlags
import net.rsprox.protocol.game.outgoing.model.worldentity.SetActiveWorld
import net.rsprox.protocol.game.outgoing.model.worldentity.SetActiveWorldV2
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZoneFullFollowsV2
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialEnclosedV2
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialFollowsV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAnim
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocDel
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocMerge
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapAnim
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV4
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjAddV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCountV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCustomise
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjDelV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjEnabledOps
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjUncustomise
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInBuildArea
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInZone
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.LocProperties
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal fun serverWorldFixtures(revision: Int): List<PacketFixture> {
    val initialPositions = initialPlayerPositions()
    return fixtureCatalog(revision) {
        fixture(
            "LOC_ADD_CHANGE_V2",
            LocAddChangeV2(990, CoordInZone(21), LocProperties(21), OpFlags(18)),
            revisions = "223",
        )
        fixture(
            "LOC_ADD_CHANGE_V2",
            LocAddChangeV2(990, CoordInZone(20), LocProperties(21), OpFlags(23)),
            revisions = "224",
        )
        fixture(
            "LOC_ADD_CHANGE_V2",
            LocAddChangeV2(291, CoordInZone(22), LocProperties(23), OpFlags(18)),
            revisions = "225",
        )
        fixture(
            "LOC_ADD_CHANGE_V2",
            LocAddChangeV2(757, CoordInZone(22), LocProperties(21), OpFlags(18)),
            revisions = "226",
        )
        fixture(
            "LOC_ADD_CHANGE_V2",
            LocAddChangeV2(524, CoordInZone(22), LocProperties(23), OpFlags(13)),
            revisions = "227",
        )
        fixture(
            "LOC_ADD_CHANGE_V2",
            LocAddChangeV2(757, CoordInZone(19), LocProperties(24), OpFlags(18)),
            revisions = "228",
        )
        fixture(
            "LOC_ADD_CHANGE_V3",
            LocAddChangeV3(123, CoordInZone(0x13), LocProperties(0x15), OpFlags(31), mapOf(1.toByte() to "Open")),
            revisions = "228-241",
        )
        fixture("LOC_ANIM", LocAnim(757, CoordInZone(19), LocProperties(22)))
        fixture("LOC_ANIM_SPECIFIC", LocAnimSpecific(291, CoordInBuildArea(524321), LocProperties(23)))
        fixture("LOC_DEL", LocDel(CoordInZone(20), LocProperties(21)))
        fixture("LOC_MERGE", LocMerge(1, 2, 1, 3, 4, 0, 0, 1, 1, 2, 3, 4), revisions = "223-241")
        fixture("MAP_ANIM", MapAnim(524, 990, 13, CoordInZone(21)))
        fixture("MAP_ANIM_SPECIFIC", MapAnimSpecific(990, 757, 18, CoordInBuildArea(524320)))
        fixture(
            "MAP_PROJANIM_V4",
            MapProjAnimV4(1922, 43, 63, 2155, 524, 33, 2388, 798288, 271944, CoordInZone(20), -13, -23),
            revisions = "223",
        )
        fixture(
            "MAP_PROJANIM_V4",
            MapProjAnimV4(2854, 38, 33, 1922, 524, 13, 1689, 600909, 206151, CoordInZone(22), -58, -63),
            revisions = "224",
        )
        fixture(
            "MAP_PROJANIM_V4",
            MapProjAnimV4(291, 53, 18, 2621, 1223, 48, 990, 469323, 206151, CoordInZone(20), -58, -68),
            revisions = "225",
        )
        fixture(
            "MAP_PROJANIM_V4",
            MapProjAnimV4(2155, 38, 48, 757, 291, 63, 990, 140358, 337737, CoordInZone(21), -68, -58),
            revisions = "226",
        )
        fixture(
            "MAP_PROJANIM_V4",
            MapProjAnimV4(757, 48, 58, 990, 524, 68, 1456, 74565, 469323, CoordInZone(19), -53, -63),
            revisions = "227",
        )
        fixture(
            "MAP_PROJANIM_V4",
            MapProjAnimV4(1922, 33, 13, 2388, 2155, 18, 757, 798288, 271944, CoordInZone(20), -43, -63),
            revisions = "228",
        )
        fixture(
            "MAP_PROJANIM_V4",
            MapProjAnimV4(2388, 63, 28, 1456, 524, 33, 1922, 469323, 74565, CoordInZone(22), -23, -53),
            revisions = "229",
        )
        fixture(
            "MAP_PROJANIM_V4",
            MapProjAnimV4(1456, 28, 58, 2854, 524, 53, 1223, 206151, 74565, CoordInZone(21), -43, -48),
            revisions = "230",
        )
        fixture(
            "MAP_PROJANIM_V4",
            MapProjAnimV4(990, 23, 43, 2388, 2621, 33, 1456, 798288, 600909, CoordInZone(19), -18, -48),
            revisions = "231",
        )
        fixture(
            "OBJ_ADD_SPECIFIC",
            ObjAddSpecific(1922, 86460779, CoordGrid(287458117), OpFlags(28), 291, 524, 23, true),
            revisions = "232-243",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(757, 120146797, CoordInZone(22), OpFlags(28), 1456, 291, 33, false),
            revisions = "223",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(291, 52774761, CoordInZone(21), OpFlags(28), 1223, 1456, 48, false),
            revisions = "224",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(757, 136989806, CoordInZone(20), OpFlags(38), 990, 291, 43, true),
            revisions = "225",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(1223, 69617770, CoordInZone(19), OpFlags(18), 1922, 1689, 38, true),
            revisions = "226",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(1223, 103303788, CoordInZone(21), OpFlags(18), 757, 990, 13, false),
            revisions = "227",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(1456, 52774761, CoordInZone(22), OpFlags(13), 524, 1223, 43, false),
            revisions = "228",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(1456, 19088743, CoordInZone(20), OpFlags(28), 1689, 757, 33, false),
            revisions = "229",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(1689, 86460779, CoordInZone(20), OpFlags(13), 990, 1922, 23, false),
            revisions = "230",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(291, 69617770, CoordInZone(20), OpFlags(48), 1456, 1223, 23, true),
            revisions = "231",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(291, 136989806, CoordInZone(21), OpFlags(33), 524, 757, 38, false),
            revisions = "232",
        )
        fixture(
            "OBJ_ADD_V3",
            ObjAddV3(1456, 136989806, CoordInZone(21), OpFlags(33), 1689, 990, 18, true),
            revisions = "233",
        )
        fixture(
            "OBJ_COUNT_SPECIFIC",
            ObjCountSpecific(291, 52774761, 35931752, CoordGrid(287458115)),
            revisions = "232-243",
        )
        fixture("OBJ_COUNT_V2", ObjCountV2(524, 52774761, 19088743, CoordInZone(22)), revisions = "223")
        fixture("OBJ_COUNT_V2", ObjCountV2(524, 19088743, 52774761, CoordInZone(22)), revisions = "224")
        fixture("OBJ_COUNT_V2", ObjCountV2(757, 69617770, 35931752, CoordInZone(19)), revisions = "225")
        fixture("OBJ_COUNT_V2", ObjCountV2(524, 19088743, 69617770, CoordInZone(21)), revisions = "226")
        fixture("OBJ_COUNT_V2", ObjCountV2(524, 52774761, 69617770, CoordInZone(19)), revisions = "227, 229")
        fixture("OBJ_COUNT_V2", ObjCountV2(990, 35931752, 19088743, CoordInZone(21)), revisions = "228")
        fixture("OBJ_COUNT_V2", ObjCountV2(757, 19088743, 69617770, CoordInZone(20)), revisions = "230")
        fixture("OBJ_COUNT_V2", ObjCountV2(524, 69617770, 52774761, CoordInZone(19)), revisions = "231")
        fixture("OBJ_COUNT_V2", ObjCountV2(291, 69617770, 52774761, CoordInZone(20)), revisions = "232")
        fixture("OBJ_COUNT_V2", ObjCountV2(757, 69617770, 19088743, CoordInZone(20)), revisions = "233")
        fixture("OBJ_CUSTOMISE", ObjCustomise(91, 123, 32, 1, 310, 2, 311, 3, 4), revisions = "226-233")
        fixture(
            "OBJ_CUSTOMISE_SPECIFIC",
            ObjCustomiseSpecific(757, 19088743, 990, -524, -1922, -1689, -1456, CoordGrid(287458116)),
            revisions = "232-243",
        )
        fixture(
            "OBJ_CUSTOMISE_SPECIFIC_V2",
            ObjCustomiseSpecificV2(
                321,
                99,
                -1,
                listOf(ObjCustomiseSpecificV2.Replacement(2, 22)),
                listOf(ObjCustomiseSpecificV2.Replacement(3, 27)),
                256,
                CoordGrid(0x11224340),
            ),
            revisions = "241-243",
        )
        fixture("OBJ_DEL_SPECIFIC", ObjDelSpecific(291, 52774761, CoordGrid(287458113)), revisions = "232-243")
        fixture("OBJ_DEL_V3", ObjDelV3(757, 35931752, CoordInZone(19)), revisions = "223, 229-230")
        fixture("OBJ_DEL_V3", ObjDelV3(291, 35931752, CoordInZone(21)), revisions = "224, 233")
        fixture("OBJ_DEL_V3", ObjDelV3(291, 52774761, CoordInZone(20)), revisions = "225, 227-228, 231-232")
        fixture("OBJ_DEL_V3", ObjDelV3(524, 52774761, CoordInZone(19)), revisions = "226")
        fixture("OBJ_ENABLED_OPS", ObjEnabledOps(757, OpFlags(13), CoordInZone(20)), revisions = "223, 227")
        fixture("OBJ_ENABLED_OPS", ObjEnabledOps(524, OpFlags(13), CoordInZone(21)), revisions = "224, 226, 232")
        fixture("OBJ_ENABLED_OPS", ObjEnabledOps(524, OpFlags(23), CoordInZone(19)), revisions = "225")
        fixture("OBJ_ENABLED_OPS", ObjEnabledOps(291, OpFlags(18), CoordInZone(21)), revisions = "228")
        fixture("OBJ_ENABLED_OPS", ObjEnabledOps(757, OpFlags(18), CoordInZone(19)), revisions = "229")
        fixture("OBJ_ENABLED_OPS", ObjEnabledOps(291, OpFlags(23), CoordInZone(20)), revisions = "230-231, 233")
        fixture(
            "OBJ_ENABLED_OPS_SPECIFIC",
            ObjEnabledOpsSpecific(524, OpFlags(13), CoordGrid(287458114)),
            revisions = "232-243",
        )
        fixture("OBJ_UNCUSTOMISE", ObjUncustomise(84, 321, 3, 4), revisions = "226-233")
        fixture(
            "OBJ_UNCUSTOMISE_SPECIFIC",
            ObjUncustomiseSpecific(291, 52774761, CoordGrid(287458113)),
            revisions = "232-243",
        )
        fixture(
            "PROJANIM_SPECIFIC_V3",
            ProjAnimSpecificV3(1922, 43, 33, 2388, 990, 13, 2155, 140358, CoordInBuildArea(0x080023), -38, -23),
            revisions = "223",
        )
        fixture(
            "PROJANIM_SPECIFIC_V3",
            ProjAnimSpecificV3(1689, 13, 33, 2621, 1456, 28, 757, 535116, CoordInBuildArea(722209), -18, -58),
            revisions = "224",
        )
        fixture(
            "PROJANIM_SPECIFIC_V4",
            ProjAnimSpecificV4(
                2155,
                58,
                43,
                2854,
                1456,
                13,
                1223,
                271944,
                535116,
                CoordInBuildArea(0x080023),
                -23,
                -18,
            ),
            revisions = "225",
        )
        fixture(
            "PROJANIM_SPECIFIC_V4",
            ProjAnimSpecificV4(
                291,
                23,
                18,
                1689,
                1922,
                33,
                2155,
                271944,
                732495,
                CoordInBuildArea(722213),
                -58,
                -68,
            ),
            revisions = "226",
        )
        fixture(
            "PROJANIM_SPECIFIC_V4",
            ProjAnimSpecificV4(
                2155,
                68,
                38,
                1922,
                2621,
                33,
                990,
                469323,
                206151,
                CoordInBuildArea(722208),
                -58,
                -18,
            ),
            revisions = "227",
        )
        fixture(
            "PROJANIM_SPECIFIC_V4",
            ProjAnimSpecificV4(
                291,
                63,
                38,
                757,
                1922,
                53,
                1223,
                798288,
                666702,
                CoordInBuildArea(722209),
                -28,
                -43,
            ),
            revisions = "228",
        )
        fixture(
            "PROJANIM_SPECIFIC_V4",
            ProjAnimSpecificV4(
                1689,
                13,
                38,
                2388,
                990,
                68,
                2155,
                535116,
                206151,
                CoordInBuildArea(722209),
                -63,
                -33,
            ),
            revisions = "229",
        )
        fixture(
            "PROJANIM_SPECIFIC_V4",
            ProjAnimSpecificV4(
                1922,
                43,
                63,
                2388,
                524,
                23,
                1223,
                600909,
                271944,
                CoordInBuildArea(722208),
                -68,
                -38,
            ),
            revisions = "230",
        )
        fixture(
            "PROJANIM_SPECIFIC_V4",
            ProjAnimSpecificV4(
                757,
                48,
                43,
                990,
                524,
                68,
                2388,
                600909,
                337737,
                CoordInBuildArea(0x080023),
                -13,
                -38,
            ),
            revisions = "231",
        )
        fixture(
            "PROJANIM_SPECIFIC_V5",
            ProjAnimSpecificV5(
                1456,
                1689,
                2388,
                1223,
                2155,
                23,
                2621,
                CoordGrid(287458113),
                535116,
                CoordGrid(287458112),
                271944,
            ),
            revisions = "231-243",
        )
        fixture("REBUILD_NORMAL_V2", RebuildNormalV2(321, 301, -1, listOf(XteaKey(1, 2, 3, 4))), revisions = "223-237")
        fixture("REBUILD_NORMAL_V3", RebuildNormalV3(321, 301, -1), revisions = "237-243")
        fixture("REBUILD_NORMAL_V3", RebuildLoginV2(321, 301, -1, initialPositions), revisions = "237-243")
        fixture(
            "REBUILD_REGION",
            RebuildRegion(321, 301, true, BuildArea(), listOf(XteaKey(1, 2, 3, 4))),
            revisions = "223-237",
        ) { expected, actual ->
            assertIs<RebuildRegion>(expected)
            assertIs<RebuildRegion>(actual)
            assertEquals(expected.zoneX, actual.zoneX)
            assertEquals(expected.zoneZ, actual.zoneZ)
            assertEquals(expected.reload, actual.reload)
            assertEquals(expected.keys, actual.keys)
            assertEquals(expected.buildArea.zoneList(), actual.buildArea.zoneList())
        }
        fixture(
            "REBUILD_REGION_V2",
            RebuildRegionV2(321, 301, true, BuildArea().also { it[0, 0, 0] = RebuildRegionZone(8) }),
            revisions = "237-243",
        ) { expected, actual ->
            assertIs<RebuildRegionV2>(expected)
            assertIs<RebuildRegionV2>(actual)
            assertEquals(expected.zoneX, actual.zoneX)
            assertEquals(expected.zoneZ, actual.zoneZ)
            assertEquals(expected.reload, actual.reload)
            assertEquals(expected.buildArea.zoneList(), actual.buildArea.zoneList())
        }
        fixture(
            "REBUILD_WORLDENTITY",
            RebuildWorldEntity(321, 301, BuildArea(), listOf(XteaKey(1, 2, 3, 4)), 17, initialPositions),
            revisions = "223-224",
        ) { expected, actual ->
            assertIs<RebuildWorldEntity>(expected)
            assertIs<RebuildWorldEntity>(actual)
            assertEquals(expected.index, actual.index)
            assertEquals(expected.baseX, actual.baseX)
            assertEquals(expected.baseZ, actual.baseZ)
            assertEquals(expected.keys, actual.keys)
            assertEquals(expected.playerInfoInitBlock, actual.playerInfoInitBlock)
            assertEquals(expected.buildArea.zoneList(), actual.buildArea.zoneList())
        }
        fixture(
            "REBUILD_WORLDENTITY",
            RebuildWorldEntity(321, 301, BuildArea(), listOf(XteaKey(1, 2, 3, 4)), 17),
            revisions = "225-228",
        ) { expected, actual ->
            assertIs<RebuildWorldEntity>(expected)
            assertIs<RebuildWorldEntity>(actual)
            assertEquals(expected.index, actual.index)
            assertEquals(expected.baseX, actual.baseX)
            assertEquals(expected.baseZ, actual.baseZ)
            assertEquals(expected.keys, actual.keys)
            assertEquals(expected.playerInfoInitBlock, actual.playerInfoInitBlock)
            assertEquals(expected.buildArea.zoneList(), actual.buildArea.zoneList())
        }
        fixture(
            "REBUILD_WORLDENTITY",
            RebuildWorldEntity(321, 301, BuildArea(), emptyList()),
            revisions = "229-237",
        ) { expected, actual ->
            assertIs<RebuildWorldEntity>(expected)
            assertIs<RebuildWorldEntity>(actual)
            assertEquals(expected.baseX, actual.baseX)
            assertEquals(expected.baseZ, actual.baseZ)
            assertEquals(expected.buildArea.zoneList(), actual.buildArea.zoneList())
        }
        fixture(
            "REBUILD_WORLDENTITY_V2",
            RebuildWorldEntityV2(321, 301, BuildArea()),
            revisions = "237-243",
        ) { expected, actual ->
            assertIs<RebuildWorldEntityV2>(expected)
            assertIs<RebuildWorldEntityV2>(actual)
            assertEquals(expected.baseX, actual.baseX)
            assertEquals(expected.baseZ, actual.baseZ)
            assertEquals(expected.buildArea.zoneList(), actual.buildArea.zoneList())
        }
        fixture("SET_ACTIVE_WORLD", SetActiveWorld(SetActiveWorld.RootWorldType(1)), revisions = "223-230")
        fixture("SET_ACTIVE_WORLD_V2", SetActiveWorldV2(SetActiveWorldV2.RootWorldType(2)), revisions = "229-243")
        fixture("UPDATE_ZONE_FULL_FOLLOWS_V2", UpdateZoneFullFollowsV2(18, 13, 23))
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, emptyList()),
            revisions = "223-241",
        )
        fixture("UPDATE_ZONE_PARTIAL_FOLLOWS_V2", UpdateZonePartialFollowsV2(18, 23, 13))
    }
}

private fun BuildArea.zoneList(): List<RebuildRegionZone> {
    return buildList {
        forEachZone { add(it) }
    }
}
