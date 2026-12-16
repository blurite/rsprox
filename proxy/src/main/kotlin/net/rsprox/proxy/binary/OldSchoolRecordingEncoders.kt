package net.rsprox.proxy.binary

import net.rsprot.compression.HuffmanCodec
import net.rsprox.protocol.GamePacketEncoder
import net.rsprox.protocol.v223.GamePacketEncoderV223
import net.rsprox.protocol.v224.GamePacketEncoderV224
import net.rsprox.protocol.v225.GamePacketEncoderV225
import net.rsprox.protocol.v226.GamePacketEncoderV226
import net.rsprox.protocol.v227.GamePacketEncoderV227
import net.rsprox.protocol.v228.GamePacketEncoderV228
import net.rsprox.protocol.v229.GamePacketEncoderV229
import net.rsprox.protocol.v230.GamePacketEncoderV230
import net.rsprox.protocol.v231.GamePacketEncoderV231
import net.rsprox.protocol.v232.GamePacketEncoderV232
import net.rsprox.protocol.v233.GamePacketEncoderV233
import net.rsprox.protocol.v234.GamePacketEncoderV234
import net.rsprox.protocol.v235.GamePacketEncoderV235
import net.rsprox.protocol.v236.GamePacketEncoderV236
import net.rsprox.protocol.v237.GamePacketEncoderV237
import net.rsprox.protocol.v238.GamePacketEncoderV238
import net.rsprox.protocol.v239.GamePacketEncoderV239
import net.rsprox.protocol.v240.GamePacketEncoderV240
import net.rsprox.protocol.v241.GamePacketEncoderV241
import net.rsprox.protocol.v242.GamePacketEncoderV242
import net.rsprox.protocol.v243.GamePacketEncoderV243
import net.rsprox.protocol.v223.game.incoming.decoder.prot.GameClientProt as Client223
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt as Server223
import net.rsprox.protocol.v224.game.incoming.decoder.prot.GameClientProt as Client224
import net.rsprox.protocol.v224.game.outgoing.decoder.prot.GameServerProt as Server224
import net.rsprox.protocol.v225.game.incoming.decoder.prot.GameClientProt as Client225
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt as Server225
import net.rsprox.protocol.v226.game.incoming.decoder.prot.GameClientProt as Client226
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt as Server226
import net.rsprox.protocol.v227.game.incoming.decoder.prot.GameClientProt as Client227
import net.rsprox.protocol.v227.game.outgoing.decoder.prot.GameServerProt as Server227
import net.rsprox.protocol.v228.game.incoming.decoder.prot.GameClientProt as Client228
import net.rsprox.protocol.v228.game.outgoing.decoder.prot.GameServerProt as Server228
import net.rsprox.protocol.v229.game.incoming.decoder.prot.GameClientProt as Client229
import net.rsprox.protocol.v229.game.outgoing.decoder.prot.GameServerProt as Server229
import net.rsprox.protocol.v230.game.incoming.decoder.prot.GameClientProt as Client230
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt as Server230
import net.rsprox.protocol.v231.game.incoming.decoder.prot.GameClientProt as Client231
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt as Server231
import net.rsprox.protocol.v232.game.incoming.decoder.prot.GameClientProt as Client232
import net.rsprox.protocol.v232.game.outgoing.decoder.prot.GameServerProt as Server232
import net.rsprox.protocol.v233.game.incoming.decoder.prot.GameClientProt as Client233
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt as Server233
import net.rsprox.protocol.v234.game.incoming.decoder.prot.GameClientProt as Client234
import net.rsprox.protocol.v234.game.outgoing.decoder.prot.GameServerProt as Server234
import net.rsprox.protocol.v235.game.incoming.decoder.prot.GameClientProt as Client235
import net.rsprox.protocol.v235.game.outgoing.decoder.prot.GameServerProt as Server235
import net.rsprox.protocol.v236.game.incoming.decoder.prot.GameClientProt as Client236
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt as Server236
import net.rsprox.protocol.v237.game.incoming.decoder.prot.GameClientProt as Client237
import net.rsprox.protocol.v237.game.outgoing.decoder.prot.GameServerProt as Server237
import net.rsprox.protocol.v238.game.incoming.decoder.prot.GameClientProt as Client238
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt as Server238
import net.rsprox.protocol.v239.game.incoming.decoder.prot.GameClientProt as Client239
import net.rsprox.protocol.v239.game.outgoing.decoder.prot.GameServerProt as Server239
import net.rsprox.protocol.v240.game.incoming.decoder.prot.GameClientProt as Client240
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt as Server240
import net.rsprox.protocol.v241.game.incoming.decoder.prot.GameClientProt as Client241
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt as Server241
import net.rsprox.protocol.v242.game.incoming.decoder.prot.GameClientProt as Client242
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt as Server242
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt as Client243
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt as Server243

