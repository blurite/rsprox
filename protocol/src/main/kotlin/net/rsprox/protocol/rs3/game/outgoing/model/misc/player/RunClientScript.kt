package net.rsprox.protocol.rs3.game.outgoing.model.misc.player

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

/** RS3 clientscript arguments use 's' for strings, 'l' for longs and other codes for ints. */
public class RunClientScript(
    public val id: Int,
    public val types: CharArray,
    public val values: List<Any>,
) : IncomingServerGameMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RunClientScript) return false
        return id == other.id && types.contentEquals(other.types) && values == other.values
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + types.contentHashCode()
        result = 31 * result + values.hashCode()
        return result
    }

    override fun toString(): String {
        val typeNames = types.contentToString()
        return "RunClientScript(id=$id, types=$typeNames, values=$values)"
    }
}
