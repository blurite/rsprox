package net.rsprox.protocol.rs3.game.outgoing.model.group

import net.rsprox.protocol.rs3.common.TypedVariable

/** Player group member values before the client clamps skill XP. */
public data class PlayerGroupMember(
    public val name: String?,
    public val flags: Int,
    public val experience: List<Int>,
    public val variables: List<TypedVariable>,
    public val lastSeenNodeId: Int,
    public val rank: Int,
    public val status: Int,
    public val team: Int,
)
