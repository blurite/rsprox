package net.rsprox.protocol.rs3.game.incoming.model.buttons

import net.rsprot.protocol.ClientProtCategory
import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.incoming.model.GameClientProtCategory

public data class IfCrmViewOp(
    public val crmServerTarget: Int,
    public val combinedId: CombinedId,
    public val sub: Int,
    public val behaviour1: Int,
    public val behaviour2: Int,
    public val behaviour3: Int,
) : IncomingGameMessage {
    override val category: ClientProtCategory
        get() = GameClientProtCategory.USER_EVENT
}
