package net.rsprox.protocol.encoder

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAt
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtCycles
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtV2
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtV3
import net.rsprox.protocol.game.outgoing.model.camera.CamMode
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveTo
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToArc
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToArcV2
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToArcV3
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCycles
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCyclesV2
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToCyclesV3
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToV2
import net.rsprox.protocol.game.outgoing.model.camera.CamMoveToV3
import net.rsprox.protocol.game.outgoing.model.camera.CamReset
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateBy
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateTo
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinate
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinateV2
import net.rsprox.protocol.game.outgoing.model.camera.CamRotateToCoordinateV3
import net.rsprox.protocol.game.outgoing.model.camera.CamShake
import net.rsprox.protocol.game.outgoing.model.camera.CamSkybox
import net.rsprox.protocol.game.outgoing.model.camera.CamSmoothReset
import net.rsprox.protocol.game.outgoing.model.camera.CamTarget
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV2
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV3
import net.rsprox.protocol.game.outgoing.model.camera.CamUnlock
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.SetNpcUpdateOrigin
import net.rsprox.protocol.game.outgoing.model.misc.client.HintArrow
import net.rsprox.protocol.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.game.outgoing.model.specific.NpcAnimSpecific
import net.rsprox.protocol.game.outgoing.model.specific.NpcHeadIconSpecific
import net.rsprox.protocol.game.outgoing.model.specific.NpcSpotAnimSpecificV2
import net.rsprox.protocol.game.outgoing.model.specific.PlayerSpotAnimSpecificV2

