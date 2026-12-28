package dev.u0addons;

import dev.u0addons.config.ConfigStore;
import dev.u0addons.feature.container.ContainerClicks;
import com.mojang.blaze3d.platform.InputConstants;
import dev.u0addons.feature.skyblock.*;
import dev.u0addons.feature.nav.NavItem;
import dev.u0addons.feature.nav.Navigation.Box;
import dev.u0addons.hud.HudLayout;
import dev.u0addons.module.ModuleRegistry;
import net.minecraft.network.chat.Component;
import java.nio.file.*;
import java.util.*;

public final class ModelCheck {
    private static void require(boolean result, String name) {
        if (!result) throw new AssertionError(name);
    }

    private static void containerClicks() {
        int left=InputConstants.MOUSE_BUTTON_LEFT, right=InputConstants.MOUSE_BUTTON_RIGHT;
        var clicks=new ContainerClicks();
        require(clicks.slotDoubleClick(true),"vanilla double click");
        clicks.overlayClick();
        clicks.overlayClick();
        require(!clicks.slotDoubleClick(true) && clicks.slotDoubleClick(true),"break only the first pair");
        clicks.overlayClick();
        require(!clicks.slotDoubleClick(false) && clicks.slotDoubleClick(true),"slow return then normal double click");

        for (int first:new int[]{left,right}) {
            clicks.gardenClick(right);
            clicks.gardenClick(left);
            clicks.gardenClick(left);
            int second=first==left?right:left;
            require(clicks.releaseGarden(first) && !clicks.releaseGarden(first),"one release per press");
            require(clicks.gardenPressed() && clicks.gardenHeld(second),"retain the other button");
            require(clicks.releaseGarden(second) && !clicks.gardenPressed(),"all buttons released");
            require(!clicks.slotDoubleClick(true) && clicks.slotDoubleClick(true),"garden breaks one pair");
        }
        clicks.gardenClick(left);
        require(!new ContainerClicks().releaseGarden(left),"different screen");
        clicks.clear();
        require(!clicks.releaseGarden(left) && clicks.slotDoubleClick(true),"screen removed");
    }

