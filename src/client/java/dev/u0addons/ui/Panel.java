package dev.u0addons.ui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

abstract class Panel extends Screen {
    static final int WHITE=0xfff5f6fc, DIM=0xffbcc2d0, BASE=0xe6191c25,
        FIELD=0x19ffffff, LINE=0x24ffffff, RED=0xffff928b;
    final Appearance style;
    final Motion motion=new Motion();
    final Glass glass=new Glass();
    boolean refresh;
    private float scale=1, visibility;
    private boolean closing;
    private String tip, lastTip;
    private int tipX,tipY;

    Panel(String name,Appearance style) {
        super(Component.literal(name));
        this.style=style;
    }
    public boolean isPauseScreen() { return false; }

    public void added() {
        super.added();
        closing=false;
        scale=1;
        motion.reset();
        motion.start("open",0);
    }

    public void onClose() {
        if (!style.animations.get()) super.onClose();
        else closing=true;
    }

    public void tick() {
        if (closing && (!style.animations.get() || visibility<.012f)) {
            super.onClose();
            return;
        }
        refreshWidgets();
    }

    private void refreshWidgets() {
        if (refresh) {
            refresh=false;
            rebuildWidgets();
        }
    }

    protected void extractBlurredBackground(GuiGraphicsExtractor g) {
        motion.frame(System.nanoTime(),style);
        visibility=motion.to("open",closing?0:1,closing?.21:.31);
        style.blur(g,visibility);
    }
    protected void extractMenuBackground(GuiGraphicsExtractor g) {
        g.fill(0,0,width,height,ARGB.color(Math.round(65*visibility),0x070b14));
    }

    private double local(double p,int size) { return (p-size*.5)/scale+size*.5; }
    private MouseButtonEvent local(MouseButtonEvent e) {
        return new MouseButtonEvent(local(e.x(),width),local(e.y(),height),e.buttonInfo());
    }
    public final boolean mouseClicked(MouseButtonEvent e,boolean twice) {
        closing=false;
        refreshWidgets();
        return click(local(e),twice);
    }
    public final boolean mouseDragged(MouseButtonEvent e,double x,double y) { return drag(local(e),x/scale,y/scale); }
    public final boolean mouseReleased(MouseButtonEvent e) { return release(local(e)); }
    public final boolean mouseScrolled(double x,double y,double dx,double dy) {
        return scrollAt(local(x,width),local(y,height),dx,dy);
    }
    boolean click(MouseButtonEvent e,boolean twice) { return super.mouseClicked(e,twice); }
    boolean drag(MouseButtonEvent e,double x,double y) { return super.mouseDragged(e,x,y); }
    boolean release(MouseButtonEvent e) { return super.mouseReleased(e); }
    boolean scrollAt(double x,double y,double dx,double dy) { return super.mouseScrolled(x,y,dx,dy); }