internal fun serverEntityFixtures(revision: Int): List<PacketFixture> {
    return fixtureCatalog(revision) {
        fixture("CAM_LOOKAT", CamLookAt(13, 18, 757, 28, 33), revisions = "223-236")
        fixture("CAM_LOOKAT_CYCLES", CamLookAtCycles(1223, 757, -1456, 524, 7, false), revisions = "239-243")
        fixture("CAM_LOOKAT_V2", CamLookAtV2(990, 291, 1223, 23, 18), revisions = "236")
        fixture("CAM_LOOKAT_V2", CamLookAtV2(291, 1223, 757, 18, 28), revisions = "237")
        fixture("CAM_LOOKAT_V2", CamLookAtV2(291, 1223, 524, 23, 28), revisions = "238")
        fixture("CAM_LOOKAT_V2", CamLookAtV2(1223, 291, 524, 28, 23), revisions = "239")
        fixture("CAM_LOOKAT_V2", CamLookAtV2(1223, 757, 524, 28, 13), revisions = "240")
        fixture("CAM_LOOKAT_V3", CamLookAtV3(524, 291, -757, 33, 28, false), revisions = "239-243")
        fixture("CAM_MODE", CamMode(13))
        fixture("CAM_MOVETO", CamMoveTo(13, 18, 757, 28, 33), revisions = "223-236")
        fixture("CAM_MOVETO_ARC", CamMoveToArc(28, 33, 13, 18, 757, 1456, true, 7), revisions = "223-236")
        fixture("CAM_MOVETO_ARC_V2", CamMoveToArcV2(1689, 990, 1922, 1223, 757, 1456, true, 7), revisions = "236")
        fixture("CAM_MOVETO_ARC_V2", CamMoveToArcV2(1223, 291, 1922, 1456, 757, 990, true, 7), revisions = "237")
        fixture("CAM_MOVETO_ARC_V2", CamMoveToArcV2(1223, 1689, 1456, 524, 990, 757, true, 7), revisions = "238")
        fixture("CAM_MOVETO_ARC_V2", CamMoveToArcV2(1922, 757, 1456, 524, 990, 291, true, 7), revisions = "239")
        fixture("CAM_MOVETO_ARC_V2", CamMoveToArcV2(990, 524, 291, 1689, 1456, 1223, false, 7), revisions = "240")
        fixture(
            "CAM_MOVETO_ARC_V3",
            CamMoveToArcV3(1223, 757, 1689, 1922, -524, 291, true, 7, false),
            revisions = "239-243",
        )
        fixture("CAM_MOVETO_CYCLES", CamMoveToCycles(13, 18, 757, 990, true, 7), revisions = "223-236")
        fixture("CAM_MOVETO_CYCLES_V2", CamMoveToCyclesV2(291, 1223, 1456, 990, false, 7), revisions = "236")
        fixture("CAM_MOVETO_CYCLES_V2", CamMoveToCyclesV2(291, 757, 990, 524, false, 7), revisions = "237")
        fixture("CAM_MOVETO_CYCLES_V2", CamMoveToCyclesV2(757, 524, 1223, 1456, false, 7), revisions = "238")
        fixture("CAM_MOVETO_CYCLES_V2", CamMoveToCyclesV2(524, 1223, 990, 291, false, 7), revisions = "239")
        fixture("CAM_MOVETO_CYCLES_V2", CamMoveToCyclesV2(1456, 524, 990, 757, true, 7), revisions = "240")
        fixture("CAM_MOVETO_CYCLES_V3", CamMoveToCyclesV3(1223, 1456, -291, 524, true, 7, true), revisions = "239-243")
        fixture("CAM_MOVETO_V2", CamMoveToV2(524, 291, 757, 33, 28), revisions = "236")
        fixture("CAM_MOVETO_V2", CamMoveToV2(757, 524, 1223, 28, 13), revisions = "237")
        fixture("CAM_MOVETO_V2", CamMoveToV2(524, 291, 1223, 28, 23), revisions = "238")
        fixture("CAM_MOVETO_V2", CamMoveToV2(291, 1223, 757, 18, 28), revisions = "239")
        fixture("CAM_MOVETO_V2", CamMoveToV2(990, 291, 757, 33, 18), revisions = "240")
        fixture("CAM_MOVETO_V3", CamMoveToV3(990, 1456, -1223, 13, 18, true), revisions = "239-243")
        fixture("CAM_RESET", CamReset)
        fixture("CAM_ROTATEBY", CamRotateBy(524, 291, 757, 7))
        fixture("CAM_ROTATETO", CamRotateTo(524, 291, 757, 7))
        fixture("CAM_ROTATETO_COORDINATE", CamRotateToCoordinate(13, 18, 757, 990, 7), revisions = "223-236")
        fixture("CAM_ROTATETO_COORDINATE_V2", CamRotateToCoordinateV2(757, 524, 291, 1223, 7), revisions = "236")
        fixture("CAM_ROTATETO_COORDINATE_V2", CamRotateToCoordinateV2(990, 524, 291, 1223, 7), revisions = "237")
        fixture("CAM_ROTATETO_COORDINATE_V2", CamRotateToCoordinateV2(524, 990, 291, 1223, 7), revisions = "238")
        fixture("CAM_ROTATETO_COORDINATE_V2", CamRotateToCoordinateV2(1223, 524, 757, 291, 7), revisions = "239")
        fixture("CAM_ROTATETO_COORDINATE_V2", CamRotateToCoordinateV2(291, 990, 757, 524, 7), revisions = "240")
        fixture(
            "CAM_ROTATETO_COORDINATE_V3",
            CamRotateToCoordinateV3(1456, 524, -1689, 291, 7, true, false),
            revisions = "239-243",
        )
        fixture("CAM_SHAKE", CamShake(13, 18, 23, 28))
        fixture("CAM_SKYBOX", CamSkybox(19088743), revisions = "238-243")
        fixture("CAM_SMOOTHRESET", CamSmoothReset(13, 18, 23, 28))
        fixture("CAM_TARGET", CamTarget(CamTarget.PlayerCamTarget(11)), revisions = "223-226")
        fixture("CAM_TARGET", CamTarget(CamTarget.NpcCamTarget(523)), revisions = "223-226")
        fixture("CAM_TARGET", CamTarget(CamTarget.WorldEntityTarget(23)), revisions = "223-226")
        fixture("CAM_TARGET_V2", CamTargetV2(CamTargetV2.PlayerCamTarget(11)), revisions = "223-228")
        fixture(
            "CAM_TARGET_V2",
            CamTargetV2(CamTargetV2.WorldEntityTarget(23, cameraLockedPlayerIndex = 42)),
            revisions = "223-228",
        )
        fixture("CAM_TARGET_V2", CamTargetV2(CamTargetV2.NpcCamTarget(-1, 321)), revisions = "229-243")
        fixture("CAM_TARGET_V3", CamTargetV3(CamTargetV3.CoordGridTarget(CoordGrid(0x11224340))), revisions = "238-243")
        fixture("CAM_UNLOCK", CamUnlock(true), revisions = "238-243")
        fixture("HINT_ARROW", HintArrow(HintArrow.ResetHintArrow), revisions = "223-234")
        fixture("HINT_ARROW", HintArrow(HintArrow.NpcHintArrow(0x1234)), revisions = "223-234")
        fixture("HINT_ARROW", HintArrow(HintArrow.PlayerHintArrow(0x0534)), revisions = "223-234")
        fixture("HINT_ARROW", HintArrow(HintArrow.TileHintArrow(3210, 3201, 23, 3)), revisions = "223-234")
        fixture("HINT_ARROW", HintArrow(HintArrow.WorldEntityHintArrow(321, 0x123456)), revisions = "235-243")
        fixture("NPC_ANIM_SPECIFIC", NpcAnimSpecific(524, 757, 13))
        fixture("NPC_HEADICON_SPECIFIC", NpcHeadIconSpecific(990, 3, 17767, 65012))
        fixture("NPC_SPOTANIM_SPECIFIC_V2", NpcSpotAnimSpecificV2(321, 17, 1, 21, 22))
        fixture("PLAYER_SPOTANIM_SPECIFIC_V2", PlayerSpotAnimSpecificV2(321, 17, 1, 21, 22))
        fixture("SET_NPC_UPDATE_ORIGIN", SetNpcUpdateOrigin(13, 18))
        fixture("SET_PLAYER_OP", SetPlayerOp(2, true, "Hello"))
    }
}
