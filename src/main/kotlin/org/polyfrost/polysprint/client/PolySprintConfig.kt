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
//? if > 1.8.9 {
import net.minecraft.client.Options
import java.io.File
import java.io.IOException
//?}
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.ConfigManager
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
    @Switch(title = "Enabled")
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

    @JvmStatic
    @Switch(title = "Disable W-Tap Sprint")
    var disableWTapSprint = false

    @JvmField
    @Include
    var toggleSprintState = false

    @JvmField
    @Include
    var toggleSneakState = false

    @JvmField
    @Include
    var vanillaToggleSprintSynced = UNSYNCED

    @JvmField
    @Include
    var vanillaToggleSneakSynced = UNSYNCED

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

    //? if > 1.8.9 {
    // Without a stored config the toggles hold code defaults, which must not replace the vanilla values
    private var storedBeforeLaunch = false
    //?}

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
        description = "Enable fly boost in creative mode.",
    )
    var toggleFlyBoost = false

    @JvmStatic
    @Slider(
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
        //? if > 1.8.9
        if (tree == null) storedBeforeLaunch = ConfigManager.active().folder.resolve(id).toFile().exists()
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

    //? if > 1.8.9 {
    fun mergeVanillaToggles(options: Options, optionsFile: File) {
        val stored = try {
            if (optionsFile.exists()) optionsFile.readLines() else emptyList()
        } catch (_: IOException) {
            return
        }.associate { it.substringBefore(':') to it.substringAfter(':', "") }

        val sprintStored = stored["toggleSprint"]?.toBooleanStrictOrNull()
        val sneakStored = stored["toggleCrouch"]?.toBooleanStrictOrNull()
        val sprint = if (storedBeforeLaunch) {
            mergeToggle(toggleSprint, sprintStored, vanillaToggleSprintSynced)
        } else {
            options.toggleSprint().get()
        }
        val sneak = if (storedBeforeLaunch) {
            mergeToggle(toggleSneak, sneakStored, vanillaToggleSneakSynced)
        } else {
            options.toggleCrouch().get()
        }
        val sprintSynced = syncedValue(sprintStored)
        val sneakSynced = syncedValue(sneakStored)
        val changed = sprint != toggleSprint || sneak != toggleSneak ||
            sprintSynced != vanillaToggleSprintSynced || sneakSynced != vanillaToggleSneakSynced

        toggleSprint = sprint
        toggleSneak = sneak
        vanillaToggleSprintSynced = sprintSynced
        vanillaToggleSneakSynced = sneakSynced
        options.toggleSprint().set(sprint)
        options.toggleCrouch().set(sneak)

        if (changed) save()
    }
    //?}

    fun syncToggleSprintFromVanilla(persist: Boolean = false) {
        //? if > 1.8.9 {
        val options = Minecraft.getInstance().options ?: return
        val vanillaToggleSprint = options.toggleSprint().get()
        val changed = toggleSprint != vanillaToggleSprint

        toggleSprint = vanillaToggleSprint

        if (persist) {
            val synced = syncedValue(vanillaToggleSprint)
            if (changed || synced != vanillaToggleSprintSynced) {
                vanillaToggleSprintSynced = synced
                save()
            }
        }
        //?}
    }

    fun syncToggleSneakFromVanilla(persist: Boolean = false) {
        //? if > 1.8.9 {
        val options = Minecraft.getInstance().options ?: return
        val vanillaToggleSneak = options.toggleCrouch().get()
        val changed = toggleSneak != vanillaToggleSneak

        toggleSneak = vanillaToggleSneak

        if (persist) {
            val synced = syncedValue(vanillaToggleSneak)
            if (changed || synced != vanillaToggleSneakSynced) {
                vanillaToggleSneakSynced = synced
                save()
            }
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
