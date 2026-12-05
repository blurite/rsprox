package net.rsprox.gui.components

import com.formdev.flatlaf.icons.FlatAbstractIcon
import com.formdev.flatlaf.ui.FlatUIUtils
import com.formdev.flatlaf.util.Animator
import com.formdev.flatlaf.util.ColorFunctions
import com.formdev.flatlaf.util.CubicBezierEasing
import com.formdev.flatlaf.util.UIScale
import java.awt.Component
import java.awt.Graphics2D
import java.awt.geom.Ellipse2D
import javax.swing.Icon
import javax.swing.JCheckBox
import javax.swing.SwingConstants
import javax.swing.UIManager

internal class SwitchCheckBox(
    text: String,
) : JCheckBox(text) {
    private var slidePosition = 0f
    private var slideStart = 0f
    private var slideEnd = 0f
    private val animator =
        Animator(140) { fraction ->
            slidePosition = slideStart + (slideEnd - slideStart) * fraction
            repaint()
        }.apply {
            interpolator = CubicBezierEasing.EASE_OUT
            resolution = 16
        }

    init {
        isOpaque = false
        horizontalTextPosition = SwingConstants.LEADING
        iconTextGap = UIScale.scale(7)
        icon = SwitchIcon
        selectedIcon = SwitchIcon
        disabledIcon = SwitchIcon
        disabledSelectedIcon = SwitchIcon
        addItemListener {
            animator.cancel()
            slideEnd = if (isSelected) 1f else 0f
            // Mouse and keyboard activation change selection while the model is still pressed and armed.
            if (isShowing && model.isPressed && model.isArmed && Animator.useAnimation()) {
                slideStart = slidePosition
                animator.start()
            } else {
                slidePosition = slideEnd
                repaint()
            }
        }
    }

    override fun removeNotify() {
        animator.cancel()
        slidePosition = slideEnd
        super.removeNotify()
    }

    // Keep the custom icons when Swing refreshes the look and feel and clears UI resources.
    private object SwitchIcon : Icon by SwitchGlyph

    private object SwitchGlyph : FlatAbstractIcon(34, 20, null) {
        override fun paintIcon(
            component: Component,
            graphics: Graphics2D,
        ) {
            val button = component as SwitchCheckBox
            val background = UIManager.getColor("Panel.background") ?: button.background
            val accent =
                UIManager.getColor("Component.accentColor")
                    ?: UIManager.getColor("Button.focusedBorderColor")
                    ?: button.foreground
            val inactiveTrack = ColorFunctions.mix(button.foreground, background, 0.32f)
            val track = ColorFunctions.mix(accent, inactiveTrack, button.slidePosition)
            val thumb = ColorFunctions.tint(track, 0.88f)

            if (button.isFocusPainted && FlatUIUtils.isPermanentFocusOwner(button)) {
                graphics.color = UIManager.getColor("Component.focusColor") ?: accent
                graphics.drawRoundRect(0, 0, 33, 19, 19, 19)
            }
            graphics.color = if (button.isEnabled) track else ColorFunctions.mix(track, background, 0.45f)
            graphics.fillRoundRect(2, 2, 30, 16, 16, 16)
            graphics.color = if (button.isEnabled) thumb else ColorFunctions.mix(thumb, background, 0.45f)
            val position =
                if (button.componentOrientation.isLeftToRight) {
                    button.slidePosition
                } else {
                    1f -
                        button.slidePosition
                }
            graphics.fill(Ellipse2D.Float(5f + 14f * position, 5f, 10f, 10f))
        }
    }
}
