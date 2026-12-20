// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker FancyStatusBars / StatusBarTracker, adapted 2026-12-19 to render-only filtering.
package dev.u0addons.feature.skyblock;

import dev.u0addons.hud.HudEditorScreen;
import dev.u0addons.module.ModuleRegistry;
import java.util.*;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class StatusDisplay {
    private static final Map<Stats,ModuleRegistry.Entry> entries=new EnumMap<>(Stats.class);
    private static final Pattern FORMAT=Pattern.compile("§[0-9a-fk-orA-FK-OR]");

    public static void register(ModuleRegistry modules) {
        for (var entry:modules.entries()) {
            if (entry.feature() instanceof StatWidget widget) entries.put(widget.stat,entry);
        }
        HudElementRegistry.replaceElement(VanillaHudElements.HEALTH_BAR,original->(g,delta)->{
            if (!replaces(Stats.HEALTH)) original.extractRenderState(g,delta);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.FOOD_BAR,original->(g,delta)->{
            if (!replaces(Stats.MANA)) original.extractRenderState(g,delta);
        });
    }

    private static boolean replaces(Stats stat) {
        return entries.get(stat).active() && !(Minecraft.getInstance().gui.screen() instanceof HudEditorScreen)
            && SkyBlock.read(stat)!=null;
    }

    public static Component overlay(Component source) {
        if (source==null || entries.isEmpty()) return source;
        var flags=EnumSet.noneOf(Stats.class);
        for (var entry:entries.entrySet()) {
            if (entry.getKey()!=Stats.SPEED && entry.getValue().active()) flags.add(entry.getKey());
        }
        if (flags.isEmpty() || !SkyBlock.active(Minecraft.getInstance())
                || Minecraft.getInstance().gui.screen() instanceof HudEditorScreen) return source;
        return filter(source,flags);
    }

    // Match across styled siblings, but remove only the portion represented by each HUD.
    public static Component filter(Component source,Set<Stats> flags) {
        String raw=source.getString();
        String plain=FORMAT.matcher(raw).replaceAll("");
        BitSet hidden=new BitSet();
        for (var stat:flags) {
            if (stat==Stats.SPEED || stat.parse(plain)==null) continue;
            var match=stat.pattern.matcher(plain);
            if (!match.find()) continue;
            int end=match.end();
            if (stat==Stats.HEALTH && plain.startsWith("+",end)) end--;
            hidden.set(match.start(),end);
        }
        if (hidden.isEmpty()) return source;
        int first=0,last=plain.length();
        while (first<last && (hidden.get(first) || Character.isWhitespace(plain.charAt(first)))) first++;
        if (first==last) return null;
        while (hidden.get(last-1) || Character.isWhitespace(plain.charAt(last-1))) last--;

        var result=Component.empty();
        int index=0;
        for (var part:source.toFlatList()) {
            String text=part.getString();
            var kept=new StringBuilder();
            var codes=FORMAT.matcher(text);
            for (int i=0;i<text.length();) {
                if (text.charAt(i)=='§' && codes.region(i,text.length()).lookingAt()) {
                    kept.append(codes.group());
                    i=codes.end();
                    continue;
                }
                if (index>=first && index<last && !hidden.get(index)) kept.append(text.charAt(i));
                index++;
                i++;
            }
            if (!kept.isEmpty()) result.append(Component.literal(kept.toString()).setStyle(part.getStyle()));
        }
        return result;
    }
}
