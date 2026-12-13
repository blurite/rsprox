package net.rsprox.proxy.rs3.binary

import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprox.cache.api.rs3.Rs3BaseVarType
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.buffer.pStringCp1252

private const val GAME_DOB_OFFSET = 10
private const val GAME_RESPONSE_OFFSET = 14
private const val LOBBY_DOB_OFFSET = 4
private const val LOBBY_ADDRESS_OFFSET = 38
private const val LOBBY_NAME_OFFSET = 48
private const val IDENTITY_BYTES = 16

internal fun runeScapeLobbyName(payload: ByteArray): String {
    val input = Unpooled.wrappedBuffer(Rs3RecordingEncoding.sanitizeSuccess(payload))
    try {
        input.readerIndex(LOBBY_NAME_OFFSET)
        return input.toJagByteBuf().gStringCp1252(versioned = true)
    } finally {
        input.release()
    }
}

/** Fixed login-success fields verified against LoginManager::LoginStepWaitingServerCredentials. */
internal fun scrubRuneScapeLoginSuccess(
    payload: ByteArray,
    world: Boolean,
    scrubName: (String) -> String,
    scrubText: (String) -> String,
): ByteArray {
    val input = Unpooled.wrappedBuffer(Rs3RecordingEncoding.sanitizeSuccess(payload))
    val output = Unpooled.buffer()
    try {
        val source = input.toJagByteBuf()
        val target = output.toJagByteBuf()
        if (world) {
            input.readerIndex(GAME_RESPONSE_OFFSET)
            val response = source.gStringCp1252()
            require(input.readableBytes() == 6 + IDENTITY_BYTES) { "Unexpected RS3 game-success layout" }
            output.writeBytes(input, 0, GAME_RESPONSE_OFFSET)
            target.pStringCp1252(scrubText(response))
            output.writeBytes(input)
            output.setMedium(GAME_DOB_OFFSET, -1)
        } else {
            input.readerIndex(LOBBY_NAME_OFFSET)
            val name = source.gStringCp1252(versioned = true)
            output.writeBytes(input, 0, LOBBY_NAME_OFFSET)
            target.pStringCp1252(scrubName(name), versioned = true)
            output.writeBytes(input, 1 + Int.SIZE_BYTES + Short.SIZE_BYTES)
            val host = source.gStringCp1252(versioned = true)
            target.pStringCp1252(host, versioned = true)
            require(
                input.readableBytes() == 2 * Short.SIZE_BYTES + IDENTITY_BYTES,
            ) { "Unexpected RS3 lobby-success layout" }
            output.writeBytes(input)
            output.setMedium(LOBBY_DOB_OFFSET, -1)
            output.setInt(LOBBY_ADDRESS_OFFSET, 0)
        }
        require(output.readableBytes() <= UByte.MAX_VALUE.toInt()) { "Scrubbed login-success body is too large" }
        return ByteArray(output.readableBytes()).also(output::readBytes)
    } finally {
        output.release()
        input.release()
    }
}

/** Native LoginStepWaitingServerClientVarConfigData: completion byte, then typed client variables. */
internal fun scrubRuneScapeInitializationVariables(
    payload: ByteArray,
    definitions: Rs3PacketDefinitions,
    scrubText: (String) -> String,
): ByteArray {
    val input = Unpooled.wrappedBuffer(payload)
    val output = Unpooled.buffer()
    try {
        val source = input.toJagByteBuf()
        val target = output.toJagByteBuf()
        val complete = source.g1()
        require(complete in 0..1) { "Invalid initialization completion flag" }
        target.p1(complete)
        while (input.isReadable) {
            val start = input.readerIndex()
            val id = source.g2()
            val definition = definitions.getVariable(Rs3VariableDomain.CLIENT, id)
            when (definition.baseType) {
                Rs3BaseVarType.INT -> input.skipBytes(Int.SIZE_BYTES)
                Rs3BaseVarType.LONG -> input.skipBytes(Long.SIZE_BYTES)
                Rs3BaseVarType.COORDINATE -> input.skipBytes(1 + 3 * Int.SIZE_BYTES)
                Rs3BaseVarType.STRING -> {
                    val original = source.gStringCp1252()
                    val scrubbed = scrubText(original)
                    if (scrubbed != original) {
                        target.p2(id)
                        target.pStringCp1252(scrubbed)
                        continue
                    }
                }
            }
            output.writeBytes(input, start, input.readerIndex() - start)
        }
        require(output.readableBytes() <= UShort.MAX_VALUE.toInt()) { "Scrubbed initialization block is too large" }
        return ByteArray(output.readableBytes()).also(output::readBytes)
    } finally {
        output.release()
        input.release()
    }
}
