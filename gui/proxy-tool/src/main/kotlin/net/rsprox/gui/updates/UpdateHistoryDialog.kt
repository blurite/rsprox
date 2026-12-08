package net.rsprox.gui.updates

import com.formdev.flatlaf.FlatLaf
import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.extras.components.FlatLabel
import com.formdev.flatlaf.util.UIScale
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.AppIcons
import net.rsprox.gui.AppProperties
import org.jdesktop.swingx.JXBusyLabel
import java.awt.CardLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Font
import java.awt.Window
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.geom.Ellipse2D
import java.io.StringReader
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.swing.BorderFactory
import javax.swing.DefaultListCellRenderer
import javax.swing.DefaultListModel
import javax.swing.JComponent
import javax.swing.JDialog
import javax.swing.JEditorPane
import javax.swing.JList
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSplitPane
import javax.swing.KeyStroke
import javax.swing.ListSelectionModel
import javax.swing.SwingUtilities
import javax.swing.SwingWorker
import javax.swing.UIManager
import javax.swing.text.html.HTML
import javax.swing.text.html.HTMLDocument
import javax.swing.text.html.HTMLEditorKit
import kotlin.math.roundToInt

/** A continuous feed: month navigation scrolls the timeline without hiding other updates. */
internal class UpdateHistoryDialog(
    owner: Window?,
    private val onRead: () -> Unit = {},
) : JDialog(owner, "RSProx update history", ModalityType.MODELESS) {
    private var entries = emptyList<UpdateEntry>()
    private var loading: SwingWorker<PreparedTimeline, Void>? = null
    private var timelineTheme: TimelineTheme? = null
    private val previouslyRead by lazy { UpdateHistory.readEntryRevisions() }
    private var readDuringVisit = false
    private var showReadBoundary = true
    private var unreadDates = emptyList<String>()
    private val monthsModel = DefaultListModel<YearMonth>()
    private var anchors = emptyList<Pair<YearMonth, Int>>()
    private var syncingMonth = false
    private var pendingMonth: YearMonth? = null
    private val months =
        JList(monthsModel).apply {
            selectionMode = ListSelectionModel.SINGLE_SELECTION
            fixedCellHeight = UIScale.scale(40)
            accessibleContext.accessibleName = "Jump to update month"
            cellRenderer =
                object : DefaultListCellRenderer() {
                    override fun getListCellRendererComponent(
                        list: JList<*>?,
                        value: Any?,
                        index: Int,
                        isSelected: Boolean,
                        cellHasFocus: Boolean,
                    ): JComponent {
                        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus)
                        text = (value as YearMonth).format(MONTH_FORMAT)
                        border = BorderFactory.createEmptyBorder(8, 10, 8, 10)
                        return this
                    }
                }
            addListSelectionListener {
                if (!it.valueIsAdjusting && !syncingMonth) selectedValue?.let(::jumpToMonth)
            }
        }
    private val reader =
        JEditorPane().apply {
            isEditable = false
            putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, true)
            font = UIManager.getFont("Label.font").deriveFont(Font.PLAIN)
            foreground = UIManager.getColor("Label.foreground")
            background = UIManager.getColor("Panel.background")
            accessibleContext.accessibleName = "Update timeline, newest first"
            editorKit = HTMLEditorKit()
        }
    private val timelineScroll =
        scroll(reader).apply {
            viewport.addChangeListener { syncVisibleMonth() }
        }
    private val resultCount = FlatLabel()
    private val loadingMessage =
        FlatLabel().apply {
            text = "Loading updates…"
            font = font.deriveFont(font.size2D + 2f)
        }
    private val loadingSpinner =
        JXBusyLabel(UIScale.scale(Dimension(64, 64))).apply {
            delay = 16
            busyPainter.apply {
                points = 96
                trailLength = 64
                val thickness = UIScale.scale(4f)
                val inset = UIScale.scale(5f)
                val diameter = UIScale.scale(54f)
                pointShape = Ellipse2D.Float(0f, 0f, thickness, thickness)
                trajectory = Ellipse2D.Float(inset, inset, diameter, diameter)
            }
            accessibleContext.accessibleName = "Loading update history"
        }
    private val retry =
        FlatButton().apply {
            text = "Retry"
            isVisible = false
            addActionListener { loadTimeline() }
        }
    private val timelineView =
        JPanel(CardLayout()).apply {
            add(
                JPanel(MigLayout("ins 20, gap 12, hidemode 3", "push[center]push", "push[][]push")).apply {
                    add(
                        JPanel(MigLayout("ins 0, gapy 16, wrap 1, hidemode 3", "[center]", "[][]")).apply {
                            isOpaque = false
                            add(loadingSpinner, "alignx center")
                            add(loadingMessage, "alignx center")
                        },
                        "wrap",
                    )
                    add(retry, "alignx center")
                },
                LOADING,
            )
            add(timelineScroll, TIMELINE)
        }

    init {
        defaultCloseOperation = HIDE_ON_CLOSE
        val close =
            FlatButton().apply {
                text = "Close"
                addActionListener { this@UpdateHistoryDialog.isVisible = false }
            }
        val borderColor = UIManager.getColor("Component.borderColor") ?: UIManager.getColor("Button.borderColor")
        val navigation =
            JPanel(MigLayout("ins 0 0 0 12, gap 8, fill, wrap 1", "[grow, fill]", "[][grow, fill]")).apply {
                border = BorderFactory.createMatteBorder(0, 0, 0, UIScale.scale(1), borderColor)
                add(
                    FlatLabel().apply {
                        text = "Months"
                        border = BorderFactory.createEmptyBorder(4, 10, 4, 0)
                    },
                )
                add(scroll(months), "grow")
            }
        contentPane =
            JPanel(MigLayout("ins 20, gap 14, fill, wrap 1", "[grow, fill]", "[][grow, fill][]")).apply {
                add(
                    JPanel(MigLayout("ins 0, gap 6, fillx", "[grow, fill][]", "[][]")).apply {
                        add(
                            FlatLabel().apply {
                                text = "What's new in RSProx"
                                icon = AppIcons.History.derive(24, 24)
                                iconTextGap = UIScale.scale(10)
                                labelType = FlatLabel.LabelType.h2
                            },
                        )
                        add(FlatLabel().apply { text = "v${AppProperties.version}" }, "alignx right, wrap")
                        add(
                            FlatLabel().apply { text = "Follow the latest features, improvements and fixes." },
                            "span 2",
                        )
                    },
                )
                add(
                    JSplitPane(JSplitPane.HORIZONTAL_SPLIT, navigation, timelineView).apply {
                        this.border = BorderFactory.createEmptyBorder()
                        resizeWeight = 0.0
                        dividerLocation = UIScale.scale(180)
                        leftComponent.minimumSize = UIScale.scale(Dimension(150, 100))
                        rightComponent.minimumSize = UIScale.scale(Dimension(300, 100))
                    },
                    "grow",
                )
                add(
                    JPanel(MigLayout("ins 0, fillx", "[grow, fill][]")).apply {
                        add(resultCount)
                        add(close)
                    },
                    "growx",
                )
            }
        rootPane.registerKeyboardAction(
            { isVisible = false },
            KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW,
        )
        minimumSize = UIScale.scale(Dimension(680, 420))
        val preferred = UIScale.scale(Dimension(1_000, 720))
        val screen = graphicsConfiguration?.bounds
        size =
            Dimension(
                minOf(preferred.width, (screen?.width ?: preferred.width) - UIScale.scale(60)),
                minOf(preferred.height, (screen?.height ?: preferred.height) - UIScale.scale(60)),
            )
        setLocationRelativeTo(owner)
        addComponentListener(
            object : ComponentAdapter() {
                override fun componentShown(e: ComponentEvent) {
                    if (readDuringVisit) clearReadBoundary()
                    if (timelineTheme != currentTheme()) loadTimeline() else notifyRead()
                    updateLoadingAnimation()
                }

                override fun componentHidden(e: ComponentEvent) {
                    loadingSpinner.isBusy = false
                }
            },
        )
        loadTimeline()
    }

    override fun dispose() {
        loadingSpinner.isBusy = false
        loading?.cancel(true)
        loading = null
        super.dispose()
    }

    private fun loadTimeline() {
        loading?.cancel(true)
        val theme = currentTheme()
        val includeReadBoundary = showReadBoundary
        timelineTheme = theme
        anchors = emptyList()
        pendingMonth = null
        months.isEnabled = false
        retry.isVisible = false
        loadingMessage.text = "Loading updates…"
        loadingSpinner.isVisible = true
        loadingSpinner.busyPainter.apply {
            baseColor = blend(theme.background, theme.foreground, 0.12f)
            highlightColor = if (theme.dark) Color(0x79C0FF) else Color(0x0969DA)
        }
        (timelineView.layout as CardLayout).show(timelineView, LOADING)
        val kit = HTMLEditorKit()
        val document = kit.createDefaultDocument() as HTMLDocument
        // Attach the empty model before loading, as Swing does for asynchronous HTML pages.
        // This avoids rebuilding all the text views on the EDT when parsing finishes.
        reader.document = document
        loading =
            object : SwingWorker<PreparedTimeline, Void>() {
                override fun doInBackground(): PreparedTimeline {
                    val updates = UpdateHistory.entries
                    val readEntries = if (includeReadBoundary) previouslyRead else null
                    kit.read(
                        StringReader(timeline(updates, theme.background, theme.foreground, theme.dark, readEntries)),
                        document,
                        0,
                    )
                    val unread = updates.filter { readEntries != null && readEntries[it.date] != it.revision }
                    return PreparedTimeline(updates, monthAnchors(document), unread.map { it.date })
                }

                override fun done() {
                    if (loading !== this || isCancelled) return
                    loading = null
                    loadingSpinner.isBusy = false
                    loadingSpinner.isVisible = false
                    val prepared =
                        try {
                            get()
                        } catch (_: Exception) {
                            loadingMessage.text = "Could not load update history."
                            retry.isVisible = true
                            return
                        }
                    initializeTimeline(prepared)
                }
            }.also { it.execute() }
        updateLoadingAnimation()
    }

    private fun updateLoadingAnimation() {
        loadingSpinner.isBusy = loading != null && loadingSpinner.isShowing
    }

    private fun currentTheme(): TimelineTheme = TimelineTheme(reader.background, reader.foreground, FlatLaf.isLafDark())

    private fun initializeTimeline(prepared: PreparedTimeline) {
        entries = prepared.entries
        unreadDates = prepared.unreadDates
        reader.caretPosition = 0
        syncingMonth = true
        try {
            monthsModel.clear()
            entries.map { YearMonth.from(it.day) }.distinct().forEach(monthsModel::addElement)
            months.selectedIndex = 0
        } finally {
            syncingMonth = false
        }
        anchors = prepared.anchors
        months.isEnabled = true
        resultCount.text = "${entries.size} ${if (entries.size == 1) "update" else "updates"}"
        (timelineView.layout as CardLayout).show(timelineView, TIMELINE)
        SwingUtilities.invokeLater {
            syncVisibleMonth()
            notifyRead()
        }
    }

    private fun notifyRead() {
        if (entries.isNotEmpty() && isShowing && loading == null && !retry.isVisible) {
            readDuringVisit = true
            onRead()
        }
    }

    private fun clearReadBoundary() {
        showReadBoundary = false
        val document = reader.document as HTMLDocument
        anchors = emptyList()
        for (id in listOf(READ_BOUNDARY) + unreadDates.map { "unread-$it" }) {
            document.getElement(id)?.let(document::removeElement)
        }
        unreadDates = emptyList()
        anchors = monthAnchors(document)
    }

    private fun jumpToMonth(month: YearMonth) {
        pendingMonth = month
        SwingUtilities.invokeLater {
            if (pendingMonth != month) return@invokeLater
            try {
                if (isDisplayable) reader.scrollToReference("month-$month")
            } finally {
                pendingMonth = null
            }
        }
    }

    private fun monthAnchors(document: HTMLDocument): List<Pair<YearMonth, Int>> {
        val iterator = document.getIterator(HTML.Tag.A)
        return buildList {
            while (iterator.isValid) {
                val name = iterator.attributes.getAttribute(HTML.Attribute.NAME) as? String
                if (name?.startsWith("month-") == true) {
                    add(YearMonth.parse(name.removePrefix("month-")) to iterator.startOffset)
                }
                iterator.next()
            }
        }
    }

    private fun syncVisibleMonth() {
        if (!isDisplayable || pendingMonth != null || anchors.isEmpty()) return
        val viewport = timelineScroll.viewport
        if (viewport.extentSize.height <= 0) return
        val top = viewport.viewPosition.y + UIScale.scale(16)
        val atBottom =
            viewport.viewPosition.y > 0 &&
                viewport.viewPosition.y + viewport.extentSize.height >= reader.height - UIScale.scale(2)
        val visible =
            if (atBottom) {
                anchors.last().first
            } else {
                anchors.lastOrNull { reader.modelToView2D(it.second)?.y?.let { y -> y <= top } == true }?.first
                    ?: anchors.first().first
            }
        if (months.selectedValue == visible) return
        syncingMonth = true
        try {
            months.setSelectedValue(visible, true)
        } finally {
            syncingMonth = false
        }
    }

    private fun timeline(
        entries: List<UpdateEntry>,
        background: Color,
        foreground: Color,
        dark: Boolean,
        readEntries: Map<String, String>?,
    ): String {
        val card = if (dark) blend(background, foreground, 0.04f) else Color.WHITE
        val line = blend(background, foreground, 0.18f)
        val muted = blend(background, foreground, 0.65f)
        val accent = if (dark) Color(0x79C0FF) else Color(0x0969DA)
        val firstRead = entries.indexOfFirst { readEntries?.get(it.date) == it.revision }
        val boundaryDate = if (firstRead > 0) entries[firstRead].date else null
        val boundaryColor = if (dark) Color(0xDA6269) else Color(0xB34C55)
        return buildString {
            append("<html><head><style>")
            append("body { margin: 0 10px 12px 12px; font-weight: normal; }")
            append("h2 { font-size: 130%; margin: 6px 0 10px 0; }")
            append(".month { color: ${hex(accent)}; font-size: 115%; margin: 4px 0 12px 0; }")
            append(".post { background-color: ${hex(card)}; border: 1px solid ${hex(line)}; padding: 14px 18px; }")
            append(".rail { border-left: 2px solid ${hex(line)}; }")
            append(".date { color: ${hex(muted)}; }")
            append(".note { margin: 6px 0 0 0; } .group { padding: 0; }")
            append("</style></head><body>")
            for ((month, updates) in entries.groupBy { YearMonth.from(it.day) }) {
                append("<a name='month-$month'></a><h2 class='month'>${month.format(MONTH_FORMAT)}</h2>")
                append("<table width='100%' cellpadding='0' cellspacing='0'>")
                for (entry in updates) {
                    if (entry.date == boundaryDate) {
                        append("<tr id='$READ_BOUNDARY'><td colspan='2'>")
                        append("<table width='100%' cellpadding='0' cellspacing='0'><tr>")
                        append(
                            "<td width='50%' valign='middle'><div style='border-top: 1px solid ${hex(boundaryColor)}; ",
                        )
                        append("font-size: 1px'>&nbsp;</div></td>")
                        append("<td nowrap align='center'><font color='${hex(boundaryColor)}'>")
                        append("&nbsp; <b>Previously seen</b> &nbsp;</font></td>")
                        append(
                            "<td width='50%' valign='middle'><div style='border-top: 1px solid ${hex(boundaryColor)}; ",
                        )
                        append("font-size: 1px'>&nbsp;</div></td>")
                        append("</tr></table></td></tr><tr><td colspan='2' height='12'></td></tr>")
                    }
                    append("<tr><td class='rail' width='24' valign='top'>")
                    append("<font color='${hex(accent)}' size='+2'>●</font></td><td class='post'>")
                    append("<table width='100%' cellpadding='16' cellspacing='0'><tr><td>")
                    append("<span class='date'>${escape(entry.formattedDate)}</span>")
                    if (entry == entries.first()) append(" &nbsp; <font color='${hex(accent)}'><b>Latest</b></font>")
                    if (readEntries != null && readEntries[entry.date] != entry.revision) {
                        val label =
                            if (readEntries.containsKey(entry.date)) {
                                "Updated since your last visit"
                            } else {
                                "New since your last visit"
                            }
                        append(" &nbsp; <span id='unread-${entry.date}'><font color='${hex(boundaryColor)}'>")
                        append("<b>$label</b></font></span>")
                    }
                    append("<h2>${escape(entry.title)}</h2><table width='100%' cellpadding='0' cellspacing='0'>")
                    section("New", entry.added, Color(0x1A7F37), Color(0x7EE787), card, dark)
                    section("Improved", entry.improved, Color(0x0969DA), Color(0x79C0FF), card, dark)
                    section("Fixed", entry.fixed, Color(0x9A6700), Color(0xFFA657), card, dark)
                    append("</table></td></tr></table></td></tr><tr><td class='rail'></td><td height='16'></td></tr>")
                }
                append("</table>")
            }
            append("</body></html>")
        }
    }

    private fun StringBuilder.section(
        title: String,
        notes: List<String>,
        light: Color,
        dark: Color,
        background: Color,
        isDark: Boolean,
    ) {
        if (notes.isEmpty()) return
        val accent = if (isDark) dark else light
        val tint = blend(background, accent, 0.06f)
        append("<tr><td class='group' bgcolor='${hex(tint)}' style='border-left: 3px solid ${hex(accent)}'>")
        append("<table width='100%' cellpadding='10' cellspacing='0'><tr><td>")
        append("<font color='${hex(accent)}'><b>$title</b></font>")
        notes.forEach { append("<p class='note'>${escape(it)}</p>") }
        append("</td></tr></table></td></tr><tr><td height='10'></td></tr>")
    }

    private fun scroll(component: JComponent): JScrollPane =
        JScrollPane(component).apply {
            border = BorderFactory.createEmptyBorder()
            horizontalScrollBarPolicy = JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
            verticalScrollBar.unitIncrement = UIScale.scale(20)
        }

    private data class PreparedTimeline(
        val entries: List<UpdateEntry>,
        val anchors: List<Pair<YearMonth, Int>>,
        val unreadDates: List<String>,
    )

    private data class TimelineTheme(
        val background: Color,
        val foreground: Color,
        val dark: Boolean,
    )

    private companion object {
        const val LOADING = "loading"
        const val TIMELINE = "timeline"
        const val READ_BOUNDARY = "read-boundary"
        val MONTH_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH)

        fun hex(color: Color): String = "#%06x".format(color.rgb and 0xffffff)

        fun blend(
            background: Color,
            foreground: Color,
            amount: Float,
        ): Color =
            Color(
                (background.red + (foreground.red - background.red) * amount).roundToInt(),
                (background.green + (foreground.green - background.green) * amount).roundToInt(),
                (background.blue + (foreground.blue - background.blue) * amount).roundToInt(),
            )

        fun escape(text: String): String = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    }
}
