package net.rsprox.protocol.encoder

import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.protocol.rs3.common.QuickChat
import net.rsprox.protocol.rs3.game.outgoing.model.appearance.AppearanceBody
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CameraUpdate
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcMask
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerMovement
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.util.PlayerInfoInitBlock
import net.rsprox.protocol.rs3.game.outgoing.model.map.RebuildNormal
import net.rsprox.protocol.rs3.game.outgoing.model.map.RebuildRegion
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.UpdateStockmarketSlotV2
import net.rsprox.protocol.rs3.game.outgoing.model.world.WorldlistFetchReply
import net.rsprox.protocol.rs3.game.outgoing.model.zone.header.UpdateZonePartialEnclosed
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocPrefetch
import java.lang.reflect.Modifier
import java.util.Objects
import kotlin.test.assertEquals

internal class ServerFixtureCatalog {
    val fixtures = mutableListOf<PacketFixture>()

    fun fixture(
        packet: String,
        message: IncomingMessage,
    ) {
        fixtures +=
            PacketFixture(packet, message, null) { expected, actual ->
                assertFieldsEqual(expected, actual, packet)
            }
    }
}

internal fun serverFixtureCatalog(define: ServerFixtureCatalog.() -> Unit): List<PacketFixture> {
    return ServerFixtureCatalog().apply(define).fixtures
}

private fun assertFieldsEqual(
    expected: Any?,
    actual: Any?,
    path: String,
) {
    if (Objects.deepEquals(expected, actual)) {
        return
    }
    if (expected is List<*> && actual is List<*>) {
        assertEquals(expected.size, actual.size, path)
        for (index in expected.indices) {
            assertFieldsEqual(expected[index], actual[index], "$path[$index]")
        }
        return
    }
    assertEquals(expected?.javaClass, actual?.javaClass, path)
    if (expected != null && expected.javaClass.name.startsWith("net.rsprox.protocol.")) {
        for (field in expected.javaClass.declaredFields) {
            if (Modifier.isStatic(field.modifiers) || field.isSynthetic) {
                continue
            }
            field.isAccessible = true
            assertFieldsEqual(field.get(expected), field.get(actual), "$path.${field.name}")
        }
    } else {
        assertEquals(expected, actual, path)
    }
}

internal fun rs3PlayerInit(): PlayerInfoInitBlock {
    return PlayerInfoInitBlock(1, 0, 3200, 3210, IntArray(2048))
}

internal fun rs3InitialRebuild(): RebuildNormal {
    return RebuildNormal(
        centerZoneZ = 405,
        format = 5,
        npcCoordinateBits = 8,
        reserved = 0x1234,
        centerZoneX = 404,
        worldAreaId = 32,
        minimumCoordinate = 0x00123456,
        maximumCoordinate = 0x00345678,
        sceneSize = 256,
        playerInfoInit = rs3PlayerInit(),
    )
}

internal fun rs3RegionRebuild(): RebuildRegion {
    return RebuildRegion(
        centerZoneZ = 405,
        reserved = 23,
        npcCoordinateBits = 8,
        format = 5,
        mode = 1,
        centerZoneX = 404,
        regionOriginX = 120,
        regionOriginZ = 125,
        rows = 1,
        columns = 2,
        templates = List(4) { plane -> listOf(listOf(plane + 0xBAFE, -1)) },
        sceneSize = 256,
    )
}

internal fun rs3PlayerInfoFixture(): PlayerInfo {
    val appearance =
        PlayerExtendedInfo.Appearance(
            flags = 0,
            size = 1,
            title = null,
            icons = emptyList(),
            visibility = 0,
            npc = null,
            npcTeam = null,
            equipment = emptyList(),
            customisations = emptyList(),
            primaryColours = List(10) { it },
            secondaryColours = List(10) { it + 1 },
            renderAnimationSet = 75,
            name = "Player fixture",
            combatLevel = 81,
            skillLevel = null,
            effectiveCombatLevel = 83,
            combatColourParameter = -1,
            backgroundSound = null,
        )
    return rs3PlayerInfoWithExtension(appearance)
}

internal fun rs3PlayerInfoWithExtension(extension: PlayerExtendedInfo): PlayerInfo {
    return PlayerInfo(
        updates = mapOf(1 to PlayerUpdateType.HighResolutionIdle(listOf(extension))),
        movementPasses =
            listOf(
                listOf(PlayerMovement.HighResolution(true, PlayerMovement.Local.IdleOrRemove(false, null))),
                emptyList(),
                listOf(PlayerMovement.Skip(2045)),
                emptyList(),
            ),
        extensionBlocks = listOf(PlayerMovement.ExtensionBlock(1, 7)),
    )
}

internal fun rs3NpcInfoFixture(): NpcInfo {
    val add = NpcUpdateType.Add(512, -3, 5, 0, 3197, 3215, 2, listOf(NpcMask.FaceEntity(1)), true)
    return NpcInfo(
        updates = mapOf(3 to add),
        coordinateBits = 8,
        additions = listOf(NpcInfo.Addition(3, true)),
        terminatedAdditions = true,
        extensionBlocks = listOf(NpcInfo.ExtensionBlock(3, 12)),
    )
}

internal fun rs3AppearanceFixture(): AppearanceBody {
    return AppearanceBody(null, null, emptyList(), emptyList(), List(10) { it }, List(10) { it + 1 }, 123)
}

internal fun rs3QuickChatFixture(): QuickChat {
    return QuickChat(
        template = "Fixture: <, <, <, <",
        parameters =
            listOf(
                QuickChat.Parameter(6, listOf(2), 0x12345678L),
                QuickChat.Parameter(7, emptyList(), 19),
                QuickChat.Parameter(8, listOf(5), 0x012345L),
                QuickChat.Parameter(9, emptyList(), Long.MIN_VALUE + 123),
            ),
    )
}

internal fun rs3WorldListFixture(): WorldlistFetchReply {
    val reply = WorldlistFetchReply.Reply(2, 0, null, listOf(WorldlistFetchReply.Population(7, 123)))
    return WorldlistFetchReply(1, 5, 5, reply)
}

internal fun rs3CameraFixture(): CameraUpdate {
    return CameraUpdate(
        headerFlags = 0xA8,
        lookMode = 0,
        positionMode = null,
        settingsMask = 1 shl 4,
        settings = listOf(CameraUpdate.Setting.Pair(4, 0.25f, 900f)),
        lookPayload = CameraUpdate.Controller.Coordinate(CameraUpdate.Vector3(1f, 2f, 3f)),
        positionPayload = null,
    )
}

internal fun rs3OfferFixture(): UpdateStockmarketSlotV2 {
    return UpdateStockmarketSlotV2(
        group = 2,
        slot = 4,
        state = 7,
        offer = UpdateStockmarketSlotV2.Offer(3, 2, 0x142268, 9876543210L, 13, 9, 1234567890L, 0, emptyList()),
        reserved = emptyList(),
    )
}

internal fun rs3ZoneFixture(
    revision: Int,
    isBeta: Boolean,
): UpdateZonePartialEnclosed {
    val selector =
        when (revision) {
            950 -> 3
            951 -> 14
            952 -> if (isBeta) 14 else 16
            else -> error("Missing enclosed zone fixture for revision $revision")
        }
    return UpdateZonePartialEnclosed(1, -3, 5, listOf(LocPrefetch(0x23145, 4)), listOf(selector))
}
