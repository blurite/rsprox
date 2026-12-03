package net.rsprox.gui

import com.formdev.flatlaf.util.SystemFileChooser
import net.rsprox.proxy.util.OperatingSystem
import net.rsprox.proxy.util.getOperatingSystem
import java.awt.Component
import java.awt.Desktop
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.prefs.Preferences
import javax.swing.JOptionPane

internal object TranscriptEditor {
    private const val EDITOR_PATH = "transcriptEditor"
    private val preferences by lazy { Preferences.userNodeForPackage(App::class.java) }
    private val operatingSystem = getOperatingSystem()

    fun configure(owner: Component) {
        val editor = configuredEditor()
        val choices = arrayOf("Choose Application…", "Use System Default", "Cancel")
        val choice =
            JOptionPane.showOptionDialog(
                owner,
                "Current transcript editor: ${editor ?: "System default"}",
                "Transcript Editor",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                choices,
                choices[0],
            )
        when (choice) {
            0 -> chooseEditor(owner, editor)
            1 -> preferences.remove(EDITOR_PATH)
        }
    }

    fun open(path: Path) {
        val transcript = path.toAbsolutePath().normalize()
        val editor = configuredEditor()
        if (editor == null) {
            Desktop.getDesktop().open(transcript.toFile())
            return
        }
        check(isEditor(editor)) { "The selected editor is unavailable. Choose another in File → Transcript Editor." }
        val command =
            if (isMacApplication(editor)) {
                listOf("/usr/bin/open", "-a", editor.toString(), transcript.toString())
            } else {
                listOf(editor.toString(), transcript.toString())
            }
        ProcessBuilder(command).start()
    }

    private fun chooseEditor(
        owner: Component,
        editor: Path?,
    ) {
        val chooser =
            SystemFileChooser().apply {
                dialogTitle = "Choose Transcript Editor"
                stateStoreID = EDITOR_PATH
                fileSelectionMode = SystemFileChooser.FILES_ONLY
                if (operatingSystem == OperatingSystem.WINDOWS) {
                    fileFilter = SystemFileChooser.FileNameExtensionFilter("Applications (*.exe)", "exe")
                    isAcceptAllFileFilterUsed = false
                    System
                        .getenv(
                            "ProgramFiles",
                        )?.let { putPlatformProperty(SystemFileChooser.WINDOWS_DEFAULT_FOLDER, it) }
                } else if (operatingSystem == OperatingSystem.MAC) {
                    putPlatformProperty(SystemFileChooser.MAC_TREATS_FILE_PACKAGES_AS_DIRECTORIES, false)
                }
                if (editor != null) {
                    currentDirectory = editor.parent?.toFile()
                    selectedFile = editor.toFile()
                } else if (operatingSystem == OperatingSystem.MAC) {
                    currentDirectory = File("/Applications")
                }
            }
        if (chooser.showOpenDialog(owner) != SystemFileChooser.APPROVE_OPTION) return
        val path =
            chooser.selectedFile
                ?.toPath()
                ?.toAbsolutePath()
                ?.normalize() ?: return
        if (isEditor(path)) {
            preferences.put(EDITOR_PATH, path.toString())
        } else {
            JOptionPane.showMessageDialog(
                owner,
                "Choose an executable application.",
                "Transcript Editor",
                JOptionPane.ERROR_MESSAGE,
            )
        }
    }

    private fun configuredEditor(): Path? = preferences.get(EDITOR_PATH, null)?.let(Path::of)

    private fun isEditor(path: Path): Boolean =
        when {
            isMacApplication(path) -> Files.isDirectory(path)
            operatingSystem == OperatingSystem.WINDOWS ->
                Files.isRegularFile(path) && path.fileName.toString().endsWith(".exe", ignoreCase = true)
            else -> Files.isRegularFile(path) && Files.isExecutable(path)
        }

    private fun isMacApplication(path: Path): Boolean =
        operatingSystem == OperatingSystem.MAC && path.fileName.toString().endsWith(".app", ignoreCase = true)
}
