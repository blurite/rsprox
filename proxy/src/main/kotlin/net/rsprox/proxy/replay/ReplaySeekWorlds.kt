package net.rsprox.proxy.replay

import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.protocol.game.outgoing.model.camera.CamTargetV3
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV7
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityUpdateType
import net.rsprox.protocol.game.outgoing.model.map.RebuildLoginV2
import net.rsprox.protocol.game.outgoing.model.worldentity.SetActiveWorldV2
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.proxy.plugin.RevisionDecoder
import net.rsprox.shared.StreamDirection

internal class ReplaySeekWorlds(
    private val timeline: ReplayTimeline,
    private val decoder: RevisionDecoder,
    private val cachedMessage: (Int) -> IncomingMessage?,
) {
    fun plan(
        start: Int,
        end: Int,
        finalRebuild: Int,
    ): Set<Int>? {
        if (timeline.header.revision != 243) return null
        return try {
            Scan(finalRebuild).plan(start, end)
        } catch (_: Exception) {
            null
        } catch (_: NotImplementedError) {
            null
        }
    }

    private inner class Scan(
        private val finalRebuild: Int,
    ) {
        private val session = Session(timeline.header.localPlayerIndex, AttributeMap())
        private val liveWorlds = mutableSetOf<Int>()
        private val discarded = mutableSetOf<Int>()
        private var activeWorld = ROOT_WORLD
        private var followingWorld = false
        private var sawWorldInSeek = false
        private var loggedIn = false
        private var needsRootZoneHeader = false

        fun plan(
            start: Int,
            end: Int,
        ): Set<Int>? {
            // WORLDENTITY_INFO is a delta. Read the recorded prefix to prove that the window
            // starts on the root world with no live child or outstanding camera target.
            for (index in 0 until end) {
                if (index == start && !isRootOnly()) return null
                val frame = timeline.frames[index]
                if (frame.direction != StreamDirection.SERVER_TO_CLIENT) continue
                if (!accept(frame, index >= start)) return null
            }
            return discarded.takeIf { sawWorldInSeek && isRootOnly() && !needsRootZoneHeader }
        }

        private fun accept(
            frame: ReplayFrame,
            inSeek: Boolean,
        ): Boolean {
            val name = frame.prot.toString()
            val afterFinalRebuild = inSeek && frame.index >= finalRebuild
            when {
                frame.prot.isReplayReconnect() || name.startsWith("LOGOUT") -> return false
                frame.prot.isReplayMapRebuild() -> {
                    if (activeWorld != ROOT_WORLD) return false
                    if (decode(frame) is RebuildLoginV2) {
                        if (loggedIn) return false
                        loggedIn = true
                    }
                }
                name == "WORLDENTITY_INFO_V7" -> {
                    if (activeWorld != ROOT_WORLD || !updateWorlds(decode(frame) as WorldEntityInfoV7)) return false
                    if (inSeek) {
                        if (liveWorlds.isNotEmpty()) sawWorldInSeek = true
                        discarded += frame.index
                    }
                }
                name == "SET_ACTIVE_WORLD_V2" -> {
                    val selection = (decode(frame) as SetActiveWorldV2).worldType
                    activeWorld =
                        when (selection) {
                            is SetActiveWorldV2.RootWorldType -> ROOT_WORLD
                            is SetActiveWorldV2.DynamicWorldType -> selection.index
                        }
                    if (activeWorld != ROOT_WORLD) {
                        if (activeWorld !in liveWorlds) return false
                        if (inSeek) discarded += frame.index
                    }
                }
                name.startsWith("WORLDENTITY_INFO") || frame.prot.isActiveWorldV1() -> return false
                name == "CAM_TARGET_V2" -> return false
                name == "CAM_TARGET_V3" -> {
                    if (activeWorld != ROOT_WORLD) return false
                    val target = (decode(frame) as CamTargetV3).type
                    followingWorld = target is CamTargetV3.WorldEntityTarget
                    if (inSeek && target is CamTargetV3.WorldEntityTarget) {
                        if (target.index !in liveWorlds) return false
                        discarded += frame.index
                    }
                }
                inSeek && followingWorld && name.startsWith("CAM_") -> return false
                activeWorld != ROOT_WORLD && inSeek -> return acceptChildFrame(frame, name)
                name.startsWith("REBUILD_WORLDENTITY") && activeWorld == ROOT_WORLD -> return false
                afterFinalRebuild && name in ZONE_HEADERS -> needsRootZoneHeader = false
                afterFinalRebuild && needsRootZoneHeader && frame.prot.isReplayIncomingZoneUpdate() -> return false
                activeWorld == ROOT_WORLD && name in ACTOR_PACKETS -> return rootActorUpdatesAreIndependent(frame)
            }
            return true
        }

        private fun updateWorlds(update: WorldEntityInfoV7): Boolean {
            for (index in update.earlyRemovals) {
                if (!liveWorlds.remove(index)) return false
            }
            for ((index, state) in update.updates) {
                val valid =
                    when (state) {
                        is WorldEntityUpdateType.LowResolutionToHighResolutionV4 -> liveWorlds.add(index)
                        WorldEntityUpdateType.HighResolutionToLowResolution -> liveWorlds.remove(index)
                        is WorldEntityUpdateType.ActiveV3,
                        WorldEntityUpdateType.Idle,
                        is WorldEntityUpdateType.ExtendedInfoOnly,
                        ->
                            index in liveWorlds
                        else -> false
                    }
                if (!valid) return false
            }
            return true
        }

        private fun acceptChildFrame(
            frame: ReplayFrame,
            name: String,
        ): Boolean {
            return when {
                // The NPC update origin is shared across active worlds. Keep it in wire order.
                name == "SET_NPC_UPDATE_ORIGIN" -> true
                frame.prot.isReplayPacketGroupMarker() || frame.prot.isReplayServerTickEnd() -> true
                name in ZONE_HEADERS -> {
                    // Standalone zone updates read the last header's coordinates even after a world switch.
                    needsRootZoneHeader = true
                    discarded.add(frame.index)
                }
                name in CHILD_SCENE_PACKETS -> discarded.add(frame.index)
                else -> false
            }
        }

        private fun rootActorUpdatesAreIndependent(frame: ReplayFrame): Boolean {
            return when (val message = cachedMessage(frame.index)) {
                is PlayerInfoV2 ->
                    message.updates.values.none { update ->
                        when (update) {
                            is PlayerUpdateType.HighResolutionIdle -> update.extendedInfo.facesWorldEntity()
                            is PlayerUpdateType.HighResolutionMovement -> update.extendedInfo.facesWorldEntity()
                            is PlayerUpdateType.LowResolutionToHighResolution -> update.extendedInfo.facesWorldEntity()
                            else -> false
                        }
                    }
                is NpcInfo ->
                    message.updates.values.none { update ->
                        when (update) {
                            is NpcUpdateType.Active -> update.extendedInfo.facesWorldEntity()
                            is NpcUpdateType.LowResolutionToHighResolution -> update.extendedInfo.facesWorldEntity()
                            else -> false
                        }
                    }
                else -> false
            }
        }

        private fun List<ExtendedInfo>.facesWorldEntity(): Boolean {
            return any { info ->
                val target = (info as? FaceExtendedInfo)?.faceType as? FaceExtendedInfo.EntityFaceType
                target?.entityType == FaceExtendedInfo.EntityType.WorldEntity
            }
        }

        private fun isRootOnly(): Boolean = activeWorld == ROOT_WORLD && liveWorlds.isEmpty() && !followingWorld

        private fun decode(frame: ReplayFrame): IncomingMessage {
            val buffer = Unpooled.wrappedBuffer(frame.payload)
            try {
                val message = decoder.decodeServerPacket(frame.prot.opcode, buffer.toJagByteBuf(), session)
                check(!buffer.isReadable)
                return message
            } finally {
                buffer.release()
            }
        }
    }

    private companion object {
        private const val ROOT_WORLD = -1
        private val ACTOR_PACKETS = setOf("PLAYER_INFO_V2", "NPC_INFO_SMALL_V6", "NPC_INFO_LARGE_V6")
        private val ZONE_HEADERS =
            setOf("UPDATE_ZONE_FULL_FOLLOWS_V2", "UPDATE_ZONE_PARTIAL_FOLLOWS_V2", "UPDATE_ZONE_PARTIAL_ENCLOSED_V2")
        private val CHILD_SCENE_PACKETS =
            setOf(
                "REBUILD_WORLDENTITY_V2",
                "NPC_INFO_SMALL_V6",
                "NPC_INFO_LARGE_V6",
                "LOC_ADD_CHANGE_V4",
            )
    }
}
