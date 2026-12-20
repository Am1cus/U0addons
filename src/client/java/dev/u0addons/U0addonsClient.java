package dev.u0addons;

import dev.u0addons.config.ConfigStore;
import dev.u0addons.hud.HudEditorScreen;
import dev.u0addons.module.ModuleRegistry;
import dev.u0addons.puzzle.NaPuzzleFeature;
import dev.u0addons.ui.HudMenuScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.slf4j.LoggerFactory;

public final class U0addonsClient implements ClientModInitializer {
    private net.minecraft.client.multiplayer.ClientLevel world;

    @Override
    public void onInitializeClient() {
        var loader = FabricLoader.getInstance();
        var config = new ConfigStore(loader.getConfigDir().resolve("u0addons-hud.properties"));
        String na = loader.getModContainer("noammaddons")
            .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");
        var modules = new ModuleRegistry(config, NaPuzzleFeature.create(config, na));
        dev.u0addons.feature.skyblock.LocationFeed.register();
        dev.u0addons.feature.skyblock.StatusDisplay.register(modules);
        dev.u0addons.feature.skyblock.GardenPlots.register(modules);
        dev.u0addons.feature.nav.Navigation.register(modules);
        HudElementRegistry.attachElementAfter(VanillaHudElements.ARMOR_BAR,
            Identifier.fromNamespaceAndPath("u0addons", "hud"), (graphics, delta) -> {
                var client = Minecraft.getInstance();
                if (client.player == null || client.gui.hud.isHidden() || client.gui.screen() instanceof HudEditorScreen) return;
                for (var entry : modules.entries()) {
                    if (entry.active()) for (var widget : entry.feature().widgets()) widget.draw(graphics, false);
                }
            });

        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("u0addons", "general"));
        var menu = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.u0addons.menu", InputConstants.KEY_U, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (world != client.level) {
                modules.clearWorld();
                dev.u0addons.feature.skyblock.PlotCommands.SHARED.clear();
                world = client.level;
            }
            if (client.player != null) {
                modules.tick();
                dev.u0addons.feature.skyblock.PlotCommands.SHARED.tick(net.minecraft.util.Util.getMillis(),client.player.connection::sendCommand);
            }
            while (menu.consumeClick()) {
                if (client.player != null && client.gui.screen() == null && client.gui.overlay() == null) {
                    client.gui.setScreen(new HudMenuScreen(menu, modules));
                }
            }
        });
        LoggerFactory.getLogger("u0addons").info("U0addons client initialized");
    }
}
