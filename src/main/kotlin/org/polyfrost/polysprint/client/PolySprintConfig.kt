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

import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.Include
import org.polyfrost.oneconfig.api.config.v1.annotations.Keybind
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.ui.v1.keybind.BindNotInScreen
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindManager
import org.polyfrost.oneconfig.api.ui.v1.keybind.OneConfigKeybind

object PolySprintConfig : Config(
    "polysprint.json",
    "/assets/polysprint/polysprint_dark.svg",
    "PolySprint",
    Category.COMBAT
) {
    @JvmStatic @Switch(title = "Enabled")
    var isEnabled = true

    @Switch(
        title = "Enable Toggle Sprint",
        subcategory = "Toggle Sprint"
    )
    var toggleSprint = true

    @Switch(
        title = "Enable Toggle Sneak",
        subcategory = "Toggle Sneak"
    )
    var toggleSneak = false

    @JvmStatic @Switch(title = "Disable W-Tap Sprint")
    var disableWTapSprint = false

    @JvmField
    @Include
    var toggleSprintState = false

    @JvmField
    @Include
    var toggleSneakState = false

    @Switch(
        title = "Always Sprint",
        subcategory = "Toggle Sprint"
    )
    var alwaysSprint = false

    val sprintToggled: Boolean
        get() = toggleSprintState || alwaysSprint

    @Switch(
        title = "Separate Keybind for Toggle Sprint",
        subcategory = "Toggle Sprint",
        description = "Use a separate keybind for Toggle Sprint."
    )
    var keybindToggleSprint = false

    // A keybind action is transient and lost on load from disk so the bind is rebuilt from the loaded keys
    // plus this stable action instead of registering the field itself
    private val sprintToggleAction: (Boolean) -> Boolean = { pressed ->
        if (keybindToggleSprint && pressed && isEnabled && isToggleSprintEnabled) {
            invertToggleSprintState()
        }

        true
    }

    @Keybind(
        title = "Toggle Sprint Keybind",
        subcategory = "Toggle Sprint"
    )
    var keybindToggleSprintKey = KeybindHelper.builder().build()

    @Switch(
        title = "Sprint Key Cancels Toggle",
        subcategory = "Toggle Sprint",
        description = "Your normal sprint key also untoggles sprinting."
    )
    var sprintKeyCancelsToggle = false

    @Switch(
        title = "Hold Sprint Key to Sprint",
        subcategory = "Toggle Sprint",
        description = "Your normal sprint key sprints while held and toggles on a tap."
    )
    var holdSprintKeyToSprint = false

    @JvmStatic @Slider(
        title = "Tap Time",
        subcategory = "Toggle Sprint",
        description = "How long, in milliseconds, a press can last and still count as a tap.",
        min = 50.0F,
        max = 500.0F,
        step = 10.0F
    )
    var holdSprintTapMs = 250.0F

    @Switch(
        title = "Separate Keybind for Toggle Sneak",
        subcategory = "Toggle Sneak",
        description = "Use a separate keybind for Toggle Sneak."
    )
    var keybindToggleSneak = false

    private val sneakToggleAction: (Boolean) -> Boolean = { pressed ->
        if (keybindToggleSneak && pressed && isEnabled && isToggleSneakEnabled) {
            invertToggleSneakState()
        }

        true
    }

    @Keybind(
        title = "Toggle Sneak Keybind",
        subcategory = "Toggle Sneak"
    )
    var keybindToggleSneakKey = KeybindHelper.builder().build()

    @Switch(
        title = "Sneak Key Cancels Toggle",
        subcategory = "Toggle Sneak",
        description = "Your normal sneak key also untoggles sneaking."
    )
    var sneakKeyCancelsToggle = false

    private var registeredSprintKeybind: OneConfigKeybind? = null
    private var registeredSneakKeybind: OneConfigKeybind? = null

    @Switch(
        title = "Show Sprint Text while Flying",
        subcategory = "Flying"
    )
    var showSprintTextWhileFlying = true

    @Switch(
        title = "Unsneak on Flight Start",
        subcategory = "Flying"
    )
    var unsneakOnFlightStart = true

    @Switch(
        title = "Fly Boost",
        subcategory = "Flying",
        description = "Enable fly boost (singleplayer only).",
    )
    var toggleFlyBoost = false

    @JvmStatic @Slider(
        title = "Fly Boost Amount",
        subcategory = "Flying",
        min = 1.0F,
        max = 10.0F,
        step = 1.0F
    )
    var flyBoostAmount = 4.0F

    init {
        addDependency("keybindToggleSprint", "toggleSprint")
        addDependency("keybindToggleSprintKey", "toggleSprint")
        addDependency("keybindToggleSprintKey", "keybindToggleSprint")
        addDependency("sprintKeyCancelsToggle", "toggleSprint")
        addDependency("sprintKeyCancelsToggle", "keybindToggleSprint")
        addDependency("alwaysSprint", "toggleSprint")
        hideIf("keybindToggleSprint") { alwaysSprint }
        hideIf("keybindToggleSprintKey") { alwaysSprint }
        hideIf("sprintKeyCancelsToggle") { alwaysSprint }

        addDependency("holdSprintKeyToSprint", "toggleSprint")
        addDependency("holdSprintTapMs", "toggleSprint")
        addDependency("holdSprintTapMs", "holdSprintKeyToSprint")
        hideIf("holdSprintKeyToSprint") { alwaysSprint || keybindToggleSprint }
        hideIf("holdSprintTapMs") { alwaysSprint || keybindToggleSprint }

        addDependency("keybindToggleSneak", "toggleSneak")
        addDependency("keybindToggleSneakKey", "toggleSneak")
        addDependency("keybindToggleSneakKey", "keybindToggleSneak")
        addDependency("sneakKeyCancelsToggle", "toggleSneak")
        addDependency("sneakKeyCancelsToggle", "keybindToggleSneak")

        addDependency("flyBoostAmount", "toggleFlyBoost")

        addCallback("toggleSprint") { syncToggleSprintToVanilla() }
        addCallback("toggleSneak") { syncToggleSneakToVanilla() }
        // 1.21.10+ resyncs the key when the screen closes
        //? if <1.21.10 {
        /*addCallback("alwaysSprint") { if (isEnabled && isToggleSprintEnabled) resyncSprintKeyState() }
        *///?}

        addCallback("keybindToggleSprintKey") { refreshSprintKeybind() }
        addCallback("keybindToggleSneakKey") { refreshSneakKeybind() }
    }

    override fun initialize(byConfigManager: Boolean) {
        super.initialize(byConfigManager)
        refreshSprintKeybind()
        refreshSneakKeybind()
    }

    private fun refreshSprintKeybind() {
        registeredSprintKeybind = replaceRegistered(registeredSprintKeybind, keybindToggleSprintKey, sprintToggleAction)
    }

    private fun refreshSneakKeybind() {
        registeredSneakKeybind = replaceRegistered(registeredSneakKeybind, keybindToggleSneakKey, sneakToggleAction)
    }

    // Action is passed in rather than read from src because it is transient and null once src loads from disk
    private fun replaceRegistered(
        old: OneConfigKeybind?,
        src: OneConfigKeybind,
        action: (Boolean) -> Boolean
    ): OneConfigKeybind? {
        old?.let { KeybindManager.unregister(it) }
        if (!src.isBound) return null
        return BindNotInScreen(src.keyCodes, src.mouseBtns, src.mods, src.durationNanos, action)
            .also { KeybindManager.register(it) }
    }

    fun syncTogglesFromVanilla(persist: Boolean = false) {
        //? if > 1.8.9 {
        syncToggleSprintFromVanilla(persist)
        syncToggleSneakFromVanilla(persist)
        //?}
    }

    fun syncToggleSprintFromVanilla(persist: Boolean = false) {
        //? if > 1.8.9 {
        val options = Minecraft.getInstance().options ?: return
        val vanillaToggleSprint = options.toggleSprint().get()
        val changed = toggleSprint != vanillaToggleSprint

        toggleSprint = vanillaToggleSprint

        if (persist && changed) {
            save()
        }
        //?}
    }

    fun syncToggleSneakFromVanilla(persist: Boolean = false) {
        //? if > 1.8.9 {
        val options = Minecraft.getInstance().options ?: return
        val vanillaToggleSneak = options.toggleCrouch().get()
        val changed = toggleSneak != vanillaToggleSneak

        toggleSneak = vanillaToggleSneak

        if (persist && changed) {
            save()
        }
        //?}
    }

    private fun syncToggleSprintToVanilla() {
        //? if > 1.8.9 {
        val options = Minecraft.getInstance().options ?: return
        options.toggleSprint().set(toggleSprint)
        options.save()
        //?}
    }

    private fun syncToggleSneakToVanilla() {
        //? if > 1.8.9 {
        val options = Minecraft.getInstance().options ?: return
        options.toggleCrouch().set(toggleSneak)
        options.save()
        //?}
    }

    fun resyncSprintKeyState() {
        //? if > 1.8.9 {
        val options = Minecraft.getInstance().options ?: return
        (options.keySprint as StickyKeyBindingSetter).`polySprint$toggle`(sprintToggled)
        //?}
    }

    fun resyncSneakKeyState() {
        //? if > 1.8.9 {
        val options = Minecraft.getInstance().options ?: return
        (options.keyShift as StickyKeyBindingSetter).`polySprint$toggle`(toggleSneakState)
        //?}
    }

    fun invertToggleSprintState() {
        if (alwaysSprint) return
        toggleSprintState = !toggleSprintState
        //? if > 1.8.9 {
        (Minecraft.getInstance().options.keySprint as StickyKeyBindingSetter).`polySprint$toggle`(PolySprintConfig.toggleSprintState)
        //?}
        save()
    }

    fun invertToggleSneakState() {
        toggleSneakState = !toggleSneakState
        //? if > 1.8.9 {
        (Minecraft.getInstance().options.keyShift as StickyKeyBindingSetter).`polySprint$toggle`(PolySprintConfig.toggleSneakState)
        //?}
        save()
    }
}
