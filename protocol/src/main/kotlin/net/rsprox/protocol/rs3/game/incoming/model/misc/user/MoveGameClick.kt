package net.rsprox.protocol.rs3.game.incoming.model.misc.user

import net.rsprot.protocol.ClientProtCategory
import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprox.protocol.game.incoming.model.GameClientProtCategory

public class MoveGameClick private constructor(
    private val _x: UShort,
    private val _z: UShort,
    public val controlKey: Boolean,
) : IncomingGameMessage {
    public constructor(
        x: Int,
        z: Int,
        controlKey: Boolean,
    ) : this(
        x.toUShort(),
        z.toUShort(),
        controlKey,
    )

    public val x: Int
        get() = _x.toInt()
    public val z: Int
        get() = _z.toInt()
    override val category: ClientProtCategory
        get() = GameClientProtCategory.USER_EVENT

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as MoveGameClick

        if (_x != other._x) return false
        if (_z != other._z) return false
        if (controlKey != other.controlKey) return false

        return true
    }

    override fun hashCode(): Int {
        var result = _x.hashCode()
        result = 31 * result + _z.hashCode()
        result = 31 * result + controlKey.hashCode()
        return result
    }

    override fun toString(): String {
        return "MoveGameClick(x=$x, z=$z, controlKey=$controlKey)"
    }
}
