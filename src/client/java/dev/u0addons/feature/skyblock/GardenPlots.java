// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors, GardenPlots and GardenPlotsWidget, 2026-12-19.
// Left-hand layout, passive profile discovery, session-scoped command queue.
package dev.u0addons.feature.skyblock;

import dev.u0addons.feature.container.ContainerClicks;
import dev.u0addons.config.*;
import dev.u0addons.hud.HudWidget;
import dev.u0addons.mixin.TabAccess;
import dev.u0addons.module.*;
import java.util.*;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.scores.*;

public final class GardenPlots implements Feature {
    private static final int[] NUMBERS={21,13,9,14,22,15,5,1,6,16,10,2,0,3,11,17,7,4,8,18,23,19,12,20,24};
    final ConfigStore config;
    final Setting<Integer> dx,dy;
    final Setting<Boolean> close;
    final PlotBook book=new PlotBook();
    private final PlotCommands commands=PlotCommands.SHARED;
    private Object profileApi;
    private java.lang.reflect.Method profileId;
    private UUID current;
    private boolean inGarden,apiKnown;

    public GardenPlots(ConfigStore config) {
        this.config=config;
        dx=Setting.range(config,"plots.x","向左偏移",0,0,2000,1);
        dy=Setting.range(config,"plots.y","上下偏移",0,-1000,1000,1);
        close=Setting.toggle(config,"plots.close","传送后关屏",false);
    }
    public int horizontalOffset() { return dx.get(); }
    public int verticalOffset() { return dy.get(); }
    public List<HudWidget> widgets() { return List.of(); }
    public List<Setting<?>> settings() { return List.of(close,dx,dy); }
    public static int number(int slot) { return NUMBERS[slot]; }
    public static int menuSlot(int slot) { return slot/5*9+2+slot%5; }

    public static int hit(int x,int y) {
        if (x<7 || y<17 || x>=97 || y>=107) return -1;
        return (y-17)/18*5+(x-7)/18;
    }

    public static Set<Integer> pestSlots(String text) {
        Set<Integer> slots=new HashSet<>();
        if (text.startsWith("Plots:")) for (String token:text.substring(6).split(",")) {
            try {
                int id=Integer.parseInt(token.strip());
                for (int i=0;i<25;i++) if (number(i)==id) slots.add(i);
            } catch (NumberFormatException ignored) {}
        }
        return slots;
    }

    private void bindProfile() {
        if (!FabricLoader.getInstance().isModLoaded("skyblock-api")) return;
        try {
            var api=Class.forName("tech.thatgravyboat.skyblockapi.api.profile.profile.ProfileAPI");
            profileApi=api.getField("INSTANCE").get(null);
            profileId=api.getMethod("getProfileUuid");
        } catch (ReflectiveOperationException ignored) {
            profileId=null;
        }
    }

    private void profile(UUID id) {
        if (id==null || id.equals(current) || id.equals(new UUID(0,0))) return;
        commands.cancel(this);
        current=id;
        book.select(id);
    }

    @Override public void clearWorld() {
        commands.cancel(this);
        book.clear();
        current=null;
        apiKnown=false;
        inGarden=false;
    }
    @Override public void stop() { clearWorld(); }

    @Override public void tick() {
        var client=Minecraft.getInstance();
        if (LocationFeed.current()!=LocationFeed.Area.GARDEN && gardenArea(client)==null) {
            if (inGarden) clearWorld();
            return;
        }
        inGarden=true;
        refreshProfile();
    }

    void refreshProfile() {
        if (profileId==null) return;
        try {
            var id=(UUID)profileId.invoke(profileApi);
            if (id!=null) {
                profile(id);
                apiKnown=true;
            } else if (apiKnown) clearWorld();
        } catch (ReflectiveOperationException ignored) {
            profileId=null;
            clearWorld();
        }
    }

