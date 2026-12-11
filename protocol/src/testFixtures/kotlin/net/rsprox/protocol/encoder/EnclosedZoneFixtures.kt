package net.rsprox.protocol.encoder

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.util.OpFlags
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialEnclosedV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAddChangeV4
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocAnim
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocDel
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocMerge
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapAnim
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV4
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV5
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjAddV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCountV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCustomise
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjDelV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjEnabledOps
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjUncustomise
import net.rsprox.protocol.game.outgoing.model.zone.payload.ScriptedProjAdd
import net.rsprox.protocol.game.outgoing.model.zone.payload.ScriptedProjChange
import net.rsprox.protocol.game.outgoing.model.zone.payload.SoundAreaV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInZone
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.LocProperties

internal fun enclosedZoneFixtures(revision: Int): List<PacketFixture> {
    return fixtureCatalog(revision) {
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(
                    LocAddChangeV3(
                        123,
                        CoordInZone(0x13),
                        LocProperties(0x15),
                        OpFlags(31),
                        mapOf(1.toByte() to "Open"),
                    ),
                ),
            ),
            revisions = "242-243",
            enclosedPacket = "LOC_ADD_CHANGE_V3",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(
                    LocAddChangeV4(
                        70000,
                        CoordInZone(0x13),
                        LocProperties(0x15),
                        OpFlags(31),
                        mapOf(1.toByte() to "Open"),
                    ),
                ),
            ),
            revisions = "242-243",
            enclosedPacket = "LOC_ADD_CHANGE_V4",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(LocAnim(757, CoordInZone(19), LocProperties(22)))),
            revisions = "242-243",
            enclosedPacket = "LOC_ANIM",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(LocDel(CoordInZone(20), LocProperties(21)))),
            revisions = "242-243",
            enclosedPacket = "LOC_DEL",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(MapAnim(524, 990, 13, CoordInZone(21)))),
            revisions = "242-243",
            enclosedPacket = "MAP_ANIM",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(
                    MapProjAnimV5(
                        2155,
                        1922,
                        1456,
                        1223,
                        291,
                        18,
                        1689,
                        732495,
                        666702,
                        CoordInZone(22),
                        CoordGrid(287458114),
                    ),
                ),
            ),
            revisions = "242-243",
            enclosedPacket = "MAP_PROJANIM_V5",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(ObjAddV3(291, 52774761, CoordInZone(22), OpFlags(38), 524, 1223, 43, false)),
            ),
            revisions = "242-243",
            enclosedPacket = "OBJ_ADD_V3",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjCountV2(524, 69617770, 19088743, CoordInZone(21)))),
            revisions = "242-243",
            enclosedPacket = "OBJ_COUNT_V2",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjCustomise(123, 500, 77, 1, 12, 2, 45, 1, 3))),
            revisions = "242-243",
            enclosedPacket = "OBJ_CUSTOMISE",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjDelV3(291, 52774761, CoordInZone(20)))),
            revisions = "242-243",
            enclosedPacket = "OBJ_DEL_V3",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjEnabledOps(757, OpFlags(18), CoordInZone(19)))),
            revisions = "242-243",
            enclosedPacket = "OBJ_ENABLED_OPS",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjUncustomise(123, 500, 1, 3))),
            revisions = "242-243",
            enclosedPacket = "OBJ_UNCUSTOMISE",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(
                    ScriptedProjAdd(
                        37,
                        123,
                        1,
                        3,
                        -3,
                        11,
                        22,
                        -20,
                        CoordGrid(0x11224340),
                        -8,
                        -31,
                        40,
                        18,
                        41,
                        55,
                        67,
                        78,
                        89,
                    ),
                ),
            ),
            revisions = "242-243",
            enclosedPacket = "SCRIPTEDPROJ_ADD",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(ScriptedProjChange(291, CoordGrid(287458118), -757, -524, -1223, 271944, 1922, false)),
            ),
            revisions = "242-243",
            enclosedPacket = "SCRIPTEDPROJ_CHANGE",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(SoundAreaV2(291, 38, 23, 28, 18, CoordInZone(19)))),
            revisions = "242-243",
            enclosedPacket = "SOUND_AREA_V2",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(LocAddChangeV2(990, CoordInZone(21), LocProperties(21), OpFlags(18))),
            ),
            revisions = "223",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(LocAnim(757, CoordInZone(19), LocProperties(22)))),
            revisions = "223-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(LocDel(CoordInZone(20), LocProperties(21)))),
            revisions = "223-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(LocMerge(1, 2, 1, 3, 4, 0, 0, 1, 1, 2, 3, 4))),
            revisions = "223-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(MapAnim(524, 990, 13, CoordInZone(21)))),
            revisions = "223-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(MapProjAnimV4(1922, 43, 63, 2155, 524, 33, 2388, 798288, 271944, CoordInZone(20), -13, -23)),
            ),
            revisions = "223",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(ObjAddV3(291, 52774761, CoordInZone(22), OpFlags(38), 524, 1223, 43, false)),
            ),
            revisions = "223-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjCountV2(524, 69617770, 19088743, CoordInZone(21)))),
            revisions = "223-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjDelV3(291, 52774761, CoordInZone(20)))),
            revisions = "223-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjEnabledOps(757, OpFlags(18), CoordInZone(19)))),
            revisions = "223-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(SoundAreaV2(291, 38, 23, 28, 18, CoordInZone(19)))),
            revisions = "223-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(LocAddChangeV2(990, CoordInZone(20), LocProperties(21), OpFlags(23))),
            ),
            revisions = "224",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(MapProjAnimV4(2854, 38, 33, 1922, 524, 13, 1689, 600909, 206151, CoordInZone(22), -58, -63)),
            ),
            revisions = "224",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(LocAddChangeV2(291, CoordInZone(22), LocProperties(23), OpFlags(18))),
            ),
            revisions = "225",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(MapProjAnimV4(291, 53, 18, 2621, 1223, 48, 990, 469323, 206151, CoordInZone(20), -58, -68)),
            ),
            revisions = "225",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(LocAddChangeV2(757, CoordInZone(22), LocProperties(21), OpFlags(18))),
            ),
            revisions = "226",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(MapProjAnimV4(2155, 38, 48, 757, 291, 63, 990, 140358, 337737, CoordInZone(21), -68, -58)),
            ),
            revisions = "226",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjCustomise(123, 500, 77, 1, 12, 2, 45, 1, 3))),
            revisions = "226-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(8, 24, 1, listOf(ObjUncustomise(123, 500, 1, 3))),
            revisions = "226-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(LocAddChangeV2(524, CoordInZone(22), LocProperties(23), OpFlags(13))),
            ),
            revisions = "227",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(MapProjAnimV4(757, 48, 58, 990, 524, 68, 1456, 74565, 469323, CoordInZone(19), -53, -63)),
            ),
            revisions = "227",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(LocAddChangeV2(757, CoordInZone(19), LocProperties(24), OpFlags(18))),
            ),
            revisions = "228",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(
                    LocAddChangeV3(
                        123,
                        CoordInZone(0x13),
                        LocProperties(0x15),
                        OpFlags(31),
                        mapOf(1.toByte() to "Open"),
                    ),
                ),
            ),
            revisions = "228-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(MapProjAnimV4(1922, 33, 13, 2388, 2155, 18, 757, 798288, 271944, CoordInZone(20), -43, -63)),
            ),
            revisions = "228",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(MapProjAnimV4(2388, 63, 28, 1456, 524, 33, 1922, 469323, 74565, CoordInZone(22), -23, -53)),
            ),
            revisions = "229",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(MapProjAnimV4(1456, 28, 58, 2854, 524, 53, 1223, 206151, 74565, CoordInZone(21), -43, -48)),
            ),
            revisions = "230",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(MapProjAnimV4(990, 23, 43, 2388, 2621, 33, 1456, 798288, 600909, CoordInZone(19), -18, -48)),
            ),
            revisions = "231",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(
                    MapProjAnimV5(
                        2155,
                        1922,
                        1456,
                        1223,
                        291,
                        18,
                        1689,
                        732495,
                        666702,
                        CoordInZone(22),
                        CoordGrid(287458114),
                    ),
                ),
            ),
            revisions = "231-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(
                    ScriptedProjAdd(
                        37,
                        123,
                        1,
                        3,
                        -3,
                        11,
                        22,
                        -20,
                        CoordGrid(0x11224340),
                        -8,
                        -31,
                        40,
                        18,
                        41,
                        55,
                        67,
                        78,
                        89,
                    ),
                ),
            ),
            revisions = "239-241",
        )
        fixture(
            "UPDATE_ZONE_PARTIAL_ENCLOSED_V2",
            UpdateZonePartialEnclosedV2(
                8,
                24,
                1,
                listOf(ScriptedProjChange(291, CoordGrid(287458118), -757, -524, -1223, 271944, 1922, false)),
            ),
            revisions = "239-241",
        )
    }
}
