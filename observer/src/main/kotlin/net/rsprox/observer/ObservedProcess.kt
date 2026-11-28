package net.rsprox.observer

/** Information retained after discovery handles have been released. */
public abstract class ObservedProcess(
    public val client: ObservedClient,
    public val parentPid: Long,
) {
    public abstract fun prepare(options: ObservationOptions): LoginCapture
}
