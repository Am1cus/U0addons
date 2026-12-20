// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors. Adapted for U0addons, 2026-12-20.
package dev.u0addons.feature.nav;

import java.util.*;
import com.google.gson.Gson;
import dev.u0addons.config.ConfigStore;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.item.ItemParser;
import com.mojang.brigadier.StringReader;
import net.minecraft.world.item.*;

public final class NavItem {
    private static final Gson JSON=new Gson();
    public String id=UUID.randomUUID().toString(), name="Garden", command="/warp garden", tooltip="Garden", title="none";
    public boolean enabled=true, confirm, close, text, background=true;
    public int anchor=1, x=8, y=0, width=22, height=22, size=16;
    public String color="#FFFFFF";
    public Icon icon=new Icon("minecraft:wheat");

    public static final class Icon {
        public String item, components;
        public int count=1;
        public Icon(String item) { this(item,"[]"); }
        public Icon(String item,String components) { this.item=item; this.components=components; }

        public ItemStack stack() {
            try {
                var input=new StringReader(item+components);
                var result=new ItemParser(Minecraft.getInstance().level.registryAccess()).parse(input);
                if (input.canRead()) return ItemStack.EMPTY;
                var stack=new ItemStack(result.item(),Math.clamp(count,1,99));
                stack.applyComponents(result.components());
                return stack;
            } catch (Exception ignored) { return ItemStack.EMPTY; }
        }
    }

    public NavItem() {}
    private NavItem(boolean confirm,Icon icon,String command,String tooltip) {
        this(confirm,icon,"none",command,tooltip);
    }
    private NavItem(boolean confirm,Icon icon,String title,String command,String tooltip) {
        this.confirm=confirm;
        this.icon=icon;
        this.title=title;
        this.command=command;
        name=this.tooltip=tooltip;
    }

    public String normalized() {
        if (command.chars().anyMatch(Character::isISOControl)) return "";
        String value=org.apache.commons.lang3.StringUtils.normalizeSpace(command);
        if (!value.startsWith("/") || value.startsWith("//") || value.length()>256) return "";
        return value.substring(1).strip();
    }

    public NavItem copy() { return JSON.fromJson(JSON.toJson(this),NavItem.class); }
    public static ArrayList<NavItem> load(ConfigStore config,boolean custom) {
        String raw=config.get(custom?"buttons.items":"quicknav.items","");
        if (!raw.isEmpty()) {
            try {
                var items=JSON.fromJson(raw,NavItem[].class);
                if (custom || items.length==14) return new ArrayList<>(List.of(items));
            } catch (RuntimeException ignored) {}
        }
        return custom?new ArrayList<>():defaults();
    }

    public static boolean save(ConfigStore config,List<NavItem> fixed,List<NavItem> extra) {
        return config.commit(Map.of("quicknav.items",JSON.toJson(fixed),"buttons.items",JSON.toJson(extra)));
    }

