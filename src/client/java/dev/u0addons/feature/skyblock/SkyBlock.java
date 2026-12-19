package dev.u0addons.feature.skyblock;

import dev.u0addons.mixin.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.scores.*;

final class SkyBlock {
    static Objective sidebar(Minecraft client) {
        var server=client.getCurrentServer();
        if (server==null || client.level==null || client.player==null) return null;
        var host=server.ip.split(":",2)[0].toLowerCase(java.util.Locale.ROOT);
        if (!host.equals("hypixel.net") && !host.endsWith(".hypixel.net")) return null;
        var board=client.level.getScoreboard();
        var team=board.getPlayersTeam(client.player.getScoreboardName());
        Objective objective=team==null?null:team.getColor().map(color->board.getDisplayObjective(color.displaySlot())).orElse(null);
        if (objective==null) objective=board.getDisplayObjective(DisplaySlot.SIDEBAR);
        return objective!=null && ChatFormatting.stripFormatting(objective.getDisplayName().getString())
            .strip().startsWith("SKYBLOCK") ? objective : null;
    }

    static Stats.Value read(Stats stat) {
        var client=Minecraft.getInstance();
        if (sidebar(client)==null) return null;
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
