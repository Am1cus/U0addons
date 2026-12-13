package dev.u0addons;

import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class HudMenuScreen extends Screen {
    private record Entry(String label, String title, String description) {}

    private static final List<Entry> ITEMS = List.of(
        new Entry("Puzzle Skipped", "Puzzle Skipped Detector",
            "根据 NA 的 Cheat Map，判断玩家是否在水房相邻且周围没有其他房间时跳过水房，并在本地聊天栏显示玩家 ID。"),
        new Entry("PY Helper", "PY Helper",
            "高亮紫色柱子的最高点，并标出踩上紫柱一秒后的最佳站位。"),
        new Entry("Healer M7R", "Healer M7R Helper",
            "在 M7 的 P3 阶段，显示 Healer 当前需要完成的任务。"),
        new Entry("Storm Leap", "Mage Leap Notifier During Storm",
            "在 Storm 阶段提醒 Mage 使用 Leap，以便更快到达紫板。"),
        new Entry("Current Mask", "Current Mask",
            "显示头盔图标和名称。空槽时隐藏。"),
        new Entry("P5 Iroha", "P5 伊吕波",
            "将 P5 凋零王的外观替换为伊吕波按按钮的表情包。")
    );
    private static final int ACCENT = 0xff65e4cd;
    private static final int WHITE = 0xfff1f6ff;
    private final KeyMapping menu;
    private Button maskToggle;
    private int selected;
    private int x, y, panelWidth, rowHeight;

    HudMenuScreen(KeyMapping menu) {
        super(Component.literal("U0addons  /  HUD"));
        this.menu = menu;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(414, width - 16);
        rowHeight = Math.min(28, (height - 74) / ITEMS.size());
        x = (width - panelWidth) / 2;
        y = (height - rowHeight * ITEMS.size() - 58) / 2;
        for (int i = 0; i < ITEMS.size(); i++) {
            addRenderableWidget(new MenuButton(i));
        }
        addRenderableWidget(Button.builder(Component.literal("HUD 布局"),
            button -> minecraft.gui.setScreen(new HudEditorScreen(this)))
            .bounds(x + panelWidth - 132, y + 6, 70, 18).build());
        maskToggle = addRenderableWidget(Button.builder(maskLabel(), button -> {
            HudLayout.MASK.enabled = !HudLayout.MASK.enabled;
            button.setMessage(maskLabel());
            HudLayout.save();
        }).bounds(x + 142, y + rowHeight * ITEMS.size() + 2, 106, 20).build());
        maskToggle.visible = selected == 4;
        addRenderableWidget(Button.builder(Component.literal("关闭"), button -> onClose())
            .bounds(x + panelWidth - 58, y + 6, 50, 18).build());
    }

    private Component maskLabel() {
        return Component.literal(HudLayout.MASK.enabled ? "显示头盔：开" : "显示头盔：关");
    }

    private final class MenuButton extends Button {
        private final int index;

        MenuButton(int i) {
            super(HudMenuScreen.this.x + 8, HudMenuScreen.this.y + 30 + i * rowHeight,
                116, rowHeight - 2, Component.literal(ITEMS.get(i).label()),
                button -> { selected = i; maskToggle.visible = i == 4; }, DEFAULT_NARRATION);
            index = i;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g, int mx, int my, float delta) {
            int left = getX(), top = getY(), baseline = top + (getHeight() - 8) / 2;
            boolean active = selected == index;
            g.fill(left, top, left + getWidth(), top + getHeight(),
                active ? 0xff174544 : isHoveredOrFocused() ? 0xff293a50 : 0xff192536);
            if (active || isHoveredOrFocused()) {
                g.fill(left, top, left + 2, top + getHeight(), active ? ACCENT : WHITE);
            }
            g.text(font, "0" + (index + 1), left + 8, baseline, active ? ACCENT : 0xff97abc3, false);
            g.text(font, getMessage(), left + 26, baseline, WHITE, false);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        int right = x + panelWidth, bottom = y + 30 + rowHeight * ITEMS.size();
        g.fill(x, y, right, bottom + 28, 0xfa101925);
        g.fill(x, y, right, y + 2, ACCENT);
        g.text(font, title, x + 12, y + 11, WHITE, false);
        g.fill(x + 130, y + 30, right - 8, bottom - 2, 0xff192536);
        int left = x + 142, line = y + 43;
        Entry entry = ITEMS.get(selected);
        g.text(font, selected == 4 ? "装备  /  HUD" : "功能预览  /  未实现", left, line, ACCENT, false);
        line += 20;
        for (var part : font.split(Component.literal(entry.title()), right - left - 18)) {
            g.text(font, part, left, line, WHITE, false);
            line += 12;
        }
        line += 6;
        for (var part : font.split(Component.literal(entry.description()), right - left - 18)) {
            g.text(font, part, left, line, 0xffc0cfe1, false);
            line += 13;
        }
        g.text(font, Component.literal("打开菜单  ").append(menu.getTranslatedKeyMessage()),
            x + 12, bottom + 9, ACCENT, false);
        g.text(font, "Esc  关闭", right - 58, bottom + 9, WHITE, false);
        super.extractRenderState(g, mx, my, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
