package net.rsprox.gui.components

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.FlatSVGIcon
import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.ui.FlatLineBorder
import com.formdev.flatlaf.util.ColorFunctions
import com.formdev.flatlaf.util.SystemFileChooser
import com.formdev.flatlaf.util.UIScale
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.App
import net.rsprox.gui.AppIcons
import net.rsprox.gui.auth.EmbeddedJagexSignIn
import net.rsprox.gui.auth.JagexAuthenticator
import net.rsprox.gui.sessions.SessionsPanel
import net.rsprox.shared.account.JagexAccount
import net.rsprox.shared.account.JagexAccount.CharacterLoadFailure
import net.rsprox.shared.account.JagexAccountStore.ImportFailure
import org.jdesktop.swingx.JXBusyLabel
import org.jdesktop.swingx.JXPanel
import java.awt.CardLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Font
import java.awt.Insets
import java.awt.event.KeyEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.io.File
import java.net.BindException
import java.nio.file.FileAlreadyExistsException
import java.util.concurrent.CancellationException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import javax.swing.BorderFactory
import javax.swing.JButton
import javax.swing.JComboBox
import javax.swing.JComponent
import javax.swing.JDialog
import javax.swing.JLabel
import javax.swing.JMenuItem
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JPopupMenu
import javax.swing.JScrollPane
import javax.swing.JSeparator
import javax.swing.JTextArea
import javax.swing.KeyStroke
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import javax.swing.UIManager

