// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors. Adapted for U0addons, 2026-12-20.
package dev.u0addons.feature.nav;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

/**
 * A special type of {@link QuickNavButton} that requires double-clicking to open.
 */
public class QuickNavConfirmationButton extends QuickNavButton {
    private static final Tooltip CONFIRM_TOOLTIP = Tooltip.create(Component.translatable("u0addons.quickNav.confirm"));
    private static final long DOUBLE_CLICK_TIME = 1000;
    private long lastClicked = 0;
    private boolean showingConfirmTooltip;

    protected final int index;

    /**
     * See {@link QuickNavButton#QuickNavButton(int, boolean, Runnable, ItemStack, String)}
     */
    public QuickNavConfirmationButton(int index, boolean toggled, Runnable action, ItemStack icon, String tooltip) {
        super(index, toggled, action, icon, tooltip);
        this.index = index;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractContents(graphics, mouseX, mouseY, a);
        if (toggled()) return;
        if (isDoubleClick() == showingConfirmTooltip) return;
        showingConfirmTooltip = !showingConfirmTooltip;
        setTooltip(showingConfirmTooltip ? CONFIRM_TOOLTIP : tooltip);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        if (isDoubleClick()) {
            super.playDownSound(soundManager);
            return;
        }
        soundManager.play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, 1.0f));
    }

    @Override
    public void onClick(MouseButtonEvent click, boolean doubled) {
        if (!isDoubleClick()) {
            lastClicked = System.currentTimeMillis();
            return;
        }

        super.onClick(click, doubled);
    }

    private boolean isDoubleClick() {
        long now = System.currentTimeMillis();
        return now - lastClicked < DOUBLE_CLICK_TIME;
    }
}