    public static void main(String[] args) throws Exception {
        containerClicks();
        dev.u0addons.ui.AppearanceChecks.run();
        require(SkyBlock.matches("mc.hypixel.net:25565",null,"§aSKYBLOCK",()->false),"direct");
        require(SkyBlock.matches("relay.example","Hypixel BungeeCord","SKYBLOCK CO-OP",()->false),"relay brand");
        require(SkyBlock.matches("relay.example:25565",null,"SKYBLOCK",()->true),"relay pack");
        require(!SkyBlock.matches("relay.example","Hypixel BungeeCord","BED WARS",()->true),"leave SkyBlock");
        require(!SkyBlock.matches("fakehypixel.net",null,"SKYBLOCK",()->false),"unrelated server");
        require(!SkyBlock.matches("mc.hypixel.net",null,"SKYBLOCKERS",()->true),"wrong mode");
        String line="§61,605/1305❤     §a270§a❈ Defense     §b548/548✎ §3200ʬ";
        require(Stats.HEALTH.parse(line).equals(new Stats.Value(1305,1305,300)),"absorption");
        require(Stats.DEFENSE.parse(line).value()==270,"defense");
        require(Stats.MANA.parse(line).equals(new Stats.Value(548,548,200)),"overflow");
        require(Stats.SPEED.parse(" Speed: ✦319").value()==319,"speed");
        require(Stats.SPEED.parse(" Attack Speed: ✦100")==null,"attack speed");
        require(Stats.HEALTH.parse("1/0❤")==null && Stats.MANA.parse("-50 Mana (AOTE)")==null,"invalid or cost");
        require(Stats.MANA.parse("125/500\uE003 10\uE017").overflow()==10,"resource pack");
        require(Stats.DEFENSE.parse("99999999999999❈")==null,"overflow input");
        var all=EnumSet.of(Stats.HEALTH,Stats.MANA,Stats.DEFENSE);
        require(StatusDisplay.filter(Component.literal(line),all)==null,"all replaced");
        var shot=Component.literal("267/267❤     14❈ Defense     100/100✎ Mana");
        require(StatusDisplay.filter(shot,all)==null,"reported screenshot");
        require(StatusDisplay.filter(shot,Set.of())==shot,"all disabled");
        require(StatusDisplay.filter(shot,Set.of(Stats.HEALTH,Stats.MANA)).getString().equals("14❈ Defense"),"independent defense");
        var mixed=Component.literal("300/500❤+20▄     ").append(Component.literal("-25 Mana (Test)")
            .withStyle(net.minecraft.ChatFormatting.AQUA)).append("     100/100✎ Mana");
        var remaining=StatusDisplay.filter(mixed,all);
        require(remaining.getString().equals("❤+20▄     -25 Mana (Test)"),"healing and skill");
        require(remaining.toFlatList().stream().anyMatch(c->c.getString().contains("Test") && c.getStyle().getColor()!=null),"styled skill");
        require(StatusDisplay.filter(Component.literal("1/0❤     1/2✎ Mana"),all).getString().equals("1/0❤"),"invalid fallback");
        require(StatusDisplay.filter(Component.literal("267/267\uE010    14\uE008 Defense    100/100\uE003 Mana"),all)==null,"icon font");
        var plots=new HashSet<Integer>();
        for (int i=0;i<25;i++) {
            require(plots.add(GardenPlots.number(i)),"duplicate plot");
            require(GardenPlots.menuSlot(i)%9>=2 && GardenPlots.menuSlot(i)%9<=6,"outside plot menu");
        }
        require(GardenPlots.number(12)==0 && GardenPlots.menuSlot(12)==22 && GardenPlots.number(24)==24,"plot order");
        for (int i=0;i<25;i++) {
            int x=7+18*(i%5),y=17+18*(i/5);
            require(GardenPlots.hit(x,y)==i && GardenPlots.hit(x+17,y+17)==i,"plot hitbox");
        }
        require(GardenPlots.hit(97,17)==-1 && GardenPlots.hit(7,107)==-1,"outside panel");
        require(GardenPlots.pestSlots("Plots: 1, 24, 1, bad, 25").equals(Set.of(7,24)),"pest mapping");
        var queue=new PlotCommands();
        var actions=new ArrayList<String>();
        queue.click("plottp Farm-1",1000,actions::add);
        queue.click("plottp barn",1001,actions::add);
        queue.click("desk",1002,actions::add);
        queue.tick(1200,actions::add);
        require(actions.equals(List.of("plottp Farm-1")),"cooldown");
        queue.tick(1201,actions::add);
        queue.tick(1201,actions::add);
        queue.tick(1402,actions::add);
        require(actions.equals(List.of("plottp Farm-1","plottp barn","desk")),"click order");
        queue.click("setspawn",1403,actions::add);
        queue.clear();
        queue.tick(1700,actions::add);
        require(actions.size()==3,"stale Garden action");
        var owner=new Object();
        queue.click("desk",2000,actions::add);
        queue.click(owner,"ah",2001,()->true,actions::add);
        queue.click("plottp barn",2002,actions::add);
        queue.cancel(owner);
        queue.tick(2201,actions::add);
        require(actions.subList(3,5).equals(List.of("desk","plottp barn")),"independent cancellation");
        queue.click(owner,"bz",2202,()->false,actions::add);
        queue.tick(2500,actions::add);
        require(actions.size()==5,"stale navigation");
        var defaults=NavItem.defaults();
        require(defaults.stream().map(NavItem::normalized).toList().equals(List.of("skills","collection","pets",
            "armor","sacks","accessories","storage","is","warp garden","hub","warp dungeon_hub","ah","bz","craft")),"upstream order");
        for(int i=0;i<14;i++) require(defaults.get(i).confirm==(i>=7 && i<=10),"double click defaults");
        require("(2/3) Pets".matches(defaults.get(2).title),"menu regex");
        var nav=new NavItem();
        var bounds=new Box(100,80,176,166);
        require(bounds.tab(0).equals(new Box(100,52,26,32)) && bounds.tab(13).equals(new Box(250,242,26,32)),"tabs");
        var coords=List.of(new Box(108,80,22,22),new Box(284,80,22,22),new Box(108,246,22,22),
            new Box(284,246,22,22),new Box(196,163,22,22));
        for(int i=0;i<5;i++) { nav.anchor=i;require(bounds.place(nav).equals(coords.get(i)),"anchor"); }
        for(String invalid:List.of("","/","hello","/ah\n/bz","//cmd","/"+"x".repeat(256))) {
            nav.command=invalid;
            require(nav.normalized().isEmpty(),"reject invalid command");
        }
        Path dir=Files.createTempDirectory("u0-config-");
        Path file=dir.resolve("layout.properties");
        try {
            Files.writeString(file,"mask.x=NaN\nmask.y=0.7\nmask.percent=123\nmask.enabled=false\nfuture=keep\n");
            var config=new ConfigStore(file);
            var modules=new ModuleRegistry(config);
            require(modules.entries().stream().noneMatch(ModuleRegistry.Entry::active),"navigation default off");
            var custom=new ArrayList<NavItem>();
            for(int i=0;i<300;i++) custom.add(new NavItem());
            require(NavItem.save(config,defaults,custom),"save navigation");
            var restoredNav=NavItem.load(new ConfigStore(file),true);
            require(restoredNav.size()==300 && restoredNav.stream().map(i->i.id).distinct().count()==300
                && restoredNav.get(200).id.equals(custom.get(200).id),"large layout IDs");
            require(NavItem.load(new ConfigStore(file),false).get(4).icon.components.equals(defaults.get(4).icon.components),"profile preserved");
            var list=new ArrayList<>(modules.entries());
            Collections.reverse(list);
            var mask=list.stream().filter(e->e.id().equals("mask")).findFirst().orElseThrow();
            require(!mask.active() && modules.widgets().size()==5,"old enabled");
            for (var e:list) {
                modules.toggle(e);
                require(e.active()==e.available(),"placeholder");
                if (e.active() && e!=mask) modules.toggle(e);
            }
            modules.star(mask);
            var a=modules.widgets().getFirst().layout();
            require(a.x.get()==.03 && a.y.get()==.7 && a.percent.get()==123,"field isolation");
            var b=new HudLayout(config,"test",.8,.5,150);
            a.move(30,40,100,100);
            b.move(30,40,100,100);
            var boxes=Map.of(a,a.place(120,120,20,20),b,b.place(120,120,20,20));
            require(HudLayout.hit(List.of(a,b),boxes,30,40)==b,"topmost");
            require(HudLayout.hit(List.of(a,b),boxes,50,40)==null,"exclusive edge");
            b.percent.set(80);
            b.reset();
            require(a.x.get()==.3 && a.y.get()==.4 && a.percent.get()==123,"independent");
            require(config.save(),"write");
            var reopened=new ConfigStore(file);
            var again=new ModuleRegistry(reopened);
            require(again.favorite(mask) && again.entries().stream().filter(ModuleRegistry.Entry::active).count()==1,"favorite");
            var restored=new HudLayout(reopened,"test",0,0,100);
            require(restored.x.get()==.8 && restored.y.get()==.5 && restored.percent.get()==150,"reset");
            require(reopened.get("future","").equals("keep"),"unknown");
            Path blocker=Files.createDirectory(dir.resolve("layout.properties.tmp"));
            try {
                require(!reopened.commit(Map.of("ui.background.file","new.png")),"failed write");
                require(reopened.get("ui.background.file","old").equals("old"),"rollback");
            } finally { Files.delete(blocker); }
            Files.writeString(file,"bad=\\uZZZZ");
            var broken=new ConfigStore(file);
            broken.put("mask.x",.2);
            require(!broken.save() && Files.readString(file).equals("bad=\\uZZZZ"),"damaged file");
            System.out.println("U0addons model checks passed");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }
}