    public final void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        refreshWidgets();
        scale=.96f+.04f*visibility;
        glass.alpha=visibility;
        tip=null;
        g.pose().pushMatrix();
        g.pose().translate(width*.5f,height*.5f).scale(scale).translate(-width*.5f,-height*.5f);
        int x=(int)Math.floor(local(mx,width)),y=(int)Math.floor(local(my,height));
        draw(g,x,y,delta);
        tooltip(g,x,y);
        g.pose().popMatrix();
    }
    void draw(GuiGraphicsExtractor g,int mx,int my,float delta) {
        super.extractRenderState(g,mx,my,delta);
    }

    void hint(String value) { tip=value; }
    private void tooltip(GuiGraphicsExtractor g,int mx,int my) {
        float fade=motion.to("tip",tip==null?0:1,.16);
        if (tip!=null) {
            lastTip=tip;
            tipX=mx;
            tipY=my;
        }
        if (lastTip==null || fade<.02f) return;
        int w=Math.min(width-16,font.width(lastTip)+14);
        var lines=font.split(Component.literal(lastTip),w-12);
        int h=lines.size()*11+7;
        int x=Math.clamp(tipX+6,5,width-w-5),y=tipY+14+h>height?tipY-h-5:tipY+14;
        g.nextStratum();
        glass.alpha*=fade;
        glass.round(g,x,y,w,h,0xf9323540);
        for(var line:lines) {
            g.text(font,line,x+6,y+4,glass.fade(WHITE),false);
            y+=11;
        }
        glass.alpha=visibility;
    }

    int accent() { return style.accent(); }
    int ink() {
        int c=accent();
        return ARGB.srgbLerp(ARGB.green(c)<125?.68f:.25f,c,WHITE);
    }
    void text(GuiGraphicsExtractor g,String value,int x,int y,int color) {
        if (glass.alpha>.02f) g.text(font,value,x,y,glass.fade(color),false);
    }
    void fit(GuiGraphicsExtractor g,String value,int x,int y,int width,int color) {
        float s=Math.min(1f,(float)width/Math.max(1,font.width(value)));
        g.pose().pushMatrix();
        g.pose().translate(x,y+4*(1-s)).scale(s);
        text(g,value,0,0,color);
        g.pose().popMatrix();
    }

    void heading(GuiGraphicsExtractor g,String value,int x,int y,int width) {
        float scale=Math.min(1.3f,(float)width/Math.max(1,font.width(value)));
        g.pose().pushMatrix();
        g.pose().translate(x,y).scale(scale);
        text(g,value,0,0,WHITE);
        g.pose().popMatrix();
    }

    class Input extends EditBox {
        private final boolean search;
        Input(int x,int y,int w,int h,String name) {
            super(Panel.this.font,x,y,w,h,Component.literal(name));
            search=name.equals("搜索");
            setBordered(false);
            setTextColor(WHITE);
        }
        private int inset() { return search?19:5; }
        public int getInnerWidth() { return getWidth()-inset()-5; }
        private MouseButtonEvent textEvent(MouseButtonEvent e) {
            return new MouseButtonEvent(e.x()-inset(),e.y(),e.buttonInfo());
        }
        public void onClick(MouseButtonEvent e,boolean twice) {
            super.onClick(textEvent(e),twice);
        }
        protected void onDrag(MouseButtonEvent e,double dx,double dy) {
            super.onDrag(textEvent(e),dx,dy);
        }
        public void extractWidgetRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            float focus=motion.to("focus"+x+"/"+y,isFocused()?1:0,.16);
            glass.round(g,x,y,w,h,ARGB.srgbLerp(focus,LINE,accent()));
            glass.round(g,x+1,y+1,w-2,h-2,0xff20232c);
            if (search) glass.icon(g,"search",x+5,y+h/2-5,10,10,DIM);
            g.pose().pushMatrix();
            g.pose().translate(inset(),(h-8)/2);
            super.extractWidgetRenderState(g,mx,my,delta);
            g.pose().popMatrix();
        }
    }

    class Action extends Button {
        private final boolean selected;
        final String hoverKey,pressKey;
        String switchKey;
        int clipTop=Integer.MIN_VALUE,clipBottom=Integer.MAX_VALUE;
        public boolean isMouseOver(double x,double y) {
            return y>=clipTop && y<clipBottom && super.isMouseOver(x,y);
        }
        String symbol, help;
        boolean toggle;
        String switchLabel;
        Action(int x,int y,int w,int h,String label,boolean selected,Runnable run) {
            super(x,y,w,h,Component.literal(label),button -> run.run(),DEFAULT_NARRATION);
            this.selected=selected;
            String key=x+"/"+y;
            hoverKey="hover"+key;
            pressKey="press"+key;
            switchKey="switch"+key+label;
        }
        public void onClick(MouseButtonEvent event,boolean twice) {
            motion.start(pressKey,1);
            super.onClick(event,twice);
        }
        float hover() { return motion.to(hoverKey,isHoveredOrFocused()?1:0,.16); }
        protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            float hover=hover(),press=motion.to(pressKey,0,.19);
            if (isHovered() && help!=null) hint(help);
            String label=getMessage().getString();
            if (toggle) {
                float on=motion.to(switchKey,selected?1:0,.19);
                int tx=x+w-29,ty=y+(h-14)/2;
                if (!switchLabel.isEmpty()) fit(g,switchLabel,x+4,ty+3,w-37,WHITE);
                glass.round(g,tx,ty,28,14,ARGB.srgbLerp(hover*.22f,ARGB.srgbLerp(on,0xff585d69,accent()),WHITE));
                int k=tx+1+Math.round(14*on);
                glass.icon(g,"circle",k,ty+2,12,12,0x35000000);
                glass.icon(g,"circle",k,ty+1,12,12,WHITE);
                return;
            }
            boolean danger=label.equals("删除") || label.startsWith("恢复");
            boolean primary=selected && (label.equals("应用") || label.equals("保存") || label.equals("选择"));
            int bg=primary?ink():selected?ARGB.color(65,accent()):danger?0x22ff736a:FIELD;
            int fg=primary?0xff101720:selected?ink():danger?RED:WHITE;
            int inset=Math.round(press);
            glass.round(g,x+inset,y+inset,w-inset*2,h-inset*2,ARGB.srgbLerp(hover*.15f+press*.09f,bg,WHITE));
            if (symbol!=null) {
                glass.icon(g,symbol,x+(w-12)/2,y+(h-12)/2,12,12,fg);
            } else {
                int tw=font.width(label);
                if (tw>w-6 && isHovered()) hint(label);
                fit(g,label,x+Math.max(3,(w-tw)/2),y+(h-8)/2,w-6,fg);
            }
        }
    }

    Action button(int x,int y,int w,int h,String label,boolean selected,Runnable run) {
        return addRenderableWidget(new Action(x,y,w,h,label,selected,run));
    }
    void toggle(int x,int y,int w,int h,String label,boolean selected,Runnable run) {
        toggle(x,y,w,h,label,label,selected,run);
    }
    void toggle(int x,int y,int w,int h,String label,String name,boolean selected,Runnable run) {
        var control=button(x,y,w,h,name,selected,run);
        control.toggle=true;
        control.switchLabel=label;
        if (label.isEmpty()) control.help=name;
    }

    class Slider extends Action {
        private final int min,max,step;
        private final String unit;
        private final IntSupplier get;
        private final IntConsumer set;
        private final Runnable commit;

        Slider(int x,int y,int w,String name,int min,int max,int step,IntSupplier get,IntConsumer set,Runnable commit) {
            super(x,y,w,16,name,false,()->{});
            unit=switch(name) {
                case "宽度","向左偏移","上下偏移","满条刻度" -> "";
                default -> "%";
            };
            this.min=min;
            this.max=max;
            this.step=step;
            this.get=get;
            this.set=set;
            this.commit=commit;
        }

        private void update(MouseButtonEvent e) {
            double ratio = Math.clamp((e.x()-getX()-5)/(getWidth()-42),0,1);
            set.accept(Math.min(max,min+step*(int)Math.round(ratio*(max-min)/step)));
        }
        public void onClick(MouseButtonEvent e,boolean twice) { update(e); }
        protected void onDrag(MouseButtonEvent e,double dx,double dy) { update(e); }
        public void onRelease(MouseButtonEvent e) { commit.run(); }
        public boolean keyPressed(KeyEvent e) {
            if (e.key()!=InputConstants.KEY_LEFT && e.key()!=InputConstants.KEY_RIGHT) return super.keyPressed(e);
            set.accept(Math.clamp(get.getAsInt()+(e.key()==InputConstants.KEY_LEFT ? -step : step),min,max));
            commit.run();
            return true;
        }

        protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
            int x=getX()+5,y=getY()+8,length=getWidth()-42;
            int end=x+(get.getAsInt()-min)*length/(max-min);
            glass.round(g,x,y-2,length,4,0x44ffffff);
            glass.round(g,x,y-2,end-x,4,accent());
            int r=5+Math.round(hover());
            glass.icon(g,"circle",end-r,y-r,2*r,2*r,WHITE);
            String value=get.getAsInt()+unit;
            text(g,value,getX()+getWidth()-font.width(value)-3,y-4,WHITE);
        }
    }
}
