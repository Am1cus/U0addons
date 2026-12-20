// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors, GardenPlotsWidget. U0addons 2026-12-19: left placement and Fabric screen events.
package dev.u0addons.feature.skyblock;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.u0addons.mixin.TabAccess;
import java.util.*;
import net.fabricmc.fabric.api.tag.client.v1.ClientTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.*;
import org.joml.Matrix3x2fStack;

final class GardenPlotsWidget {
    private static final Identifier BACKGROUND_TEXTURE=Identifier.fromNamespaceAndPath("u0addons","textures/gui/garden_plots.png");
    private static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE=Identifier.withDefaultNamespace("container/slot_highlight_back");
    private static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE=Identifier.withDefaultNamespace("container/slot_highlight_front");
    private static final Component GROSS_PEST_TEXT=Component.translatable("u0addons.gardenPlots.pests").withStyle(ChatFormatting.RED,ChatFormatting.BOLD);
    private static final Component TP_TEXT=Component.translatable("u0addons.gardenPlots.tp").withStyle(ChatFormatting.YELLOW,ChatFormatting.BOLD);
    private final GardenPlots plots;
    private final InventoryScreen screen;
    private final Set<Integer> infectedPlots=new HashSet<>();
    private final ItemStack[] items=new ItemStack[25];
    private final ItemStack[] customIconOptionsItems;
    private final ItemButtonWidget[] widgets;
    private int editingSlotIcon=-1, revision=-1, left,top,grabX,grabY,pressed=-1;
    private boolean dragging;
    private float scale;
    private long lastTab;

    GardenPlotsWidget(GardenPlots plots,InventoryScreen screen) {
        this.plots=plots;
        this.screen=screen;
        Item[] choices={Items.BARRIER,Items.WHEAT,Items.CARROT,Items.POTATO,Items.SUGAR_CANE,Items.SUNFLOWER,
            Items.BLUE_ORCHID,Items.ROSE_BUSH,Items.NETHER_WART,Items.RED_MUSHROOM,Items.CACTUS,Items.MELON,
            Items.PUMPKIN,Items.COCOA_BEANS};
        customIconOptionsItems=Arrays.stream(choices).map(ItemStack::new).toArray(ItemStack[]::new);
        customIconOptionsItems[0].set(DataComponents.ITEM_NAME,Component.literal("None"));
        customIconOptionsItems[6].set(DataComponents.ITEM_NAME,Component.literal("Moonflower"));
        widgets=new ItemButtonWidget[]{
            button(7,Items.BOOK,"openDesk","desk"),
            button(55,Items.ENDER_EYE,"spawn","warp garden"),
            button(77,Math.random()<0.001?Items.BED.pink():Items.BED.red(),"setSpawn","setspawn")
        };
        position();
    }

    private ItemButtonWidget button(int x,Item icon,String label,String command) {
        return new ItemButtonWidget(x,108,new ItemStack(icon),Component.translatable("u0addons.gardenPlots."+label),b->plots.action(command,false));
    }

    private void updatePlotItems() {
        revision=plots.book.revision;
        editingSlotIcon=-1;
        Arrays.fill(items,null);
        for (int i=0;i<25;i++) {
            var plot=plots.book.get(i);
            if (plot==null) continue;
            var stack=(plot.custom()==0?plot.icon():customIconOptionsItems[plot.custom()]).copy();
            stack.set(DataComponents.CUSTOM_NAME,Component.literal(plot.name()).withStyle(ChatFormatting.GREEN,ChatFormatting.BOLD));
            items[i]=stack;
        }
        items[12]=new ItemStack(Items.LODESTONE);
        items[12].set(DataComponents.ITEM_NAME,Component.literal("The Barn"));
    }

    private int edge() { return (screen.width-176)/2-4; }
    private int baseY() { return (screen.height-166)/2; }
    private void position() {
        scale=Math.min(1,edge()/104f);
        left=Math.max(0,edge()-Math.round(104*scale)-plots.dx.get());
        top=Math.clamp(baseY()+plots.dy.get(),0,screen.height-Math.round(132*scale));
    }

    private void updateInfestedFromTab() {
        infectedPlots.clear();
        var tab=Minecraft.getInstance().gui.hud.getTabList();
        for (var row:((TabAccess)tab).u0addonsRows()) {
            String text=ChatFormatting.stripFormatting(tab.getNameForDisplay(row).getString()).strip();
            if (!text.startsWith("Plots:")) continue;
            infectedPlots.addAll(GardenPlots.pestSlots(text));
            break;
        }
    }

