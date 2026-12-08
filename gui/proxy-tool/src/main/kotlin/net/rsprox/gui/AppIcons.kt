package net.rsprox.gui

import com.formdev.flatlaf.extras.FlatSVGIcon
import com.formdev.flatlaf.extras.FlatSVGUtils
import javax.imageio.ImageIO
import javax.swing.ImageIcon
import javax.swing.UIManager

public object AppIcons {
    public val Add: FlatSVGIcon = loadSvgIcon("add")
    public val Bug: FlatSVGIcon = loadSvgIcon("bug")
    public val Collapse: FlatSVGIcon = loadSvgIcon("collapse")
    public val Copy: FlatSVGIcon = loadSvgIcon("copy")
    public val Delete: FlatSVGIcon = loadSvgIcon("delete")
    public val Expand: FlatSVGIcon = loadSvgIcon("expand")
    public val Filter: FlatSVGIcon = loadSvgIcon("filter")
    public val Folder: FlatSVGIcon = loadSvgIcon("folder")
    public val FreeToPlayWorld: FlatSVGIcon = loadSvgIcon("free-to-play-world")
    public val Heart: FlatSVGIcon = loadSvgIcon("heart")
    public val History: FlatSVGIcon = loadSvgIcon("history")
    public val HDOS: ImageIcon = loadIcon("hdos")
    public val Java: ImageIcon = loadIcon("java")
    public val MembersWorld: FlatSVGIcon = loadSvgIcon("members-world")
    public val Native: ImageIcon = loadIcon("native")
    public val Pause: FlatSVGIcon = loadSvgIcon("pause")
    public val Push: FlatSVGIcon = loadSvgIcon("push")
    public val Recordings: FlatSVGIcon = loadSvgIcon("recordings")
    public val Remove: FlatSVGIcon = loadSvgIcon("remove")
    public val Resume: FlatSVGIcon = loadSvgIcon("resume")
    public val Run: FlatSVGIcon = loadSvgIcon("run")
    public val RuneLite: ImageIcon = loadIcon("runelite")
    public val RuneScape3: ImageIcon = loadIcon("runescape3")
    public val Settings: FlatSVGIcon = loadSvgIcon("settings")
    public val Star: FlatSVGIcon = loadStarIcon("star")
    public val StarFilled: FlatSVGIcon = loadStarIcon("star-filled")
    public val StepBack: FlatSVGIcon = loadSvgIcon("step-back")
    public val StepForward: FlatSVGIcon = loadSvgIcon("step-forward")
    public val Stop: FlatSVGIcon = loadSvgIcon("stop")
    public val Update: FlatSVGIcon = loadSvgIcon("update")
    public val Unread: FlatSVGIcon = loadSvgIcon("unread")
    public val User: FlatSVGIcon = loadSvgIcon("user")
    public val Visibility: FlatSVGIcon = FlatSVGIcon("icons/visibility.svg")
    public val VisibilityOff: FlatSVGIcon = FlatSVGIcon("icons/visibility-off.svg")
    public val Web: FlatSVGIcon = loadSvgIcon("web")

    // favicons
    public val Favicon16: ImageIcon = ImageIcon(FlatSVGUtils.svg2image("/favicon.svg", 16, 16))

    private fun loadIcon(name: String): ImageIcon {
        val image = ImageIO.read(javaClass.getResource("/icons/$name.png"))
        return ImageIcon(image)
    }

    private fun loadSvgIcon(name: String): FlatSVGIcon {
        return FlatSVGIcon(javaClass.getResource("/icons/$name.svg"))
    }

    private fun loadStarIcon(name: String): FlatSVGIcon {
        return loadSvgIcon(name).apply {
            colorFilter = FlatSVGIcon.ColorFilter { color -> UIManager.getColor("Button.focusedBorderColor") ?: color }
        }
    }
}
