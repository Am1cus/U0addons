package dev.u0addons;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

final class HudEditorScreen extends Screen {
    private final Screen parent;
    private final Map<HudLayout.Widget, HudLayout.Box> boxes = new HashMap<>();
    private HudLayout.Widget dragging;
    private double offsetX, offsetY;

    HudEditorScreen(Screen parent) {
        super(Component.literal("HUD 布局"));
        this.parent = parent;
    }

    private HudLayout.Widget at(double x, double y) {
        for (var widget : HudLayout.ALL.reversed()) {
            var box = boxes.get(widget);
            if (box != null && box.contains(x, y)) return widget;
        }
        return null;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        for (var widget : HudLayout.ALL) boxes.put(widget, widget.draw(g, true));
        var selected = dragging != null ? dragging : at(mx, my);
        for (var widget : HudLayout.ALL) {
            var b = boxes.get(widget);
            g.outline(b.x(), b.y(), b.width(), b.height(), widget == selected ? 0xff65e4cd : 0xff97abc3);
        }
        int y = my > height / 2 ? 6 : height - 38;
        g.fill(width / 2 - 149, y, width / 2 + 149, y + 32, 0xeb101925);
        String heading = selected == null ? "HUD 布局" : selected.label + "  ·  " + selected.percent + "%"
            + (selected.enabled ? "" : "  ·  已关闭");
        g.centeredText(font, heading, width / 2, y + 5, 0xff65e4cd);
        g.centeredText(font, "左键拖动   滚轮缩放   右键重置   Esc 保存返回", width / 2, y + 18, 0xfff1f6ff);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        var widget = at(e.x(), e.y());
        if (widget == null) return false;
        if (e.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            widget.move(.03, .08, 1, 1);
            widget.zoom(100);
            return true;
        }
        if (e.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        dragging = widget;
        offsetX = e.x() - boxes.get(widget).x();
        offsetY = e.y() - boxes.get(widget).y();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (dragging == null || e.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        var box = boxes.get(dragging);
        dragging.move(e.x() - offsetX, e.y() - offsetY, width - box.width(), height - box.height());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (e.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        var widget = at(x, y);
        if (widget == null || dragging != null || vertical == 0) return false;
        widget.zoom(widget.percent + (vertical > 0 ? 10 : -10));
        return true;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        HudLayout.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
