package dev.u0addons.hud;

import dev.u0addons.module.ModuleRegistry;
import dev.u0addons.ui.Appearance;
import dev.u0addons.ui.Glass;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
    private final Screen parent;
    private final Appearance appearance;
    private final Glass glass=new Glass();
    private final Map<HudWidget, HudLayout.Box> boxes = new HashMap<>();
    private HudWidget dragging;
    private double offsetX, offsetY;

    private final ModuleRegistry registry;
    private final List<HudWidget> widgets;

    public HudEditorScreen(Screen parent, ModuleRegistry registry) {
        super(Component.literal("HUD 布局"));
        this.parent = parent;
        appearance=new Appearance(registry.config);
        this.registry = registry;
        widgets = registry.widgets();
    }

    @Override
    protected void init() {
        dragging = null;
        boxes.clear();
    }

    @Override
    protected void extractBlurredBackground(GuiGraphicsExtractor g) {
        appearance.blur(g,1);
    }

    @Override
    protected void extractMenuBackground(GuiGraphicsExtractor g) {
        g.fill(0,0,width,height,0x40070b14);
    }

    private HudWidget at(double x, double y) {
        return HudLayout.hit(widgets, boxes, x, y);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        for (var widget : widgets) {
            var actual = registry.active(widget) ? widget.draw(g,false) : null;
            boxes.put(widget,actual == null ? widget.draw(g,true) : actual);
        }
        var selected = dragging != null ? dragging : at(mx, my);
        for (var widget : widgets) {
            var b = boxes.get(widget);
            g.outline(b.x(), b.y(), b.width(), b.height(), widget == selected ? appearance.accent() : 0xff97abc3);
        }
        int y = my < 44 ? height / 2 - 16 : 6;
        glass.window(g,width/2-149,y,298,32,appearance);
        String heading = selected == null ? "HUD 布局" : selected.label() + "  ·  " + selected.layout().percent.get() + "%"
            + (registry.active(selected) ? "" : "  ·  已关闭");
        g.centeredText(font, heading, width / 2, y + 5, 0xfff5f6fc);
        g.centeredText(font, "左键拖动   滚轮缩放   右键重置   Esc 保存返回", width / 2, y + 18, 0xffbcc2d0);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        var widget = at(e.x(), e.y());
        if (widget == null || dragging != null) return false;
        if (e.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            widget.layout().reset();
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
        dragging.layout().move(e.x() - offsetX, e.y() - offsetY, width - box.width(), height - box.height());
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
        var zoom = widget.layout().percent;
        zoom.set(Math.clamp(zoom.get() + (vertical > 0 ? zoom.step : -zoom.step), zoom.min, zoom.max));
        return true;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        dragging = null;
        registry.config.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
