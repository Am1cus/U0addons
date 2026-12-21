package dev.u0addons.ui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.u0addons.feature.nav.*;
import dev.u0addons.feature.nav.Navigation.Box;
import dev.u0addons.module.ModuleRegistry;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

final class NavScreen extends NavPanel {
    private final Screen parent;
    private final ModuleRegistry modules;
    private final List<NavItem> fixed,extra;
    private final Map<NavItem,QuickNavButton> previews=new IdentityHashMap<>();
    private boolean custom,layout,snap=true,dragging;
    private NavItem selected;
    private int grabX,grabY,rows;
    private String error="";

    NavScreen(Panel parent,ModuleRegistry modules,boolean custom,boolean layout) {
        super("导航",parent);
        this.parent=parent;
        this.modules=modules;
        this.custom=custom;
        this.layout=layout;
        fixed=NavItem.load(modules.config,false);
        extra=NavItem.load(modules.config,true);
        selected=extra.isEmpty()?null:extra.getFirst();
    }

    public void onClose() { minecraft.gui.setScreen(parent); }
    private void save() {
        if (NavItem.save(modules.config,fixed,extra)) onClose();
        else error="保存失败";
    }
    private void edit(NavItem item) {
        int index=fixed.indexOf(item);
        minecraft.gui.setScreen(new NavForm(this,item,index,updated->{
            if (index>=0) fixed.set(index,updated);
            else extra.set(extra.indexOf(item),selected=updated);
        }));
    }
    private void add(NavItem item) {
        item.id=UUID.randomUUID().toString();
        Box inventory=inv();
        Box garden=Navigation.garden(modules,width,height,true);
        if (conflict(item,inventory.place(item),garden)) {
            item.anchor=1;
            item.x=8;
            item.y=0;
            search: for (int x=8;x+inventory.x()+176+item.width<=width;x+=item.width+3) {
                for (int y=0;y+inventory.y()+item.height<=height-24;y+=item.height+3) {
                    item.x=x;
                    item.y=y;
                    if (!conflict(item,inventory.place(item),garden)) break search;
                }
            }
        }
        extra.add(selected=item);
        offset=Math.max(0,extra.size()-rows);
        refresh=true;
    }
    private void remove(NavItem item) {
        extra.remove(item);
        if (selected==item) selected=extra.isEmpty()?null:extra.getFirst();
        refresh=true;
    }
    private void move(int index,int delta) {
        int next=Math.clamp(index+delta,0,extra.size()-1);
        Collections.swap(extra,index,next);
        if (next<offset || next>=offset+rows) offset=next;
        refresh=true;
    }

