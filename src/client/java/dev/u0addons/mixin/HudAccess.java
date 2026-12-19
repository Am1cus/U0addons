package dev.u0addons.mixin;

import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Hud.class)
public interface HudAccess {
    @Accessor("overlayMessageTime") int u0addonsRemaining();
    @Accessor("overlayMessageString") Component u0addonsOverlay();
}
