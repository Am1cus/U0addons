package dev.u0addons.ui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

abstract class Panel extends Screen {
    static final int MINT=0xff65e4cd, WHITE=0xffeff4ff, DIM=0xffabbcd1, BASE=0xfa111824,
        FIELD=0xff1c2738, ACTIVE=0xff18403e, LINE=0xff324056;
    boolean refresh;

    Panel(String name) { super(Component.literal(name)); }
    public boolean isPauseScreen() { return false; }

    public void tick() {
        if (refresh) {
            refresh = false;
            rebuildWidgets();
        }
    }

    void text(GuiGraphicsExtractor g,String value,int x,int y,int color) {
        g.text(font,value,x,y,color,false);
    }

    class Action extends Button {
        private final boolean selected;
        Action(int x,int y,int w,int h,String label,boolean selected,Runnable run) {
            super(x,y,w,h,Component.literal(label),button -> run.run(),DEFAULT_NARRATION);
            this.selected = selected;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
            int x=getX(), y=getY(), w=getWidth(), h=getHeight();
            g.fill(x,y,x+w,y+h,selected ? ACTIVE : isHoveredOrFocused() ? LINE : FIELD);
            if (selected || isHoveredOrFocused()) g.fill(x,y,x+2,y+h,MINT);
            String label=font.plainSubstrByWidth(getMessage().getString(),w-4);
            text(g,label,x+(w-font.width(label))/2,y+(h-8)/2,selected ? MINT : WHITE);
        }
    }

    void button(int x,int y,int w,int h,String label,boolean selected,Runnable run) {
        addRenderableWidget(new Action(x,y,w,h,label,selected,run));
    }

    class Slider extends Action {
        private final int min,max,step;
        private final IntSupplier get;
        private final IntConsumer set;
        private final Runnable commit;

        Slider(int x,int y,int w,String name,int min,int max,int step,IntSupplier get,IntConsumer set,Runnable commit) {
            super(x,y,w,16,name,false,()->{});
            this.min=min;
            this.max=max;
            this.step=step;
            this.get=get;
            this.set=set;
            this.commit=commit;
        }

        private void update(MouseButtonEvent e) {
            double ratio = Math.clamp((e.x()-getX()-3)/(getWidth()-38),0,1);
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
            int x=getX()+3,y=getY()+8,length=getWidth()-38;
            int end=x+(get.getAsInt()-min)*length/(max-min);
            g.fill(x,y-1,x+length,y+1,LINE);
            g.fill(x,y-1,end,y+1,MINT);
            g.fill(end-2,y-4,end+2,y+4,isHoveredOrFocused()?WHITE:MINT);
            text(g,get.getAsInt()+"%",x+length+6,y-4,MINT);
        }
    }
}
