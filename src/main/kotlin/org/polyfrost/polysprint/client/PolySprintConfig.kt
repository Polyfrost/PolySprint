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
    @JvmStatic
    @Switch(title = "polysprint.config.isEnabled")
    var isEnabled = true

    @Switch(
        title = "polysprint.config.toggleSprint",
        subcategory = "polysprint.config.subcategory.toggle-sprint"
    )
    var toggleSprint = true

    @Switch(
        title = "polysprint.config.toggleSneak",
        subcategory = "polysprint.config.subcategory.toggle-sneak"
    )
    var toggleSneak = false

    @JvmStatic
    @Switch(title = "polysprint.config.disableWTapSprint")
    var disableWTapSprint = false

    @JvmField
    @Include
    var toggleSprintState = false

    @JvmField
    @Include
    var toggleSneakState = false

    @Switch(
        title = "polysprint.config.alwaysSprint",
        subcategory = "polysprint.config.subcategory.toggle-sprint"
    )
    var alwaysSprint = false

    val sprintToggled: Boolean
        get() = toggleSprintState || alwaysSprint

    @Switch(
        title = "polysprint.config.keybindToggleSprint",
        subcategory = "polysprint.config.subcategory.toggle-sprint",
        description = "polysprint.config.keybindToggleSprint.description"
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
        title = "polysprint.config.keybindToggleSprintKey",
        subcategory = "polysprint.config.subcategory.toggle-sprint"
    )
    var keybindToggleSprintKey = KeybindHelper.builder().build()

    @Switch(
        title = "polysprint.config.sprintKeyCancelsToggle",
        subcategory = "polysprint.config.subcategory.toggle-sprint",
        description = "polysprint.config.sprintKeyCancelsToggle.description"
    )
    var sprintKeyCancelsToggle = false

    @Switch(
        title = "polysprint.config.keybindToggleSneak",
        subcategory = "polysprint.config.subcategory.toggle-sneak",
        description = "polysprint.config.keybindToggleSneak.description"
    )
    var keybindToggleSneak = false

    private val sneakToggleAction: (Boolean) -> Boolean = { pressed ->
        if (keybindToggleSneak && pressed && isEnabled && isToggleSneakEnabled) {
            invertToggleSneakState()
        }

        true
    }

    @Keybind(
        title = "polysprint.config.keybindToggleSneakKey",
        subcategory = "polysprint.config.subcategory.toggle-sneak"
    )
    var keybindToggleSneakKey = KeybindHelper.builder().build()

    @Switch(
        title = "polysprint.config.sneakKeyCancelsToggle",
        subcategory = "polysprint.config.subcategory.toggle-sneak",
        description = "polysprint.config.sneakKeyCancelsToggle.description"
    )
    var sneakKeyCancelsToggle = false

    private var registeredSprintKeybind: OneConfigKeybind? = null
    private var registeredSneakKeybind: OneConfigKeybind? = null

    @Switch(
        title = "polysprint.config.showSprintTextWhileFlying",
        subcategory = "polysprint.config.subcategory.flying"
    )
    var showSprintTextWhileFlying = true

    @Switch(
        title = "polysprint.config.unsneakOnFlightStart",
        subcategory = "polysprint.config.subcategory.flying"
    )
    var unsneakOnFlightStart = true

    @Switch(
        title = "polysprint.config.toggleFlyBoost",
        subcategory = "polysprint.config.subcategory.flying",
        description = "polysprint.config.toggleFlyBoost.description",
    )
    var toggleFlyBoost = false

    @JvmStatic
    @Slider(
        title = "polysprint.config.flyBoostAmount",
        subcategory = "polysprint.config.subcategory.flying",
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
