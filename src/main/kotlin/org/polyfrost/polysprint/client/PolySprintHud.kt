/*
 * PolySprint - Toggle sprint and sneak with a keybind.
 *  Copyright (C) 2023  Polyfrost
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.polyfrost.polysprint.client

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import net.minecraft.client.Minecraft
import org.polyfrost.compose.composables.NodeBox
import org.polyfrost.compose.composables.NodeCanvas
import org.polyfrost.compose.composables.NodeMcText
import org.polyfrost.compose.composables.NodeRow
import org.polyfrost.compose.composables.NodeText
import org.polyfrost.compose.composables.PolyModifier
import org.polyfrost.compose.composables.align
import org.polyfrost.compose.composables.padding
import org.polyfrost.compose.composables.size
import org.polyfrost.compose.layout.PolyInsets
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Include
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import org.polyfrost.oneconfig.api.event.v1.eventHandler
import org.polyfrost.oneconfig.api.hud.v1.Font
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.api.hud.v1.TextHud
import org.polyfrost.polyui.unit.fix

class PolySprintHud : TextHud(
    id = "togglesprint.json",
    title = "PolySprint State",
    category = Category.PLAYER,
    prefix = ""
) {
    private var isSneaking = false
    private var isSprinting = false
    private var isRiding = false

    // Flight lives on the player, which a world change replaces without ever writing a new value over the
    // old one, so the fly events carry no transition to cache and the state is read from the player instead
    private val isFlying: Boolean
        get() = Minecraft.getInstance().player?.abilities?.flying == true

    init {
        brackets = true
    }

    @Dropdown(
        title = "Display Mode",
        category = "Display",
        options = ["Text", "Icons", "Icons and Text"]
    )
    var displayMode = DISPLAY_TEXT

    @Transient
    private var iconFrame = mutableStateOf(IconFrame.EMPTY)

    @Text(
        title = "Descending Held Text",
        category = "Display",
        subcategory = "Text"
    )
    var descendingHeld = "Descending (key held)"

    @Text(
        title = "Descending Toggled Text",
        category = "Display",
        subcategory = "Text"
    )
    var descendingToggled = "Descending (toggled)"

    @Text(
        title = "Descending Text",
        category = "Display",
        subcategory = "Text"
    )
    var descending = "Descending (vanilla)"

    @Text(
        title = "Flying Text",
        category = "Display",
        subcategory = "Text"
    )
    var flying = "Flying"

    @Text(
        title = "Fly Boost Text",
        category = "Display",
        subcategory = "Text"
    )
    var flyBoostText = "x boost"

    @Text(
        title = "Riding Text",
        category = "Display",
        subcategory = "Text"
    )
    var riding = "Riding"

    @Text(
        title = "Sneak Held Text",
        category = "Display",
        subcategory = "Text"
    )
    var sneakHeld = "Sneaking (key held)"

    @Text(
        title = "Sneak Toggle Text",
        category = "Display",
        subcategory = "Text"
    )
    var sneakToggle = "Sneaking (toggled)"

    @Text(
        title = "Sneaking Text",
        category = "Display",
        subcategory = "Text"
    )
    var sneak = "Sneaking (vanilla)"

    @Text(
        title = "Sprint Held Text",
        category = "Display",
        subcategory = "Text"
    )
    var sprintHeld = "Sprinting (key held)"

    @Text(
        title = "Sprint Toggle Text",
        category = "Display",
        subcategory = "Text"
    )
    var sprintToggle = "Sprinting (toggled)"

    @Text(
        title = "Sprinting Text",
        category = "Display",
        subcategory = "Text"
    )
    var sprint = "Sprinting (vanilla)"

    private var hasText = false

    @Include
    private var hiddenMigrated = false

    override fun updateFrequency(): Long = 100_000_000L

    override fun setup() {
        super.setup()

        if (!hiddenMigrated) {
            hidden = false
            hiddenMigrated = true
        }

        if (isReal) updateWhenChanged("displayMode")

        eventHandler { event: SprintStateEvent.Start ->
            when (event.type) {
                SprintStateEvent.Type.SNEAK -> isSneaking = true
                SprintStateEvent.Type.RIDE -> isRiding = true
                SprintStateEvent.Type.SPRINT -> isSprinting = true
                SprintStateEvent.Type.FLY -> {}
            }

            updateAndRecalculate()
        }.register()

        eventHandler { event: SprintStateEvent.End ->
            when (event.type) {
                SprintStateEvent.Type.SNEAK -> isSneaking = false
                SprintStateEvent.Type.RIDE -> isRiding = false
                SprintStateEvent.Type.SPRINT -> isSprinting = false
                SprintStateEvent.Type.FLY -> {}
            }

            updateAndRecalculate()
        }.register()
    }

    override fun getText(): String? {
        val sb = StringBuilder()

        val config = PolySprintConfig
        if (isFlying) {
            if (isSneaking && !isJumpHeld()) {
                if (PolySprintClient.isSneakHeld) {
                    sb.append(descendingHeld)
                } else if (config.isEnabled && isToggleSneakEnabled && config.toggleSneakState) {
                    sb.append(descendingToggled)
                } else {
                    sb.append(descending)
                }
            } else {
                sb.append(flying)

                if (isSprinting && config.showSprintTextWhileFlying) {
                    val sprintText = getSprintText(config)
                    if (sb.isNotEmpty() && sprintText.isNotEmpty()) sb.append(" + ")
                    sb.append(sprintText)
                }

                if (isFlyBoosting()) {
                    if (sb.isNotEmpty()) sb.append(' ')
                    sb.append(config.flyBoostAmount.fix(2)).append(flyBoostText)
                }
            }
        } else if (isRiding) {
            sb.append(riding)
        } else if (isSneaking || (config.isEnabled && isToggleSneakEnabled && config.toggleSneakState)) {
            if (PolySprintClient.isSneakHeld) {
                sb.append(sneakHeld)
            } else if (config.isEnabled && isToggleSneakEnabled && config.toggleSneakState) {
                sb.append(sneakToggle)
            } else {
                sb.append(sneak)
            }
        } else if (isSprinting || (config.isEnabled && isToggleSprintEnabled && config.sprintToggled)) {
            sb.append(getSprintText(config))
        }

        hasText = sb.isNotEmpty()
        if (!hasText && HudManager.isEditing) {
            sb.append(sprintToggle)
        }

        val text = sb.toString()
        val frame = if (displayMode == DISPLAY_TEXT) {
            IconFrame.EMPTY
        } else {
            val icons = if (!hasText && HudManager.isEditing) listOf(StateIcon.SPRINT) else activeIcons(config)
            IconFrame(displayMode, icons, decorate(concat(prefix, text, suffix)))
        }
        if (frame != iconFrame.value) {
            iconFrame.value = frame
            contentChanged()
        }

        return text
    }

    private fun activeIcons(config: PolySprintConfig): List<StateIcon> {
        val icons = ArrayList<StateIcon>(2)
        if (isFlying) {
            icons.add(StateIcon.FLY)
            if (isSneaking && !isJumpHeld()) {
                icons.add(StateIcon.SNEAK)
            } else if (isSprinting && config.showSprintTextWhileFlying) {
                icons.add(StateIcon.SPRINT)
            }
        } else if (!isRiding) {
            if (isSprinting || (config.isEnabled && isToggleSprintEnabled && config.sprintToggled)) {
                icons.add(StateIcon.SPRINT)
            }
            if (isSneaking || (config.isEnabled && isToggleSneakEnabled && config.toggleSneakState)) {
                icons.add(StateIcon.SNEAK)
            }
        }
        return icons
    }

    @Composable
    override fun Content() {
        val frame = iconFrame.value
        if (frame.mode == DISPLAY_TEXT || frame.icons.isEmpty()) {
            super.Content()
            return
        }

        val scale = textScale
        val color = PolyColor(textColor, textChroma, textChromaSpeed)
        val outline = if (showShadow && fullShadow) PolyColor(shadowColor, shadowChroma, shadowChromaSpeed) else null
        val shadow = showShadow && !fullShadow

        val padInsets = PolyInsets(padLeft, padTop, padRight, padBottom)
        val isStaticValid = staticWidth && staticW > 0f && staticH > 0f
        val outerModifier =
            if (isStaticValid) hudBackground().size(staticW, staticH).padding(padInsets)
            else hudBackground().padding(padInsets)

        NodeBox(modifier = outerModifier) {
            NodeRow(gap = ICON_GAP * scale, modifier = if (isStaticValid) PolyModifier.align(alignment) else PolyModifier) {
                for (icon in frame.icons) {
                    StateIconCanvas(icon, color, outline, shadow, scale)
                }
                if (frame.mode == DISPLAY_ICONS_AND_TEXT && frame.text.isNotEmpty()) {
                    StyledText(frame.text, color, outline, shadow, scale)
                }
            }
        }
    }

    @Composable
    private fun StyledText(text: String, color: PolyColor, outline: PolyColor?, shadow: Boolean, scale: Float) {
        val cased = when (caseType) {
            1 -> text.uppercase()
            2 -> text.lowercase()
            else -> text
        }
        if (font == Font.Poppins) {
            NodeText(
                text = cased,
                color = color,
                fontSize = 8f * scale,
                shadow = showShadow,
                shadowColor = PolyColor(shadowColor, shadowChroma, shadowChromaSpeed),
                shadowOffset = shadowOffsetX,
                font = getPoppinsFontName(),
            )
        } else {
            val head = buildString {
                if (textBold) append("§l")
                if (textItalic) append("§o")
                if (textUnderline) append("§n")
            }
            val tail = if (head.isNotEmpty()) "§r" else ""
            NodeMcText(head + cased + tail, outline, color, shadow, scale)
        }
    }

    @Composable
    private fun StateIconCanvas(icon: StateIcon, color: PolyColor, outline: PolyColor?, shadow: Boolean, scale: Float) {
        val size = StateIcon.SIZE * scale
        val live = color.chroma || outline?.chroma == true
        NodeCanvas(PolyModifier.size(size, size), live) { x, y, _, _ ->
            if (outline != null) {
                icon.draw(this, x - scale, y, scale, outline)
                icon.draw(this, x + scale, y, scale, outline)
                icon.draw(this, x, y - scale, scale, outline)
                icon.draw(this, x, y + scale, scale, outline)
            } else if (shadow) {
                icon.draw(this, x + scale, y + scale, scale, PolyColor(vanillaShadow(color.argb)))
            }
            icon.draw(this, x, y, scale, color)
        }
    }

    override fun clone(): Hud = (super.clone() as PolySprintHud).also {
        it.iconFrame = mutableStateOf(IconFrame.EMPTY)
    }

    override fun shouldShow(): Boolean = hasText

    private fun isJumpHeld(): Boolean =
        PolySprintClient.isKeyPhysicallyDown(Minecraft.getInstance().options.keyJump)

    private fun getSprintText(config: PolySprintConfig): String {
        if (PolySprintClient.isSprintHeld) return sprintHeld
        if (config.isEnabled && isToggleSprintEnabled && config.sprintToggled) return sprintToggle
        return sprint
    }

    override fun defaultPosition(): Pair<Float, Float> = 10f to 10f

    private data class IconFrame(val mode: Int, val icons: List<StateIcon>, val text: String) {
        companion object {
            val EMPTY = IconFrame(DISPLAY_TEXT, emptyList(), "")
        }
    }

    private companion object {
        const val DISPLAY_TEXT = 0
        const val DISPLAY_ICONS_AND_TEXT = 2
        const val ICON_GAP = 2f

        fun vanillaShadow(argb: Int): Int = (argb and 0xFCFCFC shr 2) or (argb and 0xFF000000.toInt())
    }
}
