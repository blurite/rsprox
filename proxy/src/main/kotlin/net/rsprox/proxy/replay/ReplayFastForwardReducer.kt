package net.rsprox.proxy.replay

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.protocol.Prot
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.protocol.game.outgoing.model.interfaces.IfClearInv
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvFull
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvPartial
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlag
import net.rsprox.protocol.game.outgoing.model.misc.player.SetMapFlagV2
import net.rsprox.protocol.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStat
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStatV2
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlot
import net.rsprox.protocol.game.outgoing.model.misc.player.UpdateStockMarketSlotV2
import net.rsprox.protocol.game.outgoing.model.varp.VarpLarge
import net.rsprox.protocol.game.outgoing.model.varp.VarpLong
import net.rsprox.protocol.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.proxy.plugin.RevisionDecoder
import net.rsprox.shared.StreamDirection

internal class ReplayFastForwardReducer(
    private val decoder: RevisionDecoder,
    private val localPlayerIndex: Int,
    private val cachedMessage: (Int) -> IncomingMessage? = { null },
) {
    private val packetKinds = buildPacketKinds()

    fun reduce(frames: List<ReplayFrame>): List<ReplayFrame> {
        val scratch = Unpooled.buffer()
        try {
            val pass = Pass(frames, scratch)
            for ((index, frame) in frames.withIndex()) {
                if (frame.direction != StreamDirection.SERVER_TO_CLIENT) {
                    if (frame.prot.isReplayMapBuildComplete()) pass.resetWorldUpdates()
                    continue
                }
                val kind = packetKinds.getOrNull(frame.prot.opcode) ?: continue
                if (kind != PacketKind.OTHER) pass.accept(index, frame, kind)
            }
            return pass.finish()
        } finally {
            scratch.release()
        }
    }

    private fun buildPacketKinds(): Array<PacketKind> {
        val protocols = decoder.gameServerProtProvider.allProts().filterIsInstance<Prot>()
        val maxOpcode = protocols.maxOfOrNull { it.opcode } ?: -1
        return Array(maxOpcode + 1) { PacketKind.OTHER }.apply {
            for (prot in protocols) {
                if (prot.opcode >= 0) this[prot.opcode] = classify(prot)
            }
        }
    }

    private inner class Pass(
        private val frames: List<ReplayFrame>,
        private val scratch: ByteBuf,
    ) {
        private val output: MutableList<ReplayFrame?> = frames.toMutableList()
        private val session = Session(localPlayerIndex, AttributeMap())
        private val varps = LinkedHashMap<Int, Int>()
        private val varpBatches = ArrayDeque<VarpBatch>()
        private val latest = mutableMapOf<StateKey, Int>()
        private val interfaces = ReplaySeekInterfaces(output)
        private val inventories = ReplaySeekInventories(output)
        private val worldUpdates = decoder.revision.takeIf { it in 235..243 }?.let(::ReplaySeekWorldUpdates)
        private var mapFlagCleared = false
        private var npcUpdateOrigin: ByteArray? = null

        fun accept(
            index: Int,
            frame: ReplayFrame,
            kind: PacketKind,
        ) {
            when (kind) {
                PacketKind.SCENE_BOUNDARY -> {
                    observeState(index)
                    interfaces.forgetLayout()
                    mapFlagCleared = false
                    npcUpdateOrigin = null
                    resetWorldUpdates()
                }
                PacketKind.STATE_BOUNDARY -> {
                    observeState(index)
                    if (frame.prot.toString() in UNKNOWN_PACKETS) resetWorldUpdates()
                }
                PacketKind.SCALAR -> remember(StateKey(frame.prot.toString(), 0), index)
                PacketKind.MAP_FLAG -> handleMapFlag(index, decode(frame))
                PacketKind.NPC_ORIGIN -> handleNpcOrigin(index, frame.payload)
                PacketKind.WORLD_ENTITY_REBUILD -> {
                    npcUpdateOrigin = null
                    resetWorldUpdates()
                }
                PacketKind.LEGACY_WORLD_SELECTION -> resetWorldUpdates()
                PacketKind.WORLD_SELECTION -> {
                    if (worldUpdates?.selectWorld(frame.payload) == true) output[index] = null
                }
                PacketKind.WORLD_ENTITY_INFO -> {
                    if (worldUpdates?.updateWorldEntities(frame) == true) output[index] = null
                }
                PacketKind.INTERFACE -> handleInterface(index, decode(frame))
                PacketKind.DECODED_STATE -> handleState(index, decode(frame))
                PacketKind.OTHER -> Unit
            }
        }

        fun resetWorldUpdates() {
            worldUpdates?.reset()
        }

        private fun handleNpcOrigin(
            index: Int,
            payload: ByteArray,
        ) {
            // NPC info reads the last pair of relative coordinates, including after a world switch.
            if (payload.size != 2) {
                npcUpdateOrigin = null
            } else if (payload.contentEquals(npcUpdateOrigin)) {
                output[index] = null
            } else {
                npcUpdateOrigin = payload
            }
        }

        private fun handleMapFlag(
            index: Int,
            message: IncomingMessage?,
        ) {
            val clear =
                when (message) {
                    is SetMapFlag -> message.xInBuildArea == 255 && message.zInBuildArea == 255
                    is SetMapFlagV2 -> message == SetMapFlagV2.RESET
                    else -> false
                }
            if (clear && mapFlagCleared) output[index] = null
            mapFlagCleared = clear
        }

        private fun handleInterface(
            index: Int,
            message: IncomingMessage?,
        ) {
            if (message is IfClearInv) {
                inventories.flush()
            }
            if (message != null && interfaces.updateComponent(index, message)) return

            // Interface changes can run listeners. Seal the preceding state before changing the layout.
            flushVarps(index)
            latest.clear()
            inventories.flush()
            interfaces.changeLayout(message)
        }

        private fun handleState(
            index: Int,
            message: IncomingMessage?,
        ) {
            when (message) {
                is VarpSmall -> rememberVarp(message.id, index)
                is VarpLarge -> rememberVarp(message.id, index)
                is VarpLong -> rememberVarp(message.id, index)
                is UpdateStat -> remember(StateKey("UPDATE_STAT", message.stat), index)
                is UpdateStatV2 -> {
                    latest.remove(StateKey("UPDATE_STAT", message.stat))?.let { output[it] = null }
                    remember(StateKey("UPDATE_STAT_V2", message.stat), index)
                }
                is SetPlayerOp -> remember(StateKey("SET_PLAYER_OP", message.id), index)
                is UpdateStockMarketSlot -> remember(StateKey("UPDATE_STOCKMARKET_SLOT", message.slot), index)
                is UpdateStockMarketSlotV2 -> remember(StateKey("UPDATE_STOCKMARKET_SLOT", message.slot), index)
                is UpdateInvFull -> inventories.full(index, message)
                is UpdateInvPartial -> inventories.partial(index, message)
                else -> observeState(index)
            }
        }

        private fun decode(frame: ReplayFrame): IncomingMessage? {
            cachedMessage(frame.index)?.let { return it }
            scratch.clear().writeBytes(frame.payload)
            return try {
                val message = decoder.decodeServerPacket(frame.prot.opcode, scratch.toJagByteBuf(), session)
                message.takeUnless { scratch.isReadable }
            } catch (_: Exception) {
                null
            } catch (_: NotImplementedError) {
                null
            }
        }

        private fun remember(
            key: StateKey,
            index: Int,
        ) {
            latest.put(key, index)?.let { output[it] = null }
        }

        private fun rememberVarp(
            id: Int,
            index: Int,
        ) {
            // The final write for each id is emitted at the next state boundary.
            output[index] = null
            varps.remove(id)
            varps[id] = index
        }

        private fun flushVarps(before: Int) {
            if (varps.isEmpty()) return
            varpBatches.addLast(VarpBatch(before, varps.values.map { frames[it] }))
            varps.clear()
        }

        private fun observeState(index: Int) {
            flushVarps(index)
            latest.clear()
            interfaces.observe()
            inventories.flush()
        }

        fun finish(): List<ReplayFrame> {
            // Publish the final varps before the client's last tick notification when there is one.
            val lastServerFrame =
                frames.indexOfLast {
                    it.direction == StreamDirection.SERVER_TO_CLIENT && !it.prot.isReplayPacketGroupMarker()
                }
            val lastFrame = frames.getOrNull(lastServerFrame)
            flushVarps(if (lastFrame?.prot?.isReplayServerTickEnd() == true) lastServerFrame else frames.size)
            inventories.flush()
            return buildList(output.size) {
                for ((index, frame) in output.withIndex()) {
                    if (index == varpBatches.firstOrNull()?.before) addAll(varpBatches.removeFirst().frames)
                    if (frame != null) add(frame)
                }
                varpBatches.firstOrNull()?.let { addAll(it.frames) }
            }
        }
    }

    private data class VarpBatch(
        val before: Int,
        val frames: List<ReplayFrame>,
    )

    private data class StateKey(
        val packet: String,
        val id: Int,
    )

    private enum class PacketKind {
        SCENE_BOUNDARY,
        STATE_BOUNDARY,
        SCALAR,
        MAP_FLAG,
        NPC_ORIGIN,
        WORLD_ENTITY_REBUILD,
        LEGACY_WORLD_SELECTION,
        WORLD_SELECTION,
        WORLD_ENTITY_INFO,
        INTERFACE,
        DECODED_STATE,
        OTHER,
    }

    private companion object {
        private val SCENE_BOUNDARIES = setOf("RECONNECT", "LOGOUT", "LOGOUT_WITHREASON", "LOGOUT_TRANSFER")
        private val UNKNOWN_PACKETS = setOf("UNKNOWN", "UNKNOWN_STRING")
        private val STATE_BOUNDARIES =
            setOf(
                "RUNCLIENTSCRIPT",
                "TRIGGER_ONDIALOGABORT",
                "VARP_RESET",
                "VARP_SYNC",
                "UPDATE_INV_STOPTRANSMIT",
            ) + UNKNOWN_PACKETS
        private val SCALARS = setOf("UPDATE_RUNENERGY_V2", "UPDATE_RUNWEIGHT")
        private val DECODED_STATE =
            setOf(
                "VARP_SMALL",
                "VARP_LARGE",
                "VARP_LONG",
                "UPDATE_STAT",
                "UPDATE_STAT_V2",
                "SET_PLAYER_OP",
                "UPDATE_STOCKMARKET_SLOT",
                "UPDATE_STOCKMARKET_SLOT_V2",
                "UPDATE_INV_FULL",
                "UPDATE_INV_PARTIAL",
            )

        private fun classify(prot: Prot): PacketKind {
            val name = prot.toString()
            return when {
                prot.isReplayMapRebuild() || name in SCENE_BOUNDARIES -> PacketKind.SCENE_BOUNDARY
                name in STATE_BOUNDARIES -> PacketKind.STATE_BOUNDARY
                name in SCALARS -> PacketKind.SCALAR
                name == "SET_MAP_FLAG" || name == "SET_MAP_FLAG_V2" -> PacketKind.MAP_FLAG
                name == "SET_NPC_UPDATE_ORIGIN" -> PacketKind.NPC_ORIGIN
                name.startsWith("REBUILD_WORLDENTITY") -> PacketKind.WORLD_ENTITY_REBUILD
                prot.isActiveWorldV1() -> PacketKind.LEGACY_WORLD_SELECTION
                prot.isActiveWorldV2() -> PacketKind.WORLD_SELECTION
                name.startsWith("WORLDENTITY_INFO") -> PacketKind.WORLD_ENTITY_INFO
                name.startsWith("IF_") -> PacketKind.INTERFACE
                name in DECODED_STATE -> PacketKind.DECODED_STATE
                else -> PacketKind.OTHER
            }
        }
    }
}
