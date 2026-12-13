package dev.u0addons;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.slf4j.LoggerFactory;

final class HudLayout {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("u0addons-hud.properties");
    static final Widget MASK = new Widget("mask", "Current Mask", () -> {
        var player = Minecraft.getInstance().player;
        var head = player == null ? ItemStack.EMPTY : player.getItemBySlot(EquipmentSlot.HEAD);
        return head.isEmpty() ? null : new Content(head, head.getHoverName());
    });
    static final List<Widget> ALL = List.of(MASK);

    record Content(ItemStack icon, Component name) {}
    record Box(int x, int y, int width, int height) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + width && my >= y && my < y + height;
        }
    }

    static final class Widget {
        final String id;
        final String label;
        private final java.util.function.Supplier<Content> source;
        boolean enabled = true;
        double x = .03, y = .08;
        int percent = 100;

        Widget(String id, String label, java.util.function.Supplier<Content> source) {
            this.id = id;
            this.label = label;
            this.source = source;
        }

        void move(double left, double top, int freeWidth, int freeHeight) {
            x = Math.clamp(left / Math.max(1, freeWidth), 0, 1);
            y = Math.clamp(top / Math.max(1, freeHeight), 0, 1);
        }

        void zoom(int value) {
            percent = Math.clamp(value, 50, 200);
        }

        Box draw(GuiGraphicsExtractor g, boolean editing) {
            if (!editing && !enabled) return null;
            Content content = source.get();
            if (content == null) {
                if (!editing) return null;
                content = new Content(ItemStack.EMPTY, Component.literal(label + "  /  空槽"));
            }
            var font = Minecraft.getInstance().font;
            float scale = percent / 100f;
            int limit = Math.min(210, (int)(g.guiWidth() / scale) - 36);
            List<FormattedCharSequence> lines = font.split(content.name(), limit);
            int w = 32, h = Math.max(24, 10 + lines.size() * 10);
            for (var line : lines) w = Math.max(w, 32 + font.width(line));
            int sw = Math.round(w * scale), sh = Math.round(h * scale);
            int left = (int)Math.round(x * (g.guiWidth() - sw));
            int top = (int)Math.round(y * (g.guiHeight() - sh));
            g.pose().pushMatrix();
            g.pose().translate(left, top).scale(scale);
            g.fill(0, 0, w, h, 0xd4101925);
            g.fill(0, 0, 2, h, 0xff65e4cd);
            if (content.icon().isEmpty()) g.outline(6, h / 2 - 8, 16, 16, 0xff97abc3);
            else g.item(content.icon(), 6, h / 2 - 8);
            int baseline = (h - lines.size() * 10) / 2 + 1;
            for (var line : lines) {
                g.text(font, line, 26, baseline, 0xffffffff, true);
                baseline += 10;
            }
            g.pose().popMatrix();
            return new Box(left, top, sw, sh);
        }
    }

    static void load() {
        if (!Files.exists(FILE)) return;
        Properties props = new Properties();
        try (var reader = Files.newBufferedReader(FILE)) {
            props.load(reader);
            for (var widget : ALL) {
                String key = widget.id + ".";
                widget.enabled = Boolean.parseBoolean(props.getProperty(key + "enabled", "true"));
                widget.move(Double.parseDouble(props.getProperty(key + "x", "0.03")),
                    Double.parseDouble(props.getProperty(key + "y", "0.08")), 1, 1);
                widget.zoom(Integer.parseInt(props.getProperty(key + "percent", "100")));
            }
        } catch (IOException | IllegalArgumentException e) {
            LoggerFactory.getLogger("u0addons").warn("Cannot read HUD layout", e);
        }
    }

    static void save() {
        Properties props = new Properties();
        for (var widget : ALL) {
            String key = widget.id + ".";
            props.setProperty(key + "enabled", Boolean.toString(widget.enabled));
            props.setProperty(key + "x", Double.toString(widget.x));
            props.setProperty(key + "y", Double.toString(widget.y));
            props.setProperty(key + "percent", Integer.toString(widget.percent));
        }
        try (var writer = Files.newBufferedWriter(FILE)) {
            props.store(writer, "U0addons HUD");
        } catch (IOException e) {
            LoggerFactory.getLogger("u0addons").warn("Cannot save HUD layout", e);
        }
    }
}
