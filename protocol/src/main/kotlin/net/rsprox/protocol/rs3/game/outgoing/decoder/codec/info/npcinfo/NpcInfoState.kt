package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.npcinfo

import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.BitBuf
import net.rsprot.buffer.bitbuffer.toBitBuf
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.npcinfo.extendedinfo.NpcMask

/** Decode transactionally; a rejected relative frame requires a fresh initial rebuild. */
public class NpcInfoState(
    private val decodeAddition: (BitBuf, Int) -> Addition,
    private val decodeExtendedInfo: (
        JagByteBuf,
        Int,
        Rs3PacketDefinitions?,
        NpcMorphVariables,
    ) -> List<NpcExtendedInfo>,
) {
    public data class Addition(
        public val id: Int,
        public val x: Int,
        public val z: Int,
        public val level: Int,
        public val direction: Int,
        public val teleport: Boolean,
        public val hasMask: Boolean,
    )

    private data class Npc(
        val id: Int,
        val coord: CoordGrid,
    )

    private var synchronized = true
    private var active = linkedMapOf<Int, Npc>()

    public fun decode(
        buffer: JagByteBuf,
        base: CoordGrid,
        coordinateBits: Int,
        definitions: Rs3PacketDefinitions?,
        variables: NpcMorphVariables,
    ): NpcInfo {
        check(synchronized) { "NPC_INFO_V2 state lost after a failed frame; a fresh login/rebuild is required" }
        try {
            val frame = Frame()
            val result = frame.decode(buffer, base, coordinateBits, definitions, variables)
            active = frame.next
            return result
        } catch (exception: Exception) {
            synchronized = false
            throw exception
        }
    }

    private inner class Frame {
        val next = linkedMapOf<Int, Npc>()
        private val updates = linkedMapOf<Int, NpcUpdateType>()
        private val masks = mutableListOf<Int>()
        private val retained = mutableListOf<NpcInfo.Retained>()
        private val additions = mutableListOf<NpcInfo.Addition>()
        private val extensionBlocks = mutableListOf<NpcInfo.ExtensionBlock>()
        private var terminatedAdditions = false

        fun decode(
            buffer: JagByteBuf,
            base: CoordGrid,
            coordinateBits: Int,
            definitions: Rs3PacketDefinitions?,
            variables: NpcMorphVariables,
        ): NpcInfo {
            buffer.buffer.toBitBuf().use { bits ->
                decodeActiveNpcs(bits)
                decodeAdditions(bits, base, coordinateBits)
            }
            decodeExtendedInfoBlocks(buffer, definitions, variables)
            require(buffer.readableBytes() == 0) { "NPC_INFO_V2 has ${buffer.readableBytes()} trailing bytes" }
            return NpcInfo(updates, coordinateBits, retained, additions, terminatedAdditions, extensionBlocks)
        }

        private fun decodeActiveNpcs(bits: BitBuf) {
            val previous = active.entries.toList()
            val count = bits.readNpcBits(8)
            require(count <= previous.size) { "NPC count $count exceeds previous count ${previous.size}" }
            for (position in count until previous.size) updates[previous[position].key] = NpcUpdateType.Remove
            for (position in 0 until count) {
                val (index, npc) = previous[position]
                if (bits.readNpcBits(1) == 0) {
                    next[index] = npc
                    updates[index] = NpcUpdateType.Idle
                    retained += NpcInfo.Retained(NpcUpdateType.Idle, false)
                    continue
                }
                val kind = bits.readNpcBits(2)
                if (kind == 3) {
                    updates[index] = NpcUpdateType.Remove
                    retained += NpcInfo.Retained(NpcUpdateType.Remove, false)
                    continue
                }
                var first: Int? = null
                var second: Int? = null
                val movement =
                    when (kind) {
                        0 -> NpcUpdateType.MovementType.EXT_ONLY
                        1 -> {
                            first = bits.readNpcBits(3)
                            NpcUpdateType.MovementType.WALK
                        }
                        else -> {
                            val run = bits.readNpcBits(1) != 0
                            first = bits.readNpcBits(3)
                            if (run) second = bits.readNpcBits(3)
                            if (run) NpcUpdateType.MovementType.RUN else NpcUpdateType.MovementType.CRAWL
                        }
                    }
                val hasExtensions = kind == 0 || bits.readNpcBits(1) != 0
                if (hasExtensions) masks += index
                var coord = npc.coord
                first?.let { coord = step(coord, it) }
                second?.let { coord = step(coord, it) }
                next[index] = npc.copy(coord = coord)
                val update =
                    NpcUpdateType.Active(
                        movement,
                        first,
                        second,
                        coord.level,
                        coord.x,
                        coord.z,
                        emptyList(),
                    )
                updates[index] = update
                retained += NpcInfo.Retained(update, hasExtensions)
            }
        }

        private fun decodeAdditions(
            bits: BitBuf,
            base: CoordGrid,
            coordinateBits: Int,
        ) {
            while (bits.readableBits() >= NPC_INDEX_BITS) {
                val index = bits.readNpcBits(NPC_INDEX_BITS)
                if (index == END_OF_ADDITIONS) {
                    terminatedAdditions = true
                    break
                }
                require(index !in next) { "Duplicate NPC index $index" }
                val (id, x, z, level, direction, teleport, hasMask) = decodeAddition(bits, coordinateBits)
                val coord = CoordGrid(level, base.x + x, base.z + z)
                next[index] = Npc(id, coord)
                updates[index] =
                    NpcUpdateType.Add(
                        id,
                        x,
                        z,
                        level,
                        coord.x,
                        coord.z,
                        direction,
                        emptyList(),
                        teleport,
                    )
                if (hasMask) masks += index
                additions += NpcInfo.Addition(index, hasMask)
            }
        }

        private fun decodeExtendedInfoBlocks(
            buffer: JagByteBuf,
            definitions: Rs3PacketDefinitions?,
            variables: NpcMorphVariables,
        ) {
            for (index in masks) {
                // Native advances by two bytes; this is NOT a payload-length field.
                extensionBlocks += NpcInfo.ExtensionBlock(index, buffer.g2())
                val npc = next.getValue(index)
                val extendedInfo = decodeExtendedInfo(buffer, npc.id, definitions, variables)
                val morph = extendedInfo.filterIsInstance<NpcMask.Transformation>().lastOrNull()
                if (morph != null) next[index] = npc.copy(id = morph.id)
                updates[index] =
                    when (val update = updates.getValue(index)) {
                        is NpcUpdateType.Active -> update.copy(extendedInfo = extendedInfo)
                        is NpcUpdateType.Add -> update.copy(extendedInfo = extendedInfo)
                        else -> error("NPC mask without an update for $index")
                    }
            }
        }
    }

    private fun step(
        coord: CoordGrid,
        direction: Int,
    ): CoordGrid {
        return CoordGrid(coord.level, coord.x + DX[direction], coord.z + DZ[direction])
    }

    private companion object {
        const val NPC_INDEX_BITS = 16
        const val END_OF_ADDITIONS = 0xFFFF

        // N, NE, E, SE, S, SW, W, NW.
        val DX = intArrayOf(0, 1, 1, 1, 0, -1, -1, -1)
        val DZ = intArrayOf(1, 1, 0, -1, -1, -1, 0, 1)
    }
}

public fun BitBuf.readNpcBits(count: Int): Int {
    require(isReadable(count)) { "Truncated NPC bit block" }
    return gBits(count)
}

public fun BitBuf.readSignedNpcBits(count: Int): Int {
    val shift = Int.SIZE_BITS - count
    return readNpcBits(count) shl shift shr shift
}
