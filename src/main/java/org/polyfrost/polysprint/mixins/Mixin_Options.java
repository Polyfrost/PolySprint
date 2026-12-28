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

package org.polyfrost.polysprint.mixins;

import net.minecraft.client.Options;
import org.polyfrost.polysprint.client.PolySprintClient;
import org.spongepowered.asm.mixin.Mixin;
//? if > 1.8.9 {
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public class Mixin_Options {
    //? if > 1.8.9 {
    @Unique
    private boolean polySprint$hasToggleSprint;

    @Unique
    private boolean polySprint$hasToggleCrouch;

    @Inject(method = "dataFix", at = @At("RETURN"))
    private void polySprint$findToggleOptions(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        CompoundTag stored = cir.getReturnValue();
        polySprint$hasToggleSprint = stored.contains("toggleSprint");
        polySprint$hasToggleCrouch = stored.contains("toggleCrouch");
    }

    @Inject(method = "load", at = @At("RETURN"))
    private void polySprint$mergeToggleOptions(CallbackInfo ci) {
        PolySprintClient.onVanillaOptionsLoaded((Options) (Object) this, polySprint$hasToggleSprint, polySprint$hasToggleCrouch);
        polySprint$hasToggleSprint = false;
        polySprint$hasToggleCrouch = false;
    }
    //?}

    @Inject(method = "save", at = @At("TAIL"))
    private void polySprint$syncToggleOptions(CallbackInfo ci) {
        PolySprintClient.syncTogglesFromVanillaOptions();
    }
}
