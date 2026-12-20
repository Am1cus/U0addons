// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors, StatusBar.java. U0addons 2026-12-19: rendering only.
package dev.u0addons.feature.skyblock;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.effect.MobEffects;

class StatusBar {
    enum IconPosition { LEFT, RIGHT, OFF }
    enum TextPosition { LEFT, CENTER, BAR_CENTER, RIGHT, OFF }
    enum Direction { LEFT_TO_RIGHT, RIGHT_TO_LEFT, FROM_MIDDLE }
    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("u0addons", path); }
    final Identifier icon;
    final Color[] colors = new Color[2];
    Color textColor;
    int renderWidth;
    private final int renderX = 0, renderY = 4;
    IconPosition iconPosition;
    TextPosition textPosition;
    Direction direction;
    boolean showMax, showOverflow, inFront;
    float fill, overflowFill;
    Integer value, max, overflow;

    StatusBar(String name) { icon = id("bars/icons/" + name); }
    Color[] getColors() { return colors; }
    boolean hasOverflow() { return overflow != null; }
    int transparency(int color) { return color; }

    private static final Identifier BAR_FILL = id("bars/bar_fill");
    private static final Identifier BAR_BACK = id("bars/bar_back");

    public static final int ICON_SIZE = 9;

    protected Identifier getIcon() {
        return icon;
    }

    @SuppressWarnings("incomplete-switch")
    public void extractBar(GuiGraphicsExtractor graphics) {
        if (renderWidth <= 0) return;
        int transparency = transparency(-1);
        switch (iconPosition) {
            case LEFT -> graphics.blitSprite(RenderPipelines.GUI_TEXTURED, getIcon(), renderX, renderY, ICON_SIZE, ICON_SIZE, transparency);
            case RIGHT -> graphics.blitSprite(RenderPipelines.GUI_TEXTURED, getIcon(), renderX + renderWidth - ICON_SIZE, renderY, ICON_SIZE, ICON_SIZE, transparency);
        }

        int barWidth = iconPosition.equals(IconPosition.OFF) ? renderWidth : renderWidth - ICON_SIZE - 1;
        int barX = iconPosition.equals(IconPosition.LEFT) ? renderX + ICON_SIZE + 1 : renderX;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_BACK, barX, renderY + 1, barWidth, 7, transparency);
        extractBarFill(graphics, barX, barWidth);
    }

    protected void extractBarFill(GuiGraphicsExtractor graphics, int barX, int barWidth) {
        renderBarFill(graphics, barX, barWidth, fill, transparency(colors[0].getRGB()));

        if (hasOverflow() && overflowFill > 0) {
            renderBarFill(graphics, barX, barWidth, Math.min(overflowFill, 1), transparency(colors[1].getRGB()));
        }
    }

    protected void renderBarFill(GuiGraphicsExtractor graphics, int barX, int barWidth, float fill, int argb) {
        int fillWidth = (int) ((barWidth - 2) * fill);
        int x = switch (direction) {
            case LEFT_TO_RIGHT -> barX + 1;
            case RIGHT_TO_LEFT -> barX + barWidth - fillWidth - 1;
            case FROM_MIDDLE -> barX + (barWidth - fillWidth) / 2;
        };

        if (fillWidth > 0) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BAR_FILL, x, renderY + 2, fillWidth, 5, argb);
    }

    public void extractText(GuiGraphicsExtractor graphics) {
        if (textPosition == TextPosition.OFF) return;
        Font textRenderer = Minecraft.getInstance().font;
        int barWidth = iconPosition.equals(IconPosition.OFF) ? renderWidth : renderWidth - ICON_SIZE - 1;
        int barX = iconPosition.equals(IconPosition.LEFT) ? renderX + ICON_SIZE + 2 : renderX;
        String stringValue = value == null ? "???" : String.valueOf(overflow == null || showOverflow ? value : value + overflow);
        Color displayColor = textColor == null ? colors[0] : textColor;
        MutableComponent text = Component.literal(stringValue).withStyle(style -> style.withColor(displayColor.getRGB()));

        if (showMax && max != null) {
            text.append("/").append(max.toString());
        }
        if (hasOverflow() && showOverflow && overflow != null) {
            MutableComponent literal = Component.literal(" + ").withStyle(style -> style.withColor(colors[1].getRGB()));
            literal.append(String.valueOf(overflow));
            text.append(literal);
        }

        int textWidth = textRenderer.width(text);
        int x;
        switch (textPosition) {
            case RIGHT -> x = barX + barWidth - textWidth;
            case CENTER -> x = this.renderX + (renderWidth - textWidth) / 2;
            case BAR_CENTER -> x = barX + (barWidth - textWidth) / 2;
            default -> x = barX; // Put on the left by default because I said so.
        }
        int y = this.renderY - 3;

        int color = transparency(displayColor.getRGB());
        int outlineColor = transparency(CommonColors.BLACK);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) graphics.text(textRenderer, text.getString(), x + dx, y + dy, outlineColor, false);
            }
        }
        graphics.text(textRenderer, text, x, y, color, false);
    }

    public static class ManaStatusBar extends StatusBar {

        ManaStatusBar() { super("intelligence"); }

        @Override
        protected void extractBarFill(GuiGraphicsExtractor graphics, int barX, int barWidth) {
            if (hasOverflow() && overflowFill > 0) {
                if (overflowFill > fill && inFront) {
                    renderBarFill(graphics, barX, barWidth, Math.min(overflowFill, 1), transparency(getColors()[1].getRGB()));
                    renderBarFill(graphics, barX, barWidth, fill, transparency(getColors()[0].getRGB()));
                } else {
                    renderBarFill(graphics, barX, barWidth, fill, transparency(getColors()[0].getRGB()));
                    renderBarFill(graphics, barX, barWidth, Math.min(overflowFill, 1), transparency(getColors()[1].getRGB()));
                }
            } else {
                renderBarFill(graphics, barX, barWidth, fill, transparency(getColors()[0].getRGB()));
            }
        }
    }

    public static class HealthStatusBar extends StatusBar {
        private static final Color WITHER_COLOR = new Color(76, 48, 57);
        private static final Color POISON_COLOR = new Color(94, 78, 18);
        private static final Identifier WITHER_ICON = id("bars/icons/health_wither");
        private static final Identifier POISON_ICON = id("bars/icons/health_poison");

        HealthStatusBar() { super("health"); }

        @Override
        protected void extractBarFill(GuiGraphicsExtractor graphics, int barX, int barWidth) {
            Minecraft client = Minecraft.getInstance();
            boolean withering = client.player != null && client.player.hasEffect(MobEffects.WITHER);
            boolean poisoned = client.player != null && client.player.hasEffect(MobEffects.POISON);

            int fillColor;
            if (withering) {
                fillColor = WITHER_COLOR.getRGB();
            } else if (poisoned) {
                fillColor = POISON_COLOR.getRGB();
            } else {
                fillColor = getColors()[0].getRGB();
            }

            renderBarFill(graphics, barX, barWidth, fill, transparency(fillColor));
            if (hasOverflow() && overflowFill > 0) {
                renderBarFill(graphics, barX, barWidth, Math.min(overflowFill, 1), transparency(getColors()[1].getRGB()));
            }
        }

        @Override
        protected Identifier getIcon() {
            Minecraft client = Minecraft.getInstance();
            if (client.player != null) {
                if (client.player.hasEffect(MobEffects.WITHER)) return WITHER_ICON;
                else if (client.player.hasEffect(MobEffects.POISON)) return POISON_ICON;
            }
            return super.getIcon();
        }
    }

    }
