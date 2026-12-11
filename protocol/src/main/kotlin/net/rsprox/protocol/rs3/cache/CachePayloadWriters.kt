package net.rsprox.protocol.rs3.cache

import net.rsprot.buffer.JagByteBuf
import net.rsprox.cache.api.rs3.Rs3BaseVarType
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.common.QuickChat
import net.rsprox.protocol.rs3.common.TypedVariable
import net.rsprox.protocol.rs3.game.incoming.model.events.GameLogEvent

internal fun JagByteBuf.writeClientQuickChat(
    definitions: Rs3PacketDefinitions,
    phraseId: Int,
    quickChat: QuickChat,
) {
    writeQuickChat(definitions, phraseId, quickChat, fromClient = true)
}

internal fun JagByteBuf.writeServerQuickChat(
    definitions: Rs3PacketDefinitions,
    phraseId: Int,
    quickChat: QuickChat,
) {
    writeQuickChat(definitions, phraseId, quickChat, fromClient = false)
}

private fun JagByteBuf.writeQuickChat(
    definitions: Rs3PacketDefinitions,
    phraseId: Int,
    quickChat: QuickChat,
    fromClient: Boolean,
) {
    require(phraseId in 0..UShort.MAX_VALUE.toInt()) { "Invalid quick-chat phrase ID" }
    val phrase = definitions.getQuickChatPhrase(phraseId)
    require(quickChat.template == phrase.template && quickChat.parameters.size == phrase.commands.size) {
        "Quick-chat payload does not match phrase $phraseId"
    }
    p2(phraseId)
    for ((command, parameter) in phrase.commands.zip(quickChat.parameters)) {
        require(command.id == parameter.command && command.arguments == parameter.arguments) {
            "Quick-chat command does not match phrase $phraseId"
        }
        val width = if (fromClient) command.transmitBytes else command.receiveBytes
        val value = parameter.value
        require(width in 0..Long.SIZE_BYTES && (width == 0) == (value == null)) { "Invalid quick-chat parameter" }
        if (value != null) {
            require(width == Long.SIZE_BYTES || value ushr (width * Byte.SIZE_BITS) == 0L) {
                "Quick-chat parameter exceeds its field width"
            }
            for (index in width - 1 downTo 0) {
                p1((value ushr (index * Byte.SIZE_BITS)).toInt())
            }
        }
    }
}

internal fun JagByteBuf.writeServerVariable(
    definitions: Rs3PacketDefinitions,
    domain: Rs3VariableDomain,
    variable: TypedVariable,
) {
    require(variable.id in 0..UShort.MAX_VALUE.toInt()) { "Invalid $domain variable ID" }
    val definition = definitions.getVariable(domain, variable.id)
    require(variable.scriptType == definition.scriptType) { "Incorrect $domain variable type for ${variable.id}" }
    p2(variable.id)
    if (definition.baseType == Rs3BaseVarType.COORDINATE) {
        val coordinate = requireNotNull(variable.value as? TypedVariable.Coordinate)
        p1(coordinate.plane)
        p4(coordinate.x)
        p4(coordinate.y)
        p4(coordinate.z)
    } else {
        writeValue(definition.baseType, variable.value, versionedString = false)
    }
}

internal fun JagByteBuf.writeClientVariable(
    definitions: Rs3PacketDefinitions,
    variable: TypedVariable,
) {
    require(variable.id in 0..UShort.MAX_VALUE.toInt()) { "Invalid client variable ID" }
    val definition = definitions.getVariable(Rs3VariableDomain.CLIENT, variable.id)
    require(variable.scriptType == definition.scriptType) { "Incorrect client variable type for ${variable.id}" }
    p2(variable.id)
    writeValue(definition.baseType, variable.value, versionedString = true)
}

public fun JagByteBuf.writeGameLogArguments(
    definitions: Rs3PacketDefinitions,
    message: GameLogEvent,
) {
    val parameters = definitions.getGameLogEvent(message.id).parameters
    require(parameters.size == message.arguments.size) { "Incorrect argument count for game-log event ${message.id}" }
    for ((parameter, argument) in parameters.zip(message.arguments)) {
        require(
            parameter.scriptType == argument.scriptType,
        ) { "Incorrect argument type for game-log event ${message.id}" }
        writeValue(parameter.baseType, argument.value, versionedString = false)
    }
}

private fun JagByteBuf.writeValue(
    type: Rs3BaseVarType,
    value: TypedVariable.Value,
    versionedString: Boolean,
) {
    when (type) {
        Rs3BaseVarType.INT -> p4(requireNotNull(value as? TypedVariable.IntValue).value)
        Rs3BaseVarType.LONG -> p8(requireNotNull(value as? TypedVariable.LongValue).value)
        Rs3BaseVarType.STRING ->
            pStringCp1252(
                requireNotNull(value as? TypedVariable.StringValue).value,
                versionedString,
            )
        Rs3BaseVarType.COORDINATE -> throw IllegalArgumentException("Client coordinate variables are not supported")
    }
}
