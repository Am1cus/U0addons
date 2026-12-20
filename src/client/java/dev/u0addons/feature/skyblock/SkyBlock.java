package dev.u0addons.feature.skyblock;

import dev.u0addons.mixin.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.scores.*;
import net.minecraft.resources.Identifier;
import java.util.function.BooleanSupplier;

public final class SkyBlock {
    private static final Identifier STATS=Identifier.fromNamespaceAndPath("hypixel_skyblock","textures/gui/stats.png");

    // A relay changes the address. The current sidebar must still identify the game mode.
    public static boolean matches(String address,String brand,String title,BooleanSupplier hasStats) {
        String mode=ChatFormatting.stripFormatting(title).strip().toUpperCase(java.util.Locale.ROOT);
        if (!mode.equals("SKYBLOCK") && !mode.startsWith("SKYBLOCK ")) return false;
        String host=address.split(":",2)[0].toLowerCase(java.util.Locale.ROOT);
        return host.equals("hypixel.net") || host.endsWith(".hypixel.net")
            || host.equals("hypixel.io") || host.endsWith(".hypixel.io")
            || (brand!=null && brand.contains("Hypixel BungeeCord")) || hasStats.getAsBoolean();
    }

    public static boolean active(Minecraft client) {
        if (client.player==null || client.level==null) return false;
        return switch(LocationFeed.current()) {
            case UNKNOWN -> sidebar(client)!=null;
            case OTHER -> false;
            case SKYBLOCK, GARDEN -> true;
        };
    }

    static Objective sidebar(Minecraft client) {
        var server=client.getCurrentServer();
        if (server==null || client.level==null || client.player==null) return null;
        var board=client.level.getScoreboard();
        var team=board.getPlayersTeam(client.player.getScoreboardName());
        Objective objective=team==null?null:team.getColor().map(color->board.getDisplayObjective(color.displaySlot())).orElse(null);
        if (objective==null) objective=board.getDisplayObjective(DisplaySlot.SIDEBAR);
        return objective!=null && matches(server.ip,client.player.connection.serverBrand(),
            objective.getDisplayName().getString(),()->client.getResourceManager().getResource(STATS).isPresent()) ? objective : null;
    }

    static Stats.Value read(Stats stat) {
        var client=Minecraft.getInstance();
        if (!active(client)) return null;
        var hud=client.gui.hud;
        if (stat==Stats.SPEED) {
            var tab=hud.getTabList();
            for (var row:((TabAccess)tab).u0addonsRows()) {
                var value=stat.parse(tab.getNameForDisplay(row).getString());
                if (value!=null) return value;
            }
            return null;
        }
        var access=(HudAccess)hud;
        var text=access.u0addonsOverlay();
        return access.u0addonsRemaining()>0 && text!=null ? stat.parse(text.getString()) : null;
    }
}
