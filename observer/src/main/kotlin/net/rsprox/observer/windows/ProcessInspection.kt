package net.rsprox.observer.windows

import com.sun.jna.Pointer
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.internal.windows.WindowsApi
import java.nio.file.Path

/** Valid only for the duration of the discovery callback. */
public class ProcessInspection internal constructor(
    private val handle: Pointer,
    public val executable: Path,
    pid: Long,
) {
    public val identity: ProcessIdentity = WindowsApi.identity(handle, pid)
    public val parentPid: Long = WindowsApi.parentPid(handle)

    public fun commandLine(): List<String> = WindowsApi.commandLine(handle)

    public fun jvmLibrary(): Path? = WindowsApi.jvmLibrary(handle)
}
