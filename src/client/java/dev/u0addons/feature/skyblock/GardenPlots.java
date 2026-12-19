// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors, GardenPlots and GardenPlotsWidget, 2026-12-19.
// Left of inventory, no input handlers, commands, storage or slot changes.
package dev.u0addons.feature.skyblock;

import dev.u0addons.config.*;
import dev.u0addons.hud.HudWidget;
import dev.u0addons.mixin.TabAccess;
import dev.u0addons.module.*;
import java.util.*;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.*;
import net.minecraft.world.scores.*;

public final class GardenPlots implements Feature {
    private static final int[] NUMBERS={21,13,9,14,22,15,5,1,6,16,10,2,0,3,11,17,7,4,8,18,23,19,12,20,24};
    private final Setting<Integer> dx,dy;
    public GardenPlots(ConfigStore config) {
        dx=Setting.range(config,"plots.x","向左偏移",0,0,200,1);
        dy=Setting.range(config,"plots.y","上下偏移",0,-100,100,1);
    }
    public List<HudWidget> widgets() { return List.of(); }
    public List<Setting<?>> settings() { return List.of(dx,dy); }
    public static int number(int slot) { return NUMBERS[slot]; }
    public static int menuSlot(int slot) { return slot/5*9+2+slot%5; }

    public static void register(ModuleRegistry modules) {
        var entry=modules.entries().stream().filter(e->e.id().equals("plots")).findFirst().orElseThrow();
        var plots=(GardenPlots)entry.feature();
        ScreenEvents.AFTER_INIT.register((client,screen,width,height)->{
            boolean inventory=screen instanceof InventoryScreen;
            ContainerScreen menu=screen instanceof ContainerScreen c ? c : null;
            if (!inventory && (menu==null || !screen.getTitle().getString().trim().equals("Configure Plots")
                    || menu.getMenu().getRowCount()<5)) return;
            ScreenEvents.afterExtract(screen).register((s,g,mx,my,delta)->{
                if (!entry.active() || client.player==null || client.gui.hud.isHidden()) return;
                if (!client.player.containerMenu.getCarried().isEmpty()) return;
                if (inventory && client.player.getRecipeBook().isOpen(RecipeBookType.CRAFTING)) return;
                String area=gardenArea(client);
                if (area!=null) plots.draw(client,g,menu,area,mx,my);
            });
        });
    }

    private static String gardenArea(Minecraft client) {
        var location=LocationFeed.current();
        if (location!=LocationFeed.Area.UNKNOWN && location!=LocationFeed.Area.GARDEN) return null;
        var sidebar=SkyBlock.sidebar(client);
        if (sidebar==null) return location==LocationFeed.Area.GARDEN?"Garden":null;
        var scores=client.level.getScoreboard();
        var lines=scores.listPlayerScores(sidebar).stream().filter(e->!e.isHidden())
            .sorted(Comparator.comparingInt(PlayerScoreEntry::value).reversed()
                .thenComparing(PlayerScoreEntry::owner,String.CASE_INSENSITIVE_ORDER)).limit(15).toList();
        String area="";
        for (var e:lines) {
            var line=PlayerTeam.formatNameForTeam(scores.getPlayersTeam(e.owner()),e.ownerName());
            String text=ChatFormatting.stripFormatting(line.getString()).strip();
            if (text.startsWith("⏣") || text.startsWith("\uE067")) area=text.substring(1).strip();
        }
        if (location==LocationFeed.Area.GARDEN || area.equals("The Garden") || area.equals("Garden") || area.startsWith("Plot - ")) return area;
        var tab=client.gui.hud.getTabList();
        for (var row:((TabAccess)tab).u0addonsRows()) {
            String text=ChatFormatting.stripFormatting(tab.getNameForDisplay(row).getString()).strip();
            if (text.matches("Area: (The )?Garden")) return area;
        }
        return null;
    }

    private void draw(Minecraft client,GuiGraphicsExtractor g,ContainerScreen menu,String area,int mx,int my) {
        int available=(g.guiWidth()-176)/2-4;
        float scale=Math.min(1,available/104f);
        if (scale<0.5f) return;
        int left=Math.max(0,available-Math.round(104*scale)-dx.get());
        int top=Math.clamp((g.guiHeight()-166)/2+dy.get(),0,g.guiHeight()-Math.round(132*scale));
        var pose=g.pose();
        pose.pushMatrix();
        pose.translate(left,top).scale(scale);
        g.blit(RenderPipelines.GUI_TEXTURED,Identifier.fromNamespaceAndPath("u0addons","textures/gui/garden_plots.png"),
            0,0,0,0,104,132,104,132);
        g.text(client.font,"Garden Plots",8,6,CommonColors.DARK_GRAY,false);
        String tooltip=null;
        for (int i=0;i<25;i++) {
            int x=7+i%5*18, y=17+i/5*18;
            boolean hover=(mx-left)/scale>=x && (mx-left)/scale<x+18 && (my-top)/scale>=y && (my-top)/scale<y+18;
            String name=i==12?"The Barn":String.valueOf(number(i));
            ItemStack icon=i==12?new ItemStack(Items.LODESTONE):ItemStack.EMPTY;
            if (menu!=null && i!=12) {
                var stack=menu.getMenu().getSlot(menuSlot(i)).getItem();
                if (!stack.isEmpty() && !stack.is(Items.STAINED_GLASS_PANE.red()) &&
                    !stack.is(Items.OAK_BUTTON) && !stack.is(Items.STAINED_GLASS_PANE.black())) {
                    String[] parts=ChatFormatting.stripFormatting(stack.getHoverName().getString()).split("-",2);
                    if (parts.length==2) {
                        name=parts[1].strip();
                        icon=stack.copy();
                    }
                }
            }
            if (hover) highlight(g,x,y,"back");
            if (icon.isEmpty()) g.centeredText(client.font,name,x+9,y+5,CommonColors.WHITE);
            else if (hover) {
                pose.pushMatrix();
                pose.translate(x,y).scale(1.125f);
                g.item(icon,0,0);
                pose.popMatrix();
            } else g.item(icon,x+1,y+1);
            if (hover) {
                highlight(g,x,y,"front");
                tooltip=i==12?name:"Plot - "+name;
            }
        }
        g.text(client.font,client.font.plainSubstrByWidth(area,88),8,111,CommonColors.DARK_GRAY,false);
        g.text(client.font,"仅展示",8,121,CommonColors.DARK_GRAY,false);
        if ((my-top)/scale>=108 && (my-top)/scale<122 && (mx-left)/scale>=0 &&
                (mx-left)/scale<104 && !area.isEmpty()) tooltip=area;
        pose.popMatrix();
        if (tooltip!=null) g.setComponentTooltipForNextFrame(client.font,List.of(Component.literal(tooltip)),mx,my);
    }

    private static void highlight(GuiGraphicsExtractor g,int x,int y,String layer) {
        g.blitSprite(RenderPipelines.GUI_TEXTURED,Identifier.withDefaultNamespace("container/slot_highlight_"+layer),x-3,y-3,24,24);
    }
}
