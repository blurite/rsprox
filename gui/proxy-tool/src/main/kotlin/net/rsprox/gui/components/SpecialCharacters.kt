package net.rsprox.gui.components

import org.jdesktop.swingx.decorator.AbstractHighlighter
import org.jdesktop.swingx.decorator.ComponentAdapter
import java.awt.Color
import java.awt.Component
import java.awt.FontMetrics
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Insets
import java.awt.Rectangle
import java.awt.font.TextLayout
import javax.swing.JLabel
import javax.swing.SwingUtilities
import javax.swing.border.Border
import kotlin.math.roundToInt
import java.lang.Character as UnicodeCharacter

internal fun showSpecialCharacters(
    text: String,
    onMarker: ((start: Int, end: Int, original: String) -> Unit)? = null,
): String {
    var display: StringBuilder? = null
    var nextTextStart = 0
    var index = 0
    while (index < text.length) {
        val codePoint = text.codePointAt(index)
        val end = index + UnicodeCharacter.charCount(codePoint)
        val label = specialCharacterLabel(codePoint)
        if (label != null) {
            val builder = display ?: StringBuilder(text.length).also { display = it }
            builder.append(text, nextTextStart, index)
            val start = builder.length
            builder.append(label)
            onMarker?.invoke(start, builder.length, text.substring(index, end))
            nextTextStart = end
        }
        index = end
    }
    return display?.append(text, nextTextStart, text.length)?.toString() ?: text
}

internal fun JLabel.outlineSpecialCharacters() {
    val previousBorder = border
    val base = if (previousBorder is SpecialCharacterBorder) previousBorder.base else previousBorder
    var markers: MutableList<IntRange>? = null
    val original = text
    if (original != null) {
        val display =
            showSpecialCharacters(original) { start, end, _ ->
                val ranges = markers ?: mutableListOf<IntRange>().also { markers = it }
                ranges.add(start until end)
            }
        if (display !== original) text = display
    }
    val ranges = markers
    border = if (ranges == null) base else SpecialCharacterBorder(base, ranges)
}

private class SpecialCharacterBorder(
    val base: Border?,
    private val markers: List<IntRange>,
) : Border {
    override fun getBorderInsets(component: Component): Insets = base?.getBorderInsets(component) ?: Insets(0, 0, 0, 0)

    override fun isBorderOpaque(): Boolean = base?.isBorderOpaque == true

    override fun paintBorder(
        component: Component,
        graphics: Graphics,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
    ) {
        base?.paintBorder(component, graphics, x, y, width, height)
        val label = component as JLabel
        val metrics = label.getFontMetrics(label.font)
        val insets = getBorderInsets(label)
        val view =
            Rectangle(
                x + insets.left,
                y + insets.top,
                width - insets.left - insets.right,
                height - insets.top - insets.bottom,
            )
        val textBounds = Rectangle()
        val fitted =
            SwingUtilities.layoutCompoundLabel(
                label,
                metrics,
                label.text,
                label.icon,
                label.verticalAlignment,
                label.horizontalAlignment,
                label.verticalTextPosition,
                label.horizontalTextPosition,
                view,
                Rectangle(),
                textBounds,
                label.iconTextGap,
            )
        val visibleLength = if (fitted == label.text) fitted.length else fitted.commonPrefixWith(label.text).length
        if (visibleLength == 0) return
        val graphics2D = graphics as Graphics2D
        val layout = TextLayout(fitted, label.font, graphics2D.fontRenderContext)
        val brackets = SpecialCharacterBrackets(graphics2D, metrics)
        for (marker in markers) {
            if (marker.first >= visibleLength) break
            val bounds =
                layout
                    .getLogicalHighlightShape(
                        marker.first,
                        (marker.last + 1).coerceAtMost(visibleLength),
                    ).bounds2D
            brackets.paint(
                label.foreground,
                textBounds.x + bounds.x,
                textBounds.y.toDouble(),
                bounds.width,
            )
        }
    }
}

