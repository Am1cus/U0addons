package dev.u0addons.feature.mask;

import dev.u0addons.config.*;
import dev.u0addons.hud.*;
import dev.u0addons.module.Feature;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CurrentMask implements Feature, HudWidget {
    public boolean enabledByDefault() { return true; }
    private final HudLayout layout;
    private final Setting<String> mode, color;
    private final Setting<Boolean> background;
    private final List<HudWidget> widgets = List.of(this);

    public CurrentMask(ConfigStore config) {
        layout = new HudLayout(config,"mask",.03,.08,100);
        mode = Setting.choice(config,"mask.mode","显示内容","BOTH","ICON","NAME")
            .labels(java.util.Map.of("BOTH","图标和名称","ICON","仅图标","NAME","仅名称"));
        color = Setting.color(config,"mask.color","强调色","#65E4CD");
        background = Setting.toggle(config,"mask.bg","显示背景",true);
    }

    public List<Setting<?>> settings() { return List.of(mode,layout.percent,color,background); }
    public List<HudWidget> widgets() { return widgets; }
    public HudLayout layout() { return layout; }
    public String label() { return "Current Mask"; }

    public HudLayout.Box draw(GuiGraphicsExtractor g, boolean preview) {
        return render(g,preview,0,0,0,0);
    }

    public void preview(GuiGraphicsExtractor g,int x,int y,int width,int height) {
        render(g,true,x,y,width,height);
    }

    private HudLayout.Box render(GuiGraphicsExtractor g,boolean preview,int x,int y,int width,int height) {
        var client = Minecraft.getInstance();
        var player = client.player;
        var head = preview ? new ItemStack(Items.DIAMOND_HELMET)
            : player == null ? ItemStack.EMPTY : player.getItemBySlot(EquipmentSlot.HEAD);
        if (head.isEmpty()) return null;
        var font = client.font;
        boolean icon = !mode.get().equals("NAME");
        int start = icon ? 26 : 7;
        float scale = layout.percent.get()/100f;
        int limit = Math.clamp((int)(g.guiWidth()/scale)-start-8,12,210);
        List<FormattedCharSequence> lines = mode.get().equals("ICON") ? List.of()
            : font.split(head.getHoverName(),limit);
        int w = start+6, h = Math.max(24,10+lines.size()*10);
        for (var line : lines) w = Math.max(w,start+6+font.width(line));
        if (preview) scale = Math.min(scale,Math.min((g.guiWidth()-12f)/w,(g.guiHeight()-6f)/h));
        var box = layout.place(g.guiWidth(),g.guiHeight(),Math.round(w*scale),Math.round(h*scale));
        if (width>0) {
            scale = Math.min(scale,Math.min((width-4f)/w,Math.max(1,height-2f)/h));
            box = new HudLayout.Box(x+(width-Math.round(w*scale))/2,y+(height-Math.round(h*scale))/2,w,h);
        }
        g.pose().pushMatrix();
        g.pose().translate(box.x(),box.y()).scale(scale);
        if (background.get()) g.fill(0,0,w,h,0xd4101925);
        g.fill(0,0,2,h,0xff000000 | Integer.parseInt(color.get().substring(1),16));
        if (icon) g.item(head,6,h/2-8);
        int baseline = (h-lines.size()*10)/2+1;
        for (var line : lines) {
            g.text(font,line,start,baseline,0xffffffff,true);
            baseline += 10;
        }
        g.pose().popMatrix();
        return box;
    }
}