    protected void init() {
        previews.clear();
        dragging=false;
        frame(450,290);
        int y=layout?4:top+5;
        int end=layout?width-4:left+w-6;
        button(end-83,y,40,18,"取消",false,this::onClose);
        button(end-41,y,41,18,"保存",true,this::save);
        if (layout) {
            button(4,y,48,18,"列表",false,()->{layout=false;custom=true;refresh=true;});
            button(55,y,43,18,"添加",true,()->add(new NavItem()));
            toggle(101,y,61,18,"吸附",snap,()->{snap=!snap;refresh=true;});
            if (selected!=null) {
                int x=width/2-110;
                button(x,height-22,41,18,"编辑",true,()->edit(selected));
                button(x+44,height-22,41,18,"复制",false,()->add(selected.copy()));
                button(x+88,height-22,41,18,"删除",false,()->remove(selected));
                button(x+132,height-22,41,18,"复位",false,()->{
                    selected.anchor=1;selected.x=8;selected.y=0;
                });
                toggle(x+176,height-22,45,18,"","启用",selected.enabled,()->{selected.enabled=!selected.enabled;refresh=true;});
            }
            return;
        }
        button(left+8,top+29,85,18,"快速导航",!custom,()->{custom=false;refresh=true;});
        button(left+96,top+29,85,18,"自定义按钮",custom,()->{custom=true;refresh=true;});
        button(left+w-107,top+29,99,18,"打开布局编辑器",false,()->{layout=true;refresh=true;});
        if (!custom) {
            button(left+w/2-50,top+h-30,100,18,"恢复全部默认",false,()->{
                fixed.clear();fixed.addAll(NavItem.defaults());refresh=true;
            });
            return;
        }
        button(left+8,top+h-26,78,18,"＋ 添加按钮",true,()->add(new NavItem()));
        rows=(h-86)/24;
        scrollBar(top+53,rows*24,rows,extra.size());
        for (int i=Math.max(0,offset-1);i<Math.min(extra.size(),offset+rows+1);i++) {
            var item=extra.get(i);
            int index=i,x=left+w-176,ry=top+54+(i-offset)*24;
            button(left+34,ry,w-213,20,item.name,selected==item,()->edit(item));
            toggle(x,ry,36,20,"","启用",item.enabled,()->{item.enabled=!item.enabled;refresh=true;});
            button(x+39,ry,22,20,"↑",false,()->move(index,-1));
            button(x+64,ry,22,20,"↓",false,()->move(index,1));
            button(x+89,ry,33,20,"复制",false,()->add(item.copy()));
            button(x+125,ry,33,20,"删除",false,()->remove(item));
        }
        finishRows();
    }
    private Box inv() { return new Box((width-176)/2,(height-166)/2,176,166); }
    private Box tab(int i) {
        return layout?inv().tab(i):new Box(width/2-88+i%7*25,top+h/2-30+i/7*42,26,32);
    }
    private void preview(GuiGraphicsExtractor g,NavItem item,int index,Box b,int mx,int my,float delta) {
        var widget=previews.computeIfAbsent(item,k->Navigation.create(k,index,null,()->{}));
        widget.setPosition(b.x(),b.y());
        widget.setSize(b.w(),b.h());
        widget.extractRenderState(g,mx,my,delta);
        if (!item.enabled) g.fill(b.x(),b.y(),b.x()+b.w(),b.y()+b.h(),0x99000000);
    }
    private boolean conflict(NavItem item,Box b,Box garden) {
        if (b.x()<0 || b.y()<0 || b.x()+b.w()>width || b.y()+b.h()>height || b.overlaps(inv())
            || garden!=null && b.overlaps(garden)) return true;
        for (int i=0;i<14;i++) if (fixed.get(i).enabled && b.overlaps(tab(i))) return true;
        return extra.stream().anyMatch(other->other!=item && other.enabled && b.overlaps(inv().place(other)));
    }

    public void draw(GuiGraphicsExtractor g,int mx,int my,float delta) {
        if (!layout) backdrop(g,"导航  /  "+(custom?"自定义按钮  "+extra.size():"Quick Navigation"));
        if (layout) g.fill(0,0,width,height,0x7709121c);
        if (!layout && !custom) glass.round(g,width/2-100,top+h/2-40,200,94,FIELD);
        if (layout || !custom) for (int i=0;i<14;i++) preview(g,fixed.get(i),i,tab(i),mx,my,delta);
        if (layout) {
            glass.round(g,1,1,165,24,BASE);
            glass.round(g,width-91,1,90,24,BASE);
            if (selected!=null) glass.round(g,width/2-114,height-25,229,24,BASE);
            var box=inv();
            g.blit(RenderPipelines.GUI_TEXTURED,InventoryScreen.INVENTORY_LOCATION,
                box.x(),box.y(),0,0,176,166,256,256);
            var player=minecraft.player;
            InventoryScreen.extractEntityInInventoryFollowsMouse(g,box.x()+26,box.y()+8,box.x()+75,box.y()+78,
                30,0.0625f,mx,my,player);
            for (var slot:player.inventoryMenu.slots) {
                if (!slot.isActive()) continue;
                int x=box.x()+slot.x,y=box.y()+slot.y;
                if (slot.hasItem()) g.item(slot.getItem(),x,y);
                else if (slot.getNoItemIcon()!=null)
                    g.blitSprite(RenderPipelines.GUI_TEXTURED,slot.getNoItemIcon(),x,y,16,16);
            }
            g.text(font,net.minecraft.network.chat.Component.translatable("container.crafting"),
                box.x()+97,box.y()+8,0xff404040,false);
            var garden=Navigation.garden(modules,width,height,true);
            if (garden!=null) {
                g.fill(garden.x(),garden.y(),garden.x()+garden.w(),garden.y()+garden.h(),0x90142028);
                g.outline(garden.x(),garden.y(),garden.w(),garden.h(),LINE);
                text(g,"Garden Plots",garden.x()+4,garden.y()+5,DIM);
            }
            if (dragging && snap) {
                var b=box.place(selected);
                g.fill(b.x(),0,b.x()+1,height,net.minecraft.util.ARGB.color(96,accent()));
                g.fill(0,b.y(),width,b.y()+1,net.minecraft.util.ARGB.color(96,accent()));
            }
            boolean warning=false;
            for (var item:extra) {
                var b=box.place(item);
                preview(g,item,-1,b,mx,my,delta);
                boolean bad=conflict(item,b,garden);
                warning|=bad;
                if (bad || item==selected) g.outline(b.x()-1,b.y()-1,b.w()+2,b.h()+2,bad?0xffff6262:ink());
            }
            String hint=warning?"红框 · 位置冲突或越界":"左拖移动 · 右键编辑 · 滚轮缩放";
            if (width>=450) {
                glass.round(g,width/2-53,4,162,18,BASE);
                g.centeredText(font,hint,width/2+28,9,warning?0xffff8888:WHITE);
            } else if (warning) text(g,"冲突",167,9,0xffff8888);
            if (selected!=null && width>=490) text(g,"X "+selected.x+"   Y "+selected.y,8,height-16,ink());
        } else if (!custom) {
            g.centeredText(font,"点击标签编辑  ·  暗色表示已关闭",width/2,top+54,DIM);
        } else {
            g.enableScissor(left,top+53,left+w,top+53+rows*24);
            for (int i=Math.max(0,offset-1);i<Math.min(extra.size(),offset+rows+1);i++) {
                var item=extra.get(i);
                int y=top+55+(i-offset)*24+displacement;
                if (item.text) text(g,"Aa",left+12,y+5,ink());
                else preview(g,item,-1,new Box(left+9,y,20,20),mx,my,delta);
            }
            g.disableScissor();
            text(g,"点击名称编辑，保存后生效",left+94,top+h-21,DIM);
        }
        super.draw(g,mx,my,delta);
        if (!error.isEmpty()) g.centeredText(font,error,width/2,25,0xffff8888);
    }

