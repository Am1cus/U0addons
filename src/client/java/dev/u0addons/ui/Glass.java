package dev.u0addons.ui;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public final class Glass {
    private static final Map<String,Identifier> sprites=new HashMap<>();
    public float alpha=1;

    int fade(int color) {
        return ARGB.color(Math.round((color>>>24)*alpha),color);
    }
    void icon(GuiGraphicsExtractor g,String shape,int x,int y,int w,int h,int color) {
        if (w<=0 || h<=0 || alpha<=0) return;
        var id=sprites.computeIfAbsent(shape,s->Identifier.fromNamespaceAndPath("u0addons","settings/"+s));
        g.blitSprite(RenderPipelines.GUI_TEXTURED,id,x,y,w,h,fade(color));
    }
    void round(GuiGraphicsExtractor g,int x,int y,int w,int h,int color) {
        icon(g,h>=26 && w>=26?"r12":h>=14 && w>=14?"r7":"r4",x,y,w,h,color);
    }
    public void window(GuiGraphicsExtractor g,int x,int y,int w,int h,Appearance style) {
        for(int i=8;i>=2;i-=2) round(g,x-i,y+3-i,w+2*i,h+2*i,0x0d000000);
        round(g,x-1,y-1,w+2,h+2,0x38ffffff);
        round(g,x,y,w,h,ARGB.color(style.opacity.get()*255/100,0x141720));
        g.fill(x+12,y,x+w-12,y+1,fade(0x20ffffff));
    }
}
