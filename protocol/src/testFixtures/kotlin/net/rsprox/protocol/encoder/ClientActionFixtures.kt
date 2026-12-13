package net.rsprox.protocol.encoder

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.incoming.model.buttons.If1Button
import net.rsprox.protocol.game.incoming.model.buttons.If3Button
import net.rsprox.protocol.game.incoming.model.buttons.IfButtonD
import net.rsprox.protocol.game.incoming.model.buttons.IfButtonT
import net.rsprox.protocol.game.incoming.model.locs.ExamineLoc
import net.rsprox.protocol.game.incoming.model.locs.ExamineLocV2
import net.rsprox.protocol.game.incoming.model.misc.user.MoveGameClick
import net.rsprox.protocol.game.incoming.model.misc.user.MoveMinimapClick
import net.rsprox.protocol.game.incoming.model.npcs.ExamineNpc
import net.rsprox.protocol.game.incoming.model.objs.ExamineObjV2

internal fun clientActionFixtures(revision: Int): List<PacketFixture> {
    return fixtureCatalog(revision) {
        fixture("EXAMINE_LOC", ExamineLoc(291))
        fixture("EXAMINE_LOC_V2", ExamineLocV2(74565), revisions = "242-243")
        fixture("EXAMINE_NPC", ExamineNpc(291))
        fixture("EXAMINE_OBJ_V2", ExamineObjV2(757, 291, 524))
        fixture("IF_BUTTON", If1Button(CombinedId(25, 4)))
        fixture("IF_BUTTON1", If3Button(CombinedId(0x00120034), 17, 91, 1), revisions = "223-231")
        fixture("IF_BUTTON10", If3Button(CombinedId(0x00120034), 17, 91, 10), revisions = "223-231")
        fixture("IF_BUTTON2", If3Button(CombinedId(0x00120034), 17, 91, 2), revisions = "223-231")
        fixture("IF_BUTTON3", If3Button(CombinedId(0x00120034), 17, 91, 3), revisions = "223-231")
        fixture("IF_BUTTON4", If3Button(CombinedId(0x00120034), 17, 91, 4), revisions = "223-231")
        fixture("IF_BUTTON5", If3Button(CombinedId(0x00120034), 17, 91, 5), revisions = "223-231")
        fixture("IF_BUTTON6", If3Button(CombinedId(0x00120034), 17, 91, 6), revisions = "223-231")
        fixture("IF_BUTTON7", If3Button(CombinedId(0x00120034), 17, 91, 7), revisions = "223-231")
        fixture("IF_BUTTON8", If3Button(CombinedId(0x00120034), 17, 91, 8), revisions = "223-231")
        fixture("IF_BUTTON9", If3Button(CombinedId(0x00120034), 17, 91, 9), revisions = "223-231")
        fixture("IF_BUTTOND", IfButtonD(CombinedId(3867037), 1223, 1456, CombinedId(1638699), 524, 990))
        fixture("IF_BUTTONT", IfButtonT(CombinedId(4981206), 757, 1456, CombinedId(2752868), 291, 1223))
        fixture("IF_BUTTONX", If3Button(CombinedId(1638699), 524, 757, 28), revisions = "231-243")
        fixture("MOVE_GAMECLICK", MoveGameClick(291, 524, 2))
        fixture("MOVE_MINIMAPCLICK", MoveMinimapClick(291, 524, 2, 28, 33, 1456, 2621, 2854))
    }
}
