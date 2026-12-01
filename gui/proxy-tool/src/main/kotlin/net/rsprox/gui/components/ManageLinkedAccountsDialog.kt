package net.rsprox.gui.components

import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.extras.components.FlatLabel
import net.rsprox.gui.App
import net.rsprox.gui.AppIcons
import net.rsprox.gui.auth.EmbeddedJagexSignIn
import net.rsprox.gui.auth.JagexAuthenticator
import net.rsprox.gui.sessions.SessionsPanel
import net.rsprox.shared.account.JagexAccount
import java.awt.BorderLayout
import java.awt.Component
import java.awt.Dimension
import java.net.BindException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import javax.swing.BorderFactory
import javax.swing.DefaultListCellRenderer
import javax.swing.DefaultListModel
import javax.swing.JDialog
import javax.swing.JLabel
import javax.swing.JList
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JToolBar
import javax.swing.ListSelectionModel
import javax.swing.SwingUtilities
import javax.swing.UIManager

public class ManageLinkedAccountsDialog(
    private val jagexAuthenticator: JagexAuthenticator,
    private val launchBar: LaunchBar,
    sessionsPanel: SessionsPanel,
) : JDialog() {
    private val accountsModel = DefaultListModel<JagexAccount>()
    private val addButton =
        FlatButton().apply {
            icon = AppIcons.Add
            text = "Link new account"
            addActionListener { addNewAccount(useBrowser = false) }
        }

    init {
        title = "Manage Linked Accounts"
        isModal = true
        modalityType = ModalityType.APPLICATION_MODAL
        defaultCloseOperation = DISPOSE_ON_CLOSE
        isResizable = false

        layout = BorderLayout()
        size = Dimension(400, 300)

        val contentPanel =
            JPanel().apply {
                layout = BorderLayout()
                border = BorderFactory.createEmptyBorder(10, 10, 10, 10)
            }
        this.contentPane = contentPanel

        contentPanel.add(
            FlatLabel().apply {
                text = "Linked Accounts:"
                border = BorderFactory.createEmptyBorder(0, 0, 10, 0)
            },
            BorderLayout.NORTH,
        )

        val centerPanel =
            JPanel().apply {
                layout = BorderLayout()
                border = BorderFactory.createLineBorder(UIManager.getColor("Separator.foreground"))
            }
        val linkedAccountsPanel =
            JList<JagexAccount>(accountsModel).apply {
                cellRenderer = JagexAccountCellRenderer()
                selectionMode = ListSelectionModel.SINGLE_SELECTION
                isFocusable = false
                border = null
            }

        val toolBar =
            JToolBar().apply {
                isFloatable = false
                isRollover = true

                border = BorderFactory.createMatteBorder(0, 0, 1, 0, UIManager.getColor("Separator.foreground"))

                val browserButton =
                    FlatButton().apply {
                        text = "Link in browser (port 80)"
                        addActionListener { addNewAccount(useBrowser = true) }
                    }

                val removeButton =
                    FlatButton().apply {
                        icon = AppIcons.Remove
                        toolTipText = "Remove selected account"
                        addActionListener {
                            if (linkedAccountsPanel.selectedValue == null) {
                                return@addActionListener
                            }
                            App.service.jagexAccountStore.delete(linkedAccountsPanel.selectedValue)
                            refreshAccounts()
                        }
                    }

                add(addButton)
                add(browserButton)
                add(removeButton)
            }

        centerPanel.add(toolBar, BorderLayout.NORTH)

        centerPanel.add(
            JScrollPane(linkedAccountsPanel).apply {
                border = null
            },
            BorderLayout.CENTER,
        )

        contentPanel.add(centerPanel, BorderLayout.CENTER)
        setLocationRelativeTo(sessionsPanel)
        refreshAccounts()
    }

    private fun addNewAccount(useBrowser: Boolean) {
        val account =
            if (useBrowser) {
                try {
                    jagexAuthenticator.requestOAuth2().thenApply { JagexAccount(it.code, it.idToken) }
                } catch (_: BindException) {
                    return // The HTTP server already reported the bind error.
                } catch (_: Exception) {
                    showLinkFailure(useBrowser = true)
                    return
                }
            } else {
                addButton.isEnabled = false
                CompletableFuture.supplyAsync {
                    jagexAuthenticator.requestEmbeddedOAuth2()?.let { JagexAccount(it.code, it.idToken) }
                }
            }
        account
            .thenApplyAsync { linked ->
                if (linked != null) App.service.jagexAccountStore.add(linked)
                linked
            }.whenComplete { linked, failure ->
                SwingUtilities.invokeLater {
                    if (!useBrowser) addButton.isEnabled = true
                    if (linked != null) {
                        refreshAccounts()
                    } else if (failure != null && isDisplayable) {
                        showLinkFailure(useBrowser, failure)
                    }
                }
            }
    }

    private fun showLinkFailure(
        useBrowser: Boolean,
        failure: Throwable? = null,
    ) {
        if (useBrowser) {
            JOptionPane.showMessageDialog(this, "Unable to link the Jagex account in your browser.", "Jagex Account", JOptionPane.ERROR_MESSAGE)
            return
        }
        val cause = (failure as? CompletionException)?.cause ?: failure
        val message = (cause as? EmbeddedJagexSignIn.StartupFailure)?.message ?: "Unable to link the Jagex account in the sign-in window."
        val options = arrayOf("Link in browser (port 80)", "Close")
        val choice =
            JOptionPane.showOptionDialog(
                this,
                message,
                "Jagex Account",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.ERROR_MESSAGE,
                null,
                options,
                options[1],
            )
        if (choice == 0) addNewAccount(useBrowser = true)
    }

    private fun refreshAccounts() {
        accountsModel.clear()
        accountsModel.addAll(App.service.jagexAccountStore.accounts)

        launchBar.refreshCharacters()
    }

    private class JagexAccountCellRenderer : DefaultListCellRenderer() {
        override fun getListCellRendererComponent(
            list: JList<*>?,
            value: Any?,
            index: Int,
            isSelected: Boolean,
            cellHasFocus: Boolean,
        ): Component {
            val account = value as JagexAccount
            val label = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus) as JLabel
            if (account.characters.isEmpty()) {
                val text = "No characters linked"
                label.text = text
                label.toolTipText = text
            } else {
                val text = account.characters.joinToString(", ") { it.safeDisplayName }
                label.text = truncateTextWithEllipsis(label, text)
                label.toolTipText = text
            }
            return label
        }

        private fun truncateTextWithEllipsis(
            label: JLabel,
            text: String,
        ): String {
            val fontMetrics = label.getFontMetrics(label.font)
            val availableWidth = 350
            if (fontMetrics.stringWidth(text) <= availableWidth) {
                return text
            }
            var truncatedText = text
            val ellipsis = "..."
            val ellipsisWidth = fontMetrics.stringWidth(ellipsis)
            while (fontMetrics.stringWidth(truncatedText) + ellipsisWidth > availableWidth &&
                truncatedText.isNotEmpty()
            ) {
                truncatedText = truncatedText.dropLast(1)
            }
            return "$truncatedText$ellipsis"
        }
    }
}
