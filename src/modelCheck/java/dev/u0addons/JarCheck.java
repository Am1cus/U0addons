package dev.u0addons;

import dev.u0addons.config.ConfigStore;
import dev.u0addons.module.ModuleRegistry;
import dev.u0addons.puzzle.NaPuzzleFeature;
import java.nio.file.Files;
import java.util.jar.JarFile;

/** Exercise the packaged module without initializing Minecraft or NA. */
public final class JarCheck {
    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        boolean present = Boolean.parseBoolean(args[0]);
        var loader = JarCheck.class.getClassLoader();
        var metadata = loader.getResource("com/github/noamm9/utils/dungeons/DungeonListener.class");
        require((metadata != null) == present, "NA classpath");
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
            require(jar.getEntry("dev/u0addons/puzzle/NaPuzzleFeature.class") != null, "NA adapter missing");
            for (String file : java.util.List.of("u0addons.client.mixins.json",
                    "dev/u0addons/mixin/OverlayDisplay.class","dev/u0addons/feature/skyblock/LocationFeed.class",
                    "dev/u0addons/mixin/HudAccess.class","dev/u0addons/mixin/TabAccess.class",
                    "assets/u0addons/textures/gui/garden_plots.png",
                    "assets/u0addons/textures/gui/sprites/bars/bar_fill.png.mcmeta",
                    "META-INF/skyblocker/NOTICE","META-INF/skyblocker/COPYING","META-INF/skyblocker/COPYING.LESSER"))
                require(jar.getEntry(file)!=null,"missing "+file);
            require(jar.stream().noneMatch(e -> e.getName().startsWith("com/github/noamm9/") ||
                e.getName().startsWith("net/hypixel/") ||
                e.getName().endsWith(".jar") || e.getName().endsWith("Check.class")), "bundled dependency or test");
        }
        new U0addonsClient();
        var path = Files.createTempFile("u0addons-test-", ".properties");
        try {
            Files.writeString(path, "puzzle.enabled=true\nui.favorites=puzzle\nmask.percent=130\n");
            for (String version : new String[]{"", "1.3.6", present ? "1.3.7" : ""}) {
                var config = new ConfigStore(path);
                var modules = new ModuleRegistry(config, NaPuzzleFeature.create(config, version));
                var puzzle = modules.entries().stream().filter(e -> e.id().equals("puzzle")).findFirst().orElseThrow();
                boolean active = version.equals("1.3.7");
                require(puzzle.available() == active && puzzle.active() == active, "wrong version gate");
                require(modules.favorite(puzzle) && modules.widgets().size() == 5, "favorite or HUD lost");
                require(modules.widgets().getFirst().layout().percent.get() == 130, "mask changed");
                if (active) {
                    modules.toggle(puzzle);
                    require(!puzzle.active(), "cannot disable");
                    modules.toggle(puzzle);
                    require(puzzle.active(), "cannot re-enable");
                } else {
                    modules.tick();
                    modules.toggle(puzzle);
                    require(!puzzle.active(), "unavailable module enabled");
                }
                modules.clearWorld();
            }
        } finally { Files.deleteIfExists(path); }
        System.out.println("Packaged registry checks passed, NA present = " + present);
    }
}
