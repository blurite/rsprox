package net.rsprox.observer.nativeclient

import net.rsprox.observer.EmptyProcessDiscovery
import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationOptions
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ObservedProcess
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.macos.MacProcesses
import net.rsprox.observer.nativeclient.internal.MacNativeDiscovery
import net.rsprox.observer.nativeclient.internal.NativeLoginCapture
import net.rsprox.observer.nativeclient.internal.locateNativeClient
import net.rsprox.observer.nativeclient.internal.locateWindowsStartup
import net.rsprox.observer.windows.WindowsProcessDiscovery

public object NativeDiscovery {
    public fun create(): ProcessDiscovery {
        val os = System.getProperty("os.name")
        if (os.startsWith("Mac")) {
            return MacNativeDiscovery("osclient", ObservedClientType.NATIVE, MacProcesses::isNativeOsrs)
        }
        if (!os.startsWith("Windows")) return EmptyProcessDiscovery
        return WindowsProcessDiscovery(setOf("osclient.exe")) { inspection ->
            object : ObservedProcess(
                ObservedClient(inspection.identity, inspection.executable, ObservedClientType.NATIVE),
                inspection.parentPid,
            ) {
                override fun prepare(options: ObservationOptions): LoginCapture =
                    NativeLoginCapture(
                        locateNativeClient(client.executable),
                        windowsStartup = locateWindowsStartup(client.executable),
                    )
            }
        }
    }
}
