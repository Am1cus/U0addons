// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker QuickNav and QuickNavMixin, adapted for Fabric events, 2026-12-20.
package dev.u0addons.feature.nav;

import com.mojang.blaze3d.platform.InputConstants;
import dev.u0addons.feature.container.ContainerClicks;
import dev.u0addons.config.Setting;
import dev.u0addons.feature.skyblock.*;
import dev.u0addons.hud.HudWidget;
import dev.u0addons.mixin.ContainerBounds;
import dev.u0addons.module.*;
import java.util.*;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.*;

public final class Navigation implements Feature {
    public final boolean custom;
    private static Predicate<String> hidden=id->false;
    private static Session current;

    public Navigation(boolean custom) { this.custom=custom; }
    public static void hiddenGuiElements(Predicate<String> provider) { hidden=provider; }
    public List<Setting<?>> settings() { return List.of(); }
    public List<HudWidget> widgets() { return List.of(); }
    public void stop() { PlotCommands.SHARED.cancel(this); }
    public void clearWorld() {
        PlotCommands.SHARED.cancel(this);
        current=null;
    }
    public void tick() {
        if (!SkyBlock.active(Minecraft.getInstance())) clearWorld();
    }

    public record Box(int x,int y,int w,int h) {
        public boolean hit(double mx,double my) { return x<=mx && mx<x+w && y<=my && my<y+h; }
        public boolean overlaps(Box b) { return x<b.x+b.w && x+w>b.x && y<b.y+b.h && y+h>b.y; }
        public Box tab(int i) { return new Box(x+w/2-88+i%7*25,i<7?y-28:y+h-4,26,32); }
        public Box place(NavItem item) {
            int ax=switch(item.anchor) { case 1,3->w; case 4->w/2; default->0; };
            int ay=switch(item.anchor) { case 2,3->h; case 4->h/2; default->0; };
            return new Box(x+ax+item.x,y+ay+item.y,item.width,item.height);
        }
    }

    public static Box garden(ModuleRegistry modules,int width,int height,boolean preview) {
        var plots=entry(modules,"plots");
        if (!plots.active() || !preview && !GardenPlots.visible(Minecraft.getInstance())) return null;
        int edge=(width-176)/2-4;
        float scale=Math.min(1,edge/104f);
        int w=Math.round(104*scale),h=Math.round(132*scale);
        var panel=(GardenPlots)plots.feature();
        return new Box(Math.max(0,edge-w-panel.horizontalOffset()),
            Math.clamp((height-166)/2+panel.verticalOffset(),0,height-h),w,h);
    }

    private static ModuleRegistry.Entry entry(ModuleRegistry m,String id) {
        return m.entries().stream().filter(e->e.id().equals(id)).findFirst().orElseThrow();
    }

    public static QuickNavButton create(NavItem item,int index,String title,Runnable run) {
        var icon=item.text?ItemStack.EMPTY:item.icon.stack();
        if (icon.isEmpty() && !item.text) icon=new ItemStack(Items.BARRIER);
        boolean selected=false;
        try { selected=title!=null && title.matches(item.title); }
        catch (java.util.regex.PatternSyntaxException ignored) {}
        var button=item.confirm?new QuickNavConfirmationButton(index,selected,run,icon,item.tooltip)
            :new QuickNavButton(index,selected,run,icon,item.tooltip);
        if (index<0) button.extra=item;
        return button;
    }

    public static void register(ModuleRegistry m) {
        ScreenEvents.AFTER_INIT.register((client,screen,w,h)->{
            if (!(screen instanceof AbstractContainerScreen<?> menu)) return;
            // Fabric reinitializes per-screen callbacks on resize. Keep pending releases and confirmation state.
            var previous=current;
            if (!entry(m,"quicknav").active() && !entry(m,"buttons").active()) return;
            var session=previous!=null && previous.screen==menu ? previous : new Session(menu,m);
            current=session;
            var clicks=((ContainerClicks.Host)menu).u0addons$clicks();
            ScreenEvents.remove(screen).register(s->{
                clicks.clear();
                if (current==session) current=null;
            });
            ScreenMouseEvents.allowMouseClick(screen).register((s,e)->{
                if (!session.click(e)) return true;
                if (client.gui.screen()==s) clicks.overlayClick();
                return false;
            });
            ScreenMouseEvents.allowMouseDrag(screen).register((s,e,x,y)->!session.pressed.contains(e.button()));
            ScreenMouseEvents.allowMouseRelease(screen).register((s,e)->!session.pressed.remove(e.button()));
        });
    }

