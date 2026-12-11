package net.rsprox.protocol.encoder

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV2
import net.rsprox.protocol.game.incoming.model.locs.OpLocTV3
import net.rsprox.protocol.game.incoming.model.locs.OpLocV2
import net.rsprox.protocol.game.incoming.model.locs.OpLocV3
import net.rsprox.protocol.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcTV2
import net.rsprox.protocol.game.incoming.model.npcs.OpNpcV2
import net.rsprox.protocol.game.incoming.model.objs.OpObj
import net.rsprox.protocol.game.incoming.model.objs.OpObjTV2
import net.rsprox.protocol.game.incoming.model.objs.OpObjV2
import net.rsprox.protocol.game.incoming.model.players.OpPlayer
import net.rsprox.protocol.game.incoming.model.players.OpPlayerTV2
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntity6
import net.rsprox.protocol.game.incoming.model.worldentities.OpWorldEntityT

internal fun clientInteractionFixtures(revision: Int): List<PacketFixture> {
    return fixtureCatalog(revision) {
        fixture("OPLOC1", OpLoc(990, 291, 524, true, 1), revisions = "223-235")
        fixture("OPLOC1", OpLoc(757, 990, 524, true, 1), revisions = "236")
        fixture("OPLOC1", OpLoc(990, 757, 291, false, 1), revisions = "237")
        fixture("OPLOC1_V2", OpLocV2(757, 291, 524, true, 1, 28), revisions = "237-243")
        fixture("OPLOC1_V3", OpLocV3(206151, 524, 1223, false, 1, 13), revisions = "242-243")
        fixture("OPLOC2", OpLoc(990, 291, 524, true, 2), revisions = "223-235")
        fixture("OPLOC2", OpLoc(524, 291, 757, false, 2), revisions = "236")
        fixture("OPLOC2", OpLoc(990, 524, 757, true, 2), revisions = "237")
        fixture("OPLOC2_V2", OpLocV2(524, 990, 757, true, 2, 13), revisions = "237-243")
        fixture("OPLOC2_V3", OpLocV3(140358, 757, 291, true, 2, 28), revisions = "242-243")
        fixture("OPLOC3", OpLoc(524, 757, 291, false, 3), revisions = "223-235")
        fixture("OPLOC3", OpLoc(291, 757, 524, false, 3), revisions = "236")
        fixture("OPLOC3", OpLoc(757, 524, 291, false, 3), revisions = "237")
        fixture("OPLOC3_V2", OpLocV2(757, 1223, 990, false, 3, 13), revisions = "237-243")
        fixture("OPLOC3_V3", OpLocV3(337737, 524, 757, false, 3, 13), revisions = "242-243")
        fixture("OPLOC4", OpLoc(524, 291, 757, false, 4), revisions = "223-235")
        fixture("OPLOC4", OpLoc(757, 990, 291, false, 4), revisions = "236")
        fixture("OPLOC4", OpLoc(291, 990, 524, true, 4), revisions = "237")
        fixture("OPLOC4_V2", OpLocV2(757, 291, 990, true, 4, 18), revisions = "237-243")
        fixture("OPLOC4_V3", OpLocV3(74565, 524, 990, true, 4, 33), revisions = "242-243")
        fixture("OPLOC5", OpLoc(990, 291, 757, false, 5), revisions = "223-235")
        fixture("OPLOC5", OpLoc(291, 990, 524, true, 5), revisions = "236")
        fixture("OPLOC5", OpLoc(291, 990, 757, false, 5), revisions = "237")
        fixture("OPLOC5_V2", OpLocV2(1223, 524, 757, false, 5, 13), revisions = "237-243")
        fixture("OPLOC5_V3", OpLocV3(206151, 291, 1223, false, 5, 28), revisions = "242-243")
        fixture("OPLOCT_V2", OpLocTV2(990, 524, 757, true, CombinedId(6095375), 1456, 291))
        fixture("OPLOCT_V3", OpLocTV3(469323, 1456, 291, false, CombinedId(2752868), 1223, 757), revisions = "242-243")
        fixture("OPNPC1", OpNpc(524, true, 1), revisions = "223-235")
        fixture("OPNPC1", OpNpc(291, false, 1), revisions = "236-237")
        fixture("OPNPC1_V2", OpNpcV2(524, true, 1, 23), revisions = "237-243")
        fixture("OPNPC2", OpNpc(291, false, 2), revisions = "223-237")
        fixture("OPNPC2_V2", OpNpcV2(524, true, 2, 13), revisions = "237-243")
        fixture("OPNPC3", OpNpc(524, true, 3), revisions = "223-235, 237")
        fixture("OPNPC3", OpNpc(291, false, 3), revisions = "236")
        fixture("OPNPC3_V2", OpNpcV2(757, true, 3, 18), revisions = "237-243")
        fixture("OPNPC4", OpNpc(291, false, 4), revisions = "223-236")
        fixture("OPNPC4", OpNpc(524, true, 4), revisions = "237")
        fixture("OPNPC4_V2", OpNpcV2(757, false, 4, 13), revisions = "237-243")
        fixture("OPNPC5", OpNpc(291, false, 5), revisions = "223-237")
        fixture("OPNPC5_V2", OpNpcV2(524, true, 5, 13), revisions = "237-243")
        fixture("OPNPCT_V2", OpNpcTV2(291, true, CombinedId(4981206), 524, 1223))
        fixture("OPOBJ1", OpObj(990, 524, 757, true, 1), revisions = "223-235")
        fixture("OPOBJ1", OpObj(291, 524, 757, false, 1), revisions = "236")
        fixture("OPOBJ1", OpObj(757, 291, 524, false, 1), revisions = "237")
        fixture("OPOBJ1_V2", OpObjV2(1223, 291, 757, false, 1, 18), revisions = "237-243")
        fixture("OPOBJ2", OpObj(990, 524, 291, true, 2), revisions = "223-235")
        fixture("OPOBJ2", OpObj(990, 291, 757, false, 2), revisions = "236")
        fixture("OPOBJ2", OpObj(291, 990, 757, false, 2), revisions = "237")
        fixture("OPOBJ2_V2", OpObjV2(990, 291, 757, false, 2, 33), revisions = "237-243")
        fixture("OPOBJ3", OpObj(757, 291, 990, false, 3), revisions = "223-235")
        fixture("OPOBJ3", OpObj(291, 990, 524, true, 3), revisions = "236")
        fixture("OPOBJ3", OpObj(757, 990, 524, true, 3), revisions = "237")
        fixture("OPOBJ3_V2", OpObjV2(757, 291, 1223, false, 3, 28), revisions = "237-243")
        fixture("OPOBJ4", OpObj(757, 990, 291, false, 4), revisions = "223-236")
        fixture("OPOBJ4", OpObj(990, 757, 524, true, 4), revisions = "237")
        fixture("OPOBJ4_V2", OpObjV2(990, 524, 1223, true, 4, 23), revisions = "237-243")
        fixture("OPOBJ5", OpObj(291, 524, 757, false, 5), revisions = "223-235")
        fixture("OPOBJ5", OpObj(990, 757, 291, false, 5), revisions = "236")
        fixture("OPOBJ5", OpObj(291, 524, 990, true, 5), revisions = "237")
        fixture("OPOBJ5_V2", OpObjV2(990, 757, 1223, false, 5, 13), revisions = "237-243")
        fixture("OPOBJT_V2", OpObjTV2(1689, 757, 291, false, CombinedId(7209544), 1223, 524))
        fixture("OPPLAYER1", OpPlayer(524, true, 1))
        fixture("OPPLAYER2", OpPlayer(524, true, 2))
        fixture("OPPLAYER3", OpPlayer(291, false, 3))
        fixture("OPPLAYER4", OpPlayer(291, false, 4))
        fixture("OPPLAYER5", OpPlayer(291, false, 5))
        fixture("OPPLAYER6", OpPlayer(291, false, 6))
        fixture("OPPLAYER7", OpPlayer(524, true, 7))
        fixture("OPPLAYER8", OpPlayer(524, true, 8))
        fixture("OPPLAYERT_V2", OpPlayerTV2(757, true, CombinedId(2752868), 291, 990))
        fixture("OPWORLDENTITY1", OpWorldEntity(291, false, 1), revisions = "233-243")
        fixture("OPWORLDENTITY2", OpWorldEntity(291, false, 2), revisions = "233-243")
        fixture("OPWORLDENTITY3", OpWorldEntity(291, false, 3), revisions = "233-243")
        fixture("OPWORLDENTITY4", OpWorldEntity(291, false, 4), revisions = "233-243")
        fixture("OPWORLDENTITY5", OpWorldEntity(524, true, 5), revisions = "233-243")
        fixture("OPWORLDENTITY6", OpWorldEntity6(291), revisions = "233-243")
        fixture("OPWORLDENTITYT", OpWorldEntityT(291, true, CombinedId(0x0019002B), 524, 757), revisions = "233-242")
        fixture("OPWORLDENTITYT", OpWorldEntityT(291, true, CombinedId(0x01234567), 524, 757), revisions = "243")
        fixture("OPWORLDENTITYT", OpWorldEntityT(0x3812, false, CombinedId(0x47192567), -1, -1), revisions = "243")
    }
}
