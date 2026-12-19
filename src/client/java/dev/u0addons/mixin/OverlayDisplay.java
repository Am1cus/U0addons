package dev.u0addons.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.u0addons.feature.skyblock.StatusDisplay;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
abstract class OverlayDisplay {
    // 26.3 reads the field for the null check, width and drawing. Keep all three consistent.
    @ModifyExpressionValue(method="extractOverlayMessage",require=3,allow=3,
        at=@At(value="FIELD",target="Lnet/minecraft/client/gui/Hud;overlayMessageString:Lnet/minecraft/network/chat/Component;"))
    private Component u0addonsDisplay(Component original,@Share("display") LocalRef<Component> display) {
        if (display.get()==null) display.set(StatusDisplay.overlay(original));
        return display.get();
    }
}