    public static void draw(Screen screen,GuiGraphicsExtractor g,int mx,int my,float delta,boolean front) {
        var s=current;
        if (s==null || s.screen!=screen || !s.valid()) return;
        s.position();
        for (var b:s.buttons) {
            if (!b.widget.visible || (b.index<0?!front:front && !b.widget.toggled())) continue;
            b.widget.setRenderInFront(front);
            b.widget.extractRenderState(g,mx,my,delta);
        }
    }

    private record Binding(ModuleRegistry.Entry owner,NavItem item,int index,QuickNavButton widget) {}
    private static final class Session {
        final Minecraft client=Minecraft.getInstance();
        final Object level=client.level;
        final AbstractContainerScreen<?> screen;
        final ModuleRegistry modules;
        final List<Binding> buttons=new ArrayList<>();
        final Set<Integer> pressed=new HashSet<>();
        Session(AbstractContainerScreen<?> screen,ModuleRegistry modules) {
            this.screen=screen;
            this.modules=modules;
            if (!allowed()) return;
            for (boolean custom:new boolean[]{false,true}) {
                var owner=entry(modules,custom?"buttons":"quicknav");
                if (!owner.active() || custom && !(screen instanceof InventoryScreen)) continue;
                var data=NavItem.load(modules.config,custom);
                for (int i=0;i<data.size();i++) {
                    var item=data.get(i);
                    if (!item.enabled) continue;
                    int index=custom?-1:i;
                    var widget=create(item,index,screen.getTitle().getString().trim(),()->execute(owner,item));
                    buttons.add(new Binding(owner,item,index,widget));
                }
            }
        }

        boolean allowed() {
            return level==client.level && SkyBlock.active(client) && !client.player.isCreative()
                && !hidden.test("skyblocker:quickNavigation");
        }
        boolean valid() {
            return current==this && screen==client.gui.screen() && !buttons.isEmpty() && allowed()
                && screen.getMenu()==client.player.containerMenu;
        }

        void execute(ModuleRegistry.Entry owner,NavItem item) {
            String command=item.normalized();
            if (command.isEmpty() || !valid() || !owner.active()) return;
            if (item.close) screen.onClose();
            PlotCommands.SHARED.click(owner.feature(),command,Util.getMillis(),
                ()->owner.active() && allowed() && client.player.containerMenu.getCarried().isEmpty()
                    && (item.close ? client.gui.screen()==null : valid()),client.player.connection::sendCommand);
        }

        void position() {
            var a=(ContainerBounds)screen;
            var inv=new Box(a.u0left(),a.u0top(),a.u0width(),a.u0height()-(screen instanceof ContainerScreen?1:0));
            var occupied=new ArrayList<Box>();
            occupied.add(inv);
            if (screen instanceof InventoryScreen inventory) {
                var garden=garden(modules,screen.width,screen.height,false);
                if (garden!=null) occupied.add(garden);
                if (client.player.getRecipeBook().isOpen(RecipeBookType.CRAFTING)) {
                    occupied.add(new Box(0,inv.y-8,inv.x,inv.h+16));
                    if (screen.width<379) occupied.add(new Box(inv.x-8,inv.y-8,inv.w+16,inv.h+16));
                }
                if (inventory.showsActiveEffects() && !client.player.getActiveEffects().isEmpty())
                    occupied.add(new Box(inv.x+inv.w,inv.y,128,inv.h));
            }
            boolean narrowBook=screen instanceof InventoryScreen && screen.width<379
                && client.player.getRecipeBook().isOpen(RecipeBookType.CRAFTING);
            for (var b:buttons) {
                Box box=b.index<0?inv.place(b.item):inv.tab(b.index);
                var w=b.widget;
                w.setPosition(box.x,box.y);
                w.setSize(box.w,box.h);
                w.visible=!narrowBook && b.owner.active() && (b.index>=0 || box.x>=0 && box.y>=0 &&
                    box.x+box.w<=screen.width && box.y+box.h<=screen.height &&
                    occupied.stream().noneMatch(box::overlaps));
                if (w.visible) occupied.add(box);
            }
        }

        boolean click(MouseButtonEvent e) {
            if (screen instanceof InventoryScreen && screen.width<379 && client.player!=null
                    && client.player.getRecipeBook().isOpen(RecipeBookType.CRAFTING)) return false;
            if (!valid() || e.button()!=InputConstants.MOUSE_BUTTON_LEFT && e.button()!=InputConstants.MOUSE_BUTTON_RIGHT) return false;
            position();
            for (var b:buttons) {
                if (!b.widget.visible || !b.widget.isMouseOver(e.x(),e.y())) continue;
                if (!pressed.add(e.button()) || pressed.size()>1) return true;
                if (screen.getMenu().getCarried().isEmpty() && e.button()==InputConstants.MOUSE_BUTTON_LEFT)
                    b.widget.mouseClicked(e,false);
                return true;
            }
            return false;
        }
    }
}
