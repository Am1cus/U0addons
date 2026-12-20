// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors. Adapted for U0addons, 2026-12-20.
package dev.u0addons.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerBounds {
    @Accessor("leftPos") int u0left();
    @Accessor("topPos") int u0top();
    @Accessor("imageWidth") int u0width();
    @Accessor("imageHeight") int u0height();
}
