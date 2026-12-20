package dev.u0addons.hud;

import dev.u0addons.config.*;

public final class HudLayout {
    public final Setting<Double> x, y;
    public final Setting<Integer> percent;

    private Setting<Boolean> anchored;
    public Setting<Boolean> anchor(ConfigStore config,String id) {
        anchored=Setting.toggle(config,id+".anchor","快捷栏定位",true);
        return anchored;
    }

    public HudLayout(ConfigStore config, String id, double left, double top, int scale) {
        x = Setting.position(config,id+".x",left);
        y = Setting.position(config,id+".y",top);
        percent = Setting.range(config,id+".percent","组件缩放",scale,50,200,10);
    }

    public void reset() { x.reset(); y.reset(); percent.reset(); if (anchored!=null) anchored.reset(); }

    public void move(double left, double top, int freeWidth, int freeHeight) {
        if (anchored!=null) anchored.set(false);
        x.set(Math.clamp(left / Math.max(1, freeWidth), 0, 1));
        y.set(Math.clamp(top / Math.max(1, freeHeight), 0, 1));
    }

    public record Box(int x,int y,int width,int height) {
        public boolean contains(double mx,double my) {
            return mx >= x && mx < x+width && my >= y && my < y+height;
        }
    }

    public static <T> T hit(java.util.List<T> widgets, java.util.Map<T,Box> boxes, double x, double y) {
        for (var widget : widgets.reversed()) {
            var box = boxes.get(widget);
            if (box != null && box.contains(x, y)) return widget;
        }
        return null;
    }

    public Box place(int width,int height,int w,int h) {
        return new Box((int)Math.round(x.get()*Math.max(0,width-w)),
            (int)Math.round(y.get()*Math.max(0,height-h)),w,h);
    }
}
