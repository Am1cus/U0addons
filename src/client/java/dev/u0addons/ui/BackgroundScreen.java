package dev.u0addons.ui;

import dev.u0addons.config.ConfigStore;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.system.MemoryUtil;
import net.minecraft.client.Minecraft;

final class BackgroundScreen extends Panel {
    private static BackgroundScreen picking;
    private static final SDL_DialogFileCallback PICKER = SDL_DialogFileCallback.create((data,files,index)->{
        long first = files==0 ? 0 : MemoryUtil.memGetAddress(files);
        String path = first==0 ? null : MemoryUtil.memUTF8(first);
        var client = Minecraft.getInstance();
        client.execute(()->{
            var screen = picking;
            picking = null;
            if (path!=null && screen!=null && client.gui.screen()==screen) screen.image.load(Path.of(path),true);
        });
    });
    private final HudMenuScreen parent;
    private final ConfigStore config;
    private Background image;
    private int x,y;

    BackgroundScreen(HudMenuScreen parent,ConfigStore config) {
        super("菜单背景");
        this.parent=parent;
        this.config=config;
    }

    protected void init() {
        if (image==null) image=new Background(config);
        x=width-202;
        y=(height-160)/2;
        button(x+8,y+24,170,18,"选择图片  /  拖入 PNG、JPG",false,()->{
            if (picking!=null) return;
            picking=this;
            SDLDialog.SDL_ShowOpenFileDialog(PICKER,0,minecraft.getWindow().handle(),null,(String)null,false);
        });
        button(x+80,y+62,98,17,image.contain?"完整显示":"铺满裁切",false,()->{
            image.contain=!image.contain;
            refresh=true;
        });
        addRenderableWidget(new Slider(x+65,y+86,112,"暗度",0,90,5,()->image.shade,v->image.shade=v,()->{}));
        button(x+8,y+132,65,18,"恢复默认",false,()->{image.reset();refresh=true;});
        button(x+80,y+132,45,18,"取消",false,this::onClose);
        button(x+131,y+132,47,18,"应用",true,()->{if(image.apply()) onClose();});
    }

    public void onFilesDrop(List<Path> files) {
        if (!files.isEmpty()) image.load(files.getFirst(),true);
    }

    public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        image.draw(g);
        g.fill(x,y,x+186,y+160,BASE);
        g.outline(x,y,186,160,LINE);
        text(g,"菜单背景",x+9,y+9,MINT);
        text(g,image.message!=null?image.message:image.present()?"本地图片":"默认游戏画面",x+9,y+47,DIM);
        text(g,"图片适配",x+9,y+66,WHITE);
        text(g,"背景暗度",x+9,y+90,WHITE);
        text(g,"仅在菜单中显示 · Esc 取消",x+9,y+113,DIM);
        super.extractRenderState(g,mx,my,delta);
    }

    public void onClose() { minecraft.gui.setScreen(parent); }
    public void removed() { image.close(); image=null; }
}
