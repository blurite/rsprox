package net.rsprox.protocol.rs3.game.incoming.model.misc.user

import net.rsprot.protocol.ClientProtCategory
import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprox.protocol.game.incoming.model.GameClientProtCategory

public data class MoveMinimapClick(
    public val x: Int,
    public val z: Int,
    public val keyCombination: Int,
    public val minimapWidth: Int,
    public val minimapHeight: Int,
    public val cameraAngleY: Int,
    public val fineX: Int,
    public val fineZ: Int,
) : IncomingGameMessage {
    override val category: ClientProtCategory
        get() = GameClientProtCategory.USER_EVENT
}
