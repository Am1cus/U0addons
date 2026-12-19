// SPDX-License-Identifier: LGPL-3.0-or-later
// Adapted from Skyblocker StatusBarTracker, 2026-12-19. No prediction or message rewriting.
package dev.u0addons.feature.skyblock;

import java.util.regex.Pattern;

public enum Stats {
    HEALTH("Health","生命", "([0-9,]+)/([0-9,]+)[❤\uE010]", "#FF0000","#FF5555","#FFDC00", 830,1000),
    MANA("Mana","魔力", "([0-9,]+)/([0-9,]+)[✎\uE003](?: *(?:Mana\\b|([0-9,]+)[ʬ\uE017]))?", "#00FFFF","#55FFFF","#B400FF", 350,500),
    DEFENSE("Defense","防御", "([0-9,]+)[❈\uE008](?: +Defense\\b)?", "#FFFFFF","#B9B9B9",null, 735,0),
    SPEED("Speed","速度", "^ *Speed: *[✦\uE022]?([0-9,]+) *$", "#FFFFFF","#B9B9B9",null, 319,400);

    public final String title;
    final String label, color, text, extra;
    final Pattern pattern;
    final Value sample;
    Stats(String title,String label,String regex,String color,String text,String extra,int value,int max) {
        this.title=title;
        this.label=label;
        this.color=color;
        this.text=text;
        this.extra=extra;
        pattern=Pattern.compile(regex);
        sample=new Value(value,max,extra==null?0:50);
    }
    public String description() { return label+" · "+(this==SPEED?"Tab 中的 Speed":"SkyBlock 动作栏"); }
    public String id() { return title.toLowerCase(java.util.Locale.ROOT); }
    public record Value(int value,int max,int overflow) {}

    public Value parse(String line) {
        var match=pattern.matcher(line.replaceAll("§[0-9a-fk-orA-FK-OR]",""));
        if (!match.find()) return null;
        try {
            int value=Integer.parseInt(match.group(1).replace(",",""));
            int max=match.groupCount()>1?Integer.parseInt(match.group(2).replace(",","")):0;
            if (match.groupCount()>1 && max==0) return null;
            int overflow=this==MANA && match.group(3)!=null?Integer.parseInt(match.group(3).replace(",","")):0;
            if (this==HEALTH) return new Value(Math.min(value,max),max,Math.max(0,value-max));
            if (overflow>Integer.MAX_VALUE-value) return null;
            return new Value(value,max,overflow);
        } catch (NumberFormatException ignored) { return null; }
    }
}
