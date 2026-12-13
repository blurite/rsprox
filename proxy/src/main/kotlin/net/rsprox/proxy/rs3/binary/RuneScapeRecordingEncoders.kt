package net.rsprox.proxy.rs3.binary

import net.rsprot.compression.HuffmanCodec
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.GamePacketEncoder
import net.rsprox.protocol.rs3v950.ClientPacketEncoderServiceRs3V950
import net.rsprox.protocol.rs3v950.ServerPacketEncoderServiceRs3V950
import net.rsprox.protocol.rs3v950beta.ClientPacketEncoderServiceRs3V950Beta
import net.rsprox.protocol.rs3v950beta.ServerPacketEncoderServiceRs3V950Beta
import net.rsprox.protocol.rs3v951.ClientPacketEncoderServiceRs3V951
import net.rsprox.protocol.rs3v951.ServerPacketEncoderServiceRs3V951
import net.rsprox.protocol.rs3v951beta.ClientPacketEncoderServiceRs3V951Beta
import net.rsprox.protocol.rs3v951beta.ServerPacketEncoderServiceRs3V951Beta
import net.rsprox.protocol.rs3v952.ClientPacketEncoderServiceRs3V952
import net.rsprox.protocol.rs3v952.ServerPacketEncoderServiceRs3V952
import net.rsprox.protocol.rs3v952beta.ClientPacketEncoderServiceRs3V952Beta
import net.rsprox.protocol.rs3v952beta.ServerPacketEncoderServiceRs3V952Beta
import net.rsprox.proxy.binary.recordingEncoder
import net.rsprox.proxy.rs3.Rs3ProtocolRevision
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt as Client950
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt as Server950
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt as Client950Beta
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt as Server950Beta
import net.rsprox.protocol.rs3v951.game.incoming.decoder.prot.GameClientProt as Client951
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt as Server951
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt as Client951Beta
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt as Server951Beta
import net.rsprox.protocol.rs3v952.game.incoming.decoder.prot.GameClientProt as Client952
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt as Server952
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt as Client952Beta
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt as Server952Beta

internal fun runeScapeRecordingEncoder(
    revision: Int,
    huffman: HuffmanCodec,
    definitions: Rs3PacketDefinitions,
): GamePacketEncoder {
    return when (revision) {
        Rs3ProtocolRevision.LIVE_950 ->
            recordingEncoder<Client950, Server950>(
                ClientPacketEncoderServiceRs3V950(huffman, definitions)::encode,
                ServerPacketEncoderServiceRs3V950(huffman, definitions)::encode,
            )
        Rs3ProtocolRevision.BETA_950_1 ->
            recordingEncoder<Client950Beta, Server950Beta>(
                ClientPacketEncoderServiceRs3V950Beta(huffman, definitions)::encode,
                ServerPacketEncoderServiceRs3V950Beta(huffman, definitions)::encode,
            )
        Rs3ProtocolRevision.LIVE_951 ->
            recordingEncoder<Client951, Server951>(
                ClientPacketEncoderServiceRs3V951(huffman, definitions)::encode,
                ServerPacketEncoderServiceRs3V951(huffman, definitions)::encode,
            )
        Rs3ProtocolRevision.BETA_951_1 ->
            recordingEncoder<Client951Beta, Server951Beta>(
                ClientPacketEncoderServiceRs3V951Beta(huffman, definitions)::encode,
                ServerPacketEncoderServiceRs3V951Beta(huffman, definitions)::encode,
            )
        Rs3ProtocolRevision.LIVE_952 ->
            recordingEncoder<Client952, Server952>(
                ClientPacketEncoderServiceRs3V952(huffman, definitions)::encode,
                ServerPacketEncoderServiceRs3V952(huffman, definitions)::encode,
            )
        Rs3ProtocolRevision.BETA_952_1 ->
            recordingEncoder<Client952Beta, Server952Beta>(
                ClientPacketEncoderServiceRs3V952Beta(huffman, definitions)::encode,
                ServerPacketEncoderServiceRs3V952Beta(huffman, definitions)::encode,
            )
        else -> error("Unsupported RuneScape recording revision: $revision")
    }
}
