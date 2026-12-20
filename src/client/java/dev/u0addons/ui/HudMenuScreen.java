package dev.u0addons.ui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.u0addons.config.Setting;
import dev.u0addons.hud.HudEditorScreen;
import dev.u0addons.module.ModuleRegistry;
import dev.u0addons.module.ModuleRegistry.Entry;
import java.util.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudMenuScreen extends Panel {
    private final KeyMapping menu;
    private final ModuleRegistry modules;
    private final List<String> tabs = new ArrayList<>(List.of("全部","收藏"));
    private Background background;
    private EditBox search;
    private String query="",tab="全部";
    private Entry selected;
    private boolean detail=true,compact,focusSearch,skipSlash;
    private int x,y,w,h,left,top,right,rw,listTop,listStart,settingStart,listRows,settingRows;
    private int trackTop,trackHeight,thumbHeight,settingLimit;
    private double grabOffset=-1;
    private List<Entry> results;
    private Setting<?> popup;
    private final List<Label> labels = new ArrayList<>();
    private record Label(String text,int x,int y,int color) {}

    public HudMenuScreen(KeyMapping menu,ModuleRegistry modules) {
        super("U0addons");
        this.menu=menu;
        this.modules=modules;
        modules.entries().stream().map(Entry::category).distinct().forEach(tabs::add);
    }

    private boolean showList() { return !compact || !detail; }
    private boolean showDetails() { return !compact || detail; }

    protected void init() {
        if (background==null) background=new Background(modules.config);
        labels.clear();
        settingLimit=0;
        w=Math.min(width-12,480);
        h=Math.min(height-10,294);
        x=(width-w)/2;
        y=(height-h)/2;
        compact=w<385;
        left=compact?w:Math.max(169,w*30/100);
        right=x+(compact?0:left)+10;
        rw=x+w-10-right;
        top=y+33;
        String term=query.strip().toLowerCase(Locale.ROOT);
        results=modules.entries().stream()
            .filter(e->tab.equals("全部") || (tab.equals("收藏")?modules.favorite(e):tab.equals(e.category())))
            .filter(e->(e.name()+" "+e.description()+" "+e.category()).toLowerCase(Locale.ROOT).contains(term))
            .toList();
        if (!results.contains(selected)) {
            selected=results.isEmpty()?null:results.getFirst();
            popup=null;
            settingStart=0;
        }
        button(x+w-179,y+5,65,18,"菜单背景",false,()->minecraft.gui.setScreen(new BackgroundScreen(this,modules.config)));
        button(x+w-110,y+5,65,18,"HUD 布局",true,()->minecraft.gui.setScreen(new HudEditorScreen(this,modules)));
        button(x+w-41,y+5,36,18,"关闭",false,this::onClose);

        if (showList()) buildList();
        if (showDetails()) buildDetails();
    }

    protected void setInitialFocus() {
        if (focusSearch && showList() && search!=null) {
            setInitialFocus(search);
            focusSearch=false;
        }
    }

    private void buildList() {
        int lx=x+8,lw=left-16;
        if (search==null) {
            search=new EditBox(font,lx,top,lw,17,Component.literal("搜索"));
            search.setHint(Component.literal("搜索功能…   /"));
        }
        search.setX(lx);
        search.setY(top);
        search.setWidth(lw);
        addRenderableWidget(search);
        if (!search.getValue().equals(query)) search.setValue(query);
        search.setResponder(value->{
            query=value;
            listStart=0;
            popup=null;
            focusSearch=refresh=true;
        });
        int tabX=lx,tabY=top+22;
        for (String category:tabs) {
            int tabWidth=font.width(category)+12;
            if (tabX>lx && tabX+tabWidth>lx+lw) {
                tabX=lx;
                tabY+=19;
            }
            button(tabX,tabY,tabWidth,16,category,tab.equals(category),()->{
                tab=category;
                popup=null;
                listStart=0;
                refresh=true;
            });
            tabX+=tabWidth+3;
        }
        listTop=tabY+22;
        // Only create complete rows above the footer, including their click targets.
        listRows=Math.max(0,(y+h-18-listTop)/21);
        listStart=Math.clamp(listStart,0,Math.max(0,results.size()-listRows));
        for (int i=0;i<Math.min(results.size()-listStart,listRows);i++) {
            var entry=results.get(i+listStart);
            String suffix=entry.available()?(entry.active()?"  ●":"  关"):entry.id().equals("puzzle")?"  缺 NA":"  占位";
            button(lx,listTop+i*21,lw,19,entry.name()+suffix,entry==selected,()->{
                selected=entry;
                popup=null;
                settingStart=0;
                detail=refresh=true;
            });
        }
        if (results.isEmpty()) label("没有匹配的功能",lx,listTop+6,DIM);
    }

    private void label(String value,int x,int y,int color) {
        labels.add(new Label(value,x,y,color));
    }

    private void buildDetails() {
        int nameX=right;
        if (compact) {
            button(right,top,38,17,"‹ 列表",false,()->{detail=false;popup=null;refresh=true;});
            nameX+=44;
        }
        var entry=selected;
        if (entry==null) return;
        label(entry.name(),nameX,top+4,WHITE);
        boolean fav=modules.favorite(entry);
        button(right+rw-86,top,34,17,fav?"★":"☆",fav,()->{modules.star(entry);refresh=true;});
        if (entry.available()) button(right+rw-48,top,48,17,entry.active()?"● 开启":"○ 关闭",entry.active(),
            ()->{modules.toggle(entry);refresh=true;});
        label(font.plainSubstrByWidth(entry.description(),rw),right,top+22,DIM);
        if (!entry.available()) return;
        if (entry.feature() instanceof dev.u0addons.feature.nav.Navigation nav) {
            button(right,top+42,rw,20,nav.custom?"管理自定义按钮":"配置快速导航",true,
                ()->minecraft.gui.setScreen(new NavScreen(this,modules,nav.custom,false)));
            button(right,top+68,rw,20,"物品栏按钮编辑器",false,
                ()->minecraft.gui.setScreen(new NavScreen(this,modules,true,true)));
            return;
        }
        int start=top+previewHeight()+37;
        label(popup==null?"显示设置":popup.label,right,start+4,MINT);
        var settings=entry.feature().settings();
        button(right+rw-60,start,60,16,popup==null?"恢复默认":"返回",false,()->{
            if (popup==null) {
                settings.forEach(Setting::reset);
                modules.config.save();
            }
            popup=null;
            refresh=true;
        });
        start+=19;
        int spacing=Math.clamp((y+h-19-start)/4,20,26);
        settingRows=Math.max(1,(y+h-19-start)/spacing);
        settingLimit=Math.max(0,settings.size()-settingRows);
        settingStart=Math.clamp(settingStart,0,settingLimit);
        if (settingLimit>0 && popup==null) {
            trackTop=start;
            trackHeight=(settingRows-1)*spacing+16;
            thumbHeight=Math.max(8,trackHeight*settingRows/settings.size());
        } else grabOffset=-1;
        if (popup!=null) buildPopup(start);
        else for (int i=0;i<Math.min(settingRows,settings.size()-settingStart);i++)
            control(settings.get(i+settingStart),start+i*spacing);
    }

    private int previewHeight() {
        if (selected != null && selected.available() && selected.feature().widgets().isEmpty()) return 0;
        return Math.clamp(h-188,0,72);
    }

    @SuppressWarnings("unchecked")
    private void control(Setting<?> setting,int cy) {
        int cx=right+rw/2,cw=rw-rw/2;
        label(setting.label,right,cy+4,WHITE);
        switch(setting.kind) {
            case SWITCH -> {
                var flag=(Setting<Boolean>)setting;
                button(cx+cw-46,cy,46,16,flag.get()?"● 开":"○ 关",flag.get(),()->change(flag,!flag.get()));
            }
            case RANGE -> {
                var range=(Setting<Integer>)setting;
                addRenderableWidget(new Slider(cx,cy,cw,range.label,range.min,range.max,range.step,
                    range::get,range::set,modules.config::save));
            }
            case COLOR,CHOICE -> {
                boolean color=setting.kind==Setting.Kind.COLOR;
                if (color) label("■",cx-16,cy+4,0xff000000|Integer.parseInt(setting.get().toString().substring(1),16));
                button(cx,cy,cw,16,setting.display(setting.get().toString())+"  ▾",false,()->{popup=setting;refresh=true;});
            }
            default -> throw new IllegalArgumentException(setting.key);
        }
    }

    private <T> void change(Setting<T> setting,T value) {
        setting.set(value);
        modules.config.save();
        popup=null;
        refresh=true;
    }

    @SuppressWarnings("unchecked")
    private void buildPopup(int cy) {
        var setting=(Setting<String>)popup;
        if (setting.kind==Setting.Kind.CHOICE) {
            int i=0;
            for (String option:setting.choices) {
                int col=i%2;
                button(right+col*(rw/2),cy+i/2*19,rw/2-3,16,setting.display(option),option.equals(setting.get()),()->change(setting,option));
                i++;
            }
        } else {
            var input=addRenderableWidget(new EditBox(font,right,cy,88,16,Component.literal("#RRGGBB")));
            input.setMaxLength(7);
            input.setValue(setting.get());
            button(right+94,cy,50,16,"应用",true,()->{
                if(input.getValue().matches("#[0-9a-fA-F]{6}")) change(setting,input.getValue());
                else input.setTextColor(0xffff8888);
            });
            int i=0;
            for (String hex:List.of("#65E4CD","#87BFFF","#B9A1FF","#FF91AF","#FFB568","#FFDF77","#99ED89","#FFFFFF")) {
                int bx=right+i++*rw/8;
                addRenderableWidget(new Action(bx,cy+21,rw/8-3,15,hex,false,()->change(setting,hex)){
                    protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
                        g.fill(getX(),getY(),getX()+getWidth(),getY()+15,0xff000000|Integer.parseInt(hex.substring(1),16));
                        if(isHoveredOrFocused()) g.outline(getX(),getY(),getWidth(),15,WHITE);
                    }
                });
            }
        }
    }

    public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        background.draw(g);
        g.fill(x,y,x+w,y+h,BASE);
        g.outline(x,y,w,h,LINE);
        text(g,"U0addons",x+9,y+10,MINT);
        text(g,"0.5.0",x+63,y+10,DIM);
        g.fill(x+1,y+1,x+3,y+26,MINT);
        g.fill(x+1,y+27,x+w-1,y+28,LINE);
        if (!compact) g.fill(x+left,y+28,x+left+1,y+h-18,LINE);
        g.fill(x+1,y+h-18,x+w-1,y+h-17,LINE);
        text(g,"菜单 "+menu.getTranslatedKeyMessage().getString()+"    / 搜索    Esc 返回",x+9,y+h-12,DIM);
        if (showDetails() && selected!=null && selected.available() && previewHeight()>0) {
            int sy=top+34;
            g.fill(right,sy,right+rw,sy+previewHeight(),FIELD);
            for (int col=right+12;col<right+rw;col+=12)
                for (int row=sy+12;row<sy+previewHeight();row+=12) g.fill(col,row,col+1,row+1,LINE);
            if (previewHeight()>=56) text(g,"样式预览",right+6,sy+5,DIM);
            g.enableScissor(right,sy,right+rw,sy+previewHeight());
            var widgets=selected.feature().widgets();
            if (!widgets.isEmpty()) widgets.getFirst().preview(g,right,sy,rw,previewHeight());
            g.disableScissor();
        }
        if (showList() && results.size()>listRows) {
            int track=21*listRows;
            int bar=track*listRows/results.size();
            int offset=listTop+listStart*(track-bar)/(results.size()-listRows);
            g.fill(x+left-5,offset,x+left-3,offset+bar,MINT);
        }
        if (hasScroll()) {
            int sx=x+w-6,sy=thumbTop();
            g.fill(sx,trackTop,sx+2,trackTop+trackHeight,LINE);
            boolean hover=overScroll(mx,my) || grabOffset>=0;
            g.fill(sx-(hover?1:0),sy,sx+(hover?3:2),sy+thumbHeight,MINT);
        }
        for (var l:labels) text(g,l.text,l.x,l.y,l.color);
        super.extractRenderState(g,mx,my,delta);
    }

    private boolean hasScroll() {
        return showDetails() && popup==null && settingLimit>0;
    }

    private int thumbTop() {
        return trackTop+Math.round((trackHeight-thumbHeight)*(float)settingStart/settingLimit);
    }

    private boolean overScroll(double mx,double my) {
        return hasScroll() && mx>=x+w-9 && mx<x+w-1 && my>=trackTop && my<trackTop+trackHeight;
    }

    private void scrollTo(double my) {
        double fraction=(my-trackTop-grabOffset)/(trackHeight-thumbHeight);
        int next=(int)Math.round(Math.clamp(fraction,0,1)*settingLimit);
        if (next!=settingStart) {
            settingStart=next;
            refresh=true;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event,boolean twice) {
        if (event.button()!=InputConstants.MOUSE_BUTTON_LEFT || !overScroll(event.x(),event.y()))
            return super.mouseClicked(event,twice);
        double offset=event.y()-thumbTop();
        grabOffset=offset>=0 && offset<thumbHeight?offset:thumbHeight/2.0;
        scrollTo(event.y());
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event,double dx,double dy) {
        if (grabOffset<0 || event.button()!=InputConstants.MOUSE_BUTTON_LEFT)
            return super.mouseDragged(event,dx,dy);
        scrollTo(event.y());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (grabOffset<0 || event.button()!=InputConstants.MOUSE_BUTTON_LEFT) return super.mouseReleased(event);
        grabOffset=-1;
        return true;
    }

    public boolean mouseScrolled(double mx,double my,double horizontal,double vertical) {
        if(vertical==0 || popup!=null) return false;
        int d=vertical>0?-1:1;
        if (showList() && mx<x+left) {
            if (mx<x || my<listTop || my>=listTop+21*listRows) return false;
            listStart+=d;
        }
        else if (hasScroll()) settingStart=Math.clamp(settingStart+d,0,settingLimit);
        else return false;
        refresh=true;
        return true;
    }

    public boolean keyPressed(KeyEvent e) {
        if (e.key()==InputConstants.KEY_ESCAPE) {
            if (popup!=null) popup=null;
            else if (compact && detail) detail=false;
            else if (!query.isEmpty()) {query="";listStart=0;}
            else return super.keyPressed(e);
            refresh=true;
            return true;
        }
        if (e.key()==InputConstants.KEY_SLASH && !(getFocused() instanceof EditBox)) {
            detail=false;
            popup=null;
            skipSlash=focusSearch=refresh=true;
            return true;
        }
        return super.keyPressed(e);
    }

    public boolean charTyped(CharacterEvent event) {
        boolean skip=skipSlash && event.codepoint()=='/';
        skipSlash=false;
        return skip || super.charTyped(event);
    }

    public void removed() {
        background.close();
        background=null;
        modules.config.save();
    }
}
