// SPDX-License-Identifier: LGPL-3.0-or-later
// Skyblocker FancyStatusBars and BarPositioner adapted for U0addons, 2026-12-19.
package dev.u0addons.feature.skyblock;

import dev.u0addons.config.*;
import dev.u0addons.hud.*;
import dev.u0addons.module.Feature;
import java.awt.Color;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class StatWidget implements Feature, HudWidget {
    private final Stats stat;
    private final HudLayout layout;
    private final Setting<Boolean> anchor, max, overflow;
    private final Setting<Integer> width, speedScale;
    private final Setting<String> icon, text, direction, color, extra, ink, mana;
    private final List<Setting<?>> options=new ArrayList<>();
    private StatusBar bar;

    public StatWidget(ConfigStore c,Stats stat) {
        this.stat=stat;
        String key=stat.id()+".";
        layout=new HudLayout(c,stat.id(),.5,.8,100);
        anchor=layout.anchor(c,stat.id());
        width=Setting.range(c,key+"width","宽度",stat.extra==null?48:90,25,182,1);
        icon=Setting.choice(c,key+"icon","图标","LEFT","RIGHT","OFF")
            .labels(Map.of("LEFT","左","RIGHT","右","OFF","隐藏"));
        text=Setting.choice(c,key+"text","文字","BAR_CENTER","CENTER","LEFT","RIGHT","OFF")
            .labels(Map.of("BAR_CENTER","条内居中","CENTER","整体居中","LEFT","左","RIGHT","右","OFF","隐藏"));
        direction=Setting.choice(c,key+"direction","填充方向","LEFT_TO_RIGHT","RIGHT_TO_LEFT","FROM_MIDDLE")
            .labels(Map.of("LEFT_TO_RIGHT","向右","RIGHT_TO_LEFT","向左","FROM_MIDDLE","从中间"));
        max=Setting.toggle(c,key+"max","显示上限",false);
        overflow=Setting.toggle(c,key+"overflow","分列溢出",false);
        color=Setting.color(c,key+"color","填充色",stat.color);
        extra=Setting.color(c,key+"extra","溢出色",stat.extra==null?"#FFFFFF":stat.extra);
        ink=Setting.color(c,key+"ink","文字色",stat.text);
        mana=Setting.choice(c,key+"mode","溢出模式","ORIGINAL","ACCURATE","IN_FRONT")
            .labels(Map.of("ORIGINAL","原始","ACCURATE","按总量","IN_FRONT","魔力在前"));
        speedScale=Setting.range(c,key+"scale","满条刻度",400,100,500,10);
        options.addAll(List.of(layout.percent,anchor,width,icon,text,direction,color,ink));
        if (stat.extra!=null) options.addAll(List.of(max,overflow,extra));
        if (stat==Stats.MANA) options.add(mana);
        if (stat==Stats.SPEED) options.add(speedScale);
    }

    public List<Setting<?>> settings() { return options; }
    public List<HudWidget> widgets() { return List.of(this); }
    public HudLayout layout() { return layout; }
    public String label() { return stat.title; }

    public void preview(GuiGraphicsExtractor g,int x,int y,int w,int h) {
        float scale=Math.min(1f,(w-8f)/width.get());
        paint(g,x+(w-Math.round(width.get()*scale))/2,y+(h-13)/2,scale,stat.sample);
    }

    public HudLayout.Box draw(GuiGraphicsExtractor g,boolean preview) {
        var v=preview?stat.sample:SkyBlock.read(stat);
        if (v==null) return null;
        float scale=Math.min(layout.percent.get()/100f,g.guiWidth()/(float)width.get());
        int w=Math.round(width.get()*scale), h=Math.round(13*scale);
        var box=layout.place(g.guiWidth(),g.guiHeight(),w,h);
        if (anchor.get()) {
            int mid=g.guiWidth()/2;
            int x=switch(stat) {
                case HEALTH -> mid-1-w;
                case MANA -> mid+1;
                case DEFENSE -> mid+94;
                case SPEED -> mid+144;
            };
            int bottom=stat.extra!=null?75:5;
            if (stat==Stats.SPEED && x+w>g.guiWidth()) {
                x=mid+94;
                bottom+=h+2;
            }
            box=new HudLayout.Box(Math.clamp(x,0,g.guiWidth()-w),g.guiHeight()-bottom-h,w,h);
        }
        paint(g,box.x(),box.y(),scale,v);
        return box;
    }

    private void paint(GuiGraphicsExtractor g,int x,int y,float scale,Stats.Value v) {
        if (bar==null) bar=switch(stat) {
            case HEALTH -> new StatusBar.HealthStatusBar();
            case MANA -> new StatusBar.ManaStatusBar();
            default -> new StatusBar(stat.id());
        };
        bar.renderWidth=width.get();
        bar.iconPosition=StatusBar.IconPosition.valueOf(icon.get());
        bar.textPosition=StatusBar.TextPosition.valueOf(text.get());
        bar.direction=StatusBar.Direction.valueOf(direction.get());
        bar.colors[0]=Color.decode(color.get());
        bar.colors[1]=Color.decode(extra.get());
        bar.textColor=Color.decode(ink.get());
        bar.showMax=max.get();
        bar.showOverflow=overflow.get();
        bar.inFront=mana.get().equals("IN_FRONT");
        bar.value=v.value();
        bar.max=v.max()>0?v.max():null;
        bar.overflow=v.overflow()>0?v.overflow():null;
        boolean accurate=stat==Stats.MANA && mana.get().equals("ACCURATE");
        float total=v.max()+(accurate?(float)v.overflow():0f);
        float fill=switch(stat) {
            case DEFENSE -> v.value()/(v.value()+100f);
            case SPEED -> v.value()/(float)speedScale.get();
            default -> (v.value()+(accurate?v.overflow():0))/total;
        };
        bar.fill=Math.min(1,fill);
        bar.overflowFill=total>0?Math.min(1,v.overflow()/total):0;
        g.pose().pushMatrix();
        g.pose().translate(x,y).scale(scale);
        bar.extractBar(g);
        bar.extractText(g);
        g.pose().popMatrix();
    }
}
