package net.rsprox.proxy.util

import com.github.michaelbull.logging.InlineLogger
import com.sun.jna.platform.win32.COM.COMException
import com.sun.jna.platform.win32.COM.COMUtils
import com.sun.jna.platform.win32.COM.util.IDispatch
import com.sun.jna.platform.win32.COM.util.IRawDispatchHandle
import com.sun.jna.platform.win32.COM.util.ObjectFactory
import com.sun.jna.platform.win32.COM.util.annotation.ComObject
import com.sun.jna.platform.win32.Ole32
import com.sun.jna.platform.win32.Variant
import java.nio.file.Path

/** Scroll to an existing Explorer selection after its folder view has opened. Call off the event thread. */
public fun scrollExplorerSelectionIntoView(path: Path) {
    val target = path.toAbsolutePath().normalize().toString()
    try {
        COMUtils.checkRC(Ole32.INSTANCE.CoInitializeEx(null, Ole32.COINIT_APARTMENTTHREADED))
        try {
            val factory = ObjectFactory()
            repeat(40) {
                try {
                    if (showSelectedItem(factory, target)) return
                } finally {
                    factory.disposeAll()
                }
                Thread.sleep(100)
            }
        } finally {
            Ole32.INSTANCE.CoUninitialize()
        }
    } catch (error: COMException) {
        // The ordinary Explorer selection remains available when automation is unavailable.
        logger.debug(error) { "Could not scroll the Explorer selection into view" }
    } catch (_: InterruptedException) {
        Thread.currentThread().interrupt()
    }
}

private fun showSelectedItem(
    factory: ObjectFactory,
    target: String,
): Boolean {
    val dispatch = ShellDispatch::class.java
    val shell = factory.createObject(ShellApplication::class.java)
    val windows = shell.invokeMethod(dispatch, "Windows") ?: return false
    for (index in 0 until windows.getProperty(Int::class.javaObjectType, "Count")) {
        try {
            val window = windows.invokeMethod(dispatch, "Item", index) ?: continue
            val view = window.getProperty(dispatch, "Document") ?: continue
            val selected = view.invokeMethod(dispatch, "SelectedItems") ?: continue
            if (selected.getProperty(Int::class.javaObjectType, "Count") != 1) continue
            val item = selected.invokeMethod(dispatch, "Item", 0) ?: continue
            if (!target.equals(item.getProperty(String::class.java, "Path"), ignoreCase = true)) continue

            val reference = Variant.VARIANT.ByReference(Variant.VARIANT(item.rawDispatch))
            val argument = Variant.VARIANT().apply { setValue(Variant.VT_BYREF or Variant.VT_VARIANT, reference) }
            view.invokeMethod(Void.TYPE, "SelectItem", argument, SVSI_SELECT or SVSI_ENSUREVISIBLE or SVSI_FOCUSED)
            return true
        } catch (_: COMException) {
            // Shell windows can disappear or change documents while Explorer is navigating.
            continue
        }
    }
    return false
}

private interface ShellDispatch :
    IDispatch,
    IRawDispatchHandle

@ComObject(progId = "Shell.Application")
private interface ShellApplication : ShellDispatch

private const val SVSI_SELECT = 0x01
private const val SVSI_ENSUREVISIBLE = 0x08
private const val SVSI_FOCUSED = 0x10
private val logger = InlineLogger()
