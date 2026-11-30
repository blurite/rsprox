package net.rsprox.observer

/** Information retained after discovery handles have been released. */
public abstract class ObservedProcess(
    public val client: ObservedClient,
    public val parentPid: Long,
) {
    /** Returns null when this process can be identified but has no capture backend. */
    public abstract fun prepare(options: ObservationOptions): LoginCapture?
}
