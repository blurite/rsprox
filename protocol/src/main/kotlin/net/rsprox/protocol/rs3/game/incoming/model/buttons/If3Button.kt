package net.rsprox.protocol.rs3.game.incoming.model.buttons

import net.rsprot.protocol.ClientProtCategory
import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprot.protocol.message.toIntOrMinusOne
import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.common.unsignedMediumOrMinusOne
import net.rsprox.protocol.game.incoming.model.GameClientProtCategory

public class If3Button private constructor(
    private val _combinedId: CombinedId,
    private val _obj: Int,
    private val _slot: UShort,
    public val op: Int,
) : IncomingGameMessage {
    public constructor(
        combinedId: CombinedId,
        obj: Int,
        slot: Int,
        op: Int,
    ) : this(
        combinedId,
        obj,
        slot.toUShort(),
        op,
    )

    public val combinedId: Int
        get() = _combinedId.combinedId
    public val obj: Int
        get() = _obj.unsignedMediumOrMinusOne()
    public val slot: Int
        get() = _slot.toIntOrMinusOne()
    override val category: ClientProtCategory
        get() = GameClientProtCategory.USER_EVENT

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as If3Button

        if (_combinedId != other._combinedId) return false
        if (_obj != other._obj) return false
        if (_slot != other._slot) return false
        if (op != other.op) return false

        return true
    }

    override fun hashCode(): Int {
        var result = _combinedId.hashCode()
        result = 31 * result + _obj
        result = 31 * result + _slot.hashCode()
        result = 31 * result + op
        return result
    }

    override fun toString(): String {
        return "If3Button(" +
            "combinedId=$combinedId, " +
            "obj=$obj, " +
            "slot=$slot, " +
            "op=$op" +
            ")"
    }
}
