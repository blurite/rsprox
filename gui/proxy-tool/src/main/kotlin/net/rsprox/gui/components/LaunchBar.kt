package net.rsprox.gui.components

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.extras.components.FlatComboBox
import com.formdev.flatlaf.util.SystemFileChooser
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.App
import net.rsprox.gui.AppIcons
import net.rsprox.gui.auth.JagexAuthenticator
import net.rsprox.gui.sessions.SessionType
import net.rsprox.gui.sessions.SessionsPanel
import net.rsprox.gui.util.showFocusForKeyboardNavigation
import net.rsprox.proxy.target.ProxyTargetConfig
import net.rsprox.proxy.target.ProxyTargetImportResult
import net.rsprox.proxy.util.OperatingSystem
import net.rsprox.shared.account.JagexAccount.CharacterLoadFailure
import net.rsprox.shared.account.JagexCharacter
import java.awt.Component
import java.awt.Dimension
import java.awt.EventQueue
import java.awt.event.FocusAdapter
import java.awt.event.FocusEvent
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent
import java.net.MalformedURLException
import java.net.URL
import java.util.function.Predicate
import javax.swing.BoxLayout
import javax.swing.DefaultComboBoxModel
import javax.swing.DefaultListCellRenderer
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JList
import javax.swing.JMenuItem
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JToggleButton
import javax.swing.MenuElement
import javax.swing.MenuSelectionManager
import javax.swing.ScrollPaneConstants
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.event.PopupMenuEvent
import javax.swing.event.PopupMenuListener
import javax.swing.plaf.basic.BasicComboPopup
import javax.swing.plaf.basic.DefaultMenuLayout

public data class Character(
    val name: String,
)