internal fun oldSchoolRecordingEncoder(
    revision: Int,
    huffman: HuffmanCodec,
): GamePacketEncoder {
    return when (revision) {
        223 -> {
            val encoder = GamePacketEncoderV223(huffman)
            recordingEncoder<Client223, Server223>(encoder::encode, encoder::encode)
        }
        224 -> {
            val encoder = GamePacketEncoderV224(huffman)
            recordingEncoder<Client224, Server224>(encoder::encode, encoder::encode)
        }
        225 -> {
            val encoder = GamePacketEncoderV225(huffman)
            recordingEncoder<Client225, Server225>(encoder::encode, encoder::encode)
        }
        226 -> {
            val encoder = GamePacketEncoderV226(huffman)
            recordingEncoder<Client226, Server226>(encoder::encode, encoder::encode)
        }
        227 -> {
            val encoder = GamePacketEncoderV227(huffman)
            recordingEncoder<Client227, Server227>(encoder::encode, encoder::encode)
        }
        228 -> {
            val encoder = GamePacketEncoderV228(huffman)
            recordingEncoder<Client228, Server228>(encoder::encode, encoder::encode)
        }
        229 -> {
            val encoder = GamePacketEncoderV229(huffman)
            recordingEncoder<Client229, Server229>(encoder::encode, encoder::encode)
        }
        230 -> {
            val encoder = GamePacketEncoderV230(huffman)
            recordingEncoder<Client230, Server230>(encoder::encode, encoder::encode)
        }
        231 -> {
            val encoder = GamePacketEncoderV231(huffman)
            recordingEncoder<Client231, Server231>(encoder::encode, encoder::encode)
        }
        232 -> {
            val encoder = GamePacketEncoderV232(huffman)
            recordingEncoder<Client232, Server232>(encoder::encode, encoder::encode)
        }
        233 -> {
            val encoder = GamePacketEncoderV233(huffman)
            recordingEncoder<Client233, Server233>(encoder::encode, encoder::encode)
        }
        234 -> {
            val encoder = GamePacketEncoderV234(huffman)
            recordingEncoder<Client234, Server234>(encoder::encode, encoder::encode)
        }
        235 -> {
            val encoder = GamePacketEncoderV235(huffman)
            recordingEncoder<Client235, Server235>(encoder::encode, encoder::encode)
        }
        236 -> {
            val encoder = GamePacketEncoderV236(huffman)
            recordingEncoder<Client236, Server236>(encoder::encode, encoder::encode)
        }
        237 -> {
            val encoder = GamePacketEncoderV237(huffman)
            recordingEncoder<Client237, Server237>(encoder::encode, encoder::encode)
        }
        238 -> {
            val encoder = GamePacketEncoderV238(huffman)
            recordingEncoder<Client238, Server238>(encoder::encode, encoder::encode)
        }
        239 -> {
            val encoder = GamePacketEncoderV239(huffman)
            recordingEncoder<Client239, Server239>(encoder::encode, encoder::encode)
        }
        240 -> {
            val encoder = GamePacketEncoderV240(huffman)
            recordingEncoder<Client240, Server240>(encoder::encode, encoder::encode)
        }
        241 -> {
            val encoder = GamePacketEncoderV241(huffman)
            recordingEncoder<Client241, Server241>(encoder::encode, encoder::encode)
        }
        242 -> {
            val encoder = GamePacketEncoderV242(huffman)
            recordingEncoder<Client242, Server242>(encoder::encode, encoder::encode)
        }
        243 -> {
            val encoder = GamePacketEncoderV243(huffman)
            recordingEncoder<Client243, Server243>(encoder::encode, encoder::encode)
        }
        else -> error("Old School recording scrubbing does not support revision $revision")
    }
}
