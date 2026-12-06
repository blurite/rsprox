package net.rsprox.gui.capture

import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.extras.components.FlatComboBox
import com.formdev.flatlaf.extras.components.FlatLabel
import com.formdev.flatlaf.extras.components.FlatTabbedPane
import com.formdev.flatlaf.util.UIScale
import net.miginfocom.swing.MigLayout
import java.awt.Desktop
import java.awt.Dimension
import java.awt.Window
import java.net.URI
import javax.swing.BorderFactory
import javax.swing.JComponent
import javax.swing.JDialog
import javax.swing.JEditorPane
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextField
import javax.swing.KeyStroke
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.event.HyperlinkEvent
import javax.swing.text.html.HTMLEditorKit
import kotlin.concurrent.thread

/** Offline documentation; this window has no connection to capture or permission-check lifecycles. */
internal class CaptureInformationDialog(
    owner: Window?,
) : JDialog(owner, "About automatic capture", ModalityType.MODELESS) {
    private val overview = createReader("Capture overview")
    private val technical = createReader("Capture technical details")
    private val platform =
        FlatComboBox<CapturePlatform>().apply {
            CapturePlatform.entries.forEach { addItem(it) }
            selectedItem = CapturePlatform.current() ?: CapturePlatform.WINDOWS
            accessibleContext.accessibleName = "Operating system"
            addActionListener { refresh() }
        }

    init {
        defaultCloseOperation = DISPOSE_ON_CLOSE
        val close =
            FlatButton().apply {
                text = "Close"
                addActionListener { dispose() }
            }
        contentPane =
            JPanel(MigLayout("ins 18, gap 12, fill, wrap 1", "[grow, fill]", "[][][grow, fill][]")).apply {
                add(
                    FlatLabel().apply {
                        text = "How automatic capture works"
                        labelType = FlatLabel.LabelType.h2
                    },
                )
                add(
                    JPanel(MigLayout("ins 0, gap 8", "[][]", "[center]")).apply {
                        add(
                            FlatLabel().apply {
                                text = "Operating system"
                                labelFor = platform
                            },
                        )
                        add(platform)
                    },
                    "alignx left",
                )
                add(
                    FlatTabbedPane().apply {
                        addTab("Overview", scroll(overview))
                        addTab("Technical details", scroll(technical))
                    },
                    "grow",
                )
                add(
                    JPanel(MigLayout("ins 0, fillx", "[grow][]")).apply { add(close, "skip 1") },
                    "growx",
                )
            }
        rootPane.registerKeyboardAction(
            { dispose() },
            KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW,
        )
        rootPane.defaultButton = close
        refresh()
        minimumSize = UIScale.scale(Dimension(520, 360))
        val preferred = UIScale.scale(Dimension(760, 650))
        val bounds = graphicsConfiguration?.bounds
        size =
            Dimension(
                minOf(preferred.width, (bounds?.width ?: preferred.width) - UIScale.scale(60)),
                minOf(preferred.height, (bounds?.height ?: preferred.height) - UIScale.scale(80)),
            )
        setLocationRelativeTo(owner)
    }

    private fun refresh() {
        val selected = platform.selectedItem as CapturePlatform
        overview.text = "<html><body>${CaptureInformation.overview(selected)}</body></html>"
        technical.text = "<html><body>${CaptureInformation.technical(selected)}</body></html>"
        overview.caretPosition = 0
        technical.caretPosition = 0
    }

    private fun createReader(name: String): JEditorPane =
        JEditorPane().apply {
            isEditable = false
            putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, true)
            UIManager.getFont("Label.font")?.let { font = it.deriveFont(it.size2D + UIScale.scale(1f)) }
            foreground = UIManager.getColor("Label.foreground")
            background = UIManager.getColor("Panel.background")
            accessibleContext.accessibleName = name
            val link = UIManager.getColor("Component.linkColor") ?: UIManager.getColor("Button.focusedBorderColor")
            editorKit =
                HTMLEditorKit().apply {
                    styleSheet.addRule("body { margin: 14px; }")
                    styleSheet.addRule("h2 { font-size: 115%; margin-top: 16px; margin-bottom: 6px; }")
                    styleSheet.addRule("p { margin-top: 6px; margin-bottom: 10px; }")
                    styleSheet.addRule("li { margin-bottom: 5px; }")
                    styleSheet.addRule("code { font-family: Monospaced; font-size: 100%; }")
                    if (link != null) styleSheet.addRule("a { color: #%06x; }".format(link.rgb and 0xffffff))
                }
            addHyperlinkListener {
                if (it.eventType == HyperlinkEvent.EventType.ACTIVATED) openLink(it.description)
            }
        }

    private fun scroll(reader: JEditorPane): JScrollPane =
        JScrollPane(reader).apply {
            border = BorderFactory.createEmptyBorder()
            horizontalScrollBarPolicy = JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
            verticalScrollBar.unitIncrement = UIScale.scale(16)
        }

    private fun openLink(address: String) {
        val uri = runCatching { URI(address) }.getOrNull() ?: return
        if (uri.scheme != "https") return
        thread(isDaemon = true, name = "Capture documentation link") {
            runCatching {
                check(Desktop.isDesktopSupported())
                Desktop.getDesktop().browse(uri)
            }.onFailure {
                SwingUtilities.invokeLater {
                    if (isDisplayable) {
                        JOptionPane.showMessageDialog(
                            this,
                            JPanel(MigLayout("ins 0, wrap 1", "[grow, fill]")).apply {
                                add(FlatLabel().apply { text = "Open this address in your browser:" })
                                add(
                                    JTextField(address, 42).apply {
                                        isEditable = false
                                        selectAll()
                                    },
                                )
                            },
                            "Documentation link",
                            JOptionPane.INFORMATION_MESSAGE,
                        )
                    }
                }
            }
        }
    }
}
