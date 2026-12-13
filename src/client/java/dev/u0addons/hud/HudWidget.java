package dev.u0addons.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface HudWidget {
    String label();
    void preview(GuiGraphicsExtractor g,int x,int y,int width,int height);
    HudLayout layout();
    HudLayout.Box draw(GuiGraphicsExtractor g, boolean preview);
}