internal class SpecialCharacterBrackets(
    private val graphics: Graphics2D,
    metrics: FontMetrics,
) {
    // Match the bracket geometry in IntelliJ Community's SpecialCharacterFragment.
    private val capHeight =
        metrics.font
            .createGlyphVector(graphics.fontRenderContext, "H")
            .visualBounds.height
            .toInt()
    private val top = metrics.ascent - minOf(metrics.ascent, capHeight + 4)
    private val bottom = metrics.ascent + minOf(metrics.descent, 4) - 1

    fun paint(
        foreground: Color,
        x: Double,
        y: Double,
        width: Double,
    ) {
        val left = x.roundToInt()
        val right = ((x + width).roundToInt() - 1).coerceAtLeast(left)
        val topY = y.roundToInt() + top
        val bottomY = y.roundToInt() + bottom
        val previousColor = graphics.color
        graphics.color = foreground
        graphics.drawLine(left, topY, right, topY)
        graphics.drawLine(left, bottomY, right, bottomY)
        graphics.drawLine(left, topY, left, topY + 2)
        graphics.drawLine(right, topY, right, topY + 2)
        graphics.drawLine(left, bottomY - 2, left, bottomY)
        graphics.drawLine(right, bottomY - 2, right, bottomY)
        graphics.color = previousColor
    }
}

private fun specialCharacterLabel(codePoint: Int): String? =
    when (codePoint) {
        '\t'.code, '\n'.code, '\r'.code, ' '.code -> null
        in 0x00..0x1F -> CONTROL_LABELS[codePoint]
        0x7F -> "DEL"
        0x85 -> "NEL"
        0xA0 -> "NBSP"
        0xAD -> "SHY"
        0x034F -> "CGJ"
        0x061C -> "ALM"
        0x180E -> "MVS"
        0x200B -> "ZWSP"
        0x200C -> "ZWNJ"
        0x200D -> "ZWJ"
        0x200E -> "LRM"
        0x200F -> "RLM"
        0x2028 -> "LS"
        0x2029 -> "PS"
        0x202A -> "LRE"
        0x202B -> "RLE"
        0x202C -> "PDF"
        0x202D -> "LRO"
        0x202E -> "RLO"
        0x202F -> "NNBSP"
        0x2060 -> "WJ"
        0x2066 -> "LRI"
        0x2067 -> "RLI"
        0x2068 -> "FSI"
        0x2069 -> "PDI"
        0xFEFF -> "BOM"
        else ->
            when (UnicodeCharacter.getType(codePoint).toByte()) {
                UnicodeCharacter.CONTROL, UnicodeCharacter.FORMAT, UnicodeCharacter.SPACE_SEPARATOR ->
                    "U+${codePoint.toString(16).uppercase().padStart(4, '0')}"
                else -> null
            }
    }

private val CONTROL_LABELS =
    arrayOf(
        "NUL",
        "SOH",
        "STX",
        "ETX",
        "EOT",
        "ENQ",
        "ACK",
        "BEL",
        "BS",
        "HT",
        "LF",
        "VT",
        "FF",
        "CR",
        "SO",
        "SI",
        "DLE",
        "DC1",
        "DC2",
        "DC3",
        "DC4",
        "NAK",
        "SYN",
        "ETB",
        "CAN",
        "EM",
        "SUB",
        "ESC",
        "FS",
        "GS",
        "RS",
        "US",
    )

internal class SpecialCharacterHighlighter : AbstractHighlighter() {
    override fun canHighlight(
        component: Component,
        adapter: ComponentAdapter,
    ): Boolean = component is JLabel && adapter.convertColumnIndexToModel(adapter.column) == 1

    override fun doHighlight(
        component: Component,
        adapter: ComponentAdapter,
    ): Component {
        (component as JLabel).outlineSpecialCharacters()
        return component
    }
}
