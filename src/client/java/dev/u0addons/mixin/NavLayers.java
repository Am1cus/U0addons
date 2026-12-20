// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors. Adapted for U0addons, 2026-12-20.
package dev.u0addons.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

@Mixin(Screen.class)
public abstract class NavLayers {
    @Inject(method = "extractBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractDeferredSubtitles()V"))
    protected void u0addons$extractUnselectedQuickNavButtons(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) { dev.u0addons.feature.nav.Navigation.draw((Screen)(Object)this, graphics, mouseX, mouseY, a, false); }

    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", shift = At.Shift.AFTER))
    protected void u0addons$extractSelectedQuickNavButtons(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) { dev.u0addons.feature.nav.Navigation.draw((Screen)(Object)this, graphics, mouseX, mouseY, a, true); }
}
