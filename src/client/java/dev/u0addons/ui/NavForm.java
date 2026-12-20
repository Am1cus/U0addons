package dev.u0addons.ui;

import dev.u0addons.feature.nav.*;
import java.util.*;
import java.util.function.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

final class NavForm extends NavPanel {
    private final NavScreen parent;
    private final Consumer<NavItem> done;
    private final int index;
    private NavItem draft;
    private final Map<String,String> numbers=new HashMap<>();
    private final List<String> labels=new ArrayList<>();
    private int pitch;
    private String error="";
    private QuickNavButton preview;

    NavForm(NavScreen parent,NavItem item,int index,Consumer<NavItem> done) {
        super("编辑按钮");
        this.parent=parent;
        this.index=index;
        this.done=done;
        draft=item.copy();
    }
    public void onClose() { minecraft.gui.setScreen(parent); }
    private void apply() {
        if (!numbers.isEmpty()) error="检查数字范围";
        else if (draft.normalized().isEmpty()) error="请输入 / 开头的单条指令";
        else if (!draft.text && draft.icon.stack().isEmpty()) error="物品或组件无效";
        else if (draft.text && !draft.color.matches("#[a-fA-F0-9]{6}")) error="颜色格式 #RRGGBB";
        else {
            try { java.util.regex.Pattern.compile(draft.title); }
            catch (IllegalArgumentException invalid) { error="标题正则无效";return; }
            done.accept(draft);
            onClose();
        }
    }
    private void field(String name,String value,Consumer<String> setter) {
        int i=labels.size();
        labels.add(name);
        int col=i%2,row=i/2,cw=(w-20)/2;
        int x=left+8+col*cw,y=top+43+row*pitch;
        var box=addRenderableWidget(new EditBox(font,x,y,cw-6,Math.min(17,pitch-11),Component.literal(name)));
        box.setMaxLength(65536);
        box.setValue(numbers.getOrDefault(name,value));
        box.setResponder(v->{setter.accept(v);preview=null;error="";});
    }
    private void number(String name,int value,int min,int max,IntConsumer setter) {
        field(name,""+value,v->{
            try {
                int n=Integer.parseInt(v);
                if (n>=min && n<=max) {
                    setter.accept(n);
                    numbers.remove(name);
                    return;
                }
            } catch (NumberFormatException ignored) {}
            numbers.put(name,v);
        });
    }
    protected void init() {
        frame(472,index<0?288:234);
        pitch=index<0?Math.min(32,(h-94)/6):32;
        labels.clear();
        preview=null;
        field(index<0?"按钮名称":"UI Title · 正则",index<0?draft.name:draft.title,v->{if(index<0)draft.name=v;else draft.title=v;});
        field("Click Event · 指令",draft.command,v->draft.command=v);
        field("Tooltip · 文字或 JSON",draft.tooltip,v->draft.tooltip=v);
        if (!draft.text) {
            field("物品 ID",draft.icon.item,v->draft.icon.item=v);
            field("物品组件 [ … ]",draft.icon.components,v->draft.icon.components=v);
            number("数量 1–99",draft.icon.count,1,99,v->draft.icon.count=v);
        } else field("文字颜色 #RRGGBB",draft.color,v->draft.color=v);
        if (index<0) {
            number("X",draft.x,-32768,32768,v->draft.x=v);
            number("Y",draft.y,-32768,32768,v->draft.y=v);
            number("宽 12–1024",draft.width,12,1024,v->draft.width=v);
            number("高 12–1024",draft.height,12,1024,v->draft.height=v);
            if (!draft.text) number("图标尺寸 1–1024",draft.size,1,1024,v->draft.size=v);
        }
        int y=top+33+((labels.size()+1)/2)*pitch,x=left+8;
        int rowWidth=2*((w-20)/2)-6;
        int gap=index<0?3+Math.floorMod(-rowWidth,3):3;
        int step=index<0?(rowWidth+gap)/3:(w-14)/4;
        button(x,y,step-gap,17,draft.enabled?"已开启":"已关闭",draft.enabled,()->{draft.enabled=!draft.enabled;refresh=true;});
        button(x+step,y,step-gap,17,draft.confirm?"双击确认":"单击执行",draft.confirm,()->{draft.confirm=!draft.confirm;refresh=true;});
        if (index<0) {
            button(x+step*2,y,rowWidth-step*2,17,draft.text?"纯文字":"图标",true,()->{
                draft.text=!draft.text;numbers.clear();refresh=true;
                if(draft.text && draft.width==22) draft.width=80;
            });
            if (!draft.text) button(x+step*2,y+20,rowWidth-step*2,17,"背景 "+(draft.background?"开":"关"),draft.background,()->{draft.background=!draft.background;refresh=true;});
        }
        if (!draft.text) {
            int pickerX=index<0?x:x+step*2;
            int pickerWidth=index<0?step*2-gap:step*2-4;
            button(pickerX,index<0?y+20:y,pickerWidth,17,"选择 SkyBlock 物品",true,()->minecraft.gui.setScreen(new NavPicker(this,icon->{
                icon.count=draft.icon.count;draft.icon=icon;
            })));
        }
        button(x,top+h-23,67,17,"恢复默认",false,()->{
            NavItem defaults=index<0?new NavItem():NavItem.defaults().get(index);
            defaults.id=draft.id;
            defaults.anchor=draft.anchor;
            defaults.close=draft.close;
            draft=defaults;
            numbers.clear();error="";refresh=true;
        });
        button(left+w-100,top+h-23,43,17,"取消",false,this::onClose);
        button(left+w-53,top+h-23,45,17,"应用",true,this::apply);
    }
    public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        backdrop(g,index<0?"编辑自定义按钮":"Quick Navigation  /  "+(index+1));
        for (int i=0;i<labels.size();i++) {
            String label=labels.get(i);
            text(g,label,left+8+i%2*((w-20)/2),top+32+i/2*pitch,numbers.containsKey(label)?0xffff7777:DIM);
        }
        if (!draft.text || draft.color.matches("#[a-fA-F0-9]{6}")) {
            if (preview==null) preview=Navigation.create(draft,index,null,()->{});
            if (index<0) preview.setSize(Math.min(124,draft.width),Math.min(28,draft.height));
            preview.setPosition(left+w-8-preview.getWidth(),top+1);
            preview.extractRenderState(g,mx,my,delta);
        }
        super.extractRenderState(g,mx,my,delta);
        if (!error.isEmpty()) text(g,error,left+80,top+h-18,0xffff8888);
    }
}
