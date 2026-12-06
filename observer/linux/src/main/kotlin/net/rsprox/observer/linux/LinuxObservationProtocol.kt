package net.rsprox.observer.linux

/** Private framed pipe protocol between RSProx and its Linux tracing helper. */
public object LinuxObservationProtocol {
    public const val READY: Int = 1
    public const val BYTES: Int = 2
    public const val DISCONNECTED: Int = 3
    public const val CAPTURE: Int = 4
    public const val STOPPED: Int = 5
    public const val FAILED: Int = 6
    public const val NATIVE_CAPTURE: Int = 7
    public const val JVM_CAPTURE: Int = 8
    public const val CAPTURE_LOSS: Int = 9
    public const val PERMISSION_FAILED: Int = 10
    public const val STOP: Int = 0
    public const val CAPTURED: Int = 1
    public const val MAX_FRAME_BYTES: Int = 16 * 1024 * 1024 + 32
    public const val MAX_TRANSFER_BYTES: Int = 16 * 1024 * 1024
}
