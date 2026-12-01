package net.rsprox.gui.components

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.FlatSVGIcon
import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.ui.FlatLineBorder
import com.formdev.flatlaf.util.ColorFunctions
import com.formdev.flatlaf.util.UIScale
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.App
import net.rsprox.gui.AppIcons
import net.rsprox.gui.auth.AuthHttpServer
import net.rsprox.gui.auth.EmbeddedJagexSignIn
import net.rsprox.gui.auth.JagexAuthenticator
import net.rsprox.gui.sessions.SessionsPanel
import net.rsprox.shared.account.JagexAccount
import org.jdesktop.swingx.JXBusyLabel
import org.jdesktop.swingx.JXPanel
import java.awt.AWTEvent
import java.awt.CardLayout
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.EventQueue
import java.awt.Font
import java.awt.Insets
import java.awt.KeyboardFocusManager
import java.awt.Toolkit
import java.awt.Window
import java.awt.event.AWTEventListener
import java.awt.event.FocusEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.net.BindException
import java.util.concurrent.CancellationException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.function.Predicate
import javax.swing.BorderFactory
import javax.swing.JButton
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
    private val listBackground = ColorFunctions.mix(UIManager.getColor("Panel.background"), UIManager.getColor("Label.foreground"), 0.96f)
    private val rows =
        JXPanel().apply {
            layout = MigLayout("insets 0, gap 0, fillx, wrap 1", "[grow, fill]", "[]")
            background = listBackground
            setScrollableTracksViewportWidth(true)
            setScrollableTracksViewportHeight(false)
        }
    private val removeButtons = mutableListOf<JButton>()
    private val accountPages = JPanel(CardLayout())
    private var browserRequest: CompletableFuture<AuthHttpServer.OAuth2Response>? = null
    private var keyboardFocusVisible = EventQueue.getCurrentEvent() is KeyEvent
    private val keyboardFocusOwner = Predicate<JComponent> { keyboardFocusVisible && it.isEnabled && it.hasFocus() }
    private val focusIndicatorListener = AWTEventListener(::updateFocusIndicator)
    private val addAccent = UIManager.getColor("Button.focusedBorderColor")
    private val addForeground = if (ColorFunctions.luma(addAccent) >= 0.22f) Color(0x171717) else Color.WHITE
    private val addButtonStyle =
        mapOf(
            "toolbar.spacingInsets" to Insets(0, 0, 0, 0),
            "toolbar.hoverBackground" to ColorFunctions.tint(addAccent, 0.12f),
            "toolbar.pressedBackground" to ColorFunctions.shade(addAccent, 0.12f),
            "toolbar.focusColor" to addForeground,
        )
    private val addButton = FlatButton().apply {
        text = "Add account"
        foreground = addForeground
        buttonType = FlatButton.ButtonType.toolBarButton
        toolTipText = "Add a Jagex account in RSProx"
        putClientProperty(FlatClientProperties.STYLE, addButtonStyle + ("toolbar.margin" to Insets(0, 10, 0, 10)))
        addActionListener { addAccount(SignInMethod.EMBEDDED) }
    }
    private val addOptionsButton = FlatButton().apply {
        icon = AppIcons.Expand.derive(14, 14).setColorFilter(FlatSVGIcon.ColorFilter { _ -> addForeground })
        buttonType = FlatButton.ButtonType.toolBarButton
        toolTipText = "Other sign-in options"
        getAccessibleContext().accessibleName = toolTipText
        putClientProperty(FlatClientProperties.STYLE, addButtonStyle + ("toolbar.margin" to Insets(0, 0, 0, 0)))
        addActionListener { showAddOptions() }
    }
    private val addControls = JPanel(MigLayout("insets 0, gap 0, novisualpadding", "[][][]", "[]")).apply {
        background = addAccent
        border = FlatLineBorder(Insets(1, 1, 1, 1), UIManager.getColor("Separator.foreground"), 1f, 8)
        add(addButton, "h 30!")
        add(JSeparator(SwingConstants.VERTICAL), "w 1!, h 16!")
        add(addOptionsButton, "w 28!, h 30!")
    }
    private val progress = JXBusyLabel(UIScale.scale(Dimension(16, 16))).apply {
        busyPainter.baseColor = UIManager.getColor("Separator.foreground")
        busyPainter.highlightColor = UIManager.getColor("Label.foreground")
    }
    private val statusText = JTextArea().apply {
        font = UIManager.getFont("Label.font")
        isEditable = false
        isFocusable = false
        isOpaque = false
        lineWrap = true
        wrapStyleWord = true
    }
    private val cancelButton = FlatButton().apply {
        text = "Cancel"
        addActionListener { browserRequest?.cancel(false) }
    }
    init {
        defaultCloseOperation = DISPOSE_ON_CLOSE
        contentPane = JPanel(MigLayout("insets 18 20 14 20, fill, wrap 1", "[grow, fill]", "[grow, fill]12[]"))
        val listPadding = UIScale.scale(4)
        accountPages.border = BorderFactory.createCompoundBorder(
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
            JPanel(MigLayout("insets 0, gapx 8, fillx, hidemode 3, novisualpadding", "[][grow, fill][]12[]", "[]")).apply {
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
                if (cancelButton.isShowing) browserRequest?.cancel(false)
                else if (addButton.isEnabled) dispose()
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

    override fun addNotify() {
        super.addNotify()
        Toolkit.getDefaultToolkit().addAWTEventListener(focusIndicatorListener, AWTEvent.FOCUS_EVENT_MASK or AWTEvent.MOUSE_EVENT_MASK)
    }

    override fun removeNotify() {
        Toolkit.getDefaultToolkit().removeAWTEventListener(focusIndicatorListener)
        super.removeNotify()
    }

    private fun updateFocusIndicator(event: AWTEvent) {
        if (event.id != MouseEvent.MOUSE_PRESSED && event.id != FocusEvent.FOCUS_GAINED) return
        val component = event.source as? Component ?: return
        val window = (component as? Window) ?: SwingUtilities.getWindowAncestor(component)
        if (generateSequence(window) { it.owner }.none { it === this }) return

        when (event) {
            is MouseEvent -> {
                keyboardFocusVisible = false
                KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner?.repaint()
            }
            is FocusEvent -> {
                when (event.cause) {
                    FocusEvent.Cause.TRAVERSAL,
                    FocusEvent.Cause.TRAVERSAL_FORWARD,
                    FocusEvent.Cause.TRAVERSAL_BACKWARD,
                    FocusEvent.Cause.TRAVERSAL_UP,
                    FocusEvent.Cause.TRAVERSAL_DOWN,
                    -> keyboardFocusVisible = true
                    else -> Unit
                }
                (component as? JComponent)?.putClientProperty(FlatClientProperties.COMPONENT_FOCUS_OWNER, keyboardFocusOwner)
                component.repaint()
            }
        }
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
            show(addOptionsButton, addOptionsButton.width - preferredSize.width, addOptionsButton.height)
        }
    }

    private fun addAccount(method: SignInMethod) {
        if (!addButton.isEnabled) return

        setAddingAccount(true)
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
                            jagexAuthenticator.requestEmbeddedOAuth2()?.let { JagexAccount(it.code, it.idToken) }
                        }
                    SignInMethod.BROWSER ->
                        jagexAuthenticator.requestOAuth2().also { browserRequest = it }.thenApply { JagexAccount(it.code, it.idToken) }
                }
            } catch (failure: Exception) {
                finishAddingAccount(method, null, failure)
                return
            }
        account.thenApplyAsync { linked ->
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
        setAddingAccount(false)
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

    private fun setAddingAccount(adding: Boolean) {
        addButton.isEnabled = !adding
        addOptionsButton.isEnabled = !adding
        addControls.background = if (adding) UIManager.getColor("Button.disabledBackground") else addAccent
        removeButtons.forEach { it.isEnabled = !adding }
        defaultCloseOperation = if (adding) DO_NOTHING_ON_CLOSE else DISPOSE_ON_CLOSE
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
        removeButtons.clear()
        store.accounts.forEachIndexed { index, account ->
            if (index > 0) rows.add(JSeparator())
            val name = jagexAuthenticator.accountNickname(account.idToken) ?: "Jagex account ${index + 1}"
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
        val removeButton =
            FlatButton().apply {
                text = "Remove…"
                getAccessibleContext().accessibleName = "Remove $name"
                addActionListener { removeAccount(account, name) }
            }
        removeButtons.add(removeButton)
        return JPanel(MigLayout("insets 12 10 12 10, gapy 4, fillx, novisualpadding", "[grow, fill]14[]", "[][]")).apply {
            isOpaque = false
            add(
                JLabel().apply {
                    putClientProperty("html.disable", true)
                    text = name
                    font = font.deriveFont(Font.BOLD, font.size2D + UIScale.scale(1f))
                },
            )
            add(removeButton, "spany 2, aligny top, h 28!, wrap")
            add(
                JTextArea(account.characters.joinToString(", ") { it.safeDisplayName }.ifEmpty { "No characters available" }).apply {
                    font = UIManager.getFont("Label.font")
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