    @SuppressWarnings("deprecation")
    void draw(GuiGraphicsExtractor graphics,int mx,int my,float a) {
        if (revision!=plots.book.revision) updatePlotItems();
        if (!dragging) position();
        if (scale<=0) return;
        if (System.currentTimeMillis()-lastTab>3000) {
            lastTab=System.currentTimeMillis();
            updateInfestedFromTab();
        }
        int mouseX=(int)Math.floor((mx-left)/scale),mouseY=(int)Math.floor((my-top)/scale);
        graphics.pose().pushMatrix();
        graphics.pose().translate(left,top).scale(scale);
        Font textRenderer = Minecraft.getInstance().font;
        Matrix3x2fStack matrices = graphics.pose();
        matrices.pushMatrix();
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND_TEXTURE, 0, 0, 0, 0, 104, 132, 104, 132);
        graphics.text(textRenderer, editingSlotIcon < 0 ? Component.translatable("u0addons.gardenPlots") : Component.literal("Custom Icon"), 8, 6, CommonColors.DARK_GRAY, false);
        long timeMillis = System.currentTimeMillis();
        ItemStack[] stacks = editingSlotIcon >= 0 ? customIconOptionsItems : items;
        for (int i = 0; i < stacks.length; i++) {
            int slotX = 7 + (i % 5) * 18;
            int slotY = 17 + (i / 5) * 18;
            boolean hovered = slotX <= mouseX && mouseX < slotX + 18 && slotY <= mouseY && mouseY < slotY + 18;
            boolean infested = infectedPlots.contains(i);
            if (hovered) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_BACK_SPRITE, slotX - 3, slotY - 3, 24, 24);
            }
            ItemStack item = stacks[i];
            // Still show hover highlight & pest outline in empty slots.
            if (item == null) {
                if (hovered)
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_FRONT_SPRITE, slotX - 3, slotY - 3, 24, 24);
                if (infested && (timeMillis & 512) != 0)
                    graphics.outline(slotX + 1, slotY + 1, 16, 16, CommonColors.RED);
                continue;
            }
            if (hovered) {
                //noinspection deprecation
                if (ClientTags.isInLocal(ConventionalItemTags.GLASS_PANES, item.getItem().builtInRegistryHolder().key())) {
                    graphics.item(item, slotX + 1, slotY + 1);
                } else {
                    matrices.pushMatrix();
                    matrices.translate(slotX, slotY);
                    matrices.scale(1.125f, 1.125f);
                    graphics.item(item, 0, 0);
                    matrices.popMatrix();
                }
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_FRONT_SPRITE, slotX - 3, slotY - 3, 24, 24);
            } else
                graphics.item(item, slotX + 1, slotY + 1);
            if (editingSlotIcon >= 0) {
                if (hovered) {
                    graphics.setComponentTooltipForNextFrame(textRenderer, List.of(item.getHoverName()), mx, my);
                }
                continue;
            }
            if (infested && (timeMillis & 512) != 0) {
                graphics.outline(slotX + 1, slotY + 1, 16, 16, CommonColors.RED);
            }
            // tooltip
            if (hovered) {
                List<Component> tooltip = infested ?
                        List.of(
                                Component.translatable("u0addons.gardenPlots.plot", item.getHoverName()),
                                GROSS_PEST_TEXT,
                                Component.empty(),
                                TP_TEXT) :
                        i == 12 ?
                                List.of(
                                        item.getHoverName(),
                                        Component.empty(),
                                        TP_TEXT) :
                                List.of(
                                        Component.translatable("u0addons.gardenPlots.plot", item.getHoverName()),
                                        Component.empty(),
                                        TP_TEXT
                                );
                graphics.setComponentTooltipForNextFrame(textRenderer, tooltip, mx, my);
            }
        }
        matrices.popMatrix();
        for (ItemButtonWidget widget : widgets) {
            widget.extractRenderState(graphics, mouseX, mouseY, a);
        }
        matrices.popMatrix();
        if (title(mouseX,mouseY)) {
            graphics.requestCursor(CursorTypes.RESIZE_ALL);
            String area=GardenPlots.currentArea(Minecraft.getInstance());
            if (!area.isEmpty()) graphics.setTooltipForNextFrame(Component.literal(area),mx,my);
        }
    }

    private boolean title(int x,int y) { return x>4 && x<100 && y>4 && y<15; }

    boolean click(MouseButtonEvent event) {
        plots.refreshProfile();
        if (scale<=0 || revision!=plots.book.revision) return false;
        boolean right=event.button()==InputConstants.MOUSE_BUTTON_RIGHT;
        if (!right && event.button()!=InputConstants.MOUSE_BUTTON_LEFT) return false;
        int x=(int)Math.floor((event.x()-left)/scale),y=(int)Math.floor((event.y()-top)/scale);
        if (x<0 || y<0 || x>=104 || y>=132) return false;
        if (pressed>=0) return true;
        if (title(x,y)) {
            pressed=event.button();
            if (right && event.hasShiftDown()) {
                plots.dx.reset();
                plots.dy.reset();
                plots.config.save();
                position();
            } else {
                grabX=(int)event.x()-left;
                grabY=(int)event.y()-top;
                dragging=true;
            }
            return true;
        }
        if (!right) for (var widget:widgets) {
            if (widget.mouseClicked(new MouseButtonEvent(x,y,event.buttonInfo()),false)) {
                pressed=event.button();
                return true;
            }
        }
        int slot=GardenPlots.hit(x,y);
        if (slot<0) return false;
        if (editingSlotIcon>=0) {
            if (slot>=customIconOptionsItems.length) return false;
            plots.book.customize(editingSlotIcon,slot);
            updatePlotItems();
        } else if (items[slot]==null) return false;
        else if (right && slot!=12) editingSlotIcon=slot;
        else if (right) return false;
        else plots.action("plottp "+(slot==12?"barn":plots.book.get(slot).name()),true);
        pressed=event.button();
        return true;
    }

    boolean drag(MouseButtonEvent event) {
        if (pressed!=event.button()) return false;
        if (dragging) {
            left=Math.clamp((int)event.x()-grabX,0,edge()-Math.round(104*scale));
            top=Math.clamp((int)event.y()-grabY,0,screen.height-Math.round(132*scale));
        }
        return true;
    }

    boolean release(MouseButtonEvent event) {
        if (pressed!=event.button()) return false;
        pressed=-1;
        if (dragging) {
            dragging=false;
            plots.dx.set(edge()-Math.round(104*scale)-left);
            plots.dy.set(top-baseY());
            plots.config.save();
        }
        return true;
    }
}
