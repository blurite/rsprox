package net.rsprox.proxy.replay

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.protocol.Prot
import net.rsprox.protocol.game.outgoing.model.inv.UpdateInvPartial
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.proxy.plugin.RevisionDecoder
import net.rsprox.shared.StreamDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import net.rsprox.protocol.v235.game.outgoing.decoder.prot.GameServerProt as GameServerProtV235

class ReplayFastForwardReducerTest {
    @Test
    fun `final varps use their decoded ids and precede the next observer`() {
        val frames =
            buildList {
                smallVarp(101, 2)
                smallVarp(102, 3)
                packet(GameServerProt.SERVER_TICK_END)
                packet(GameServerProt.VARP_LARGE) {
                    p4Alt3(455)
                    p2Alt2(101)
                }
                script()
                smallVarp(101, 6)
                packet(GameServerProt.VARP_SYNC)
                smallVarp(101, 7)
                packet(GameServerProt.VARP_LONG) {
                    p4Alt2(8)
                    p4Alt2(10)
                    p2Alt1(101)
                }
                packet(GameServerProt.SERVER_TICK_END)
            }

        assertEquals(listOf(2, 1, 3, 4, 5, 6, 8, 9), reducer.reduce(frames).map { it.index })
    }

    @Test
    fun `skills options and offers keep independent latest values`() {
        val frames =
            buildList {
                packet(GameServerProt.UPDATE_RUNENERGY_V2) { p2(1500) }
                stat(1, 800)
                playerOp(1)
                offer(0)
                packet(GameServerProt.UPDATE_RUNWEIGHT) { p2(8) }
                stat(2, 100)
                playerOp(2)
                offer(1)
                packet(GameServerProt.UPDATE_RUNENERGY_V2) { p2(10_000) }
                stat(1, 900)
                playerOp(1)
                offer(0)
                packet(GameServerProt.UPDATE_RUNWEIGHT) { p2(10) }
            }

        assertEquals((5..12).toList(), reducer.reduce(frames).map { it.index })
    }

    @Test
    fun `map flag clears collapse across ticks and stop at destinations and rebuilds`() {
        val frames =
            buildList {
                packet(GameServerProt.SET_MAP_FLAG_V2) { p4(-1) }
                packet(GameServerProt.SERVER_TICK_END)
                packet(GameServerProt.SET_MAP_FLAG_V2) { p4(-1) }
                packet(GameServerProt.SET_MAP_FLAG_V2) { p4((3200 shl 14) or 3200) }
                packet(GameServerProt.SET_MAP_FLAG_V2) { p4(-1) }
                packet(GameServerProt.SET_MAP_FLAG_V2) { p4(-1) }
                packet(GameServerProt.REBUILD_NORMAL_V3)
                packet(GameServerProt.SET_MAP_FLAG_V2) { p4(-1) }
                packet(GameServerProt.SET_MAP_FLAG_V2) { p4(-1) }
                packet(GameServerProt.SET_MAP_FLAG_V2)
                packet(GameServerProt.SET_MAP_FLAG_V2) { p4(-1) }
                packet(GameServerProt.SET_MAP_FLAG_V2) { p4(-1) }
            }

        assertEquals(listOf(0, 1, 3, 4, 6, 7, 9, 10), reducer.reduce(frames).map { it.index })
    }

    @Test
    fun `legacy map flag clears use both coordinate sentinels`() {
        val frames =
            buildList {
                for (value in listOf(0xFFFF, 0xFFFF, 0xFF14, 0xFFFF, 0xFFFF)) {
                    packet(GameServerProtV235.SET_MAP_FLAG) { p2(value) }
                }
            }

        val legacyReducer = ReplayFastForwardReducer(loadDecoder(235), 0)
        assertEquals(listOf(0, 2, 3), legacyReducer.reduce(frames).map { it.index })
    }

