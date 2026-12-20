// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors. Adapted for U0addons, 2026-12-20.
package dev.u0addons.feature.nav;

import java.time.Duration;

import com.mojang.serialization.JsonOps;
import org.jspecify.annotations.Nullable;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;


@Environment(value = EnvType.CLIENT)
public class QuickNavButton extends net.minecraft.client.gui.components.Button {
    private static final long TOGGLE_DURATION = 1000;
    private final int index;
    private final boolean toggled;
    private final Runnable action;
    private final ItemStack icon;
    NavItem extra;
    protected final Tooltip tooltip;

    private boolean temporaryToggled = false;
    private long toggleTime;

    // Stores whether the button is currently rendering in front of the main inventory background.
    private boolean renderInFront;
    private int alpha = 255;

    /**
     * Checks if the current tab is a top tab based on its index.
     *
     * @return true if the index is less than 7, false otherwise.
     */
    private boolean isTopTab() {
        return index < 7;
    }

    public boolean toggled() {
        return toggled || temporaryToggled;
    }

    public void setRenderInFront(boolean renderInFront) {
        this.renderInFront = renderInFront;
    }

    public float getAlpha() {
        return alpha / 255f;
    }

    /**
     * Constructs a new QuickNavButton with the given parameters.
     *
     * @param index   the index of the button.
     * @param toggled the toggled state of the button.
     * @param action the command to execute when the button is clicked.
     * @param icon    the icon to display on the button.
     * @param tooltip the tooltip to show when hovered
     */
    public QuickNavButton(int index, boolean toggled, Runnable action, ItemStack icon, String tooltip) {
        super(0, 0, 26, 32, Component.empty(), unused -> {}, DEFAULT_NARRATION);
        this.index = index;
        this.toggled = toggled;
        this.action = action;
        this.icon = icon;
        this.toggleTime = 0;
        if (tooltip == null || tooltip.isEmpty()) {
            this.tooltip = null;
            return;
        }
        Tooltip tip;
        try {
            setTooltip(tip = Tooltip.create(ComponentSerialization.CODEC.decode(JsonOps.INSTANCE, com.google.gson.JsonParser.parseString(tooltip)).getOrThrow().getFirst()));
        } catch (Exception _) {
            setTooltip(tip = Tooltip.create(Component.literal(tooltip)));
        }
        this.tooltip = tip;
        setTooltipDelay(Duration.ofMillis(100));
    }

    /**
     * Handles click events. If the button is not currently toggled,
     * it sets the toggled state to true and sends a message with the command after cooldown.
     */
    @Override
    public void onClick(MouseButtonEvent click, boolean doubled) {
        if (!this.temporaryToggled || System.currentTimeMillis()-toggleTime>=TOGGLE_DURATION) {
            this.temporaryToggled = true;
            this.toggleTime = System.currentTimeMillis();
            action.run();
            this.alpha = 0;
        }
    }

    /**
     * As of 1.21.8, vanilla's creative inventory tabs aren't tab navigable due to them not being proper GUI buttons and instead they're
     * manually drawn and the click logic is manual as well. If that ever changes, this should be adjusted to match the new vanilla behaviour.
     */
    @Override
    public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent navigation) {
        return null;
    }

    /**
     * Renders the button on screen. This includes both its texture and its icon.
     * The method first updates the coordinates of the button,
     * then calculates appropriate values for rendering based on its current state,
     * and finally draws both the background and icon of the button on screen.
     *
     * @param graphics the context in which to render the button
     * @param mouseX  the x-coordinate of the mouse cursor
     * @param mouseY  the y-coordinate of the mouse cursor
     */
    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {


        // Note that this changes the return value of `toggled()`, so do not call it after this point.
        // Instead, use `renderInFront` to determine whether the button is currently rendering in front of the main inventory background.
        if (this.temporaryToggled && System.currentTimeMillis() - this.toggleTime >= TOGGLE_DURATION) {
            this.temporaryToggled = false; // Reset toggled state
        }
        //"animation"
        if (alpha < 255) {
            alpha = Math.min(alpha + 10, 255);
        }

        if (extra!=null) {
            if (extra.text || extra.background) extractDefaultSprite(graphics);
            if (extra.text) {
                var font=Minecraft.getInstance().font;
                String label=font.plainSubstrByWidth(extra.name, width-4);
                graphics.centeredText(font,label,getX()+width/2,getY()+(height-8)/2,0xff000000 | Integer.parseInt(extra.color.substring(1),16));
            } else {
                int size=Math.min(extra.size,Math.min(width,height));
                var pose=graphics.pose();
                pose.pushMatrix();
                pose.translate(getX()+(width-size)/2f,getY()+(height-size)/2f);
                pose.scale(size/16f);
                graphics.item(icon,0,0);
                pose.popMatrix();
            }
            if (alpha<255) graphics.fill(getX(),getY(),getX()+width,getY()+height,ARGB.color((255-alpha)/3,-1));
            handleCursor(graphics);
            return;
        }
        Identifier tabTexture = getTexture();

        // Render the button texture, always with full alpha if it's not rendering in front
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, tabTexture, this.getX(), this.getY(), this.width, this.height, renderInFront ? ARGB.color(alpha, -1) : -1);
        // Render the button icon
        int yOffset = this.index < 7 ? 1 : -1;
        graphics.item(this.icon, this.getX() + 5, this.getY() + 8 + yOffset);

        this.handleCursor(graphics);
    }

    private Identifier getTexture() {
        String name="tab_" + (isTopTab() ? "top" : "bottom") + "_" + (renderInFront ? "selected" : "unselected") + "_" + (index % 7 + 1);
        var atlas=Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.GUI);
        var custom=Identifier.fromNamespaceAndPath("skyblocker","quick_nav/"+name);
        return atlas.getSprite(custom).equals(atlas.missingSprite())
            ? Identifier.withDefaultNamespace("container/creative_inventory/"+name) : custom;
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput builder) {}
}
