package net.rsprox.observer.internal

/** Minimal bounded parser used on the debug thread, before bytes can reach Java. */
internal class ServerLoginProbe {
    private enum class Stage { GREETING, SKIP, RESPONSE, LENGTH_HIGH, LENGTH_LOW, DONE }

    private var stage = Stage.GREETING
    private var remaining = 0
    private var high = 0
    var rejected: Boolean = false
        private set

    fun beforeDelivery(bytes: ByteArray): Boolean {
        for (byte in bytes) {
            val value = byte.toInt() and 255
            when (stage) {
                Stage.GREETING -> {
                    rejected = value != 0
                    stage = if (value == 0) Stage.SKIP else Stage.DONE
                    remaining = 8
                }
                Stage.SKIP -> if (--remaining == 0) stage = Stage.RESPONSE
                Stage.RESPONSE ->
                    when (value) {
                        2, 15, 64 -> {
                            stage = Stage.DONE
                            return true
                        }
                        69 -> stage = Stage.LENGTH_HIGH
                        61 -> {
                            remaining = 1
                            stage = Stage.SKIP
                        }
                        else -> {
                            rejected = true
                            stage = Stage.DONE
                        }
                    }
                Stage.LENGTH_HIGH -> {
                    high = value
                    stage = Stage.LENGTH_LOW
                }
                Stage.LENGTH_LOW -> {
                    remaining = (high shl 8) or value
                    stage = if (remaining == 0) Stage.RESPONSE else Stage.SKIP
                }
                Stage.DONE -> return false
            }
        }
        return false
    }
}
