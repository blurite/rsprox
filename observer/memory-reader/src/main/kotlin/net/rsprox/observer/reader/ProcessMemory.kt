@file:Suppress("JAVA_MODULE_DOES_NOT_EXPORT_PACKAGE")

package net.rsprox.observer.reader

import java.io.IOException

/** Platform memory adapter; thread control is owned by the external tracing worker. */
internal abstract class ProcessMemory : ReadOnlyDebugger() {
    @Synchronized
    fun invalidate() = clearCache()

    companion object {
        fun open(
            pid: Int,
            identity: Long,
        ): ProcessMemory =
            when {
                System.getProperty("os.name").startsWith("Windows") -> WindowsProcessMemory(pid, identity)
                System.getProperty("os.name") == "Linux" -> LinuxProcessMemory(pid, identity)
                System.getProperty("os.name").startsWith("Mac") -> MacProcessMemory(pid, identity)
                else -> throw IOException("External memory observation is unsupported on this operating system.")
            }
    }
}
