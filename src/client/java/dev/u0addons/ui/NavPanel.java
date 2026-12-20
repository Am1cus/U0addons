package dev.u0addons.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

abstract class NavPanel extends Panel {
    int left,top,w,h,offset,limit;
    private int trackX,trackY,travel,thumb;
    private double grab=-1;

    NavPanel(String title) { super(title); }

    void frame(int maxWidth,int maxHeight) {
        w=Math.min(width-10,maxWidth);
        h=Math.min(height-10,maxHeight);
        left=(width-w)/2;
        top=(height-h)/2;
        limit=0;
    }

    void scrollBar(int y,int length,int rows,int total) {
        trackX=left+w-12;
        trackY=y;
        limit=Math.max(0,total-rows);
        offset=Math.clamp(offset,0,limit);
        thumb=Math.max(12,length*rows/Math.max(1,total));
        travel=length-thumb;
    }

    private int thumbY() { return trackY+offset*travel/limit; }
    void backdrop(GuiGraphicsExtractor g,String title) {
        g.fill(left,top,left+w,top+h,BASE);
        g.outline(left,top,w,h,LINE);
        text(g,title,left+10,top+10,MINT);
        if (limit>0) {
            g.fill(trackX,trackY,trackX+6,trackY+travel+thumb,FIELD);
            g.fill(trackX,thumbY(),trackX+6,thumbY()+thumb,MINT);
        }
    }
    private void scroll(int next) {
        offset=Math.clamp(next,0,limit);
        refresh=true;
    }
    public boolean mouseScrolled(double x,double y,double dx,double dy) {
        if (limit==0) return false;
        scroll(offset-(int)Math.signum(dy));
        return true;
    }
    public boolean mouseClicked(MouseButtonEvent e,boolean twice) {
        if (limit>0 && e.button()==InputConstants.MOUSE_BUTTON_LEFT && e.x()>=trackX-2 && e.x()<trackX+8
                && e.y()>=trackY && e.y()<trackY+travel+thumb) {
            grab=e.y()-thumbY();
            if (grab<0 || grab>=thumb) grab=thumb/2.0;
            return mouseDragged(e,0,0);
        }
        return super.mouseClicked(e,twice);
    }
    public boolean mouseDragged(MouseButtonEvent e,double dx,double dy) {
        if (grab<0) return super.mouseDragged(e,dx,dy);
        scroll((int)Math.round((e.y()-trackY-grab)*limit/travel));
        return true;
    }
    public boolean mouseReleased(MouseButtonEvent e) {
        if (grab<0) return super.mouseReleased(e);
        grab=-1;
        return true;
    }
}
