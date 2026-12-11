package net.rsprox.protocol.v242.game.outgoing.model.info.npcinfo

import io.netty.buffer.ByteBuf
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.bitbuffer.BitBuf
import net.rsprot.buffer.bitbuffer.toBitBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprox.cache.api.CacheProvider
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.exceptions.DecodeError
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.MoveSpeed
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoDecoder
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoMovement
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoMovement.Movement
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BaseAnimationSetExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BodyCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.CombatLevelChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadIconCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.NameChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.TransformationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ModelCustomisation
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ResetCustomisation
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.EnabledOpsExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExactMoveExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FreezeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.Headbar
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HeadbarExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.Hit
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.HitmarkExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.OpaqueEntityInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.Spotanim
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SpotanimExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.TintingExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.TransparencyExtendedInfo

@Suppress("DuplicatedCode")
internal class NpcInfoClient(
    val cache: CacheProvider,
) : NpcInfoDecoder {
    private var deletedNPCCount: Int = 0
    private var deletedNPC = IntArray(1000)
    private var npc = arrayOfNulls<Npc>(65536)
    private var transmittedNPCCount = 0
    private var transmittedNPC = IntArray(65536)
    private var extraUpdateNPCCount: Int = 0
    private var extraUpdateNPC: IntArray = IntArray(250)
    private var cycle = 0

    private val updates: MutableMap<Int, UpdateType> = mutableMapOf()
    private val extendedInfoBlocks: MutableMap<Int, List<ExtendedInfo>> = mutableMapOf()

    override fun decode(
        buffer: ByteBuf,
        large: Boolean,
        baseCoord: CoordGrid,
        version: Int,
    ): NpcInfo {
        deletedNPCCount = 0
        extraUpdateNPCCount = 0
        val retained = mutableListOf<NpcInfoMovement.Retained>()
        val additions = mutableListOf<NpcInfoMovement.Addition>()
        val hasTerminator =
            buffer.toBitBuf().use { bitBuffer ->
                processHighResolution(bitBuffer, retained)
                processLowResolution(large, bitBuffer, baseCoord, version, additions)
            }
        processExtendedInfo(buffer.toJagByteBuf())
        for (i in 0..<deletedNPCCount) {
            val index = deletedNPC[i]
            if (cycle != checkNotNull(npc[index]).lastTransmitCycle) {
                npc[index] = null
            }
        }
        if (buffer.isReadable) {
            throw IllegalStateException("npc info buffer still readable: ${buffer.readableBytes()}")
        }
        for (i in 0..<transmittedNPCCount) {
            if (npc[transmittedNPC[i]] == null) {
                throw IllegalStateException("Npc null at i $i")
            }
        }
        cycle++
        val result = mutableMapOf<Int, NpcUpdateType>()
        for ((index, update) in updates) {
            when (update) {
                UpdateType.IDLE -> {
                    // Too spammy, continue
                    continue
                }
                UpdateType.LOW_RESOLUTION_TO_HIGH_RESOLUTION -> {
                    val npc = checkNotNull(npc[index])
                    val extendedInfo = this.extendedInfoBlocks[index] ?: emptyList()
                    result[index] =
                        NpcUpdateType.LowResolutionToHighResolution(
                            npc.id,
                            npc.spawnCycle,
                            npc.coord.x,
                            npc.coord.z,
                            npc.coord.level,
                            npc.angle,
                            npc.jump,
                            extendedInfo,
                        )
                }
                UpdateType.HIGH_RESOLUTION_TO_LOW_RESOLUTION -> {
                    result[index] = NpcUpdateType.HighResolutionToLowResolution
                }
                UpdateType.ACTIVE -> {
                    val npc = checkNotNull(npc[index])
                    val extendedInfo = this.extendedInfoBlocks[index] ?: emptyList()
                    result[index] =
                        NpcUpdateType.Active(
                            npc.coord.x,
                            npc.coord.z,
                            npc.coord.level,
                            npc.steps.toList(),
                            npc.moveSpeed,
                            extendedInfo,
                            npc.jump,
                        )
                }
            }
        }
        this.updates.clear()
        this.extendedInfoBlocks.clear()
        return NpcInfo(result, NpcInfoMovement(retained, additions, hasTerminator))
    }

    private fun processExtendedInfo(buffer: JagByteBuf) {
        for (i in 0..<extraUpdateNPCCount) {
            val index = extraUpdateNPC[i]
            val npc = checkNotNull(npc[index])
            var flag = buffer.g1()
            if ((flag and EXTENDED_SHORT) != 0) {
                flag += buffer.g1() shl 8
            }
            if ((flag and EXTENDED_MEDIUM) != 0) {
                flag += buffer.g1() shl 16
            }
            if ((flag and EXTENDED_INT != 0)) {
                flag += buffer.g1() shl 24
            }
            val blocks = mutableListOf<ExtendedInfo>()

            this.extendedInfoBlocks[index] = blocks

            if (flag and HEADICON_CUSTOMISATION != 0) {
                decodeHeadiconCustomisation(buffer, blocks)
            }
            if (flag and SPOTANIM != 0) {
                decodeSpotanim(buffer, blocks)
            }
            if (flag and HITMARKS != 0) {
                decodeHitmarks(buffer, blocks)
            }
            if (flag and SEQUENCE != 0) {
                decodeSequence(buffer, blocks)
            }
            if (flag and NPC_TRANSPARENCY != 0) {
                decodeTransparency(buffer, blocks)
            }
            if (flag and HEAD_CUSTOMISATION != 0) {
                decodeHeadCustomisationV2(npc.id, buffer, blocks)
            }
            if (flag and BODY_CUSTOMISATION_V3 != 0) {
                decodeBodyCustomisationV3(buffer, blocks)
            }
            if (flag and HEADBARS != 0) {
                decodeHeadbars(buffer, blocks)
            }
            if (flag and SAY != 0) {
                decodeSay(buffer, blocks)
            }
            if (flag and NAME_CHANGE != 0) {
                decodeNameChange(buffer, blocks)
            }
            if (flag and FACING != 0) {
                decodeFacing(buffer, blocks)
            }
            if (flag and TINTING != 0) {
                decodeTinting(buffer, blocks)
            }
            if (flag and NPC_FREEZE != 0) {
                decodeFreeze(buffer, blocks)
            }
            if (flag and 0x40 != 0) {
                blocks += OpaqueEntityInfo(0x40, buffer.g3())
            }
            if (flag and OPS != 0) {
                decodeEnabledOps(buffer, blocks)
            }
            if (flag and TRANSFORMATION != 0) {
                decodeTransformation(buffer, blocks, npc)
            }
            if (flag and BODY_CUSTOMISATION_V2 != 0) {
                decodeBodyCustomisationV2(npc.id, buffer, blocks)
            }
            if (flag and EXACT_MOVE != 0) {
                decodeExactMove(buffer, blocks)
            }
            if (flag and BAS_CHANGE != 0) {
                decodeBaseAnimationSet(buffer, blocks)
            }
            if (flag and 0x80000 != 0) {
                blocks += OpaqueEntityInfo(0x80000, buffer.g3())
            }
            if (flag and BODY_CUSTOMISATION_V4 != 0) {
                decodeBodyCustomisationV4(buffer, blocks)
            }
            if (flag and 0x20000 != 0) {
                blocks += OpaqueEntityInfo(0x20000, buffer.g1())
            }
            if (flag and LEVEL_CHANGE != 0) {
                decodeCombatLevelChange(buffer, blocks)
            }
        }
    }

    private fun decodeBaseAnimationSet(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val flag = buffer.g4()
        val turnLeftAnim = if (flag and 0x1 != 0) buffer.g2Alt3() else null
        val turnRightAnim = if (flag and 0x2 != 0) buffer.g2Alt1() else null
        val walkAnim = if (flag and 0x4 != 0) buffer.g2Alt2() else null
        val walkAnimBack = if (flag and 0x8 != 0) buffer.g2Alt1() else null
        val walkAnimLeft = if (flag and 0x10 != 0) buffer.g2Alt3() else null
        val walkAnimRight = if (flag and 0x20 != 0) buffer.g2Alt2() else null
        val runAnim = if (flag and 0x40 != 0) buffer.g2Alt3() else null
        val runAnimBack = if (flag and 0x80 != 0) buffer.g2Alt1() else null
        val runAnimLeft = if (flag and 0x100 != 0) buffer.g2Alt1() else null
        val runAnimRight = if (flag and 0x200 != 0) buffer.g2() else null
        val crawlAnim = if (flag and 0x400 != 0) buffer.g2Alt3() else null
        val crawlAnimBack = if (flag and 0x800 != 0) buffer.g2() else null
        val crawlAnimLeft = if (flag and 0x1000 != 0) buffer.g2() else null
        val crawlAnimRight = if (flag and 0x2000 != 0) buffer.g2() else null
        val readyAnim = if (flag and 0x4000 != 0) buffer.g2Alt3() else null
        blocks +=
            BaseAnimationSetExtendedInfo(
                turnLeftAnim,
                turnRightAnim,
                walkAnim,
                walkAnimBack,
                walkAnimLeft,
                walkAnimRight,
                runAnim,
                runAnimBack,
                runAnimLeft,
                runAnimRight,
                crawlAnim,
                crawlAnimBack,
                crawlAnimLeft,
                crawlAnimRight,
                readyAnim,
            )
    }

    private fun decodeHitmarks(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val hitCount = buffer.g1Alt3()
        val hits = ArrayList<Hit>(hitCount)
        for (i in 0..<hitCount) {
            val type = buffer.gSmart1or2()
            val value = buffer.gSmart1or2()
            val delay = buffer.gSmart1or2()
            val limit = buffer.gSmart1or2()
            hits +=
                Hit(
                    type,
                    value,
                    -1,
                    -1,
                    delay,
                    limit,
                )
        }
        blocks += HitmarkExtendedInfo(hits)
    }

    private fun decodeHeadbars(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val headbarCount = buffer.g1()
        val headbars = ArrayList<Headbar>(headbarCount)
        for (i in 0..<headbarCount) {
            val type = buffer.gSmart1or2()
            val endTime = buffer.gSmart1or2()
            if (endTime == 0x7FFF) {
                headbars +=
                    Headbar(
                        type,
                        -1,
                        -1,
                        -1,
                        -1,
                    )
                continue
            }
            val startTime = buffer.gSmart1or2()
            val startFill = buffer.g1Alt1()
            val endFill =
                if (endTime > 0) {
                    buffer.g1Alt3()
                } else {
                    startFill
                }
            headbars +=
                Headbar(
                    type,
                    startFill,
                    endFill,
                    startTime,
                    endTime,
                )
        }
        blocks += HeadbarExtendedInfo(headbars)
    }

    private fun decodeSpotanimOld(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val spotanims = mutableMapOf<Int, Spotanim>()
        val count = buffer.g1Alt1()
        for (i in 0..<count) {
            val slot = buffer.g1()
            val id = buffer.g2Alt3()
            val heightAndDelay = buffer.g4Alt3()
            val height = heightAndDelay ushr 16
            val delay = heightAndDelay and 0xFFFF
            spotanims[slot] = Spotanim(id, delay, height)
        }
        blocks += SpotanimExtendedInfo(spotanims)
    }

    private fun decodeSpotanim(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val spotanims = mutableMapOf<Int, Spotanim>()
        val count = buffer.g1Alt3()
        for (i in 0..<count) {
            val slot = buffer.g1Alt3()
            val id = buffer.g2Alt3()
            val heightAndDelay = buffer.g4Alt2()
            val loops = buffer.g1Alt2() == 1
            val height = heightAndDelay ushr 16
            val delay = heightAndDelay and 0xFFFF
            spotanims[slot] = Spotanim(id, delay, height, loops)
        }
        blocks += SpotanimExtendedInfo(spotanims)
    }

    private fun decodeSequence(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val id = buffer.g2()
        val delay = buffer.g1()
        blocks += SequenceExtendedInfo(id, delay)
    }

    private fun decodeCombatLevelChange(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val level = buffer.g4Alt2()
        blocks += CombatLevelChangeExtendedInfo(level)
    }

    private fun decodeFreeze(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val delay = buffer.g2Alt3()
        val duration = buffer.g2Alt1()
        val cancelSequence = buffer.g1() == 1
        blocks += FreezeExtendedInfo(delay, duration, cancelSequence)
    }

    private fun decodeTransparency(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val start = buffer.g2sAlt2()
        val end = buffer.g2sAlt2()
        val startTransparency = buffer.g1sAlt1()
        val endTransparency = buffer.g1sAlt1()
        val useStartTransparency = buffer.g1Alt2() == 1
        blocks +=
            TransparencyExtendedInfo(
                start,
                end,
                startTransparency,
                endTransparency,
                useStartTransparency,
            )
    }

    private fun decodeTinting(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val start = buffer.g2Alt2()
        val end = buffer.g2()
        val hue = buffer.g1Alt2()
        val saturation = buffer.g1Alt3()
        val lightness = buffer.g1Alt2()
        val weight = buffer.g1Alt3()
        blocks +=
            TintingExtendedInfo(
                start,
                end,
                hue,
                saturation,
                lightness,
                weight,
            )
    }

    private fun decodeTransformation(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
        npc: Npc,
    ) {
        val id = buffer.g2Alt2()
        blocks += TransformationExtendedInfo(id)
        npc.id = id
    }

    private fun decodeEnabledOps(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val flag = buffer.g1Alt1()
        blocks += EnabledOpsExtendedInfo(flag)
    }

    private fun decodeBodyCustomisationV4(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val flag = buffer.g1Alt1()
        if (flag and 0x1 != 0) {
            blocks += BodyCustomisationExtendedInfo(ResetCustomisation, null, BodyCustomisationExtendedInfo.Format.V4)
            return
        }
        val models =
            if (flag and 0x2 != 0) {
                val count = buffer.g1()
                val models = ArrayList<Int>(count)
                for (i in 0..<count) {
                    val modelId = buffer.g4Alt3()
                    models += modelId
                }
                models
            } else {
                null
            }
        var recolAll: Int? = null
        val recolours =
            if (flag and 0x4 != 0) {
                if (buffer.g1Alt1() == 1) {
                    recolAll = buffer.g2Alt2()
                }
                // A selected colour of 65535 falls back to the inline list as well.
                if (recolAll == null || recolAll == 65535) {
                    val count = buffer.g1Alt1()
                    val recolours = ArrayList<Int>(count)
                    for (i in 0..<count) {
                        recolours += buffer.g2Alt1()
                    }
                    recolours
                } else {
                    null
                }
            } else {
                null
            }
        val retextures =
            if (flag and 0x8 != 0) {
                val count = buffer.g1Alt1()
                val retextures = ArrayList<Int>(count)
                for (i in 0..<count) {
                    retextures += buffer.g2Alt3()
                }
                retextures
            } else {
                null
            }
        val mirror = flag and 0x10 != 0
        val playerComposition =
            if (flag and 0x20 != 0) {
                val bodyType = buffer.g1Alt3()
                val identKitCount = buffer.g1Alt3()
                val identKit =
                    List(identKitCount) {
                        buffer.g2Alt1()
                    }
                BodyCustomisationExtendedInfo.PlayerComposition(
                    bodyType,
                    identKit,
                )
            } else {
                null
            }
        blocks +=
            BodyCustomisationExtendedInfo(
                ModelCustomisation(
                    models,
                    recolours,
                    retextures,
                    mirror,
                    recolAll,
                ),
                playerComposition,
                BodyCustomisationExtendedInfo.Format.V4,
            )
    }

    private fun decodeBodyCustomisationV3(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val flag = buffer.g1()
        if (flag and 0x1 != 0) {
            blocks += BodyCustomisationExtendedInfo(ResetCustomisation, null, BodyCustomisationExtendedInfo.Format.V3)
            return
        }
        val models =
            if (flag and 0x2 != 0) {
                val count = buffer.g1()
                val models = ArrayList<Int>(count)
                for (i in 0..<count) {
                    val modelId = buffer.g4Alt2()
                    models += modelId
                }
                models
            } else {
                null
            }
        val recolours =
            if (flag and 0x4 != 0) {
                val count = buffer.g1Alt1()
                val recolours = ArrayList<Int>(count)
                for (i in 0..<count) {
                    recolours += buffer.g2Alt3()
                }
                recolours
            } else {
                null
            }
        val retextures =
            if (flag and 0x8 != 0) {
                val count = buffer.g1Alt1()
                val retextures = ArrayList<Int>(count)
                for (i in 0..<count) {
                    retextures += buffer.g2()
                }
                retextures
            } else {
                null
            }
        val mirror = flag and 0x10 != 0
        val playerComposition =
            if (flag and 0x20 != 0) {
                val bodyType = buffer.g1Alt3()
                val identKitCount = buffer.g1Alt3()
                val identKit =
                    List(identKitCount) {
                        buffer.g2Alt1()
                    }
                BodyCustomisationExtendedInfo.PlayerComposition(
                    bodyType,
                    identKit,
                )
            } else {
                null
            }
        blocks +=
            BodyCustomisationExtendedInfo(
                ModelCustomisation(
                    models,
                    recolours,
                    retextures,
                    mirror,
                ),
                playerComposition,
                BodyCustomisationExtendedInfo.Format.V3,
            )
    }

    private fun decodeBodyCustomisationV2(
        id: Int,
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val flag = buffer.g1Alt2()
        if (flag and 0x1 != 0) {
            blocks += BodyCustomisationExtendedInfo(ResetCustomisation, null, BodyCustomisationExtendedInfo.Format.V2)
            return
        }
        val models =
            if (flag and 0x2 != 0) {
                val count = buffer.g1Alt1()
                val models = ArrayList<Int>(count)
                for (i in 0..<count) {
                    val modelId = buffer.g4Alt1()
                    models += modelId
                }
                models
            } else {
                null
            }
        val recolours =
            if (flag and 0x4 != 0) {
                val cache = cache.get()
                val npc =
                    cache.getNpcType(id)
                        ?: throw DecodeError("Npc $id not found in cache $cache! Npc info decoding cannot continue.")
                val length = npc.recoldest.size
                val recolours = ArrayList<Int>(length)
                for (i in 0..<length) {
                    recolours += buffer.g2()
                }
                recolours
            } else {
                null
            }
        val retextures =
            if (flag and 0x8 != 0) {
                val cache = cache.get()
                val npc =
                    cache.getNpcType(id)
                        ?: throw DecodeError("Npc $id not found in cache $cache! Npc info decoding cannot continue.")
                val length = npc.retexdest.size
                val retextures = ArrayList<Int>(length)
                for (i in 0..<length) {
                    retextures += buffer.g2()
                }
                retextures
            } else {
                null
            }
        val mirror =
            if (flag and 0x10 != 0) {
                buffer.g1Alt2() == 1
            } else {
                null
            }
        blocks +=
            BodyCustomisationExtendedInfo(
                ModelCustomisation(
                    models,
                    recolours,
                    retextures,
                    mirror,
                ),
                null,
                BodyCustomisationExtendedInfo.Format.V2,
            )
    }

    private fun decodeHeadCustomisationV2(
        id: Int,
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val flag = buffer.g1Alt2()
        if (flag and 0x1 != 0) {
            blocks += HeadCustomisationExtendedInfo(ResetCustomisation)
            return
        }
        val models =
            if (flag and 0x2 != 0) {
                val count = buffer.g1Alt2()
                val models = ArrayList<Int>(count)
                for (i in 0..<count) {
                    val modelId = buffer.g4Alt1()
                    models += modelId
                }
                models
            } else {
                null
            }
        val recolours =
            if (flag and 0x4 != 0) {
                val cache = cache.get()
                val npc =
                    cache.getNpcType(id)
                        ?: throw DecodeError("Npc $id not found in cache $cache! Npc info decoding cannot continue.")
                val length = npc.recoldest.size
                val recolours = ArrayList<Int>(length)
                for (i in 0..<length) {
                    recolours += buffer.g2Alt2()
                }
                recolours
            } else {
                null
            }
        val retextures =
            if (flag and 0x8 != 0) {
                val cache = cache.get()
                val npc =
                    cache.getNpcType(id)
                        ?: throw DecodeError("Npc $id not found in cache $cache! Npc info decoding cannot continue.")
                val length = npc.retexdest.size
                val retextures = ArrayList<Int>(length)
                for (i in 0..<length) {
                    retextures += buffer.g2Alt3()
                }
                retextures
            } else {
                null
            }
        val mirror =
            if (flag and 0x10 != 0) {
                buffer.g1Alt3() == 1
            } else {
                null
            }
        blocks +=
            HeadCustomisationExtendedInfo(
                ModelCustomisation(
                    models,
                    recolours,
                    retextures,
                    mirror,
                ),
            )
    }

    private fun decodeSay(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val text = buffer.gjstr()
        blocks += SayExtendedInfo(text)
    }

    private fun decodeExactMove(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val deltaX1 = buffer.g1sAlt3()
        val deltaZ1 = buffer.g1s()
        val deltaX2 = buffer.g1sAlt2()
        val deltaZ2 = buffer.g1sAlt3()
        val delay1 = buffer.g2Alt1()
        val delay2 = buffer.g2()
        val direction = buffer.g2()
        blocks +=
            ExactMoveExtendedInfo(
                deltaX1,
                deltaZ1,
                delay1,
                deltaX2,
                deltaZ2,
                delay2,
                direction,
            )
    }

    private fun decodeNameChange(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val text = buffer.gjstr()
        blocks += NameChangeExtendedInfo(text)
    }

    private fun decodeHeadiconCustomisation(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val flag = buffer.g1Alt2()
        val groups = IntArray(8)
        val indices = IntArray(8)
        for (i in 0..<8) {
            if (flag and (1 shl i) != 0) {
                groups[i] = buffer.gSmart2or4null()
                indices[i] = buffer.gSmart1or2null()
            } else {
                groups[i] = -1
                indices[i] = -1
            }
        }
        blocks += HeadIconCustomisationExtendedInfo(groups, indices)
    }

    private fun decodeFacing(
        buffer: JagByteBuf,
        blocks: MutableList<ExtendedInfo>,
    ) {
        val flag = buffer.g1Alt1()
        val walkType =
            when (val walkTypeValue = flag and 0x7) {
                0 -> FaceExtendedInfo.WalkType.CancelOnWalk
                1 -> FaceExtendedInfo.WalkType.TurnOnWalk
                else -> error("Unknown walk type: $walkTypeValue")
            }
        val kind = flag ushr 3 and 0x7
        val instant = (flag ushr 6 and 0x1) == 1
        when (kind) {
            0 -> {
                val entityType =
                    when (val entityTypeValue = buffer.gSmart1or2()) {
                        0 -> FaceExtendedInfo.EntityType.None
                        1 -> FaceExtendedInfo.EntityType.Npc
                        2 -> FaceExtendedInfo.EntityType.Player
                        3 -> FaceExtendedInfo.EntityType.WorldEntity
                        else -> error("Unknown entity type: $entityTypeValue")
                    }
                val index = buffer.gSmart2or4null()
                val fallbackAngle = buffer.gSmart1or2()
                blocks +=
                    FaceExtendedInfo(
                        FaceExtendedInfo.EntityFaceType(
                            entityType,
                            index,
                            fallbackAngle,
                        ),
                        walkType,
                        instant,
                    )
            }
            1 -> {
                val x = buffer.gSmart1or2()
                val z = buffer.gSmart1or2()
                val bitpackedSize = buffer.gSmart1or2()
                val sizeX = bitpackedSize and 0xF
                val sizeZ = bitpackedSize ushr 4 and 0xF
                blocks +=
                    FaceExtendedInfo(
                        FaceExtendedInfo.LocFaceType(
                            x,
                            z,
                            sizeX,
                            sizeZ,
                        ),
                        walkType,
                        instant,
                    )
            }
            2 -> {
                val angle = buffer.gSmart1or2()
                blocks +=
                    FaceExtendedInfo(
                        FaceExtendedInfo.AngleFaceType(
                            angle,
                        ),
                        walkType,
                        instant,
                    )
            }
            3 -> {
                blocks +=
                    FaceExtendedInfo(
                        FaceExtendedInfo.ResetFaceType,
                        walkType,
                        instant,
                    )
            }
            else -> error("Unknown kind: $kind")
        }
    }

    private fun processHighResolution(
        buffer: BitBuf,
        retained: MutableList<NpcInfoMovement.Retained>,
    ) {
        val count = buffer.gBits(8)
        if (count < transmittedNPCCount) {
            for (i in count..<transmittedNPCCount) {
                deletedNPC[deletedNPCCount++] = transmittedNPC[i]
                updates[transmittedNPC[i]] = UpdateType.HIGH_RESOLUTION_TO_LOW_RESOLUTION
            }
        }
        require(count <= transmittedNPCCount) {
            "Too many npcs to process: $count, $transmittedNPCCount"
        }
        transmittedNPCCount = 0
        for (i in 0..<count) {
            val index = transmittedNPC[i]
            val npc = requireNotNull(npc[index])
            npc.steps.clear()
            val hasUpdate = buffer.gBits(1)
            if (hasUpdate == 0) {
                transmittedNPC[transmittedNPCCount++] = index
                npc.lastTransmitCycle = cycle
                npc.clearMovement()
                updates[index] = UpdateType.IDLE
                retained += NpcInfoMovement.Retained(index, Movement.Idle)
                continue
            }
            val updateType = buffer.gBits(2)
            val movement =
                when (updateType) {
                    0 -> {
                        transmittedNPC[transmittedNPCCount++] = index
                        npc.lastTransmitCycle = cycle
                        npc.clearMovement()
                        extraUpdateNPC[extraUpdateNPCCount++] = index
                        updates[index] = UpdateType.ACTIVE
                        Movement.ExtendedInfo
                    }
                    1 -> {
                        transmittedNPC[transmittedNPCCount++] = index
                        npc.lastTransmitCycle = cycle
                        val walkDirection = buffer.gBits(3)
                        npc.addRouteWaypointAdjacent(
                            walkDirection,
                            MoveSpeed.WALK,
                        )
                        val extendedInfo = buffer.gBits(1)
                        if (extendedInfo == 1) {
                            this.extraUpdateNPC[extraUpdateNPCCount++] = index
                        }
                        updates[index] = UpdateType.ACTIVE
                        Movement.Walk(walkDirection, extendedInfo == 1)
                    }
                    2 -> {
                        transmittedNPC[transmittedNPCCount++] = index
                        npc.lastTransmitCycle = cycle
                        val run = buffer.gBits(1) == 1
                        val firstDirection = buffer.gBits(3)
                        npc.addRouteWaypointAdjacent(firstDirection, if (run) MoveSpeed.RUN else MoveSpeed.CRAWL)
                        val secondDirection = if (run) buffer.gBits(3) else null
                        if (secondDirection != null) npc.addRouteWaypointAdjacent(secondDirection, MoveSpeed.RUN)
                        val extendedInfo = buffer.gBits(1) == 1
                        if (extendedInfo) this.extraUpdateNPC[extraUpdateNPCCount++] = index
                        updates[index] = UpdateType.ACTIVE
                        if (secondDirection == null) {
                            Movement.Crawl(firstDirection, extendedInfo)
                        } else {
                            Movement.Run(firstDirection, secondDirection, extendedInfo)
                        }
                    }
                    3 -> {
                        npc.clearMovement()
                        deletedNPC[deletedNPCCount++] = index
                        updates[index] = UpdateType.HIGH_RESOLUTION_TO_LOW_RESOLUTION
                        Movement.Remove
                    }
                    else -> error("Unexpected NPC movement opcode $updateType")
                }
            retained += NpcInfoMovement.Retained(index, movement)
        }
    }

    private fun processLowResolution(
        large: Boolean,
        buffer: BitBuf,
        baseCoord: CoordGrid,
        version: Int,
        additions: MutableList<NpcInfoMovement.Addition>,
    ): Boolean {
        while (true) {
            val indexBitCount = 16
            val capacity = (1 shl indexBitCount)
            if (buffer.readableBits() >= indexBitCount + 12) {
                val index = buffer.gBits(indexBitCount)
                if (capacity - 1 != index) {
                    var isNew = false
                    if (npc[index] == null) {
                        npc[index] = Npc(-1, CoordGrid.INVALID)
                        isNew = true
                    }
                    val existingType = updates[index]
                    if (existingType == UpdateType.HIGH_RESOLUTION_TO_LOW_RESOLUTION) {
                        // Teleport
                        updates[index] = UpdateType.ACTIVE
                    } else {
                        updates[index] = UpdateType.LOW_RESOLUTION_TO_HIGH_RESOLUTION
                    }
                    val npc = checkNotNull(npc[index])
                    transmittedNPC[transmittedNPCCount++] = index
                    npc.lastTransmitCycle = cycle

                    var spawnCycle: Int? = null
                    var spawnCycleSize: NpcInfoMovement.SpawnCycleSize? = null
                    val typeIdSize: NpcInfoMovement.TypeIdSize
                    val deltaX: Int
                    val deltaZ: Int
                    val jump: Int
                    val extendedInfo: Int
                    val angle: Int
                    if (version == 6) {
                        deltaX = decodeDelta(large, buffer)
                        angle = NPC_TURN_ANGLES[buffer.gBits(3)]
                        extendedInfo = buffer.gBits(1)
                        typeIdSize = NpcInfoMovement.TypeIdSize.entries[buffer.gBits(2)]
                        npc.id = buffer.gBits(typeIdSize.bits)
                        val hasSpawnCycle = buffer.gBits(1) == 1
                        if (hasSpawnCycle) {
                            spawnCycleSize = NpcInfoMovement.SpawnCycleSize.entries[buffer.gBits(2)]
                            spawnCycle = buffer.gBits(spawnCycleSize.bits)
                            npc.spawnCycle = spawnCycle
                        }
                        jump = buffer.gBits(1)
                        deltaZ = decodeDelta(large, buffer)
                        if (isNew) {
                            npc.turnAngle = angle
                            npc.angle = angle
                        }
                        // reset bas
                        if (npc.turnSpeed == 0) {
                            npc.angle = 0
                        }
                        if (extendedInfo == 1) {
                            this.extraUpdateNPC[extraUpdateNPCCount++] = index
                        }
                    } else {
                        val hasSpawnCycle = buffer.gBits(1) == 1
                        if (hasSpawnCycle) {
                            spawnCycleSize = NpcInfoMovement.SpawnCycleSize.FULL
                            spawnCycle = buffer.gBits(spawnCycleSize.bits)
                            npc.spawnCycle = spawnCycle
                        }

                        typeIdSize = NpcInfoMovement.TypeIdSize.MEDIUM
                        npc.id = buffer.gBits(typeIdSize.bits)
                        angle = NPC_TURN_ANGLES[buffer.gBits(3)]
                        deltaX = decodeDelta(large, buffer)
                        jump = buffer.gBits(1)
                        deltaZ = decodeDelta(large, buffer)
                        extendedInfo = buffer.gBits(1)
                        if (isNew) {
                            npc.turnAngle = angle
                            npc.angle = angle
                        }
                        // reset bas
                        if (npc.turnSpeed == 0) {
                            npc.angle = 0
                        }
                        if (extendedInfo == 1) {
                            this.extraUpdateNPC[extraUpdateNPCCount++] = index
                        }
                    }
                    additions +=
                        NpcInfoMovement.Addition(
                            index,
                            npc.id,
                            jump == 1,
                            extendedInfo == 1,
                            angle,
                            deltaX,
                            deltaZ,
                            spawnCycle,
                            typeIdSize,
                            spawnCycleSize,
                        )
                    npc.addRouteWaypoint(
                        baseCoord,
                        deltaX,
                        deltaZ,
                        jump == 1,
                    )
                    continue
                }
                return true
            }
            return false
        }
    }

    private fun decodeDelta(
        large: Boolean,
        buffer: BitBuf,
    ): Int =
        if (large) {
            var delta = buffer.gBits(8)
            if (delta > 127) {
                delta -= 256
            }
            delta
        } else {
            var delta = buffer.gBits(6)
            if (delta > 31) {
                delta -= 64
            }
            delta
        }

    private class Npc(
        var id: Int,
        var coord: CoordGrid,
    ) {
        var lastTransmitCycle: Int = 0
        var moveSpeed: MoveSpeed = MoveSpeed.STATIONARY
        var turnAngle = 0
        var angle = 0
        var spawnCycle = 0
        var turnSpeed = 32
        var jump: Boolean = false
        var steps: MutableList<Int> = mutableListOf()

        fun clearMovement() {
            this.moveSpeed = MoveSpeed.STATIONARY
            this.jump = false
        }

        fun addRouteWaypoint(
            baseCoord: CoordGrid,
            relativeX: Int,
            relativeZ: Int,
            jump: Boolean,
        ) {
            coord = CoordGrid(baseCoord.level, baseCoord.x + relativeX, baseCoord.z + relativeZ)
            moveSpeed = MoveSpeed.STATIONARY
            this.jump = jump
        }

        fun addRouteWaypointAdjacent(
            opcode: Int,
            speed: MoveSpeed,
        ) {
            steps += opcode
            var x = coord.x
            var z = coord.z
            if (opcode == 0) {
                --x
                ++z
            }

            if (opcode == 1) {
                ++z
            }

            if (opcode == 2) {
                ++x
                ++z
            }

            if (opcode == 3) {
                --x
            }

            if (opcode == 4) {
                ++x
            }

            if (opcode == 5) {
                --x
                --z
            }

            if (opcode == 6) {
                --z
            }

            if (opcode == 7) {
                ++x
                --z
            }

            coord = CoordGrid(coord.level, x, z)
            moveSpeed = speed
        }
    }

    private companion object {
        private val NPC_TURN_ANGLES = intArrayOf(768, 1024, 1280, 512, 1536, 256, 0, 1792)
        private const val EXTENDED_SHORT: Int = 0x4
        private const val EXTENDED_MEDIUM: Int = 0x400
        private const val EXTENDED_INT: Int = 0x200000

        private const val LEVEL_CHANGE: Int = 0x4000
        private const val SEQUENCE: Int = 0x2
        private const val NAME_CHANGE: Int = 0x200
        private const val OPS: Int = 0x8000
        private const val SPOTANIM: Int = 0x1
        private const val HEADBARS: Int = 0x1000000
        private const val BAS_CHANGE: Int = 0x800000
        private const val SAY: Int = 0x10
        private const val EXACT_MOVE: Int = 0x800
        private const val HITMARKS: Int = 0x400000
        private const val TRANSFORMATION: Int = 0x80
        private const val FACING: Int = 0x20
        private const val HEADICON_CUSTOMISATION: Int = 0x40000
        private const val BODY_CUSTOMISATION_V2: Int = 0x10000
        private const val BODY_CUSTOMISATION_V3: Int = 0x2000000
        private const val BODY_CUSTOMISATION_V4: Int = 0x2000
        private const val HEAD_CUSTOMISATION: Int = 0x100000
        private const val TINTING: Int = 0x100
        private const val NPC_TRANSPARENCY: Int = 0x1000
        private const val NPC_FREEZE: Int = 0x8

        private enum class UpdateType {
            IDLE,
            LOW_RESOLUTION_TO_HIGH_RESOLUTION,
            HIGH_RESOLUTION_TO_LOW_RESOLUTION,
            ACTIVE,
        }
    }
}
