package net.rsprox.protocol.encoder

import net.rsprox.protocol.game.outgoing.model.interfaces.IfClearInv
import net.rsprox.protocol.game.outgoing.model.interfaces.IfCloseSub
import net.rsprox.protocol.game.outgoing.model.interfaces.IfMoveSub
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.game.outgoing.model.interfaces.IfOpenTop
import net.rsprox.protocol.game.outgoing.model.interfaces.IfResync
import net.rsprox.protocol.game.outgoing.model.interfaces.IfResyncV2
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetAngle
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetAnim
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetColour
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetEvents
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetEventsV2
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetHide
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetModel
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetModelV2
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetNpcHead
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetNpcHeadActive
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetObject
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerHead
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelBaseColour
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelBodyType
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelObj
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPlayerModelSelf
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPosition
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetRotateSpeed
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetScrollPos
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvFull
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvPartial
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvStopTransmit
import net.rsprox.protocol.game.outgoing.model.varp.VarpLarge
import net.rsprox.protocol.game.outgoing.model.varp.VarpLong
import net.rsprox.protocol.game.outgoing.model.varp.VarpReset
import net.rsprox.protocol.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.game.outgoing.model.varp.VarpSync

internal fun serverInterfaceFixtures(revision: Int): List<PacketFixture> {
    return fixtureCatalog(revision) {
        fixture("IF_CLEARINV", IfClearInv(25, 299))
        fixture("IF_CLOSESUB", IfCloseSub(25, 299))
        fixture("IF_MOVESUB", IfMoveSub(42, 356, 25, 299))
        fixture("IF_OPENSUB", IfOpenSub(42, 356, 291, 23))
        fixture("IF_OPENTOP", IfOpenTop(291))
        fixture(
            "IF_RESYNC",
            IfResync(
                123,
                listOf(IfResync.SubInterfaceMessage(1, 2, 345, 3)),
                listOf(IfResync.InterfaceEventsMessage(2, 3, 5, 6, 789)),
            ),
            revisions = "223-231",
        )
        fixture(
            "IF_RESYNC_V2",
            IfResyncV2(
                25,
                listOf(IfResyncV2.SubInterfaceMessage(25, 4, 33, 1)),
                listOf(IfResyncV2.InterfaceEventsMessage(25, 4, 0, 3, 5, 17)),
            ),
            revisions = "231-243",
        )
        fixture("IF_SETANGLE", IfSetAngle(42, 356, 757, 291, 990))
        fixture("IF_SETANIM", IfSetAnim(25, 299, -524))
        fixture("IF_SETCOLOUR", IfSetColour(25, 299, 524))
        fixture("IF_SETEVENTS", IfSetEvents(76, 470, 524, 291, 52774761), revisions = "223")
        fixture("IF_SETEVENTS", IfSetEvents(76, 470, 291, 524, 52774761), revisions = "224")
        fixture("IF_SETEVENTS", IfSetEvents(59, 413, 291, 524, 69617770), revisions = "225")
        fixture("IF_SETEVENTS", IfSetEvents(76, 470, 757, 291, 35931752), revisions = "226")
        fixture("IF_SETEVENTS", IfSetEvents(42, 356, 990, 757, 19088743), revisions = "227-228")
        fixture("IF_SETEVENTS", IfSetEvents(25, 299, 757, 524, 69617770), revisions = "229")
        fixture("IF_SETEVENTS", IfSetEvents(25, 299, 524, 990, 52774761), revisions = "230")
        fixture("IF_SETEVENTS", IfSetEvents(42, 356, 291, 757, 69617770), revisions = "231")
        fixture("IF_SETEVENTS_V2", IfSetEventsV2(59, 413, 524, 990, 19088743, 86460779), revisions = "231-243")
        fixture("IF_SETHIDE", IfSetHide(25, 299, false))
        fixture("IF_SETMODEL", IfSetModel(42, 356, 291), revisions = "223-237")
        fixture("IF_SETMODEL_V2", IfSetModelV2(25, 299, 35931752), revisions = "237-243")
        fixture("IF_SETNPCHEAD", IfSetNpcHead(25, 299, 524))
        fixture("IF_SETNPCHEAD_ACTIVE", IfSetNpcHeadActive(42, 356, 291))
        fixture("IF_SETOBJECT", IfSetObject(42, 356, 757, 19088743))
        fixture("IF_SETPLAYERHEAD", IfSetPlayerHead(25, 299))
        fixture("IF_SETPLAYERMODEL_BASECOLOUR", IfSetPlayerModelBaseColour(42, 356, 23, 13))
        fixture("IF_SETPLAYERMODEL_BODYTYPE", IfSetPlayerModelBodyType(25, 299, 18))
        fixture("IF_SETPLAYERMODEL_OBJ", IfSetPlayerModelObj(42, 356, 19088743))
        fixture("IF_SETPLAYERMODEL_SELF", IfSetPlayerModelSelf(25, 299, false))
        fixture("IF_SETPOSITION", IfSetPosition(42, 356, -291, -757))
        fixture("IF_SETROTATESPEED", IfSetRotateSpeed(25, 299, 757, 524))
        fixture("IF_SETSCROLLPOS", IfSetScrollPos(25, 299, 524))
        fixture("IF_SETTEXT", IfSetText(25, 299, "Text fixture"))
        fixture(
            "UPDATE_INV_FULL",
            UpdateInvFull(25, 4, 321, listOf(UpdateInvFull.Obj(32, 2), UpdateInvFull.Obj(263, 1250))),
        )
        fixture(
            "UPDATE_INV_PARTIAL",
            UpdateInvPartial(
                25,
                4,
                321,
                listOf(UpdateInvPartial.IndexedObj(3, -1, 0), UpdateInvPartial.IndexedObj(129, 263, 1250)),
            ),
        )
        fixture("UPDATE_INV_STOPTRANSMIT", UpdateInvStopTransmit(291))
        fixture("VARP_LARGE", VarpLarge(524, 19088743))
        fixture("VARP_LONG", VarpLong(321, 0x123456789ABCDEF), revisions = "241-243")
        fixture("VARP_RESET", VarpReset)
        fixture("VARP_SMALL", VarpSmall(524, -13))
        fixture("VARP_SYNC", VarpSync)
    }
}
