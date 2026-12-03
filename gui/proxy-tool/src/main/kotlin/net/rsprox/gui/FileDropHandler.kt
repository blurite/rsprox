package net.rsprox.gui

import net.rsprox.proxy.ProxyService
import net.rsprox.proxy.binary.readBinaryHeader
import java.awt.datatransfer.DataFlavor
import java.io.File
import java.nio.file.Path
import javax.swing.JButton
import javax.swing.JOptionPane
import javax.swing.TransferHandler

public class FileDropHandler(
    public val service: ProxyService,
    private val transcriptionManager: TranscriptionManager,
    private val openReplay: (Path) -> Unit,
) : TransferHandler() {
    override fun canImport(support: TransferSupport): Boolean {
        return support.dataFlavors.any(DataFlavor::isFlavorJavaFileListType)
    }

    override fun importData(support: TransferSupport): Boolean {
        if (!this.canImport(support)) {
            return false
        }

        @Suppress("UNCHECKED_CAST")
        val files =
            try {
                support.transferable.getTransferData(DataFlavor.javaFileListFlavor) as List<File>
            } catch (e: Exception) {
                return false
            }

        val binaryFiles = files.filter { it.isFile && it.extension.equals("bin", ignoreCase = true) }
        if (binaryFiles.isEmpty()) {
            return false
        }
        if (binaryFiles.size == 1) {
            val file = binaryFiles.single()
            try {
                readBinaryHeader(file.toPath())
            } catch (error: Exception) {
                JOptionPane.showMessageDialog(
                    support.component,
                    "Unable to read binary header: ${error.message}",
                    "Open Binary Dump",
                    JOptionPane.ERROR_MESSAGE,
                )
                return false
            }
            val pane = binaryOpenPane(file.name)
            val dialog = pane.createDialog(support.component, "Open Binary Dump")
            val choice =
                try {
                    dialog.isVisible = true
                    pane.value as? Int ?: -1
                } finally {
                    dialog.dispose()
                }
            when (choice) {
                0 -> {
                    openReplay(file.toPath())
                    return true
                }
                1 -> {
                    transcriptionManager.submitBinary(service, file)
                    return true
                }
                else -> return false
            }
        }

        for (file in binaryFiles) {
            transcriptionManager.submitBinary(service, file)
        }

        return true
    }
}

internal fun binaryOpenPane(name: String): JOptionPane {
    val replay = JButton("Replay")
    val transcribe = JButton("Transcribe")
    val cancel = JButton("Cancel")
    val options = arrayOf(replay, transcribe, cancel)
    val pane =
        JOptionPane(
            "How would you like to open $name?",
            JOptionPane.QUESTION_MESSAGE,
            JOptionPane.DEFAULT_OPTION,
            null,
            options,
            replay,
        )
    options.forEachIndexed { index, button -> button.addActionListener { pane.value = index } }
    return pane
}
