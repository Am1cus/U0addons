package dev.u0addons;

import dev.u0addons.config.ConfigStore;
import dev.u0addons.module.ModuleRegistry;
import java.nio.file.Files;
import java.util.jar.JarFile;

/** Exercise the packaged module without initializing Minecraft. */
public final class JarCheck {
    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        var location = U0addonsClient.class.getProtectionDomain().getCodeSource().getLocation();
        require(location.getPath().endsWith(".jar"), "not testing a jar");
        require(ModuleRegistry.class.getProtectionDomain().getCodeSource().getLocation().equals(location), "registry source");
        try (var jar = new JarFile(java.nio.file.Path.of(location.toURI()).toFile())) {
            var manifest=com.google.gson.JsonParser.parseString(new String(
                jar.getInputStream(jar.getJarEntry("fabric.mod.json")).readAllBytes(),
                java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var icon=jar.getJarEntry(manifest.get("icon").getAsString());
            require(icon!=null,"Fabric icon missing");
            var image=javax.imageio.ImageIO.read(jar.getInputStream(icon));
            require(image!=null && image.getWidth()==256 && image.getHeight()==256,"invalid Fabric icon");
            for (String file : java.util.List.of("u0addons.client.mixins.json",
                    "dev/u0addons/mixin/OverlayDisplay.class","dev/u0addons/feature/skyblock/LocationFeed.class",
                    "dev/u0addons/mixin/HudAccess.class","dev/u0addons/mixin/TabAccess.class",
                    "assets/u0addons/textures/gui/garden_plots.png",
                    "assets/u0addons/textures/gui/sprites/bars/bar_fill.png.mcmeta",
                    "META-INF/skyblocker/NOTICE","META-INF/skyblocker/COPYING","META-INF/skyblocker/COPYING.LESSER"))
                require(jar.getEntry(file)!=null,"missing "+file);
            require(jar.stream().noneMatch(e -> e.getName().startsWith("dev/u0addons/puzzle/") ||
                e.getName().startsWith("com/github/noamm9/") ||
                e.getName().startsWith("net/hypixel/") ||
                e.getName().endsWith(".jar") || e.getName().endsWith("Check.class")), "bundled dependency or test");
        }
        new U0addonsClient();
        var path = Files.createTempFile("u0addons-test-", ".properties");
        try {
            Files.writeString(path, "puzzle.enabled=true\nui.favorites=puzzle,mask\nmask.percent=130\n");
            var modules = new ModuleRegistry(new ConfigStore(path));
            require(modules.entries().stream().noneMatch(e -> e.id().equals("puzzle")), "removed module restored");
            var mask = modules.entries().stream().filter(e -> e.id().equals("mask")).findFirst().orElseThrow();
            require(modules.favorite(mask) && modules.widgets().size() == 5, "favorite or HUD lost");
            require(modules.widgets().getFirst().layout().percent.get() == 130, "mask changed");
        } finally { Files.deleteIfExists(path); }
        System.out.println("Packaged registry checks passed");
    }
}
