package net.rsprox.protocol.rs3.game.outgoing.model.group

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage
import net.rsprox.protocol.rs3.common.TypedVariable

/** Null version means clear; versions above one install an empty group, not a clear. */
public data class PlayerGroupFull(
    public val version: Int?,
    public val group: Group?,
) : IncomingServerGameMessage {
    public data class Group(
        public val flags: Int,
        public val updateNumber: Int,
        public val creationTimeMillis: Long,
        public val displayName: String,
        public val maxSize: Int,
        public val unknownInt: Int,
        public val unknownLong: Long,
        public val members: List<PlayerGroupMember>,
        public val bannedNames: List<String>,
        public val variables: List<TypedVariable>,
    )
}
