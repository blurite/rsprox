package net.rsprox.proxy.util

import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.WString
import com.sun.jna.platform.win32.COM.COMUtils
import com.sun.jna.platform.win32.Ole32
import com.sun.jna.platform.win32.WinNT.HRESULT
import com.sun.jna.ptr.PointerByReference
import com.sun.jna.win32.StdCallLibrary
import java.nio.file.Path

/** Opens Explorer with the file selected. Call off the event thread. */
public fun selectInExplorer(path: Path) {
    val ole = Ole32.INSTANCE
    COMUtils.checkRC(ole.CoInitializeEx(null, Ole32.COINIT_APARTMENTTHREADED))
    try {
        val item = PointerByReference()
        COMUtils.checkRC(shell.SHParseDisplayName(WString(path.toString()), null, item, 0, null))
        try {
            // A zero item count tells the shell to select this item in its parent folder.
            COMUtils.checkRC(shell.SHOpenFolderAndSelectItems(item.value, 0, null, 0))
        } finally {
            ole.CoTaskMemFree(item.value)
        }
    } finally {
        ole.CoUninitialize()
    }
}

private val shell = Native.load("shell32", ExplorerShell::class.java)

@Suppress("ktlint:standard:function-naming")
private interface ExplorerShell : StdCallLibrary {
    fun SHParseDisplayName(
        name: WString,
        bindContext: Pointer?,
        item: PointerByReference,
        attributes: Int,
        requestedAttributes: Pointer?,
    ): HRESULT

    fun SHOpenFolderAndSelectItems(
        item: Pointer,
        count: Int,
        children: Pointer?,
        flags: Int,
    ): HRESULT
}
