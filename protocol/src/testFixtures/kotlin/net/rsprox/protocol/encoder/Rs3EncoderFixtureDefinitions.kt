package net.rsprox.protocol.encoder

import net.rsprox.cache.api.rs3.Rs3AppearanceItem
import net.rsprox.cache.api.rs3.Rs3BaseVarType
import net.rsprox.cache.api.rs3.Rs3GameLogEventDefinition
import net.rsprox.cache.api.rs3.Rs3NpcDefinition
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3QuickChatCommand
import net.rsprox.cache.api.rs3.Rs3QuickChatPhrase
import net.rsprox.cache.api.rs3.Rs3VarbitDefinition
import net.rsprox.cache.api.rs3.Rs3VariableDefinition
import net.rsprox.cache.api.rs3.Rs3VariableDomain

internal const val QUICK_CHAT_PHRASE_ID = 42
internal const val GAME_LOG_EVENT_ID = 17

internal object Rs3EncoderFixtureDefinitions : Rs3PacketDefinitions {
    private val int = Rs3VariableDefinition(0, Rs3BaseVarType.INT)
    private val long = Rs3VariableDefinition(1, Rs3BaseVarType.LONG)
    private val string = Rs3VariableDefinition(2, Rs3BaseVarType.STRING)
    private val variables = mapOf(10 to int, 20 to long, 30 to string)

    override val equipmentSlotKinds: List<Int> = emptyList()

    override fun getItem(id: Int): Rs3AppearanceItem {
        error("Unexpected item definition lookup: $id")
    }

    override fun getNpc(id: Int): Rs3NpcDefinition {
        error("Unexpected NPC definition lookup: $id")
    }

    override fun getVarbit(id: Int): Rs3VarbitDefinition {
        check(id == 6)
        return Rs3VarbitDefinition(domain = 0, base = 10, startBit = 0, endBit = 7)
    }

    override fun getQuickChatPhrase(id: Int): Rs3QuickChatPhrase {
        check(id == QUICK_CHAT_PHRASE_ID)
        return Rs3QuickChatPhrase(
            "Fixture: <, <, <, <",
            listOf(
                Rs3QuickChatCommand(6, 0, 4, listOf(2)),
                Rs3QuickChatCommand(7, 1, 1, emptyList()),
                Rs3QuickChatCommand(8, 3, 3, listOf(5)),
                Rs3QuickChatCommand(9, 8, 8, emptyList()),
            ),
        )
    }

    override fun getGameLogEvent(id: Int): Rs3GameLogEventDefinition {
        check(id == GAME_LOG_EVENT_ID)
        return Rs3GameLogEventDefinition(listOf(int, long, string))
    }

    override fun getVariableOrNull(
        domain: Rs3VariableDomain,
        id: Int,
    ): Rs3VariableDefinition? {
        check(domain in setOf(Rs3VariableDomain.CLIENT, Rs3VariableDomain.CLAN, Rs3VariableDomain.PLAYER))
        return variables[id]
    }
}
