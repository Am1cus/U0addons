package dev.u0addons.mixin;

import dev.u0addons.feature.container.ContainerClicks;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AbstractContainerScreen.class)
abstract class ContainerClickMixin implements ContainerClicks.Host {
    @Unique private final ContainerClicks u0addons$clickState = new ContainerClicks();

    @Override public ContainerClicks u0addons$clicks() { return u0addons$clickState; }

    // Fabric consumes the overlay press but MouseHandler still timestamps it. Only break
    // the slot double-click chain, after Screen.mouseClicked has handled normal widgets.
    @ModifyVariable(method="mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z",
        at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot(DD)Lnet/minecraft/world/inventory/Slot;"),
        argsOnly=true, index=2, require=1, allow=1)
    private boolean u0addons$slotDoubleClick(boolean doubled) {
        return u0addons$clickState.slotDoubleClick(doubled);
    }
}
