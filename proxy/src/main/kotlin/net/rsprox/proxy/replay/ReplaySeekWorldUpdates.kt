package net.rsprox.proxy.replay

internal class ReplaySeekWorldUpdates(
    revision: Int,
) {
    private val rootIndex = if (revision < 237) -1 else 0
    private var rootLevel: Int? = null
    private var previousLevelMatches = false
    private var idleRootUpdate: ReplayFrame? = null

    fun reset() {
        rootLevel = null
        previousLevelMatches = false
        idleRootUpdate = null
    }

    fun selectWorld(payload: ByteArray): Boolean {
        val level = payload.getOrNull(2)?.toInt()
        if (payload.size != 3 || level == null || level !in 0..3) {
            reset()
            return false
        }
        val index = (payload[0].toInt() shl 8) or (payload[1].toInt() and 0xff)
        if (index != rootIndex) {
            if (index < 0) {
                reset()
            } else {
                rootLevel = null
                previousLevelMatches = false
            }
            return false
        }
        if (rootLevel != level) {
            rootLevel = level
            previousLevelMatches = false
            return false
        }
        // The first repeat at the same level still copies the current level into the previous level.
        val redundant = previousLevelMatches
        previousLevelMatches = true
        return redundant
    }

    fun updateWorldEntities(frame: ReplayFrame): Boolean {
        val name = frame.prot.toString()
        if (rootLevel == null || (name != "WORLDENTITY_INFO_V6" && name != "WORLDENTITY_INFO_V7")) {
            idleRootUpdate = null
            return false
        }
        val payload = frame.payload
        val previous = idleRootUpdate
        if (previous?.prot == frame.prot && payload.contentEquals(previous.payload)) return true
        idleRootUpdate = frame.takeIf { hasOnlyIdleEntries(payload) }
        return false
    }

    private fun hasOnlyIdleEntries(payload: ByteArray): Boolean {
        if (payload.isEmpty() || payload.size != 1 + 2 * (payload[0].toInt() and 0xff)) return false
        // Both formats encode idle as opcode 1 with zero flags. Exact length rules out spawns.
        // Keep the first packet of each count because a shortened list removes trailing worlds.
        return (1 until payload.size step 2).all { payload[it] == 1.toByte() && payload[it + 1] == 0.toByte() }
    }
}
