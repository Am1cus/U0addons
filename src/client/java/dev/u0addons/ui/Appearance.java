package dev.u0addons.ui;

import dev.u0addons.config.ConfigStore;
import dev.u0addons.config.Setting;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Appearance {
    final Setting<Boolean> animations, blur;
    final Setting<Integer> speed, strength, opacity;
    final Setting<String> accent;
    final List<Setting<?>> settings;
    private String lastColor;
    private int tint;

    public Appearance(ConfigStore config) {
        animations = Setting.toggle(config,"ui.motion","菜单动画",true);
        blur = Setting.toggle(config,"ui.blur","动态模糊",true);
        speed = Setting.range(config,"ui.speed","动画速度",100,50,200,5);
        strength = Setting.range(config,"ui.strength","模糊强度",50,10,100,5);
        opacity = Setting.range(config,"ui.opacity","菜单不透明度",86,65,100,1);
        accent = Setting.color(config,"ui.accent","强调色","#65E4CD");
        settings = List.of(animations,blur,speed,strength,opacity,accent);
    }

    public int accent() {
        if (!accent.get().equals(lastColor)) {
            lastColor = accent.get();
            tint = 0xff000000 | Integer.parseInt(lastColor.substring(1),16);
        }
        return tint;
    }

    // GameRenderer extracts the options anew before each GUI frame. Never write Options.
    public void blur(GuiGraphicsExtractor g,float visibility) {
        int radius=radius(visibility);
        if (radius==0) return;
        Minecraft.getInstance().gameRenderer.gameRenderState().optionsRenderState.menuBackgroundBlurriness=radius;
        g.blurBeforeThisStratum();
    }

    int radius(float visibility) {
        return blur.get() ? Math.round(strength.get() * visibility / 10f) : 0;
    }
}
