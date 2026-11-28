package net.rsprox.proxy.recording

import io.netty.buffer.Unpooled
import io.netty.channel.Channel
import net.rsprot.buffer.extensions.g1
import net.rsprot.buffer.extensions.g2
import net.rsprot.buffer.extensions.g3
import net.rsprot.buffer.extensions.gjstr
import net.rsprot.buffer.extensions.p1
import net.rsprot.buffer.extensions.p2
import net.rsprot.buffer.extensions.p3
import net.rsprot.buffer.extensions.p4
import net.rsprot.buffer.extensions.pdata
import net.rsprot.buffer.extensions.pjstr
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.crypto.crc.CyclicRedundancyCheck
import net.rsprot.protocol.util.CombinedId
import net.rsprot.protocol.util.gCombinedId
import net.rsprot.protocol.util.gCombinedIdAlt1
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprot.protocol.util.gCombinedIdAlt3
import net.rsprox.proxy.attributes.INCOMING_BANK_PIN
import net.rsprox.proxy.channel.getServerToClientStreamCipher
import net.rsprox.proxy.client.ClientPacket
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.server.ServerPacket

/** The same recording redaction for relayed and externally observed packets. */
public class PacketSanitizer {
    private var bankPinComponent: CombinedId? = null

    public fun sanitizeClient(
        channel: Channel,
        msg: ClientPacket<*>,
        revision: Int,
    ) {
        when (msg.prot.toString()) {
            "RESUME_P_COUNTDIALOG" -> {
                // Nothing to erase unless the bank pin interface is currently open
                if (channel.attr(INCOMING_BANK_PIN).get() != true) {
                    return
                }
                channel.attr(INCOMING_BANK_PIN).set(null)
                val replacement = channel.alloc().buffer(4)
                // Replace the real bank pin with a value of zero
                replacement.p4(0)
                msg.replacePayload(replacement)
            }
            "EVENT_KEYBOARD" -> {
                val buffer = msg.payload.toJagByteBuf()
                val count = buffer.readableBytes() / 4
                val replacement =
                    Unpooled
                        .buffer(count * 4)
                        .toJagByteBuf()
                for (i in 0..<count) {
                    // Note(revision): These buffer methods change

                    // Erase any keypresses in general
                    // There is no value in keeping key presses in the logs, at best it helps bot developers,
                    // at worst it leaks sensitive information like private message contents,
                    // which could be re-assembled by going through keyboard events.

                    when (revision) {
                        223 -> {
                            buffer.g1Alt3() // Key
                            val delta = buffer.g3()
                            replacement.p1Alt3(0)
                            replacement.p3(delta)
                        }
                        224 -> {
                            val delta = buffer.g3()
                            buffer.g1Alt1() // Key
                            replacement.p3(delta)
                            replacement.p1Alt1(0)
                        }
                        225 -> {
                            buffer.g1Alt1() // Key
                            val delta = buffer.g3Alt2()
                            replacement.p1Alt1(0)
                            replacement.p3Alt2(delta)
                        }
                        226 -> {
                            val delta = buffer.g3Alt2()
                            buffer.g1Alt1() // Key
                            replacement.p3Alt2(delta)
                            replacement.p1Alt1(0)
                        }
                        227 -> {
                            buffer.g1() // Key
                            val delta = buffer.g3()
                            replacement.p1(0)
                            replacement.p3(delta)
                        }
                        228 -> {
                            buffer.g1Alt2() // Key
                            val delta = buffer.g3Alt2()
                            replacement.p1Alt2(0)
                            replacement.p3Alt2(delta)
                        }
                        229 -> {
                            val delta = buffer.g3()
                            buffer.g1() // Key
                            replacement.p3(delta)
                            replacement.p1(0)
                        }
                        230 -> {
                            val delta = buffer.g3Alt2()
                            buffer.g1() // Key
                            replacement.p3Alt2(delta)
                            replacement.p1(0)
                        }
                        231 -> {
                            buffer.g1Alt1() // Key
                            val delta = buffer.g3Alt2()
                            replacement.p1Alt1(0)
                            replacement.p3Alt2(delta)
                        }
                        232 -> {
                            buffer.g1() // Key
                            val delta = buffer.g3Alt3()
                            replacement.p1(0)
                            replacement.p3Alt3(delta)
                        }
                        233 -> {
                            val delta = buffer.g3Alt1()
                            buffer.g1Alt3() // Key
                            replacement.p3Alt1(delta)
                            replacement.p1Alt3(0)
                        }
                        234 -> {
                            buffer.g1Alt2() // Key
                            val delta = buffer.g3()
                            replacement.p1Alt2(0)
                            replacement.p3(delta)
                        }
                        235 -> {
                            buffer.g1Alt2() // Key
                            val delta = buffer.g3Alt3()
                            replacement.p1Alt2(0)
                            replacement.p3Alt3(delta)
                        }
                        236 -> {
                            buffer.g1Alt1() // Key
                            val delta = buffer.g3Alt2()
                            replacement.p1Alt1(0)
                            replacement.p3Alt2(delta)
                        }
                        237 -> {
                            val delta = buffer.g3Alt1()
                            buffer.g1Alt2() // Key
                            replacement.p3Alt1(delta)
                            replacement.p1Alt2(0)
                        }
                        238 -> {
                            buffer.g1() // Key
                            val delta = buffer.g3Alt2()
                            replacement.p1(0)
                            replacement.p3Alt2(delta)
                        }
                        239 -> {
                            buffer.g1Alt2() // Key
                            val delta = buffer.g3Alt1()
                            replacement.p1Alt2(0)
                            replacement.p3Alt1(delta)
                        }
                        240 -> {
                            buffer.g1() // Key
                            val delta = buffer.g3()
                            replacement.p1(0)
                            replacement.p3(delta)
                        }
                        241 -> {
                            val delta = buffer.g3Alt1()
                            buffer.g1() // Key
                            replacement.p3Alt1(delta)
                            replacement.p1(0)
                        }
                        242 -> {
                            val delta = buffer.g3Alt3()
                            buffer.g1() // Key
                            replacement.p3Alt3(delta)
                            replacement.p1(0)
                        }
                        243 -> {
                            val delta = buffer.g3()
                            buffer.g1Alt3() // Key
                            replacement.p3(delta)
                            replacement.p1Alt3(0)
                        }
                    }
                }

                msg.replacePayload(replacement.buffer)
            }
            else -> {
                // No-op
            }
        }
    }

