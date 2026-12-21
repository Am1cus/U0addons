package dev.u0addons.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.AbstractWidget;
import java.util.ArrayList;
import java.util.List;

abstract class NavPanel extends Panel {
    int left,top,w,h,offset,limit;
    private int trackX,trackY,travel,thumb;
    private double grab=-1;
    private int pitch, first, last;
    private final List<Integer> positions=new ArrayList<>();
    int displacement;

    NavPanel(String title,Panel parent) { super(title,parent.style); }

    void frame(int maxWidth,int maxHeight) {
        w=Math.min(width-10,maxWidth);
        h=Math.min(height-10,maxHeight);
        left=(width-w)/2;
        top=(height-h)/2;
        limit=first=last=displacement=0;
        positions.clear();
    }

    void scrollBar(int y,int length,int rows,int total) {
        trackX=left+w-12;
        trackY=y;
        limit=Math.max(0,total-rows);
        offset=Math.clamp(offset,0,limit);
        thumb=Math.max(12,length*rows/Math.max(1,total));
        travel=length-thumb;
        pitch=length/rows;
        first=children().size();
    }

    void finishRows() {
        last=children().size();
        for (int i=first;i<last;i++) {
            var row=(Action)children().get(i);
            row.clipTop=trackY;
            row.clipBottom=trackY+travel+thumb;
            positions.add(row.getY());
        }
    }

    @Override
    void draw(GuiGraphicsExtractor g,int mx,int my,float delta) {
        for (int i=0;i<children().size();i++) {
            var widget=(AbstractWidget)children().get(i);
            if (i>=first && i<last) {
                if (i==first) g.enableScissor(left,trackY,left+w,trackY+travel+thumb);
                widget.setY(positions.get(i-first)+displacement);
                widget.visible=widget.getY()+widget.getHeight()>trackY && widget.getY()<trackY+travel+thumb;
            }
            widget.extractRenderState(g,mx,my,delta);
            if (first<last && i==last-1) g.disableScissor();
        }
    }

    private int thumbY() { return trackY+offset*travel/limit; }
    void backdrop(GuiGraphicsExtractor g,String title) {
        if (limit>0) {
            float shown=motion.to("navScroll",offset,.17);
            displacement=grab>=0?0:Math.round(Math.clamp(offset-shown,-1f,1f)*pitch);
            if (grab>=0) motion.start("navScroll",offset);
        } else displacement=0;
        glass.window(g,left,top,w,h,style);
        text(g,title,left+10,top+10,ink());
        if (limit>0) {
            glass.round(g,trackX+2,thumbY(),2,thumb,0x7affffff);
        }
    }
    private void scroll(int next) {
        offset=Math.clamp(next,0,limit);
        refresh=true;
    }
    public boolean scrollAt(double x,double y,double dx,double dy) {
        if (limit==0 || x<left || x>=left+w || y<trackY || y>=trackY+travel+thumb) return false;
        scroll(offset-(int)Math.signum(dy));
        return true;
    }
    public boolean click(MouseButtonEvent e,boolean twice) {
        if (limit>0 && e.button()==InputConstants.MOUSE_BUTTON_LEFT && e.x()>=trackX-2 && e.x()<trackX+8
                && e.y()>=trackY && e.y()<trackY+travel+thumb) {
            grab=e.y()-thumbY();
            if (grab<0 || grab>=thumb) grab=thumb/2.0;
            return drag(e,0,0);
        }
        return super.click(e,twice);
    }
    public boolean drag(MouseButtonEvent e,double dx,double dy) {
        if (grab<0) return super.drag(e,dx,dy);
        scroll((int)Math.round((e.y()-trackY-grab)*limit/travel));
        return true;
    }
    public boolean release(MouseButtonEvent e) {
        if (grab<0) return super.release(e);
        grab=-1;
        return true;
    }
}