    void action(String command,boolean teleport) {
        var client=Minecraft.getInstance();
        if (client.player==null || gardenArea(client)==null || !(client.gui.screen() instanceof InventoryScreen)) return;
        if (command.length()>256 || command.chars().anyMatch(Character::isISOControl)) return;
        if (teleport && close.get()) client.gui.screen().onClose();
        var level=client.level;
        var profile=current;
        commands.click(this,command,Util.getMillis(),()->{
            if (level!=client.level || gardenArea(client)==null) return false;
            return Objects.equals(profile,current);
        },client.player.connection::sendCommand);
    }

    public static void register(ModuleRegistry modules) {
        var entry=modules.entries().stream().filter(e->e.id().equals("plots")).findFirst().orElseThrow();
        var plots=(GardenPlots)entry.feature();
        plots.bindProfile();
        ClientReceiveMessageEvents.GAME.register((message,overlay)->{
            if (!entry.active() || overlay || Minecraft.getInstance().level==null) return;
            String line=ChatFormatting.stripFormatting(message.getString());
            if (line.matches("Profile ID: [a-fA-F0-9-]{36}") && SkyBlock.active(Minecraft.getInstance())) {
                try { plots.profile(UUID.fromString(line.substring(12))); }
                catch (IllegalArgumentException ignored) {}
            }
        });
        ScreenEvents.AFTER_INIT.register((client,screen,width,height)->{
            if (screen instanceof ContainerScreen menu && screen.getTitle().getString().trim().equals("Configure Plots")
                    && menu.getMenu().getRowCount()>=5) {
                var openedWorld=client.level;
                var openedProfile=plots.current;
                ScreenEvents.remove(screen).register(s->{
                    if (entry.active() && client.player!=null && openedWorld==client.level && gardenArea(client)!=null) {
                        plots.refreshProfile();
                        if (Objects.equals(openedProfile,plots.current)) plots.book.capture(menu.getMenu());
                    }
                });
                return;
            }
            if (!(screen instanceof InventoryScreen inventory)) return;
            var clicks=((ContainerClicks.Host)inventory).u0addons$clicks();
            if (!entry.active() && !clicks.gardenPressed()) return;
            var panel=new GardenPlotsWidget(plots,inventory);
            ScreenEvents.remove(screen).register(s->clicks.clear());
            ScreenEvents.afterExtract(screen).register((s,g,mx,my,delta)->{
                if (entry.active() && visible(client)) panel.draw(g,mx,my,delta);
            });
            ScreenMouseEvents.allowMouseClick(screen).register((s,event)->{
                if (!entry.active() || !visible(client) || !panel.click(event,clicks.gardenPressed())) return true;
                if (client.gui.screen()==s) clicks.gardenClick(event.button());
                return false;
            });
            ScreenMouseEvents.allowMouseDrag(screen).register((s,event,x,y)->{
                if (!clicks.gardenHeld(event.button())) return true;
                if (entry.active() && visible(client)) panel.drag(event);
                return false;
            });
            ScreenMouseEvents.allowMouseRelease(screen).register((s,event)->{
                if (!clicks.releaseGarden(event.button())) return true;
                panel.release(event);
                return false;
            });
        });
    }

    public static boolean visible(Minecraft client) {
        return client.player!=null && !client.gui.hud.isHidden() && client.player.containerMenu.getCarried().isEmpty()
            && !client.player.getRecipeBook().isOpen(RecipeBookType.CRAFTING) && gardenArea(client)!=null;
    }

    private static String gardenArea(Minecraft client) {
        var location=LocationFeed.current();
        if (location!=LocationFeed.Area.UNKNOWN) return location==LocationFeed.Area.GARDEN?"Garden":null;
        var sidebar=SkyBlock.sidebar(client);
        if (sidebar==null) return null;
        String area=currentArea(client);
        if (area.equals("The Garden") || area.equals("Garden") || area.startsWith("Plot - ")) return area;
        var tab=client.gui.hud.getTabList();
        for (var row:((TabAccess)tab).u0addonsRows()) {
            String text=ChatFormatting.stripFormatting(tab.getNameForDisplay(row).getString()).strip();
            if (text.matches("Area: (The )?Garden")) return area;
        }
        return null;
    }

    static String currentArea(Minecraft client) {
        var sidebar=SkyBlock.sidebar(client);
        if (sidebar==null) return "";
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
        return area;
    }
}
