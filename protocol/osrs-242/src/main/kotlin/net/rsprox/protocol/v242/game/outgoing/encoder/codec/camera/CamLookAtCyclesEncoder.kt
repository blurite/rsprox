package net.rsprox.protocol.v242.game.outgoing.encoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.camera.CamLookAtCycles
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class CamLookAtCyclesEncoder : MessageEncoder<GameServerProt, CamLookAtCycles> {
    override val prot: GameServerProt = GameServerProt.CAM_LOOKAT_CYCLES

    override fun encode(
        buffer: JagByteBuf,
        message: CamLookAtCycles,
    ) {
        buffer.p1(message.heightRelative.toInt())
        buffer.p2(message.height)
        buffer.p2Alt1(message.cycles)
        buffer.p2Alt2(message.x)
        buffer.p2(message.z)
        buffer.p1Alt1(message.easing.id)
    }
}