public class ManageLinkedAccountsDialog(
    private val jagexAuthenticator: JagexAuthenticator,
    private val launchBar: LaunchBar,
    sessionsPanel: SessionsPanel,
) : JDialog(SwingUtilities.getWindowAncestor(sessionsPanel), "Jagex Accounts", ModalityType.APPLICATION_MODAL) {
    private val store = App.service.jagexAccountStore
    private val listBackground =
        ColorFunctions.mix(
            UIManager.getColor("Panel.background"),
            UIManager.getColor("Label.foreground"),
            0.96f,
        )
    private val rows =
        JXPanel().apply {
            layout = MigLayout("insets 0, gap 0, fillx, wrap 1", "[grow, fill]", "[]")
            background = listBackground
            setScrollableTracksViewportWidth(true)
            setScrollableTracksViewportHeight(false)
        }
    private val rowActions = mutableListOf<JButton>()
    private val accountPages = JPanel(CardLayout())
    private var browserRequest: CompletableFuture<String>? = null
    private val addAccent = UIManager.getColor("Button.focusedBorderColor")
    private val addForeground = if (ColorFunctions.luma(addAccent) >= 0.22f) Color(0x171717) else Color.WHITE
    private val addButtonStyle =
        mapOf(
            "toolbar.spacingInsets" to Insets(0, 0, 0, 0),
            "toolbar.hoverBackground" to ColorFunctions.tint(addAccent, 0.12f),
            "toolbar.pressedBackground" to ColorFunctions.shade(addAccent, 0.12f),
            "toolbar.focusColor" to addForeground,
        )
    private val addButton =
        FlatButton().apply {
            text = "Add account"
            foreground = addForeground
            buttonType = FlatButton.ButtonType.toolBarButton
            toolTipText = "Add a Jagex account in RSProx"
            putClientProperty(FlatClientProperties.STYLE, addButtonStyle + ("toolbar.margin" to Insets(0, 10, 0, 10)))
            addActionListener { addAccount(SignInMethod.EMBEDDED) }
        }
    private val addOptionsButton =
        FlatButton().apply {
            icon = AppIcons.Expand.derive(14, 14).setColorFilter(FlatSVGIcon.ColorFilter { _ -> addForeground })
            buttonType = FlatButton.ButtonType.toolBarButton
            toolTipText = "Other sign-in options"
            getAccessibleContext().accessibleName = toolTipText
            putClientProperty(FlatClientProperties.STYLE, addButtonStyle + ("toolbar.margin" to Insets(0, 0, 0, 0)))
            addActionListener { showAddOptions() }
        }
    private val addControls =
        JPanel(MigLayout("insets 0, gap 0, novisualpadding", "[][][]", "[]")).apply {
            background = addAccent
            border = FlatLineBorder(Insets(1, 1, 1, 1), UIManager.getColor("Separator.foreground"), 1f, 8)
            add(addButton, "h 30!")
            add(JSeparator(SwingConstants.VERTICAL), "w 1!, h 16!")
            add(addOptionsButton, "w 28!, h 30!")
        }
    private val progress =
        JXBusyLabel(UIScale.scale(Dimension(16, 16))).apply {
            busyPainter.baseColor = UIManager.getColor("Separator.foreground")
            busyPainter.highlightColor = UIManager.getColor("Label.foreground")
        }
    private val statusText =
        JTextArea().apply {
            font = UIManager.getFont("Label.font")
            isEditable = false
            isFocusable = false
            isOpaque = false
            lineWrap = true
            wrapStyleWord = true
        }
    private val cancelButton =
        FlatButton().apply {
            text = "Cancel"
            addActionListener { browserRequest?.cancel(false) }
        }

    init {
        defaultCloseOperation = DISPOSE_ON_CLOSE
        contentPane = JPanel(MigLayout("insets 18 20 14 20, fill, wrap 1", "[grow, fill]", "[grow, fill]12[]"))
        val listPadding = UIScale.scale(4)
        accountPages.border =
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Separator.foreground")),
                BorderFactory.createEmptyBorder(listPadding, listPadding, listPadding, listPadding),
            )
        accountPages.background = listBackground
        accountPages.add(
            JPanel(MigLayout("insets 0, fill", "[grow, center]", "[grow, center]")).apply {
                background = listBackground
                add(JLabel("No Jagex accounts added yet"))
            },
            "empty",
        )
        accountPages.add(
            JScrollPane(rows).apply {
                border = null
                viewport.background = listBackground
                horizontalScrollBarPolicy = JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
                verticalScrollBar.unitIncrement = UIScale.scale(16)
            },
            "accounts",
        )
        contentPane.add(accountPages, "w 0:480, h 0:172, grow")
        contentPane.add(
            JPanel(
                MigLayout("insets 0, gapx 8, fillx, hidemode 3, novisualpadding", "[][grow, fill][]12[]", "[]"),
            ).apply {
                add(progress, "cell 0 0")
                // The text should wrap within the space left by the buttons.
                add(statusText, "cell 1 0, w 0:0, growx")
                add(cancelButton, "cell 2 0, h 32!")
                add(addControls, "cell 3 0")
            },
        )

        addWindowListener(
            object : WindowAdapter() {
                override fun windowOpened(event: WindowEvent) {
                    addButton.requestFocusInWindow()
                }
            },
        )
        rootPane.registerKeyboardAction(
            {
                if (cancelButton.isShowing) {
                    browserRequest?.cancel(false)
                } else if (addButton.isEnabled) {
                    dispose()
                }
            },
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW,
        )
        showStatus()
        refreshAccounts()
        pack()
        minimumSize = Dimension(UIScale.scale(435), UIScale.scale(235))
        setLocationRelativeTo(sessionsPanel)
    }

    private fun showAddOptions() {
        JPopupMenu().apply {
            border = FlatLineBorder(Insets(3, 3, 3, 3), UIManager.getColor("Separator.foreground"), 1f, 8)
            add(
                JMenuItem("Add in browser (legacy)…").apply {
                    getAccessibleContext().accessibleDescription = "Opens your default browser. Requires local port 80."
                    addActionListener { addAccount(SignInMethod.BROWSER) }
                },
            )
            add(
                JMenuItem("Import RuneLite credentials…").apply {
                    getAccessibleContext().accessibleDescription = "Choose your RuneLite credentials.properties file."
                    addActionListener { importRuneLiteCredentials() }
                },
            )
            show(addOptionsButton, addOptionsButton.width - preferredSize.width, addOptionsButton.height)
        }
    }

    private fun importRuneLiteCredentials() {
        val chooser =
            SystemFileChooser().apply {
                dialogTitle = "Import RuneLite credentials"
                fileSelectionMode = SystemFileChooser.FILES_ONLY
                val directory = File(System.getProperty("user.home"), ".runelite")
                if (directory.isDirectory) setCurrentDirectory(directory)
            }
        if (chooser.showOpenDialog(this) != SystemFileChooser.APPROVE_OPTION) return
        val path = chooser.selectedFile?.toPath() ?: return

        setWorking(true)
        showStatus("Importing RuneLite credentials…", working = true)
        CompletableFuture
            .runAsync { store.importRuneLiteCredentials(path) }
            .whenComplete { _, failure ->
                SwingUtilities.invokeLater {
                    setWorking(false)
                    val cause = (failure as? CompletionException)?.cause ?: failure
                    if (cause == null) {
                        refreshAccounts()
                        launchBar.refreshCharacters()
                        showStatus()
                    } else {
                        showStatus((cause as? ImportFailure)?.message ?: "Unable to import RuneLite credentials.")
                    }
                }
            }
    }

    internal fun showForAddingAccount() {
        SwingUtilities.invokeLater {
            if (isShowing) addAccount(SignInMethod.EMBEDDED)
        }
        isVisible = true
    }

    private fun addAccount(method: SignInMethod) {
        if (!addButton.isEnabled) return

        setWorking(true)
        showStatus(
            if (method == SignInMethod.BROWSER) "Finish in browser." else "Waiting for Jagex sign-in…",
            working = true,
            cancellable = method == SignInMethod.BROWSER,
        )
        val account =
            try {
                when (method) {
                    SignInMethod.EMBEDDED ->
                        CompletableFuture.supplyAsync {
                            jagexAuthenticator.requestEmbeddedOAuth2()?.let { JagexAccount(it) }
                        }
                    SignInMethod.BROWSER ->
                        jagexAuthenticator.requestOAuth2().also { browserRequest = it }.thenApply { JagexAccount(it) }
                }
            } catch (failure: Exception) {
                finishAddingAccount(method, null, failure)
                return
            }
        account
            .thenApplyAsync { linked ->
                if (linked != null) {
                    SwingUtilities.invokeLater { showStatus("Adding account…", working = true) }
                    store.add(linked)
                }
                linked
            }.whenComplete { linked, failure ->
                SwingUtilities.invokeLater { finishAddingAccount(method, linked, failure) }
            }
    }

    private fun finishAddingAccount(
        method: SignInMethod,
        linked: JagexAccount?,
        failure: Throwable?,
    ) {
        browserRequest = null
        setWorking(false)
        val cause = (failure as? CompletionException)?.cause ?: failure
        when {
            linked != null -> {
                refreshAccounts()
                launchBar.refreshCharacters()
                showStatus()
            }
            cause == null || cause is CancellationException -> showStatus()
            cause is BindException ->
                showStatus("Port 80 is unavailable. Use Add account to sign in here.")
            cause is EmbeddedJagexSignIn.StartupFailure ->
                showStatus(cause.message)
            method == SignInMethod.EMBEDDED ->
                showStatus("Unable to add the account. Try again or use the browser option.")
            else ->
                showStatus("Unable to add the account in your browser.")
        }
    }

    private fun setWorking(working: Boolean) {
        addButton.isEnabled = !working
        addOptionsButton.isEnabled = !working
        addControls.background = if (working) UIManager.getColor("Button.disabledBackground") else addAccent
        rowActions.forEach { it.isEnabled = !working }
        defaultCloseOperation = if (working) DO_NOTHING_ON_CLOSE else DISPOSE_ON_CLOSE
    }

    private fun showStatus(
        message: String? = null,
        working: Boolean = false,
        cancellable: Boolean = false,
    ) {
        statusText.text = message.orEmpty()
        progress.isVisible = working
        progress.isBusy = working
        cancelButton.isVisible = cancellable
        if (cancellable) cancelButton.requestFocusInWindow()
        statusText.isVisible = message != null
        contentPane.revalidate()
        contentPane.repaint()
    }

    private fun refreshAccounts() {
        rows.removeAll()
        rowActions.clear()
        store.accounts.forEachIndexed { index, account ->
            if (index > 0) rows.add(JSeparator())
            val name =
                if (account.importedCharacterId !=
                    null
                ) {
                    "Imported from RuneLite"
                } else {
                    account.nickname ?: "Jagex account ${index + 1}"
                }
            rows.add(accountRow(account, name))
        }
        (accountPages.layout as CardLayout).show(accountPages, if (store.accounts.isEmpty()) "empty" else "accounts")
        rows.revalidate()
        rows.repaint()
    }

    private fun accountRow(
        account: JagexAccount,
        name: String,
    ): JPanel {
        val loadFailure = account.characterLoadFailure
        val accountDetails =
            when (loadFailure) {
                CharacterLoadFailure.SIGN_IN_REQUIRED ->
                    if (account.importedCharacterId != null) {
                        "This session is unavailable. Import a fresh RuneLite credentials file."
                    } else {
                        "Jagex rejected this session. Use Add account to sign in again."
                    }
                CharacterLoadFailure.UNAVAILABLE -> "Couldn't load characters. Restart RSProx to retry."
                null -> {
                    account.characters.joinToString(", ") { it.safeDisplayName }.ifEmpty { "No characters available" }
                }
            }
        val removeButton =
            FlatButton().apply {
                text = "Remove…"
                getAccessibleContext().accessibleName = "Remove $name"
                addActionListener { removeAccount(account, name) }
            }
        rowActions.add(removeButton)
        val actions =
            JPanel(MigLayout("insets 0, gapx 6, novisualpadding", "[][]", "[]")).apply {
                isOpaque = false
                if (account.sessionId != null && account.characters.isNotEmpty()) {
                    val exportButton =
                        FlatButton().apply {
                            text = "Export…"
                            toolTipText = "Export RuneLite credentials"
                            getAccessibleContext().accessibleName = "Export RuneLite credentials for $name"
                            addActionListener { exportRuneLiteCredentials(account) }
                        }
                    rowActions.add(exportButton)
                    add(exportButton, "h 28!")
                }
                add(removeButton, "h 28!")
            }
        return JPanel(
            MigLayout("insets 12 10 12 10, gapy 4, fillx, novisualpadding", "[grow, fill]14[]", "[][]"),
        ).apply {
            isOpaque = false
            add(
                JLabel().apply {
                    putClientProperty("html.disable", true)
                    text = name
                    font = font.deriveFont(Font.BOLD, font.size2D + UIScale.scale(1f))
                },
            )
            add(actions, "spany 2, aligny top, wrap")
            add(
                JTextArea(accountDetails).apply {
                    font = UIManager.getFont("Label.font")
                    if (loadFailure != null) foreground = UIManager.getColor("Button.focusedBorderColor")
                    isEditable = false
                    isFocusable = false
                    isOpaque = false
                    lineWrap = true
                    wrapStyleWord = true
                },
                "w 0:0, growx",
            )
        }
    }

    private fun exportRuneLiteCredentials(account: JagexAccount) {
        val characters = account.characters
        if (characters.isEmpty()) return
        val defaultCharacter =
            JComboBox(characters.map { it.safeDisplayName }.toTypedArray()).apply {
                selectedIndex = characters.indexOfFirst { it.accountId == store.selectedCharacterId }.coerceAtLeast(0)
            }
        val options = arrayOf("Continue", "Cancel")
        val choice =
            JOptionPane.showOptionDialog(
                this,
                JPanel(MigLayout("insets 0, wrap 1", "[grow, fill]", "[]8[][]")).apply {
                    add(JLabel("This file contains an account-wide session in plain text."))
                    add(JLabel("Default character").apply { labelFor = defaultCharacter })
                    add(defaultCharacter)
                },
                "Export RuneLite credentials",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[1],
            )
        if (choice != 0) return
        val character = characters[defaultCharacter.selectedIndex]
        val chooser =
            SystemFileChooser().apply {
                dialogTitle = "Save RuneLite credentials"
                fileSelectionMode = SystemFileChooser.FILES_ONLY
                selectedFile = File("credentials.properties")
            }
        if (chooser.showSaveDialog(this) != SystemFileChooser.APPROVE_OPTION) return
        val path = chooser.selectedFile?.toPath() ?: return

        setWorking(true)
        showStatus("Saving RuneLite credentials…", working = true)
        CompletableFuture
            .runAsync { store.exportRuneLiteCredentials(account, character, path) }
            .whenComplete { _, failure ->
                SwingUtilities.invokeLater {
                    setWorking(false)
                    val cause = (failure as? CompletionException)?.cause ?: failure
                    showStatus(
                        when (cause) {
                            null -> "RuneLite credentials exported."
                            is FileAlreadyExistsException -> "That file already exists. Choose a different filename."
                            else -> "Unable to export RuneLite credentials."
                        },
                    )
                }
            }
    }

    private fun removeAccount(
        account: JagexAccount,
        name: String,
    ) {
        val options = arrayOf("Remove account", "Cancel")
        val choice =
            JOptionPane.showOptionDialog(
                this,
                JLabel().apply {
                    putClientProperty("html.disable", true)
                    text = "Remove $name from RSProx?"
                },
                "Remove Jagex account",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[1],
            )
        if (choice != 0) return
        try {
            store.delete(account)
            refreshAccounts()
            launchBar.refreshCharacters()
            showStatus()
        } catch (_: Exception) {
            showStatus("Unable to remove the Jagex account.")
        }
    }

    private enum class SignInMethod {
        EMBEDDED,
        BROWSER,
    }
}
