package net.rsprox.proxy.rs3

import net.rsprot.compression.HuffmanCodec
import net.rsprot.crypto.cipher.StreamCipher
import net.rsprox.protocol.rs3v950.ClientPacketDecoderServiceRs3V950
import net.rsprox.protocol.rs3v950.GameClientProtProviderRs3V950
import net.rsprox.protocol.rs3v950.GameServerProtProviderRs3V950
import net.rsprox.protocol.rs3v950.ServerPacketDecoderServiceRs3V950
import net.rsprox.protocol.rs3v950beta.ClientPacketDecoderServiceRs3V950Beta
import net.rsprox.protocol.rs3v950beta.GameClientProtProviderRs3V950Beta
import net.rsprox.protocol.rs3v950beta.GameServerProtProviderRs3V950Beta
import net.rsprox.protocol.rs3v950beta.ServerPacketDecoderServiceRs3V950Beta
import net.rsprox.protocol.rs3v951.ClientPacketDecoderServiceRs3V951
import net.rsprox.protocol.rs3v951.GameClientProtProviderRs3V951
import net.rsprox.protocol.rs3v951.GameServerProtProviderRs3V951
import net.rsprox.protocol.rs3v951.ServerPacketDecoderServiceRs3V951
import net.rsprox.protocol.rs3v951beta.ClientPacketDecoderServiceRs3V951Beta
import net.rsprox.protocol.rs3v951beta.GameClientProtProviderRs3V951Beta
import net.rsprox.protocol.rs3v951beta.GameServerProtProviderRs3V951Beta
import net.rsprox.protocol.rs3v951beta.ServerPacketDecoderServiceRs3V951Beta
import net.rsprox.protocol.rs3v952.ClientPacketDecoderServiceRs3V952
import net.rsprox.protocol.rs3v952.GameClientProtProviderRs3V952
import net.rsprox.protocol.rs3v952.GameServerProtProviderRs3V952
import net.rsprox.protocol.rs3v952.ServerPacketDecoderServiceRs3V952
import net.rsprox.protocol.rs3v952beta.ClientPacketDecoderServiceRs3V952Beta
import net.rsprox.protocol.rs3v952beta.GameClientProtProviderRs3V952Beta
import net.rsprox.protocol.rs3v952beta.GameServerProtProviderRs3V952Beta
import net.rsprox.protocol.rs3v952beta.ServerPacketDecoderServiceRs3V952Beta
import net.rsprox.proxy.rs3.protocol.Rs3ProtDecoder
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt as GameClientProt950
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt as GameServerProt950
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt as GameClientProt950Beta
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt as GameServerProt950Beta
import net.rsprox.protocol.rs3v951.game.incoming.decoder.prot.GameClientProt as GameClientProt951
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt as GameServerProt951
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt as GameClientProt951Beta
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt as GameServerProt951Beta
import net.rsprox.protocol.rs3v952.game.incoming.decoder.prot.GameClientProt as GameClientProt952
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt as GameServerProt952
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt as GameClientProt952Beta
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt as GameServerProt952Beta

public object Rs3DecoderLoader {
    public fun load(
        revision: Int,
        huffmanCodec: HuffmanCodec,
        serverCipher: () -> StreamCipher? = { null },
    ): Rs3RevisionDecoder {
        return when (revision) {
            Rs3ProtocolRevision.LIVE_950 ->
                Rs3RevisionDecoder(
                    revision = 950,
                    clientPacketDecoder = ClientPacketDecoderServiceRs3V950(huffmanCodec),
                    serverPacketDecoder = ServerPacketDecoderServiceRs3V950(huffmanCodec, serverCipher),
                    gameClientProtProvider = GameClientProtProviderRs3V950,
                    gameServerProtProvider = GameServerProtProviderRs3V950,
                    clientProtTable =
                        GameClientProt950.entries.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                    serverProtTable =
                        GameServerProt950.entries.filter { it != GameServerProt950.RECONNECT }.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                )
            Rs3ProtocolRevision.BETA_950_1 ->
                Rs3RevisionDecoder(
                    revision = revision,
                    clientPacketDecoder = ClientPacketDecoderServiceRs3V950Beta(huffmanCodec),
                    serverPacketDecoder = ServerPacketDecoderServiceRs3V950Beta(huffmanCodec, serverCipher),
                    gameClientProtProvider = GameClientProtProviderRs3V950Beta,
                    gameServerProtProvider = GameServerProtProviderRs3V950Beta,
                    clientProtTable =
                        GameClientProt950Beta.entries.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                    serverProtTable =
                        GameServerProt950Beta.entries.filter { it != GameServerProt950Beta.RECONNECT }.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                )
            Rs3ProtocolRevision.LIVE_951 ->
                Rs3RevisionDecoder(
                    revision = revision,
                    clientPacketDecoder = ClientPacketDecoderServiceRs3V951(huffmanCodec),
                    serverPacketDecoder = ServerPacketDecoderServiceRs3V951(huffmanCodec, serverCipher),
                    gameClientProtProvider = GameClientProtProviderRs3V951,
                    gameServerProtProvider = GameServerProtProviderRs3V951,
                    clientProtTable =
                        GameClientProt951.entries.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                    serverProtTable =
                        GameServerProt951.entries.filter { it != GameServerProt951.RECONNECT }.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                )
            Rs3ProtocolRevision.BETA_951_1 ->
                Rs3RevisionDecoder(
                    revision = revision,
                    clientPacketDecoder = ClientPacketDecoderServiceRs3V951Beta(huffmanCodec),
                    serverPacketDecoder = ServerPacketDecoderServiceRs3V951Beta(huffmanCodec, serverCipher),
                    gameClientProtProvider = GameClientProtProviderRs3V951Beta,
                    gameServerProtProvider = GameServerProtProviderRs3V951Beta,
                    clientProtTable =
                        GameClientProt951Beta.entries.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                    serverProtTable =
                        GameServerProt951Beta.entries.filter { it != GameServerProt951Beta.RECONNECT }.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                )
            Rs3ProtocolRevision.LIVE_952 ->
                Rs3RevisionDecoder(
                    revision = revision,
                    clientPacketDecoder = ClientPacketDecoderServiceRs3V952(huffmanCodec),
                    serverPacketDecoder = ServerPacketDecoderServiceRs3V952(huffmanCodec, serverCipher),
                    gameClientProtProvider = GameClientProtProviderRs3V952,
                    gameServerProtProvider = GameServerProtProviderRs3V952,
                    clientProtTable =
                        GameClientProt952.entries.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                    serverProtTable =
                        GameServerProt952.entries.filter { it != GameServerProt952.RECONNECT }.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                )
            Rs3ProtocolRevision.BETA_952_1 ->
                Rs3RevisionDecoder(
                    revision = revision,
                    clientPacketDecoder = ClientPacketDecoderServiceRs3V952Beta(huffmanCodec),
                    serverPacketDecoder = ServerPacketDecoderServiceRs3V952Beta(huffmanCodec, serverCipher),
                    gameClientProtProvider = GameClientProtProviderRs3V952Beta,
                    gameServerProtProvider = GameServerProtProviderRs3V952Beta,
                    clientProtTable =
                        GameClientProt952Beta.entries.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                    serverProtTable =
                        GameServerProt952Beta.entries.filter { it != GameServerProt952Beta.RECONNECT }.associate {
                            it.opcode to Rs3ProtDecoder.ProtEntry(it.size, it.name)
                        },
                )
            else -> throw UnsupportedRs3RevisionException(Rs3ProtocolRevision(revision))
        }
    }
}
