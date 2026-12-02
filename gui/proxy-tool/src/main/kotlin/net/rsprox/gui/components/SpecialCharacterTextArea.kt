package net.rsprox.gui.components

import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Point
import java.util.TreeMap
import javax.swing.JTextArea
import javax.swing.text.Position
import javax.swing.text.Utilities
import kotlin.math.abs

internal class SpecialCharacterTextArea : JTextArea() {
    // Keep absolute display offsets so trimming the console never shifts the remaining markers.
    private val markers = TreeMap<Long, Marker>()
    private var displayOffset = 0L

    init {
        isEditable = false
    }

    fun replaceOriginalText(text: String) {
        markers.clear()
        displayOffset = 0
        document.remove(0, document.length)
        appendOriginalText(text)
    }

    fun appendOriginalText(text: String) {
        if (text.isEmpty()) return
        val offset = displayOffset + document.length
        val display =
            showSpecialCharacters(text) { start, end, original ->
                markers[offset + start] = Marker(offset + end, original)
            }
        append(display)
    }

    fun removeOriginalPrefix(length: Int) {
        var cut = displayOffset + length
        while (markers.isNotEmpty() && markers.firstKey() < cut) {
            val (start, marker) = markers.pollFirstEntry()
            cut += marker.end - start - marker.original.length
        }
        val removed = (cut - displayOffset).toInt()
        displayOffset = cut
        document.remove(0, removed)
    }

    override fun getSelectedText(): String? {
        val start = displayOffset + selectionStart
        val end = displayOffset + selectionEnd
        if (start == end) return null
        val selected = markersIn(start, end)
        if (selected.isEmpty()) return super.getSelectedText()
        return buildString {
            var cursor = start
            for ((offset, marker) in selected) {
                appendDisplayText(cursor, offset)
                append(marker.original)
                cursor = marker.end
            }
            appendDisplayText(cursor, end)
        }
    }

    override fun paintComponent(graphics: Graphics) {
        super.paintComponent(graphics)
        if (markers.isEmpty()) return
        val clip = graphics.clipBounds ?: bounds.apply { setLocation(0, 0) }
        val firstOffset = viewToModel2D(Point(0, clip.y)).coerceAtLeast(0)
        val lastOffset = viewToModel2D(Point(width, clip.y + clip.height)).coerceAtLeast(firstOffset)
        val firstLine = getLineStartOffset(getLineOfOffset(firstOffset))
        val lastLine = getLineEndOffset(getLineOfOffset(lastOffset))
        val brackets = SpecialCharacterBrackets(graphics as Graphics2D, getFontMetrics(font))
        for ((start, marker) in markersIn(displayOffset + firstLine, displayOffset + lastLine)) {
            paintMarker(brackets, (start - displayOffset).toInt(), (marker.end - displayOffset).toInt())
        }
    }

    private fun paintMarker(
        brackets: SpecialCharacterBrackets,
        start: Int,
        end: Int,
    ) {
        val textUi = getUI()
        val left = textUi.modelToView2D(this, start, Position.Bias.Forward) ?: return
        val right = textUi.modelToView2D(this, end, Position.Bias.Backward) ?: return
        if (left.y != right.y) {
            // A narrow wrapped view can split a marker. Outline the portion on each row.
            val split = Utilities.getRowEnd(this, start) + 1
            if (split in (start + 1) until end) {
                paintMarker(brackets, start, split)
                paintMarker(brackets, split, end)
            }
            return
        }
        val color = if (start in selectionStart until selectionEnd) selectedTextColor else foreground
        brackets.paint(
            color,
            minOf(left.x, right.x),
            left.y,
            abs(right.x - left.x),
        )
    }

    // Include a marker if the range starts inside it, including when copying a partial selection.
    private fun markersIn(
        start: Long,
        end: Long,
    ): Map<Long, Marker> {
        val firstMarker = markers.floorEntry(start)?.takeIf { it.value.end > start }?.key ?: start
        return markers.subMap(firstMarker, end)
    }

    private fun StringBuilder.appendDisplayText(
        start: Long,
        end: Long,
    ) {
        if (start < end) append(document.getText((start - displayOffset).toInt(), (end - start).toInt()))
    }

    private data class Marker(
        val end: Long,
        val original: String,
    )
}