public class LaunchBar(
    private val sessionsPanel: SessionsPanel,
) : JPanel() {
    private val sessionTypes =
        SessionType.entries
            .filter { type ->
                // Custom java is not yet offered
                if (type == SessionType.Java) {
                    return@filter false
                }
                // Mac native patcher is too fragile, so just disable the button on MacOS.
                if (App.service.operatingSystem == OperatingSystem.MAC && type == SessionType.Native) {
                    return@filter false
                }
                return@filter true
            }.toTypedArray()

    private val jagexAuthenticator = JagexAuthenticator()
    private val sessionTypesModel = DefaultComboBoxModel(sessionTypes)
    private val charactersModel = DefaultComboBoxModel<JagexCharacter>()
    private val characterDropdown =
        FlatComboBox<JagexCharacter>().apply {
            model = charactersModel
            renderer = JagexCharacterCellRenderer()
            configureComboBox()
        }
    private val accountStatus =
        JLabel().apply {
            foreground = UIManager.getColor("Button.focusedBorderColor")
            isVisible = false
        }
    private val addAccountButton =
        FlatButton().apply {
            text = "Add Jagex account…"
            horizontalAlignment = SwingConstants.LEFT
            addActionListener { showManageLinkedAccounts(startSignIn = !accountStatus.isVisible) }
        }
    private val manageAccountsButton =
        FlatButton().apply {
            text = "Manage accounts…"
            buttonType = FlatButton.ButtonType.toolBarButton
            isRequestFocusEnabled = false
            showFocusForKeyboardNavigation()
            accessibleContext.accessibleName = "Manage Jagex Accounts"
            putClientProperty(
                FlatClientProperties.STYLE,
                "foreground: \$Button.focusedBorderColor; toolbar.spacingInsets: 0,0,0,0; toolbar.margin: 0,5,0,5",
            )
            addActionListener { showManageLinkedAccounts() }
        }
    private val passwordLoginDropdown =
        FlatComboBox<String>().apply {
            model = DefaultComboBoxModel(arrayOf("Username & Password"))
            configureComboBox()
            isEnabled = false
            toolTipText = "Enter your username and password in the game client."
        }
    private val launchButton =
        LaunchSessionButton().apply {
            text = "Launch Session"
            addActionListener { launchConfiguration() }
        }
    private var refreshingCharacters = false
    internal var launchUnavailableReason: String? = null
        private set(value) {
            val previous = field
            field = value
            firePropertyChange("launchUnavailableReason", previous, value)
        }
    private val favouriteCharacterButtons = linkedMapOf<Int, JToggleButton>()
    private val favouriteCharactersPanel =
        JPanel(MigLayout("ins 0, gap 6!, alignx left", "[128!, fill][128!, fill][128!, fill]", "[]")).apply {
            isOpaque = false
        }
    private val favouritesHint =
        JLabel("Use the star to add favourites").apply {
            isEnabled = false
        }
    private val favouriteButton =
        FlatButton().apply {
            icon = AppIcons.Star.derive(18, 18)
            buttonType = FlatButton.ButtonType.square
            putClientProperty(FlatClientProperties.STYLE_CLASS, STYLE_IMPORT_BUTTON)
            addActionListener { toggleFavouriteCharacter() }
        }
    private val rs3BetaToggle =
        JCheckBox("Beta").apply {
            isOpaque = false
            isSelected = App.service.getSelectedRs3Beta()
            toolTipText = "Use the RuneScape 3 beta client and servers"
            addActionListener { App.service.setSelectedRs3Beta(isSelected) }
        }
    private val favouritesRow =
        JPanel(MigLayout("ins 0, gap 12, fillx, hidemode 3", "[fill, grow][]", "[26!, center]")).apply {
            isOpaque = false
            add(favouriteCharactersPanel, "cell 0 0, growx, wmin 0")
            add(favouritesHint, "cell 0 0, aligny center")
            add(rs3BetaToggle, "cell 1 0, alignx right, aligny center")
        }

    public lateinit var clientTypeDropdown: FlatComboBox<SessionType>
        private set

    private val proxyTargetDropdown: FlatComboBox<ProxyTargetConfig>

    init {
        layout =
            MigLayout(
                "ins 0, gapx 12, gapy 8, fillx, hidemode 3",
                "[fill, grow 50][fill, grow 50]",
                "[][][][]",
            )
        isOpaque = false
        val targetConfigs = App.service.proxyTargets
        val targetConfigsModel = DefaultComboBoxModel(targetConfigs.toTypedArray())
        proxyTargetDropdown =
            FlatComboBox<ProxyTargetConfig>().apply {
                model = targetConfigsModel
                renderer = ProxyTargetCellRenderer()
                selectedIndex = App.service.getSelectedProxyTarget()
                configureComboBox()
            }

        proxyTargetDropdown.addActionListener {
            App.service.setSelectedProxyTarget(proxyTargetDropdown.selectedIndex)
            refreshCharacters()
        }

        val importTargetsButton =
            ImportTargetButton().apply {
                toolTipText = "Import Proxy Targets"
                addActionListener { importProxyTargets() }
            }

        characterDropdown.addActionListener {
            if (!refreshingCharacters && usesJagexAccounts()) {
                val character = charactersModel.selectedItem as? JagexCharacter
                App.service.jagexAccountStore.selectedCharacterId = character?.accountId
                refreshFavouriteSelection()
                updateLaunchAvailability()
            }
        }
        characterDropdown.addPopupMenuListener(
            object : PopupMenuListener {
                override fun popupMenuWillBecomeVisible(e: PopupMenuEvent?) {
                    val child = characterDropdown.getAccessibleContext().getAccessibleChild(0)
                    if (child is BasicComboPopup) {
                        child.removeAll()
                        App.service.jagexAccountStore.accounts.forEach { account ->
                            if (account.characters.isEmpty()) return@forEach
                            if (child.subElements.size > 0) {
                                child.addSeparator()
                            }
                            account.characters.forEach { character ->
                                child.add(
                                    JMenuItem(character.safeDisplayName).apply {
                                        addActionListener {
                                            characterDropdown.selectedItem = character
                                        }
                                    },
                                )
                            }
                        }
                        sizeAccountPopup(characterDropdown, child)
                    }
                }

                override fun popupMenuWillBecomeInvisible(e: PopupMenuEvent?) {
                }

                override fun popupMenuCanceled(e: PopupMenuEvent?) {
                }
            },
        )

        clientTypeDropdown =
            FlatComboBox<SessionType>().apply {
                model = sessionTypesModel
                renderer = SessionTypeCellRenderer()
                selectedIndex = App.service.getSelectedClient()
                configureComboBox()
            }

        val proxyTargetLabel = createFieldLabel("Proxy Target")

        fun updateProxyTargetRowState() {
            val isRs3 = (clientTypeDropdown.selectedItem as? SessionType)?.isRs3 == true
            rs3BetaToggle.isVisible = isRs3
            val disabledReason =
                if (isRs3) "Proxy target selection is currently only supported for Old School RuneScape." else null
            proxyTargetLabel.isEnabled = !isRs3
            proxyTargetDropdown.isEnabled = !isRs3
            proxyTargetDropdown.renderer = ProxyTargetCellRenderer(if (isRs3) "RuneScape 3" else null)
            importTargetsButton.isEnabled = !isRs3
            proxyTargetLabel.toolTipText = disabledReason
            proxyTargetDropdown.toolTipText = disabledReason
            importTargetsButton.toolTipText = disabledReason ?: "Import Proxy Targets"
            revalidate()
            repaint()
        }

        clientTypeDropdown.addActionListener {
            App.service.setSelectedClient(clientTypeDropdown.selectedIndex)
            updateProxyTargetRowState()
            refreshCharacters()
        }

        add(
            JPanel(MigLayout("ins 0, gapx 8, fillx, hidemode 3", "[grow][]", "[]")).apply {
                isOpaque = false
                add(createFieldLabel("Account"))
                add(manageAccountsButton)
            },
        )
        add(createFieldLabel("Client Type"), "aligny center, wrap")
        add(
            JPanel(MigLayout("ins 0, gap 5, fillx, hidemode 3", "[fill, grow][]", "[$CONTROL_HEIGHT!, center]")).apply {
                isOpaque = false
                add(characterDropdown, "cell 0 0, growx, wmin 0, h $CONTROL_HEIGHT!")
                add(addAccountButton, "cell 0 0, growx, wmin 0, h $CONTROL_HEIGHT!")
                add(passwordLoginDropdown, "cell 0 0, growx, wmin 0, h $CONTROL_HEIGHT!")
                add(favouriteButton, "cell 1 0, w $CONTROL_HEIGHT!, h $CONTROL_HEIGHT!")
            },
            "growx, wmin 0, h $CONTROL_HEIGHT!, aligny center",
        )
        add(clientTypeDropdown, "growx, h $CONTROL_HEIGHT!, aligny center, wrap")
        add(accountStatus, "spanx 2, growx, wrap")
        add(favouritesRow, "spanx 2, growx, h 26!, wrap")
        add(proxyTargetLabel, "spanx 2, growx, gaptop 4, wrap")
        add(proxyTargetDropdown, "growx, h $CONTROL_HEIGHT!, spanx 2, split 2")
        add(importTargetsButton, "w $CONTROL_HEIGHT!, h $CONTROL_HEIGHT!, wrap")
        add(launchButton, "spanx 2, growx, h 34!, gaptop 8")

        updateProxyTargetRowState()
        refreshCharacters()
    }

    private fun usesJagexAccounts(
        sessionType: SessionType? = sessionTypesModel.selectedItem as? SessionType,
        proxyTarget: ProxyTargetConfig = App.service.currentProxyTarget,
    ): Boolean = sessionType?.isRs3 == true || proxyTarget.supportsJagexAccounts

    public fun refreshCharacters() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater { refreshCharacters() }
            return
        }
        val usesJagexAccounts = usesJagexAccounts()
        val store = App.service.jagexAccountStore
        val accounts = if (usesJagexAccounts) store.accounts else emptyList()
        val characters = accounts.flatMap { it.characters }
        val loadFailures = accounts.mapNotNull { it.characterLoadFailure }.toSet()
        accountStatus.text =
            when {
                loadFailures.size > 1 -> "Some saved Jagex accounts need attention."
                CharacterLoadFailure.SIGN_IN_REQUIRED in loadFailures -> "Sign in again to load your Jagex characters."
                CharacterLoadFailure.UNAVAILABLE in loadFailures ->
                    "Couldn't load characters from a saved Jagex account."
                else -> ""
            }
        accountStatus.isVisible = loadFailures.isNotEmpty()
        val selected = characters.find { it.accountId == store.selectedCharacterId } ?: characters.singleOrNull()
        refreshingCharacters = true
        try {
            charactersModel.removeAllElements()
            characters.forEach(charactersModel::addElement)
            charactersModel.selectedItem = selected
        } finally {
            refreshingCharacters = false
        }
        if (selected != null && selected.accountId != store.selectedCharacterId) {
            store.selectedCharacterId = selected.accountId
        }
        characterDropdown.isVisible = usesJagexAccounts && characters.isNotEmpty()
        favouriteButton.isVisible = characterDropdown.isVisible
        addAccountButton.isVisible = usesJagexAccounts && characters.isEmpty()
        val reviewAccounts = addAccountButton.isVisible && accountStatus.isVisible
        addAccountButton.text = if (reviewAccounts) "Review Jagex accounts…" else "Add Jagex account…"
        manageAccountsButton.isVisible = usesJagexAccounts && !reviewAccounts
        passwordLoginDropdown.isVisible = !usesJagexAccounts
        refreshFavouriteCharacters()
        updateLaunchAvailability()
    }

    private fun updateLaunchAvailability() {
        launchUnavailableReason =
            when {
                !usesJagexAccounts() || charactersModel.selectedItem != null -> null
                charactersModel.size == 0 -> accountStatus.text.ifEmpty { "Add a Jagex account to launch." }
                else -> "Select a Jagex character to launch."
            }
        launchButton.isEnabled = launchUnavailableReason == null
        launchButton.toolTipText = launchUnavailableReason ?: "Launch Session"
    }

    private fun refreshFavouriteSelection() {
        val favourites = App.service.getFavouriteCharacterIds()
        val selected = charactersModel.selectedItem as? JagexCharacter
        val isFavourite = selected?.accountId in favourites
        favouriteButton.icon = (if (isFavourite) AppIcons.StarFilled else AppIcons.Star).derive(18, 18)
        favouriteButton.isEnabled = selected != null
        favouriteButton.toolTipText = if (isFavourite) "Remove from favourites" else "Add to favourites"
        favouriteButton.accessibleContext.accessibleName = favouriteButton.toolTipText
        for ((id, button) in favouriteCharacterButtons) {
            button.isSelected = selected?.accountId == id
        }
    }

    private fun refreshFavouriteCharacters() {
        val favourites = App.service.getFavouriteCharacterIds()
        val characters = (0 until charactersModel.size).map(charactersModel::getElementAt).associateBy { it.accountId }
        favouriteCharactersPanel.removeAll()
        favouriteCharacterButtons.clear()
        for (id in favourites) {
            val character = characters[id] ?: continue
            favouriteCharactersPanel.add(
                JToggleButton(character.safeDisplayName).apply {
                    icon = AppIcons.StarFilled.derive(12, 12)
                    iconTextGap = 4
                    favouriteCharacterButtons[id] = this
                    toolTipText = character.safeDisplayName
                    putClientProperty(FlatClientProperties.STYLE_CLASS, "rsproxFavourite")
                    addActionListener {
                        charactersModel.selectedItem = character
                    }
                },
                "growx, wmin 0, h 26!",
            )
        }
        favouriteCharactersPanel.isVisible = favouriteCharactersPanel.componentCount > 0
        favouritesHint.isVisible = charactersModel.size > 0 && !favouriteCharactersPanel.isVisible
        favouritesRow.isVisible = charactersModel.size > 0 || rs3BetaToggle.isVisible
        refreshFavouriteSelection()
        revalidate()
        repaint()
    }

    private fun toggleFavouriteCharacter() {
        val character = charactersModel.selectedItem as? JagexCharacter ?: return
        val favourites = App.service.getFavouriteCharacterIds().toMutableList()
        if (!favourites.remove(character.accountId)) {
            if (favourites.size < 3) {
                favourites += character.accountId
            } else {
                val characters =
                    App.service.jagexAccountStore.accounts
                        .flatMap { it.characters }
                        .associateBy { it.accountId }
                val options =
                    favourites.map { characters[it]?.safeDisplayName ?: "Unavailable character ($it)" } + "Cancel"
                val choice =
                    JOptionPane.showOptionDialog(
                        this,
                        "Choose a favourite to replace with ${character.safeDisplayName}.",
                        "Replace Favourite",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options.toTypedArray(),
                        options.last(),
                    )
                if (choice !in favourites.indices) return
                favourites[choice] = character.accountId
            }
        }
        App.service.setFavouriteCharacterIds(favourites)
        refreshFavouriteCharacters()
    }

    public fun launchConfiguration() {
        val sessionType = sessionTypesModel.selectedItem as? SessionType ?: return
        val proxyTarget = App.service.currentProxyTarget
        val character =
            if (usesJagexAccounts(sessionType, proxyTarget)) {
                charactersModel.selectedItem as? JagexCharacter ?: return
            } else {
                null
            }
        sessionsPanel.createSession(
            sessionType,
            character,
            rs3Beta = sessionType.isRs3 && rs3BetaToggle.isSelected,
            proxyTarget = proxyTarget,
        )
    }

    internal fun reloadProxyTargets() {
        val previousIndex = proxyTargetDropdown.selectedIndex
        val previousTarget = proxyTargetDropdown.selectedItem as? ProxyTargetConfig
        App.service.reloadProxyTargets()
        val targets = App.service.proxyTargets
        val selectedIndex =
            if (previousIndex > 0) {
                targets
                    .indexOfFirst {
                        it.id != 0 &&
                            it.name.equals(
                                previousTarget?.name,
                                ignoreCase = true,
                            )
                    }.coerceAtLeast(0)
            } else {
                0
            }
        if (previousIndex != selectedIndex) {
            App.service.setSelectedProxyTarget(selectedIndex)
        }
        proxyTargetDropdown.model =
            DefaultComboBoxModel(targets.toTypedArray()).apply {
                selectedItem = targets[selectedIndex]
            }
        refreshCharacters()
    }

    private fun importProxyTargets() {
        val options = arrayOf("From File...", "From URL...")
        val choice =
            JOptionPane.showOptionDialog(
                this,
                "How would you like to import proxy targets?",
                "Import Proxy Targets",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options.first(),
            )

        when (choice) {
            0 -> importProxyTargetsFromFile()
            1 -> importProxyTargetsFromUrl()
        }
    }

    private fun importProxyTargetsFromFile() {
        val chooser = SystemFileChooser()
        chooser.fileSelectionMode = SystemFileChooser.FILES_ONLY
        val result = chooser.showOpenDialog(this)
        if (result != SystemFileChooser.APPROVE_OPTION) {
            return
        }

        val selectedFile = chooser.selectedFile ?: return
        attemptImport { App.service.importProxyTargets(selectedFile.toPath()) }
    }

    private fun importProxyTargetsFromUrl() {
        val input =
            JOptionPane.showInputDialog(
                this,
                "Enter the URL of a proxy target YAML file:",
                "Import Proxy Targets",
                JOptionPane.QUESTION_MESSAGE,
            ) ?: return

        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return
        }

        try {
            val url = URL(trimmed)
            attemptImport { App.service.importProxyTargets(url) }
        } catch (malformed: MalformedURLException) {
            JOptionPane.showMessageDialog(
                this,
                malformed.message ?: "The provided URL is invalid.",
                "Import Failed",
                JOptionPane.ERROR_MESSAGE,
            )
        }
    }

    private fun attemptImport(action: () -> ProxyTargetImportResult) {
        try {
            val importResult = action()
            showImportSummary(importResult)
        } catch (iae: IllegalArgumentException) {
            JOptionPane.showMessageDialog(
                this,
                iae.message ?: "Unable to import proxy targets.",
                "Import Failed",
                JOptionPane.ERROR_MESSAGE,
            )
        } catch (t: Throwable) {
            JOptionPane.showMessageDialog(
                this,
                t.message ?: "Unable to import proxy targets.",
                "Import Failed",
                JOptionPane.ERROR_MESSAGE,
            )
        }
    }

    private fun showImportSummary(result: ProxyTargetImportResult) {
        val summaryParts = mutableListOf<String>()
        if (result.addedCount > 0) {
            summaryParts +=
                if (result.addedCount == 1) "1 new target added" else "${result.addedCount} new targets added"
        }
        if (result.replacedCount > 0) {
            summaryParts +=
                if (result.replacedCount == 1) "1 target updated" else "${result.replacedCount} targets updated"
        }
        if (summaryParts.isEmpty()) {
            summaryParts += "No targets were imported."
        }

        val message = StringBuilder(summaryParts.joinToString(separator = "\n"))
        if (result.skippedTargets.isNotEmpty()) {
            message.append('\n')
            message.append('\n')
            message.append("Skipped entries: ")
            message.append(result.skippedTargets.joinToString())
        }
        message.append('\n')
        message.append('\n')
        message.append("Targets file: ")
        message.append(result.destination)
        message.append('\n')
        message.append("Restart RSProx to use the updated targets.")

        val messageType =
            if (result.skippedTargets.isEmpty()) {
                JOptionPane.INFORMATION_MESSAGE
            } else {
                JOptionPane.WARNING_MESSAGE
            }

        JOptionPane.showMessageDialog(
            this,
            message.toString(),
            "Proxy Targets Import",
            messageType,
        )
    }

    private fun showManageLinkedAccounts(startSignIn: Boolean = false) {
        val dialog = ManageLinkedAccountsDialog(jagexAuthenticator, this, sessionsPanel)
        if (startSignIn) dialog.showForAddingAccount() else dialog.isVisible = true
    }

    private class ProxyTargetCellRenderer(
        private val displayNameOverride: String? = null,
    ) : DefaultListCellRenderer() {
        override fun getListCellRendererComponent(
            list: JList<*>?,
            value: Any?,
            index: Int,
            isSelected: Boolean,
            cellHasFocus: Boolean,
        ) = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus).apply {
            if (displayNameOverride != null) {
                text = displayNameOverride
            } else if (value is ProxyTargetConfig) {
                text =
                    if (value.revision != null && value.revision != "latest_supported") {
                        "${value.name} (${value.revision})"
                    } else {
                        value.name
                    }
            }
        }
    }

    private class JagexCharacterCellRenderer : DefaultListCellRenderer() {
        override fun getListCellRendererComponent(
            list: JList<*>?,
            value: Any?,
            index: Int,
            isSelected: Boolean,
            cellHasFocus: Boolean,
        ) = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus).apply {
            text = (value as? JagexCharacter)?.safeDisplayName ?: "Select a character…"
        }
    }

    private class LaunchSessionButton : FlatButton() {
        override fun updateUI() {
            super.updateUI()
            applyLaunchButtonStyle(this)
        }
    }

    private class ImportTargetButton : FlatButton() {
        override fun updateUI() {
            super.updateUI()
            applyImportButtonStyle(this)
        }
    }

    private interface PassiveMenuElement : MenuElement {
        override fun processMouseEvent(
            event: MouseEvent,
            path: Array<out MenuElement>,
            manager: MenuSelectionManager,
        ) = Unit

        override fun processKeyEvent(
            event: KeyEvent,
            path: Array<out MenuElement>,
            manager: MenuSelectionManager,
        ) = Unit

        override fun menuSelectionChanged(isIncluded: Boolean) = Unit
    }

    private class ScrollableMenuPanel :
        JPanel(),
        PassiveMenuElement {
        init {
            layout = DefaultMenuLayout(this, BoxLayout.Y_AXIS)
            isOpaque = false
        }

        override fun getSubElements(): Array<MenuElement> = components.filterIsInstance<MenuElement>().toTypedArray()

        override fun getComponent(): Component = this
    }

    private class MenuScrollPane(
        private val menuPanel: ScrollableMenuPanel,
    ) : JScrollPane(menuPanel),
        PassiveMenuElement {
        init {
            border = null
            viewportBorder = null
            isOpaque = false
            viewport.isOpaque = false
            horizontalScrollBarPolicy = ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
            verticalScrollBarPolicy = ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS
        }

        override fun getSubElements(): Array<MenuElement> = arrayOf(menuPanel)

        override fun getComponent(): Component = this
    }

    private companion object {
        private const val CONTROL_HEIGHT = 30

        private fun createFieldLabel(text: String): JLabel {
            return JLabel(text)
        }

        private fun <T> FlatComboBox<T>.configureComboBox() {
            minimumWidth = 120
            maximumRowCount = 12
            putClientProperty(FlatClientProperties.STYLE_CLASS, STYLE_LAUNCH_COMBO)

            var showFocus = true
            var openedWithMouse = false
            putClientProperty(
                FlatClientProperties.COMPONENT_FOCUS_OWNER,
                Predicate<JComponent> {
                    showFocus &&
                        it.hasFocus()
                },
            )
            addPopupMenuListener(
                object : PopupMenuListener {
                    override fun popupMenuWillBecomeVisible(event: PopupMenuEvent) {
                        openedWithMouse = EventQueue.getCurrentEvent() is MouseEvent
                        showFocus = true
                        repaint()
                    }

                    override fun popupMenuWillBecomeInvisible(event: PopupMenuEvent) {
                        if (openedWithMouse || EventQueue.getCurrentEvent() is MouseEvent) {
                            showFocus = false
                            repaint()
                        }
                    }

                    override fun popupMenuCanceled(event: PopupMenuEvent) = Unit
                },
            )
            addFocusListener(
                object : FocusAdapter() {
                    override fun focusGained(event: FocusEvent) {
                        when (event.cause) {
                            FocusEvent.Cause.TRAVERSAL,
                            FocusEvent.Cause.TRAVERSAL_FORWARD,
                            FocusEvent.Cause.TRAVERSAL_BACKWARD,
                            -> {
                                showFocus = true
                                repaint()
                            }
                            else -> Unit
                        }
                    }
                },
            )
        }

        private fun sizeAccountPopup(
            comboBox: FlatComboBox<JagexCharacter>,
            popup: BasicComboPopup,
        ) {
            popup.preferredSize = null
            popup.minimumSize = null
            val components = popup.components
            if (components.count { it is JMenuItem } > comboBox.maximumRowCount) {
                val lastVisibleIndex =
                    components
                        .withIndex()
                        .filter { it.value is JMenuItem }
                        .elementAt(comboBox.maximumRowCount - 1)
                        .index
                val visibleHeight = components.take(lastVisibleIndex + 1).sumOf { it.preferredSize.height }
                popup.removeAll()

                val menuPanel =
                    ScrollableMenuPanel().apply {
                        components.forEach { add(it) }
                    }
                val scrollPane =
                    MenuScrollPane(menuPanel).apply {
                        val menuSize = menuPanel.preferredSize
                        preferredSize =
                            Dimension(
                                menuSize.width + verticalScrollBar.preferredSize.width,
                                visibleHeight,
                            )
                        verticalScrollBar.unitIncrement =
                            components
                                .filterIsInstance<JMenuItem>()
                                .first()
                                .preferredSize.height
                    }
                popup.add(scrollPane)
                SwingUtilities.invokeLater {
                    if (popup.isVisible) {
                        MenuSelectionManager.defaultManager().setSelectedPath(
                            arrayOf<MenuElement>(popup, scrollPane, menuPanel),
                        )
                    }
                }
            }

            val preferred = popup.preferredSize
            val width = maxOf(comboBox.width, preferred.width)
            popup.preferredSize = Dimension(width, preferred.height)
            popup.minimumSize = Dimension(comboBox.width, preferred.height)
            popup.setPopupSize(width, preferred.height)
        }

        private fun applyLaunchButtonStyle(button: FlatButton) {
            button.icon = null
            button.buttonType = FlatButton.ButtonType.square
            button.isContentAreaFilled = true
            button.putClientProperty(FlatClientProperties.STYLE_CLASS, STYLE_LAUNCH_BUTTON)
        }

        private fun applyImportButtonStyle(button: FlatButton) {
            button.text = null
            button.icon = AppIcons.Add
            button.horizontalAlignment = SwingConstants.CENTER
            button.verticalAlignment = SwingConstants.CENTER
            button.horizontalTextPosition = SwingConstants.CENTER
            button.verticalTextPosition = SwingConstants.CENTER
            button.iconTextGap = 0
            button.buttonType = FlatButton.ButtonType.square
            button.isContentAreaFilled = true
            button.preferredSize = Dimension(CONTROL_HEIGHT, CONTROL_HEIGHT)
            button.minimumSize = Dimension(CONTROL_HEIGHT, CONTROL_HEIGHT)
            button.putClientProperty(FlatClientProperties.STYLE_CLASS, STYLE_IMPORT_BUTTON)
        }

        private const val STYLE_LAUNCH_BUTTON = "rsproxLaunch"
        private const val STYLE_IMPORT_BUTTON = "rsproxTargetImport"
        private const val STYLE_LAUNCH_COMBO = "rsproxLaunch"
    }
}
