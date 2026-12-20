// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker contributors, GardenPlots.java. U0addons 2026-12-19: local profile snapshots.
package dev.u0addons.feature.skyblock;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import dev.u0addons.config.ConfigStore;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.*;
import org.slf4j.LoggerFactory;

final class PlotBook {
    record Plot(String name,ItemStack icon,int custom) {}
    private Plot[] plots=new Plot[25];
    private ConfigStore file;
    private UUID profile;
    int revision;

    Plot get(int i) { return plots[i]; }
    void clear() {
        plots=new Plot[25];
        file=null;
        profile=null;
        revision++;
    }

    void select(UUID id) {
        if (id==null || id.equals(profile)) return;
        Plot[] pending=profile==null && Arrays.stream(plots).anyMatch(Objects::nonNull)?plots:null;
        clear();
        profile=id;
        var directory=FabricLoader.getInstance().getConfigDir().resolve("u0addons/garden");
        try {
            java.nio.file.Files.createDirectories(directory);
        } catch (java.io.IOException ex) {
            LoggerFactory.getLogger("u0addons").warn("Cannot create Garden directory",ex);
            if (pending!=null) plots=pending;
            return;
        }
        file=new ConfigStore(directory.resolve(id+".properties"));
        var ops=Minecraft.getInstance().level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        for (int i=0;i<25;i++) {
            String name=file.get(i+".name","");
            if (name.isBlank()) continue;
            try {
                var image=JsonParser.parseString(file.get(i+".icon","null"));
                var stack=ItemStack.CODEC.parse(ops,image).getOrThrow();
                int custom=Integer.parseInt(file.get(i+".custom","0"));
                plots[i]=new Plot(name,stack,custom>=0 && custom<14?custom:0);
            } catch (RuntimeException ex) {
                LoggerFactory.getLogger("u0addons").warn("Cannot load Garden slot {}",i,ex);
            }
        }
        if (pending!=null) {
            for (int i=0;i<25;i++) {
                Plot value=pending[i];
                if (value==null) continue;
                int choice=value.custom()==0 && plots[i]!=null?plots[i].custom():value.custom();
                plots[i]=new Plot(value.name(),value.icon(),choice);
            }
            save();
        }
    }

    void capture(ChestMenu menu) {
        Plot[] next=plots.clone();
        int found=0;
        for (int i=0;i<25;i++) {
            if (i==12) continue;
            var stack=menu.getSlot(GardenPlots.menuSlot(i)).getItem();
            if (stack.isEmpty()) continue;
            if (stack.is(Items.STAINED_GLASS_PANE.red()) ||
                stack.is(Items.STAINED_GLASS_PANE.black()) || stack.is(Items.OAK_BUTTON)) {
                next[i]=null;
                continue;
            }
            String[] parts=ChatFormatting.stripFormatting(stack.getHoverName().getString()).split("-",2);
            if (parts.length!=2 || parts[1].isBlank()) continue;
            var icon=new ItemStack(stack.getItem());
            icon.copyFrom(DataComponents.PROFILE,stack);
            icon.copyFrom(DataComponents.ITEM_MODEL,stack);
            icon.copyFrom(DataComponents.CUSTOM_MODEL_DATA,stack);
            next[i]=new Plot(parts[1].strip(),icon,plots[i]==null?0:plots[i].custom());
            found++;
        }
        if (found==0) return;
        plots=next;
        revision++;
        save();
    }

    void customize(int i,int choice) {
        var plot=plots[i];
        if (plot==null) return;
        plots[i]=new Plot(plot.name(),plot.icon(),choice);
        revision++;
        save();
    }

    private void save() {
        if (file==null) return;
        var ops=Minecraft.getInstance().level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        for (int i=0;i<25;i++) {
            var plot=plots[i];
            file.put(i+".name",plot==null?"":plot.name());
            file.put(i+".custom",plot==null?0:plot.custom());
            file.put(i+".icon",plot==null?"":ItemStack.CODEC.encodeStart(ops,plot.icon()).getOrThrow().toString());
        }
        file.save();
    }
}