    @Test
    fun `identical NPC origins collapse across ticks and world switches but stop at changed origins and rebuilds`() {
        val frames =
            buildList {
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p2(0x0307) }
                packet(GameServerProt.NPC_INFO_SMALL_V6) { p1(0) }
                packet(GameServerProt.SERVER_TICK_END)
                packet(GameServerProt.SET_ACTIVE_WORLD_V2) { p3(0x000100) }
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p2(0x0307) }
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p2(0x0703) }
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p2(0x0307) }
                packet(GameServerProt.REBUILD_WORLDENTITY_V2)
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p2(0x0307) }
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p2(0x0307) }
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p1(0) }
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p2(0x0307) }
                packet(GameServerProt.RECONNECT)
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p2(0x0307) }
                packet(GameServerProt.SET_NPC_UPDATE_ORIGIN) { p2(0x0307) }
            }

        assertEquals(listOf(0, 1, 2, 3, 5, 6, 7, 8, 10, 11, 12, 13), reducer.reduce(frames).map { it.index })
    }

    @Test
    fun `root updates set both planes before dropping repeats and start over at scene boundaries`() {
        val frames =
            buildList {
                selectWorld(0, 0)
                packet(GameServerProt.SERVER_TICK_END)
                selectWorld(0, 0)
                selectWorld(0, 0)
                repeat(2) { selectWorld(7, 0) }
                repeat(3) { selectWorld(0, 0) }
                repeat(3) { selectWorld(0, 1) }
                packet(GameServerProt.REBUILD_NORMAL_V3)
                repeat(3) { selectWorld(0, 1) }
                add(
                    ReplayFrame(
                        size,
                        0,
                        0,
                        0,
                        StreamDirection.CLIENT_TO_SERVER,
                        GameClientProt.MAP_BUILD_COMPLETE,
                        byteArrayOf(),
                    ),
                )
                repeat(3) { selectWorld(0, 1) }
            }

        assertEquals(frames.indices.toList() - setOf(3, 8, 11, 15, 19), reducer.reduce(frames).map { it.index })
    }

    @Test
    fun `idle world updates retain removals extra state and updates from other worlds`() {
        val frames =
            buildList {
                selectWorld(0, 0)
                idleWorldUpdate(2)
                packet(GameServerProt.SERVER_TICK_END)
                idleWorldUpdate(2)
                idleWorldUpdate(1)
                idleWorldUpdate(1)
                repeat(2) {
                    packet(GameServerProt.WORLDENTITY_INFO_V7) {
                        p1(1)
                        p1(1)
                        p1(1)
                        p1(17)
                    }
                }
                idleWorldUpdate(1)
                idleWorldUpdate(1)
                selectWorld(7, 0)
                repeat(2) { idleWorldUpdate(1) }
                selectWorld(0, 0)
                repeat(2) { idleWorldUpdate(1) }
                packet(GameServerProt.REBUILD_WORLDENTITY_V2)
                selectWorld(0, 0)
                repeat(2) { idleWorldUpdate(1) }
            }

        assertEquals(frames.indices.toList() - setOf(3, 5, 9, 15, 19), reducer.reduce(frames).map { it.index })
    }

    @Test
    fun `legacy root id uses negative one and does not collapse child id zero`() {
        val frames =
            buildList {
                repeat(3) { selectWorld(0, 0, GameServerProtV235.SET_ACTIVE_WORLD_V2) }
                repeat(3) { selectWorld(-1, 0, GameServerProtV235.SET_ACTIVE_WORLD_V2) }
                repeat(2) { idleWorldUpdate(1, GameServerProtV235.WORLDENTITY_INFO_V6) }
            }

        val reducer = ReplayFastForwardReducer(loadDecoder(235), 0)
        assertEquals(listOf(0, 1, 2, 3, 4, 6), reducer.reduce(frames).map { it.index })
    }

    @Test
    fun `closed subinterfaces drop component updates while live and script-visible updates survive`() {
        val frames =
            buildList {
                open(100, 1, 200)
                text(200, 1, "read by a script")
                script()
                text(200, 1, "obsolete")
                text(100, 1, "old root text")
                close(100, 1)
                open(100, 1, 200)
                text(200, 1, "reopened")
                text(200, 1, "latest")
                text(100, 1, "new root text")
            }

        assertEquals(listOf(0, 1, 2, 4, 5, 6, 8, 9), reducer.reduce(frames).map { it.index })
    }

    @Test
    fun `closing one attachment keeps updates to a group that is still mounted`() {
        val frames =
            buildList {
                open(100, 1, 200)
                open(100, 2, 200)
                text(200, 1, "still mounted")
                close(100, 1)
                text(200, 2, "closing")
                close(100, 2)
            }

        assertEquals(listOf(0, 1, 2, 3, 5), reducer.reduce(frames).map { it.index })
    }

    @Test
    fun `inventory snapshots supersede earlier updates and sparse writes merge after the snapshot`() {
        val frames =
            buildList {
                partial(-1, 93, Slot(4, 10, 5))
                snapshot(93)
                partial(-1, 93, Slot(1, 8, 2), Slot(140, 20, 200_000))
                partial(-1, 93, Slot(1, -1, 0), Slot(6, 40, 100))
            }

        val reduced = reducer.reduce(frames)
        assertEquals(listOf(1, 3), reduced.map { it.index })
        val merged = decodePartial(reduced.last())
        val slots = merged.objs.associate { it.slot to Slot(it.slot, it.id, it.count) }
        assertEquals(listOf(Slot(1, -1, 0), Slot(6, 40, 100), Slot(140, 20, 200_000)).associateBy { it.index }, slots)
    }

    @Test
    fun `inventory writes stay ordered across cache aliases component aliases and stop transmit`() {
        val frames =
            buildList {
                partial(-1, 93, Slot(1, 10, 3))
                partial(0x640001, 93, Slot(1, 11, 3))
                partial(0x640001, 94, Slot(1, 12, 3))
                partial(-1, 93, Slot(1, 13, 3))
                packet(GameServerProt.UPDATE_INV_STOPTRANSMIT) { p2(93) }
                partial(-1, 93, Slot(1, 14, 3))
            }

        assertEquals(listOf(0, 1, 2, 3, 4, 5), reducer.reduce(frames).map { it.index })
    }

    private fun decodePartial(frame: ReplayFrame): UpdateInvPartial {
        val buffer = Unpooled.wrappedBuffer(frame.payload)
        try {
            return assertIs(
                decoder.decodeServerPacket(frame.prot.opcode, buffer.toJagByteBuf(), Session(0, AttributeMap())),
            )
        } finally {
            buffer.release()
        }
    }

    private fun MutableList<ReplayFrame>.packet(
        prot: Prot,
        write: JagByteBuf.() -> Unit = {},
    ) {
        val buffer = Unpooled.buffer()
        try {
            buffer.toJagByteBuf().write()
            val payload = ByteArray(buffer.readableBytes()).also { buffer.readBytes(it) }
            add(ReplayFrame(size, 0, 0, 0, StreamDirection.SERVER_TO_CLIENT, prot, payload))
        } finally {
            buffer.release()
        }
    }

    private fun MutableList<ReplayFrame>.smallVarp(
        id: Int,
        value: Int,
    ) {
        packet(GameServerProt.VARP_SMALL) {
            p1Alt1(value)
            p2Alt3(id)
        }
    }

    private fun MutableList<ReplayFrame>.selectWorld(
        id: Int,
        plane: Int,
        prot: Prot = GameServerProt.SET_ACTIVE_WORLD_V2,
    ) {
        packet(prot) {
            p2(id)
            p1(plane)
        }
    }

    private fun MutableList<ReplayFrame>.idleWorldUpdate(
        count: Int,
        prot: Prot = GameServerProt.WORLDENTITY_INFO_V7,
    ) {
        packet(prot) {
            p1(count)
            repeat(count) {
                p1(1)
                p1(0)
            }
        }
    }

    private fun MutableList<ReplayFrame>.stat(
        skill: Int,
        experience: Int,
    ) {
        packet(GameServerProt.UPDATE_STAT_V2) {
            p1Alt3(skill)
            p4(experience)
            p1Alt3(10)
            p1Alt2(10)
        }
    }

    private fun MutableList<ReplayFrame>.playerOp(index: Int) {
        packet(GameServerProt.SET_PLAYER_OP) {
            p1Alt3(index)
            pjstr("Follow")
            p1Alt3(0)
        }
    }

    private fun MutableList<ReplayFrame>.offer(slot: Int) {
        packet(GameServerProt.UPDATE_STOCKMARKET_SLOT) {
            p1(slot)
            repeat(19) { p1(0) }
        }
    }

    private fun MutableList<ReplayFrame>.script() {
        packet(GameServerProt.RUNCLIENTSCRIPT) {
            pjstr("")
            p4(5)
        }
    }

    private fun MutableList<ReplayFrame>.open(
        parent: Int,
        component: Int,
        child: Int,
    ) {
        packet(GameServerProt.IF_OPENSUB) {
            p2(child)
            p4((parent shl 16) or component)
            p1Alt3(0)
        }
    }

    private fun MutableList<ReplayFrame>.close(
        parent: Int,
        component: Int,
    ) {
        packet(GameServerProt.IF_CLOSESUB) { p4((parent shl 16) or component) }
    }

    private fun MutableList<ReplayFrame>.text(
        interfaceId: Int,
        component: Int,
        text: String,
    ) {
        packet(GameServerProt.IF_SETTEXT) {
            p4((interfaceId shl 16) or component)
            pjstr(text)
        }
    }

    private fun MutableList<ReplayFrame>.snapshot(inventoryId: Int) {
        packet(GameServerProt.UPDATE_INV_FULL) {
            p4(-1)
            p2(inventoryId)
            p2(1)
            p1Alt2(10)
            p2Alt3(13)
        }
    }

    private fun MutableList<ReplayFrame>.partial(
        component: Int,
        inventoryId: Int,
        vararg slots: Slot,
    ) {
        packet(GameServerProt.UPDATE_INV_PARTIAL) {
            p4(component)
            p2(inventoryId)
            for (slot in slots) {
                pSmart1or2(slot.index)
                p2(slot.id + 1)
                if (slot.id == -1) continue
                p1(slot.count.coerceAtMost(255))
                if (slot.count >= 255) p4(slot.count)
            }
        }
    }

    private data class Slot(
        val index: Int,
        val id: Int,
        val count: Int,
    )

    private companion object {
        private val decoder by lazy { loadDecoder(243) }
        private val reducer by lazy { ReplayFastForwardReducer(decoder, 0) }

        private fun loadDecoder(revision: Int): RevisionDecoder {
            HuffmanProvider.load()
            val loader = DecoderLoader()
            loader.load(ReplayCacheProvider, revision)
            return loader.getDecoder(revision, ReplayCacheProvider)
        }
    }
}
