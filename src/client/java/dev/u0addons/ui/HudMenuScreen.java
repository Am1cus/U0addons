package dev.u0addons.ui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.u0addons.config.Setting;
import dev.u0addons.hud.HudEditorScreen;
import dev.u0addons.module.ModuleRegistry;
import dev.u0addons.module.ModuleRegistry.Entry;
import java.util.*;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.util.ARGB;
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
    private boolean appearance;
    private int spacing,cardY,cardH;
    private List<Setting<?>> settings=List.of();
    private String page="";
    private final List<Row> rows=new ArrayList<>();
    private record Row(AbstractWidget widget,int x,int y,boolean list) {}
    private int listIndex,detailIndex,controlsIndex;
    private final Map<AbstractWidget,Integer> sheetPositions=new LinkedHashMap<>();
    private float shownList,shownSettings;
    private static final int PITCH=23;

    public HudMenuScreen(KeyMapping menu,ModuleRegistry modules) {
        super("U0addons",new Appearance(modules.config));
        this.menu=menu;
        this.modules=modules;
        modules.entries().stream().map(Entry::category).distinct().forEach(tabs::add);
    }

    private boolean showList() { return !compact || !detail; }
    private boolean showDetails() { return !compact || detail; }

    protected void init() {
        if (background==null) background=new Background(modules.config);
        rows.clear();
        sheetPositions.clear();
        settings=List.of();
        cardH=0;
        settingLimit=0;
        w=Math.min(width-18,544);
        h=Math.min(height-14,340);
        x=(width-w)/2;
        y=(height-h)/2;
        compact=w<385;
        left=compact?w:Math.max(158,w*32/100);
        right=x+(compact?0:left)+13;
        rw=x+w-13-right;
        top=y+36;
        String term=query.strip().toLowerCase(Locale.ROOT);
        results=modules.entries().stream()
            .filter(e->tab.equals("全部") || (tab.equals("收藏")?modules.favorite(e):tab.equals(e.category())))
            .filter(e->(e.name()+" "+e.description()+" "+e.category()).toLowerCase(Locale.ROOT).contains(term))
            .toList();
        if (!appearance && !results.contains(selected)) {
            selected=results.isEmpty()?null:results.getFirst();
            popup=null;
            settingStart=0;
        }
        button(x+w-196,y+7,42,18,"外观",appearance,()->{
            appearance=!appearance;
            detail=true;
            resetPage();
        });
        button(x+w-150,y+7,59,18,"菜单背景",false,()->minecraft.gui.setScreen(new BackgroundScreen(this,modules.config)));
        button(x+w-87,y+7,55,18,"HUD 布局",false,()->minecraft.gui.setScreen(new HudEditorScreen(this,modules)));
        var close=button(x+w-28,y+7,20,18,"关闭",false,this::onClose);
        close.symbol="close";
        close.help="关闭  Esc";
        listIndex=children().size();
        if (showList()) buildList();
        detailIndex=children().size();
        controlsIndex=-1;
        if (showDetails()) buildDetails();
        if (controlsIndex<0) controlsIndex=children().size();
        String next=appearance?"appearance":selected==null?"":selected.id();
        if (!next.equals(page)) {
            motion.start("page",0);
            motion.start("settings",0);
            page=next;
        }
    }

    private void resetPage() {
        popup=null;
        settingStart=0;
        refresh=true;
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
            search=new Input(lx,top,lw,18,"搜索");
            search.setHint(Component.literal("搜索功能…   /").withColor(DIM & 0xffffff));
        }
        search.setX(lx);
        search.setY(top);
        search.setWidth(lw);
        addRenderableWidget(search);
        if (!search.getValue().equals(query)) search.setValue(query);
        search.setResponder(value->{
            query=value;
            appearance=false;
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
                appearance=false;
                popup=null;
                listStart=0;
                refresh=true;
            });
            tabX+=tabWidth+3;
        }
        listTop=tabY+22;
        // Only create complete rows above the footer, including their click targets.
        listIndex=children().size();
        listRows=Math.max(1,(y+h-10-listTop)/PITCH);
        listStart=Math.clamp(listStart,0,Math.max(0,results.size()-listRows));
        for (int i=0;i<results.size();i++) {
            var entry=results.get(i);
            int cy=listTop+i*PITCH;
            var row=addRenderableWidget(new Action(lx,cy,lw,21,entry.name(),false,()->{
                selected=entry;
                appearance=false;
                detail=true;
                resetPage();
            }) {
                protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
                    int sy=getY();
                    float f=hover();
                    if (f>.01f) glass.round(g,lx,sy,lw,21,ARGB.color((int)(26*f),WHITE));
                    String icon=switch(entry.id()) {
                        case "health" -> "heart";
                        case "mana" -> "water";
                        case "defense" -> "shield";
                        case "speed","mask" -> entry.id();
                        case "plots" -> "leaf";
                        case "quicknav" -> "compass";
                        case "puzzle" -> "bolt";
                        default -> "grid";
                    };
                    int tint=switch(entry.id()) {
                        case "health" -> RED;
                        case "mana","quicknav" -> 0xff87bfff;
                        case "speed","buttons" -> 0xffffcb82;
                        case "defense","mask" -> 0xffc2acff;
                        default -> ink();
                    };
                    glass.icon(g,icon,lx+6,sy+5,11,11,entry.available()?tint:DIM);
                    fit(g,entry.name(),lx+23,sy+7,lw-40,entry.available()?WHITE:DIM);
                    if (entry.available()) glass.icon(g,"circle",lx+lw-12,sy+8,5,5,entry.active()?accent():0x50ffffff);
                    else text(g,"–",lx+lw-13,sy+6,DIM);
                    if (isHovered() && !entry.available()) hint(entry.description());
                }
            });
            row.clipTop=listTop;
            row.clipBottom=listTop+listRows*PITCH;
            row.visible=cy>=listTop+listStart*PITCH && cy<row.clipBottom+listStart*PITCH;
            row.setY(cy-listStart*PITCH);
            rows.add(new Row(row,lx,cy,true));
        }
    }

    private void buildDetails() {
        if (compact) button(right,top,38,17,"‹ 列表",false,()->{detail=false;appearance=false;resetPage();});
        var entry=selected;
        if (!appearance && entry==null) return;
        if (!appearance) {
            boolean fav=modules.favorite(entry);
            var star=button(right+rw-62,top,24,18,"收藏",fav,()->{modules.star(entry);refresh=true;});
            star.symbol="star";
            star.help=fav?"取消收藏":"添加收藏";
            if (entry.available()) toggle(right+rw-33,top,33,18,"",entry.name(),entry.active(),
                ()->{modules.toggle(entry);refresh=true;});
            if (!entry.available()) return;
            if (entry.feature() instanceof dev.u0addons.feature.nav.Navigation nav) {
                button(right,top+48,rw,23,nav.custom?"管理自定义按钮":"配置快速导航",true,
                    ()->minecraft.gui.setScreen(new NavScreen(this,modules,nav.custom,false)));
                button(right,top+76,rw,23,"物品栏按钮编辑器",false,
                    ()->minecraft.gui.setScreen(new NavScreen(this,modules,true,true)));
                return;
            }
        }
        settings=appearance?style.settings:entry.feature().settings();
        if (settings.isEmpty()) return;
        int start=top+previewHeight()+41;
        button(right+rw-60,start,60,16,popup==null?"恢复默认":"返回",false,()->{
            if (popup==null) {
                settings.forEach(Setting::reset);
                modules.config.save();
            }
            dismiss();
        });
        cardY=start+20;
        int space=y+h-10-cardY;
        spacing=Math.clamp(space/Math.min(6,settings.size()),19,28);
        settingRows=Math.max(1,space/spacing);
        settingLimit=Math.max(0,settings.size()-settingRows);
        settingStart=Math.clamp(settingStart,0,settingLimit);
        cardH=spacing*Math.min(settings.size(),settingRows);
        if (settingLimit>0 && popup==null) {
            trackTop=cardY;
            trackHeight=cardH;
            thumbHeight=Math.max(8,trackHeight*settingRows/settings.size());
        } else grabOffset=-1;
        if (popup!=null) {
            cardH=popup.kind==Setting.Kind.CHOICE ? 10+19*((popup.choices.size()+1)/2) : 49;
            int first=children().size();
            buildPopup(cardY+6);
            for(int i=first;i<children().size();i++) {
                var widget=(AbstractWidget)children().get(i);
                sheetPositions.put(widget,widget.getY());
            }
        } else buildRows();
    }

    private void buildRows() {
        controlsIndex=children().size();
        for (int i=0;i<settings.size();i++) {
            control(settings.get(i),cardY+i*spacing+(spacing-16)/2);
            var widget=(Action)children().getLast();
            widget.clipTop=cardY;
            widget.clipBottom=cardY+cardH;
            widget.visible=i>=settingStart && i<settingStart+settingRows;
            rows.add(new Row(widget,widget.getX(),widget.getY(),false));
            widget.setY(widget.getY()-settingStart*spacing);
        }
    }

    private void dismiss() {
        if (popup!=null) motion.start("sheet",0);
        popup=null;
        refresh=true;
    }

    private int previewHeight() {
        if (appearance || selected==null || !selected.available() || selected.feature().widgets().isEmpty()) return 0;
        return Math.clamp(h-191,0,80);
    }

    @SuppressWarnings("unchecked")
    private void control(Setting<?> setting,int cy) {
        int cx=right+rw/2,cw=rw-rw/2-7;

        switch(setting.kind) {
            case SWITCH -> {
                var flag=(Setting<Boolean>)setting;
                toggle(cx+cw-34,cy,34,16,"",flag.label,flag.get(),()->change(flag,!flag.get()));
            }
            case RANGE -> {
                var range=(Setting<Integer>)setting;
                addRenderableWidget(new Slider(cx,cy,cw,range.label,range.min,range.max,range.step,
                    range::get,range::set,modules.config::save));
            }
            case COLOR,CHOICE -> {
                boolean color=setting.kind==Setting.Kind.COLOR;
                String value=setting.get().toString();
                addRenderableWidget(new Action(cx,cy,cw,16,setting.display(value),false,()->{
                    popup=setting;
                    motion.start("sheet",0);
                    refresh=true;
                }) {
                    protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
                        int bx=getX(),by=getY();
                        glass.round(g,bx,by,cw,16,ARGB.srgbLerp(hover(),FIELD,LINE));
                        if (color) glass.icon(g,"circle",bx+5,by+3,10,10,0xff000000|Integer.parseInt(value.substring(1),16));
                        fit(g,setting.display(value),bx+(color?19:7),by+4,cw-(color?36:24),WHITE);
                        glass.icon(g,"down",bx+cw-14,by+4,8,8,DIM);
                    }
                });
            }
            default -> throw new IllegalArgumentException(setting.key);
        }
    }

    private <T> void change(Setting<T> setting,T value) {
        setting.set(value);
        modules.config.save();
        dismiss();
    }

    @SuppressWarnings("unchecked")
    private void buildPopup(int cy) {
        var setting=(Setting<String>)popup;
        if (setting.kind==Setting.Kind.CHOICE) {
            int i=0;
            for (String option:setting.choices) {
                int col=i%2;
                button(right+5+col*((rw-6)/2),cy+i/2*19,rw/2-8,16,setting.display(option),option.equals(setting.get()),()->change(setting,option));
                i++;
            }
        } else {
            var input=addRenderableWidget(new Input(right+6,cy,88,16,"#RRGGBB"));
            input.setMaxLength(7);
            input.setValue(setting.get());
            button(right+100,cy,50,16,"应用",true,()->{
                if(input.getValue().matches("#[0-9a-fA-F]{6}")) change(setting,input.getValue());
                else input.setTextColor(0xffff8888);
            });
            int i=0;
            for (String hex:List.of("#65E4CD","#87BFFF","#B9A1FF","#FF91AF","#FFB568","#FFDF77","#99ED89","#FFFFFF")) {
                int bx=right+6+i++*(rw-8)/8;
                addRenderableWidget(new Action(bx,cy+21,(rw-8)/8-4,15,hex,false,()->change(setting,hex)){
                    protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float delta) {
                        glass.round(g,getX(),getY(),getWidth(),15,0xff000000|Integer.parseInt(hex.substring(1),16));
                        if(isHoveredOrFocused()) hint(hex);
                    }
                });
            }
        }
    }

    protected void extractBlurredBackground(GuiGraphicsExtractor g) {
        if (background.present()) {
            background.draw(g);
            g.nextStratum();
        }
        super.extractBlurredBackground(g);
    }

    public void draw(GuiGraphicsExtractor g,int mx,int my,float delta) {

        glass.window(g,x,y,w,h,style);
        if (!compact) glass.round(g,x+4,y+4,left-4,h-8,0x12ffffff);
        glass.icon(g,"mask",x+11,y+8,15,15,accent());
        text(g,"U0addons",x+31,y+12,WHITE);
        if (mx>=x && mx<x+90 && my>=y && my<top) hint("0.6.0  ·  "+menu.getTranslatedKeyMessage().getString()+" 打开  / 搜索");
        for (int i=0;i<listIndex;i++) {
            var widget=(AbstractWidget)children().get(i);
            widget.extractRenderState(g,mx,my,delta);
        }
        if (showList()) drawList(g,mx,my,delta);
        if (showDetails()) drawDetails(g,mx,my,delta);
    }

    private void drawList(GuiGraphicsExtractor g,int mx,int my,float delta) {
        int track=PITCH*listRows;
        shownList=Math.clamp(motion.to("list",listStart,.18),0,Math.max(0,results.size()-listRows));
        if (results.isEmpty()) text(g,"没有匹配的功能",x+14,listTop+6,DIM);
        g.enableScissor(x,listTop,x+left,listTop+track);
        int index=results.indexOf(selected);
        if (!appearance && index>=0) {
            int sy=listTop+Math.round((motion.to("highlight",index,.21)-shownList)*PITCH);
            glass.round(g,x+8,sy,left-16,21,ARGB.color(58,accent()));
        }
        for (Row row:rows) if (row.list) {
            var widget=row.widget;
            widget.setY(row.y-Math.round(shownList*PITCH));
            widget.visible=widget.getY()+21>listTop && widget.getY()<listTop+track;
            if (widget.visible) widget.extractRenderState(g,mx,my,delta);
        }
        g.disableScissor();
        if (results.size()>listRows) {
            int bar=track*listRows/results.size();
            int offset=listTop+Math.round(shownList*(track-bar)/(results.size()-listRows));
            glass.round(g,x+left-4,offset,2,bar,0x75ffffff);
        }
    }

    private void drawDetails(GuiGraphicsExtractor g,int mx,int my,float delta) {
        float saved=glass.alpha;
        float pageFade=motion.to("page",1,.22);
        int shift=Math.round(7*(1-Motion.easeInOut(pageFade)));
        glass.alpha*=pageFade;
        if (appearance || selected!=null) {
            int titleX=right+(compact?44:0)+shift;
            String name=appearance?"外观":selected.name();
            heading(g,name,titleX,top+4,rw-(compact?44:0)-68);
            fit(g,appearance?"调整菜单动效和材质，HUD 样式保持独立。":selected.description(),right+shift,top+22,rw,DIM);
        }
        int ph=previewHeight();
        if (ph>0) {
            int sy=top+36;
            glass.round(g,right+shift,sy,rw,ph,0x55040711);
            g.enableScissor(right+shift,sy,right+shift+rw,sy+ph);
            if (pageFade>.2f) selected.feature().widgets().getFirst().preview(g,right+shift,sy,rw,ph);
            g.disableScissor();
        }
        float sheet=motion.to("sheet",1,.18);
        if (cardH>0) {
            text(g,popup==null?(appearance?"菜单偏好":"显示设置"):popup.label,right+shift,cardY-16,ink());
            glass.round(g,right+shift,cardY,rw,cardH,FIELD);
        }
        for (int i=detailIndex;i<controlsIndex;i++) {
            var widget=(AbstractWidget)children().get(i);
            Integer sheetY=sheetPositions.get(widget);
            float alpha=glass.alpha;
            if (sheetY!=null) {
                widget.setY(sheetY-Math.round(6*(1-Motion.easeOut(sheet))));
                glass.alpha*=sheet;
            }
            widget.extractRenderState(g,mx,my,delta);
            glass.alpha=alpha;
        }
        if (cardH>0 && popup==null) {
            shownSettings=grabOffset>=0?settingStart:Math.clamp(motion.to("settings",settingStart,.18),0,settingLimit);
            if (grabOffset>=0) motion.start("settings",settingStart);
            glass.alpha*=sheet;
            shift+=Math.round(4*(1-sheet));
            g.enableScissor(right,cardY,right+rw+shift,cardY+cardH);
            int i=0;
            for (Row row:rows) if (!row.list) {
                var widget=row.widget;
                int sy=cardY+i*spacing-Math.round(shownSettings*spacing);
                widget.setPosition(row.x+shift,row.y-Math.round(shownSettings*spacing));
                widget.visible=sy+spacing>cardY && sy<cardY+cardH;
                if (widget.visible) {
                    if (i>0 && sy>cardY) g.fill(right+9,sy,right+rw-9,sy+1,glass.fade(0x16ffffff));
                    fit(g,settings.get(i).label,right+9+shift,sy+(spacing-8)/2,rw/2-12,WHITE);
                    widget.extractRenderState(g,mx,my,delta);
                }
                i++;
            }
            g.disableScissor();
        }
        if (hasScroll()) {
            int sx=x+w-8,sy=thumbTop();
            boolean hover=overScroll(mx,my) || grabOffset>=0;
            glass.round(g,sx,sy,hover?3:2,thumbHeight,hover?ink():0x80ffffff);
        }
        glass.alpha=saved;
    }

    private boolean hasScroll() {
        return showDetails() && popup==null && settingLimit>0;
    }

    private int thumbTop() {
        return trackTop+Math.round((trackHeight-thumbHeight)*shownSettings/settingLimit);
    }

    private boolean overScroll(double mx,double my) {
        return hasScroll() && mx>=x+w-9 && mx<x+w-1 && my>=trackTop && my<trackTop+trackHeight;
    }

    private void scrollTo(double my) {
        double fraction=(my-trackTop-grabOffset)/(trackHeight-thumbHeight);
        int next=(int)Math.round(Math.clamp(fraction,0,1)*settingLimit);
        settingStart=next;
    }

    @Override
    public boolean click(MouseButtonEvent event,boolean twice) {
        if (event.button()!=InputConstants.MOUSE_BUTTON_LEFT || !overScroll(event.x(),event.y()))
            return super.click(event,twice);
        double offset=event.y()-thumbTop();
        grabOffset=offset>=0 && offset<thumbHeight?offset:thumbHeight/2.0;
        scrollTo(event.y());
        return true;
    }

    @Override
    public boolean drag(MouseButtonEvent event,double dx,double dy) {
        if (grabOffset<0 || event.button()!=InputConstants.MOUSE_BUTTON_LEFT)
            return super.drag(event,dx,dy);
        scrollTo(event.y());
        return true;
    }

    @Override
    public boolean release(MouseButtonEvent event) {
        if (grabOffset<0 || event.button()!=InputConstants.MOUSE_BUTTON_LEFT) return super.release(event);
        grabOffset=-1;
        return true;
    }

    public boolean scrollAt(double mx,double my,double horizontal,double vertical) {
        if(vertical==0 || popup!=null) return false;
        int d=vertical>0?-1:1;
        if (showList() && mx<x+left) {
            if (mx<x || my<listTop || my>=listTop+PITCH*listRows) return false;
            listStart=Math.clamp(listStart+d,0,Math.max(0,results.size()-listRows));
        }
        else if (hasScroll() && mx>=right && mx<x+w && my>=top && my<y+h) settingStart=Math.clamp(settingStart+d,0,settingLimit);
        else return false;
        return true;
    }

    public boolean keyPressed(KeyEvent e) {
        if (e.key()==InputConstants.KEY_ESCAPE) {
            if (popup!=null) dismiss();
            else if (appearance) {appearance=false;resetPage();}
            else if (compact && detail) detail=false;
            else if (!query.isEmpty()) {query="";listStart=0;}
            else return super.keyPressed(e);
            refresh=true;
            return true;
        }
        if (e.key()==InputConstants.KEY_SLASH && !(getFocused() instanceof EditBox)) {
            detail=false;
            appearance=false;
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