    public fun sanitizeServer(
        serverChannel: Channel,
        clientChannel: Channel,
        msg: ServerPacket<*>,
        revision: Int,
    ) {
        val prot = msg.prot
        // Both the message private and message private echo follow the same consistent structure
        // of [String: name, EncodedString: contents]
        when (prot.toString()) {
            "MESSAGE_PRIVATE_ECHO" -> {
                val payload = msg.payload
                val readableBytes = payload.readableBytes()
                val name = payload.gjstr()
                val huffman = HuffmanProvider.get()
                val contents = huffman.decode(payload)
                val replacement = serverChannel.alloc().buffer(readableBytes)
                replacement.pjstr(name)
                // Replace the contents of private messages with asterisks of the same msg length
                huffman.encode(replacement, "*".repeat(contents.length))
                msg.replacePayload(replacement)
            }
            "MESSAGE_PRIVATE" -> {
                val payload = msg.payload
                val readableBytes = payload.readableBytes()
                val name = payload.gjstr()
                val worldId = payload.g2()
                val worldMessageCounter = payload.g3()
                val chatCrownType = payload.g1()
                val huffman = HuffmanProvider.get()
                val contents = huffman.decode(payload)
                val replacement = serverChannel.alloc().buffer(readableBytes)
                replacement.pjstr(name)
                replacement.p2(worldId)
                replacement.p3(worldMessageCounter)
                replacement.p1(chatCrownType)
                // Replace the contents of private messages with asterisks of the same msg length
                huffman.encode(replacement, "*".repeat(contents.length))
                msg.replacePayload(replacement)
            }
            "URL_OPEN" -> {
                val array = ByteArray(msg.payload.readableBytes())
                msg.payload.readBytes(array)
                val isaac = serverChannel.getServerToClientStreamCipher()
                for (i in array.indices) {
                    array[i] = (array[i].toInt() - isaac.nextInt()).toByte()
                }
                val buf = Unpooled.wrappedBuffer(array)
                val url =
                    try {
                        buf.gjstr()
                    } finally {
                        buf.release()
                    }
                // Secure RuneScape URLs follow the pattern seen below:
                // https://secure.runescape.com/m=weblogin
                // /s=*/p=*/redirect.ws?rpt=1&mod=news&dest=runefest---new-date-announced
                // ^These URLs contain sensitive data, and as such, we strip anything after the
                // secure.runescape.com/ part. This ensures we still get insight about what the URL was,
                // but not any of the potential credentials that come with it.
                val safeUrl =
                    url.replace(SENSITIVE_URL_REGEX) { match ->
                        val (sensitiveSuffix) = match.destructured
                        // Take the sensitive suffix of the URL and replace it with just asterisks
                        match.value.replace(sensitiveSuffix, "*".repeat(sensitiveSuffix.length))
                    }
                val output = serverChannel.alloc().buffer(safeUrl.length + 1)
                output.pjstr(safeUrl)
                msg.replacePayload(output)
            }
            "IF_OPENSUB" -> {
                // Note(revision): This block changes in each revision and must be updated
                val buf = msg.payload.toJagByteBuf()
                val interfaceId: Int
                val targetComponent: CombinedId
                when (revision) {
                    223 -> {
                        buf.skipRead(1)
                        interfaceId = buf.g2Alt1()
                        targetComponent = buf.gCombinedId()
                    }
                    224 -> {
                        interfaceId = buf.g2Alt3()
                        targetComponent = buf.gCombinedId()
                        buf.skipRead(1)
                    }
                    225 -> {
                        targetComponent = buf.gCombinedIdAlt3()
                        interfaceId = buf.g2Alt2()
                        buf.skipRead(1)
                    }
                    226 -> {
                        targetComponent = buf.gCombinedIdAlt2()
                        interfaceId = buf.g2Alt2()
                        buf.skipRead(1)
                    }
                    227 -> {
                        interfaceId = buf.g2Alt2()
                        targetComponent = buf.gCombinedIdAlt2()
                        buf.skipRead(1)
                    }
                    228 -> {
                        targetComponent = buf.gCombinedIdAlt1()
                        buf.skipRead(1)
                        interfaceId = buf.g2Alt1()
                    }
                    229 -> {
                        interfaceId = buf.g2()
                        targetComponent = buf.gCombinedIdAlt1()
                        buf.skipRead(1)
                    }
                    230 -> {
                        buf.skipRead(1)
                        interfaceId = buf.g2Alt2()
                        targetComponent = buf.gCombinedIdAlt3()
                    }
                    231 -> {
                        interfaceId = buf.g2Alt2()
                        buf.skipRead(1)
                        targetComponent = buf.gCombinedIdAlt3()
                    }
                    232 -> {
                        buf.skipRead(1)
                        targetComponent = buf.gCombinedIdAlt3()
                        interfaceId = buf.g2Alt1()
                    }
                    233 -> {
                        interfaceId = buf.g2Alt3()
                        targetComponent = buf.gCombinedIdAlt1()
                        buf.skipRead(1)
                    }
                    234 -> {
                        interfaceId = buf.g2()
                        buf.skipRead(1)
                        targetComponent = buf.gCombinedId()
                    }
                    235 -> {
                        interfaceId = buf.g2()
                        buf.skipRead(1)
                        targetComponent = buf.gCombinedIdAlt2()
                    }
                    236 -> {
                        targetComponent = buf.gCombinedIdAlt3()
                        buf.skipRead(1)
                        interfaceId = buf.g2()
                    }
                    237 -> {
                        targetComponent = buf.gCombinedIdAlt3()
                        buf.skipRead(1)
                        interfaceId = buf.g2()
                    }
                    238 -> {
                        interfaceId = buf.g2()
                        buf.skipRead(1)
                        targetComponent = buf.gCombinedIdAlt2()
                    }
                    239 -> {
                        interfaceId = buf.g2Alt3()
                        targetComponent = buf.gCombinedIdAlt3()
                        buf.skipRead(1)
                    }
                    240 -> {
                        buf.skipRead(1)
                        interfaceId = buf.g2Alt3()
                        targetComponent = buf.gCombinedIdAlt3()
                    }
                    241 -> {
                        targetComponent = buf.gCombinedIdAlt3()
                        interfaceId = buf.g2Alt2()
                        buf.skipRead(1)
                    }
                    242 -> {
                        targetComponent = buf.gCombinedIdAlt2()
                        interfaceId = buf.g2Alt2()
                        buf.skipRead(1)
                    }
                    243 -> {
                        interfaceId = buf.g2()
                        targetComponent = buf.gCombinedId()
                        buf.skipRead(1)
                    }

                    else -> {
                        error("Unsupported revision: $revision")
                    }
                }
                if (interfaceId == BANK_PIN_INTERFACE) {
                    this.bankPinComponent = targetComponent
                    clientChannel.attr(INCOMING_BANK_PIN).set(true)
                }
            }
            "IF_CLOSESUB" -> {
                val combinedId = msg.payload.toJagByteBuf().gCombinedId()
                if (combinedId == this.bankPinComponent) {
                    this.bankPinComponent = null
                    clientChannel.attr(INCOMING_BANK_PIN).set(null)
                }
            }
            "UPDATE_UID192" -> {
                // Erase all the UID data
                // We shouldn't keep it as this could bear some relevance when it comes to
                // account recovery, as it is another piece of information that can be
                // used to link to a specific user.
                val data = ByteArray(24)
                val crc = CyclicRedundancyCheck.computeCrc32(data)
                val buffer = Unpooled.buffer(28)
                buffer.pdata(data)
                buffer.p4(crc)
                msg.replacePayload(buffer)
            }
            "SITE_SETTINGS", "SET_WEBSITE_TOKEN" -> {
                val old = msg.payload.gjstr()
                // Similarly to update uid192, since both of them are linked, this can be followed
                // back to account recovery system.
                val replacement = Unpooled.buffer().pjstr("*".repeat(old.length))
                msg.replacePayload(replacement)
            }
            else -> {
                // no-op, we don't care about other packets
            }
        }
    }

    private companion object {
        private val SENSITIVE_URL_REGEX: Regex = Regex("""^https?://(?:www\.)?secure\.runescape\.com/(.*)$""")
        private const val BANK_PIN_INTERFACE: Int = 213
    }
}