    private NavItem hit(double x,double y) {
        for (var item:extra.reversed()) if (inv().place(item).hit(x,y)) return item;
        return null;
    }
    public boolean click(MouseButtonEvent e,boolean twice) {
        if (super.click(e,twice)) return true;
        if (!layout && !custom && e.button()==InputConstants.MOUSE_BUTTON_LEFT) {
            for (int i=0;i<14;i++) if (tab(i).hit(e.x(),e.y())) { edit(fixed.get(i)); return true; }
        }
        if (!layout) return false;
        var item=hit(e.x(),e.y());
        if (item==null) return false;
        selected=item;
        if (e.button()==InputConstants.MOUSE_BUTTON_RIGHT) edit(item);
        else if (e.button()==InputConstants.MOUSE_BUTTON_LEFT) {
            rebuildWidgets();
            dragging=true;
            grabX=(int)e.x()-item.x;
            grabY=(int)e.y()-item.y;
        }
        return true;
    }
    private int align(int value,int size,int start,int length) {
        if (snap) for (int target:new int[]{start,start+length,start-size,start+length-size})
            if (Math.abs(value-target)<=3) return target;
        return value;
    }
    public boolean drag(MouseButtonEvent e,double dx,double dy) {
        if (!dragging) return super.drag(e,dx,dy);
        var inv=inv();
        selected.x=(int)e.x()-grabX;
        selected.y=(int)e.y()-grabY;
        var b=inv.place(selected);
        selected.x+=Math.clamp(align(b.x(),b.w(),inv.x(),inv.w()),0,Math.max(0,width-b.w()))-b.x();
        selected.y+=Math.clamp(align(b.y(),b.h(),inv.y(),inv.h()),0,Math.max(0,height-b.h()))-b.y();
        return true;
    }
    public boolean release(MouseButtonEvent e) {
        dragging=false;
        return super.release(e);
    }
    public boolean scrollAt(double x,double y,double dx,double dy) {
        if (!layout) return super.scrollAt(x,y,dx,dy);
        var item=hit(x,y);
        if (item==null) return false;
        int step=(int)Math.signum(dy)*2;
        item.width=Math.clamp(item.width+step,12,1024);
        item.height=Math.clamp(item.height+step,12,1024);
        item.size=Math.clamp(item.size+step,1,1024);
        return true;
    }
}
