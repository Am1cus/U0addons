package dev.u0addons.ui;

import com.mojang.blaze3d.platform.NativeImage;
import dev.u0addons.config.ConfigStore;
import java.io.IOException;
import java.nio.file.*;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

final class Background implements AutoCloseable {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("u0addons","menu_background");
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("u0addons");
    private static final String FILE = "ui.background.file";
    private final ConfigStore config;
    private int w,h;
    private NativeImage pending;
    boolean contain;
    int shade;
    String message;

    Background(ConfigStore config) {
        this.config = config;
        contain = config.get("ui.background.fit","COVER").equals("CONTAIN");
        shade = dev.u0addons.config.Setting.range(config,"ui.background.shade","",50,0,90,5).get();
        String name = config.get(FILE,"");
        if (name.matches("background-[ab]\\.png")) load(DIR.resolve(name),false);
    }

    void load(Path path, boolean selected) {
        if (!Files.isRegularFile(path)) return;
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!name.matches(".*\\.(png|jpe?g)")) {
            message = "请使用 PNG 或 JPG";
            return;
        }
        try (var stream = Files.newInputStream(path)) {
            var image = decode(stream);
            close();
            w = image.getWidth();
            h = image.getHeight();
            Minecraft.getInstance().getTextureManager().register(ID,new DynamicTexture(() -> "U0addons background",image));
            if (selected) pending = image;
            message = null;
        } catch (IOException | IllegalArgumentException e) {
            message = "无法加载图片，请重新选择";
        }
    }

    // 26.3 NativeImage.read validates a PNG header, even for JPEG input.
    private static NativeImage decode(java.io.InputStream stream) throws IOException {
        try (var input = new javax.imageio.stream.MemoryCacheImageInputStream(stream)) {
            var readers = javax.imageio.ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("Unknown image");
            var reader = readers.next();
            try {
                reader.setInput(input);
                int longest = Math.max(reader.getWidth(0),reader.getHeight(0));
                int step = Math.max(1,(longest+2047)/2048);
                var params = reader.getDefaultReadParam();
                params.setSourceSubsampling(step,step,0,0);
                var rgb = reader.read(0,params);
                var image = new NativeImage(rgb.getWidth(),rgb.getHeight(),false);
                for (int y=0; y<rgb.getHeight(); y++)
                    for (int x=0; x<rgb.getWidth(); x++) image.setPixel(x,y,rgb.getRGB(x,y));
                return image;
            } finally {
                reader.dispose();
            }
        }
    }

    boolean present() { return w > 0; }

    void draw(GuiGraphicsExtractor g) {
        if (!present()) return;
        int width = g.guiWidth(), height = g.guiHeight();
        double sx = (double)width/w, sy = (double)height/h;
        double scale = contain ? Math.min(sx,sy) : Math.max(sx,sy);
        int dw = (int)Math.round(w*scale), dh = (int)Math.round(h*scale);
        int x = (width-dw)/2, y = (height-dh)/2;
        g.fill(0,0,width,height,0xff101826);
        g.blit(ID,x,y,x+dw,y+dh,0,1,0,1);
        g.fill(0,0,width,height,(shade*255/100)<<24 | 0x060b18);
    }

    void reset() {
        close();
        contain = false;
        shade = 50;
        message = null;
    }

    boolean apply() {
        String next = present() ? config.get(FILE,"") : "";
        if (pending != null) {
            String file = "background-a.png".equals(config.get(FILE,"")) ? "background-b.png" : "background-a.png";
            try {
                Files.createDirectories(DIR);
                pending.writeToFile(DIR.resolve(file));
                next = file;
            } catch (IOException e) {
                message = "图片保存失败";
                return false;
            }
        }
        if (config.commit(java.util.Map.of(FILE,next,"ui.background.fit",contain ? "CONTAIN" : "COVER",
            "ui.background.shade",Integer.toString(shade)))) return true;
        message = "配置保存失败";
        return false;
    }

    public void close() {
        if (present()) Minecraft.getInstance().getTextureManager().release(ID);
        pending = null;
        w = h = 0;
    }
}