    public static ArrayList<NavItem> defaults() {
        return new ArrayList<>(List.of(
            new NavItem(false, new Icon("minecraft:diamond_sword"), "Your Skills", "/skills", "Skills"),
            new NavItem(false, new Icon("minecraft:painting"), "Collections", "/collection", "Collections"),
            new NavItem(false, new Icon("minecraft:bone"), "(?:\\(\\d+/\\d+\\) )?Pets", "/pets", "Pets"),
            new NavItem(false, new Icon("minecraft:leather_chestplate", "[minecraft:dyed_color=8991416]"), "\\(\\d+/\\d+\\) Armor Sets", "/armor", "Armor Sets"),
            new NavItem(false, new Icon("minecraft:player_head", "[minecraft:profile={id:[I;-2081424676,-57521078,-2073572414,158072763],name:\"\",properties:[{name:\"textures\",value:\"ewogICJ0aW1lc3RhbXAiIDogMTU5MTMxMDU4NTYwOSwKICAicHJvZmlsZUlkIiA6ICI0MWQzYWJjMmQ3NDk0MDBjOTA5MGQ1NDM0ZDAzODMxYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJNZWdha2xvb24iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODBhMDc3ZTI0OGQxNDI3NzJlYTgwMDg2NGY4YzU3OGI5ZDM2ODg1YjI5ZGFmODM2YjY0YTcwNjg4MmI2ZWMxMCIKICAgIH0KICB9Cn0=\"}]}]"), "Sack of Sacks", "/sacks", "Sacks"),
            new NavItem(false, new Icon("minecraft:player_head", "[minecraft:profile={name:\"5da6bec64bd942bc\",id:[I;1571208902,1272529596,-1566400349,-679283814],properties:[{name:\"textures\",value:\"eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTYxYTkxOGMwYzQ5YmE4ZDA1M2U1MjJjYjkxYWJjNzQ2ODkzNjdiNGQ4YWEwNmJmYzFiYTkxNTQ3MzA5ODVmZiJ9fX0=\"}]}]"), "Accessory Bag(?: \\(\\d/\\d\\))?", "/accessories", "Accessories"),
            new NavItem(false, new Icon("minecraft:ender_chest"), "(?:Rift )?Storage(?: \\(\\d/\\d\\))?", "/storage", "Storage"),
            new NavItem(true, new Icon("minecraft:player_head", "[minecraft:profile={name:\"421a8ef40eff47f4\",id:[I;1109036788,251611124,-2126904485,-130621758],properties:[{name:\"textures\",value:\"eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzljODg4MWU0MjkxNWE5ZDI5YmI2MWExNmZiMjZkMDU5OTEzMjA0ZDI2NWRmNWI0MzliM2Q3OTJhY2Q1NiJ9fX0=\"}]}]"), "/is", "Home"),
            new NavItem(true, new Icon("minecraft:player_head", "[minecraft:profile={name:\"e30e30d02878417c\",id:[I;-485609264,678969724,-1929747597,-718202427],properties:[{name:\"textures\",value:\"eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjQ4ODBkMmMxZTdiODZlODc1MjJlMjA4ODI2NTZmNDViYWZkNDJmOTQ5MzJiMmM1ZTBkNmVjYWE0OTBjYjRjIn19fQ==\"}]}]"), "/warp garden", "Garden"),
            new NavItem(true, new Icon("minecraft:player_head", "[minecraft:profile={id:[I;-300151517,-631415889,-1193921967,-1821784279],name:\"\",properties:[{name:\"textures\",value:\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDdjYzY2ODc0MjNkMDU3MGQ1NTZhYzUzZTA2NzZjYjU2M2JiZGQ5NzE3Y2Q4MjY5YmRlYmVkNmY2ZDRlN2JmOCJ9fX0=\"}]}]"), "/hub", "Skyblock Hub"),
            new NavItem(true, new Icon("minecraft:player_head", "[minecraft:profile={id:[I;1605800870,415127827,-1236127084,15358548],name:\"\",properties:[{name:\"textures\",value:\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzg5MWQ1YjI3M2ZmMGJjNTBjOTYwYjJjZDg2ZWVmMWM0MGExYjk0MDMyYWU3MWU3NTQ3NWE1NjhhODI1NzQyMSJ9fX0=\"}]}]"), "/warp dungeon_hub", "Dungeons Hub"),
            new NavItem(false, new Icon("minecraft:gold_block"), "^(?:Auctions Browser|Co-op Auction House|Auction House|Manage Auctions|Your Bids|BIN Auction View|Auction View|Auctions:.*)$", "/ah", "Auction House"),
            new NavItem(false, new Icon("minecraft:player_head", "[minecraft:profile={id:[I;-562285948,532499670,-1705302742,775653035],name:\"\",properties:[{name:\"textures\",value:\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmZlMmRjZGE0MWVjM2FmZjhhZjUwZjI3MmVjMmUwNmE4ZjUwOWUwZjgwN2YyMzU1YTFmNWEzM2MxYjY2ZTliNCJ9fX0=\"}]}]"), "(?:Co-op )?Bazaar .*", "/bz", "Bazaar"),
            new NavItem(false, new Icon("minecraft:crafting_table"), "Craft Item", "/craft", "Crafting Table")
        ));
    }
}
