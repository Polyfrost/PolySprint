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
import org.polyfrost.compose.composables.NodeRow
import org.polyfrost.compose.composables.PolyModifier
import org.polyfrost.compose.composables.align
import org.polyfrost.compose.composables.padding
import org.polyfrost.compose.composables.size
import org.polyfrost.compose.layout.PolyInsets
import org.polyfrost.compose.minecraft.mc.McSpriteKind
import org.polyfrost.compose.minecraft.mc.McSpriteRegion
import org.polyfrost.compose.minecraft.mc.NodeMcSprite
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Include
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import org.polyfrost.oneconfig.api.event.v1.eventHandler
import org.polyfrost.oneconfig.api.event.v1.invoke.EventHandler
import org.polyfrost.oneconfig.api.hud.v1.Hud
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import org.polyfrost.oneconfig.api.hud.v1.TextHud
import kotlin.math.roundToInt

class PolySprintHud : TextHud(
    id = "togglesprint.json",
    title = "PolySprint State",
    category = Category.PLAYER,
    prefix = ""
) {
    private var isSneaking = false
    private var isSprinting = false

    // Flight lives on the player, which a world change replaces without ever writing a new value over the
    // old one, so the fly events carry no transition to cache and the state is read from the player instead
    private val isFlying: Boolean
        get() = Minecraft.getInstance().player?.abilities?.flying == true

    private val isRiding: Boolean
        get() = Minecraft.getInstance().player?.vehicle != null

    init {
        brackets = true
    }

    @Dropdown(
        title = "polysprint.config.displayMode",
        category = "polysprint.config.category.display",
        options = ["polysprint.config.displayMode.option.text", "polysprint.config.displayMode.option.icons"]
    )
    var displayMode = DISPLAY_TEXT

    @Transient
    private var icons = mutableStateOf(emptyList<StateIcon>())

    @Text(
        title = "polysprint.config.descendingHeld",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var descendingHeld = "Descending (key held)"

    @Text(
        title = "polysprint.config.descendingToggled",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var descendingToggled = "Descending (toggled)"

    @Text(
        title = "polysprint.config.descending",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var descending = "Descending (vanilla)"

    @Text(
        title = "polysprint.config.flying",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var flying = "Flying"

    @Text(
        title = "polysprint.config.flyBoostText",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var flyBoostText = "x boost"

    @Text(
        title = "polysprint.config.riding",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var riding = "Riding"

    @Text(
        title = "polysprint.config.sneakHeld",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var sneakHeld = "Sneaking (key held)"

    @Text(
        title = "polysprint.config.sneakToggle",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var sneakToggle = "Sneaking (toggled)"

    @Text(
        title = "polysprint.config.sneak",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var sneak = "Sneaking (vanilla)"

    @Text(
        title = "polysprint.config.sprintHeld",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var sprintHeld = "Sprinting (key held)"

    @Text(
        title = "polysprint.config.sprintToggle",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var sprintToggle = "Sprinting (toggled)"

    @Text(
        title = "polysprint.config.sprint",
        category = "polysprint.config.category.display",
        subcategory = "polysprint.config.subcategory.text"
    )
    var sprint = "Sprinting (vanilla)"

    private var hasText = false

    private var handlers = emptyList<EventHandler<*>>()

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

        val startHandler = eventHandler { event: SprintStateEvent.Start ->
            when (event.type) {
                SprintStateEvent.Type.SNEAK -> isSneaking = true
                SprintStateEvent.Type.SPRINT -> isSprinting = true
                SprintStateEvent.Type.FLY -> {}
            }

            updateAndRecalculate()
        }

        val endHandler = eventHandler { event: SprintStateEvent.End ->
            when (event.type) {
                SprintStateEvent.Type.SNEAK -> isSneaking = false
                SprintStateEvent.Type.SPRINT -> isSprinting = false
                SprintStateEvent.Type.FLY -> {}
            }

            updateAndRecalculate()
        }

        handlers = listOf(startHandler, endHandler)
    }

    override fun remove() {
        super.remove()
        handlers.forEach { it.unregister() }
        handlers = emptyList()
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
                    // the slider sets whole numbers, but the config file can hold long fractions
                    sb.append((config.flyBoostAmount * 100).roundToInt() / 100f).append(flyBoostText)
                }
            }
        } else if (isRiding) {
            sb.append(riding)
        } else if (isSneaking || isSneakToggleActive()) {
            if (PolySprintClient.isSneakHeld) {
                sb.append(sneakHeld)
            } else if (config.isEnabled && isToggleSneakEnabled && config.toggleSneakState) {
                sb.append(sneakToggle)
            } else {
                sb.append(sneak)
            }
        } else if (isSprinting || isSprintToggleActive()) {
            sb.append(getSprintText(config))
        }

        hasText = sb.isNotEmpty()
        if (!hasText && HudManager.isEditing) {
            sb.append(sprintToggle)
        }

        val shown = if (displayMode == DISPLAY_TEXT) {
            emptyList()
        } else {
            activeIcons(config).ifEmpty { if (!hasText && HudManager.isEditing) listOf(StateIcon.SPRINT) else emptyList() }
        }
        if (shown != icons.value) {
            icons.value = shown
            contentChanged()
        }

        return sb.toString()
    }

    private fun activeIcons(config: PolySprintConfig): List<StateIcon> {
        val icons = ArrayList<StateIcon>(2)
        if (isRiding && !isFlying) return icons
        if (isFlying) {
            if (isSneaking && !isJumpHeld()) {
                icons.add(StateIcon.FLY)
                icons.add(StateIcon.SNEAK)
            } else {
                if (isFlyBoosting()) return icons
                icons.add(StateIcon.FLY)
                if (isSprinting && config.showSprintTextWhileFlying) icons.add(StateIcon.SPRINT)
            }
        } else {
            if (isSprinting || isSprintToggleActive()) {
                icons.add(StateIcon.SPRINT)
            }
            if (isSneaking || isSneakToggleActive()) {
                icons.add(StateIcon.SNEAK)
            }
        }
        return icons
    }

    @Composable
    override fun Content() {
        val shown = icons.value
        if (shown.isEmpty()) {
            super.Content()
            return
        }

        val scale = textScale
        val color = PolyColor(textColor, textChroma, textChromaSpeed)

        val padInsets = PolyInsets(padLeft, padTop, padRight, padBottom)
        val isStaticValid = staticWidth && staticW > 0f && staticH > 0f
        val outerModifier =
            if (isStaticValid) hudBackground().size(staticW, staticH).padding(padInsets)
            else hudBackground().padding(padInsets)

        val size = ICON_SIZE * scale
        NodeBox(modifier = outerModifier) {
            NodeRow(gap = ICON_GAP * scale, modifier = if (isStaticValid) PolyModifier.align(alignment) else PolyModifier) {
                for (icon in shown) {
                    if (icon.isSprite) {
                        NodeMcSprite(
                            SPEED_SPRITE, size, size,
                            kind = SPEED_SPRITE_KIND,
                            region = SPEED_SPRITE_REGION,
                            tint = (color.argb and 0xFF000000.toInt()) or 0xFFFFFF,
                        )
                    } else {
                        StateIconCanvas(icon, color, showShadow, scale)
                    }
                }
            }
        }
    }

    @Composable
    private fun StateIconCanvas(icon: StateIcon, color: PolyColor, shadow: Boolean, scale: Float) {
        val size = ICON_SIZE * scale
        val pixel = ICON_PIXEL * scale
        NodeCanvas(PolyModifier.size(size, size), color.chroma) { x, y, _, _ ->
            val left = x + scale
            val top = y + scale
            if (shadow) {
                icon.draw(this, left + scale, top + scale, pixel, PolyColor(vanillaShadow(color.argb)))
            }
            icon.draw(this, left, top, pixel, color)
        }
    }

    override fun clone(): Hud = (super.clone() as PolySprintHud).also {
        it.icons = mutableStateOf(emptyList())
        it.handlers = emptyList()
    }

    override fun shouldShow(): Boolean = hasText || icons.value.isNotEmpty()

    private fun isJumpHeld(): Boolean =
        PolySprintClient.isKeyPhysicallyDown(Minecraft.getInstance().options.keyJump)

    private fun getSprintText(config: PolySprintConfig): String {
        if (PolySprintClient.isSprintHeld) return sprintHeld
        if (config.isEnabled && isToggleSprintEnabled && config.sprintToggled) return sprintToggle
        return sprint
    }

    override fun defaultPosition(): Pair<Float, Float> = 10f to 10f

    private companion object {
        const val DISPLAY_TEXT = 0
        const val ICON_GAP = 2f

        // The speed sprite is 18px. The 8px pixel art is drawn at 2x with a 1px margin to match it.
        const val ICON_SIZE = 18f
        const val ICON_PIXEL = 2f

        //? if > 1.8.9 {
        const val SPEED_SPRITE = "minecraft:mob_effect/speed"
        val SPEED_SPRITE_KIND = McSpriteKind.AtlasSprite
        val SPEED_SPRITE_REGION = McSpriteRegion.FULL
        //?} else {
        /*const val SPEED_SPRITE = "minecraft:textures/gui/container/inventory"
        val SPEED_SPRITE_KIND = McSpriteKind.Texture
        val SPEED_SPRITE_REGION = McSpriteRegion(0f, 198f, 18f, 18f, 256f, 256f)
        *///?}

        fun vanillaShadow(argb: Int): Int = (argb and 0xFCFCFC shr 2) or (argb and 0xFF000000.toInt())
    }
}
