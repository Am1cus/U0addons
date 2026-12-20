package dev.u0addons;

import dev.u0addons.config.ConfigStore;
import dev.u0addons.feature.skyblock.*;
import dev.u0addons.hud.HudLayout;
import dev.u0addons.module.ModuleRegistry;
import net.minecraft.network.chat.Component;
import java.nio.file.*;
import java.util.*;

public final class ModelCheck {
    private static void require(boolean result, String name) {
        if (!result) throw new AssertionError(name);
    }

    public static void main(String[] args) throws Exception {
        dev.u0addons.puzzle.PuzzleChecks.run();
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
        Path dir=Files.createTempDirectory("u0-config-");
        Path file=dir.resolve("layout.properties");
        try {
            Files.writeString(file,"mask.x=NaN\nmask.y=0.7\nmask.percent=123\nmask.enabled=false\nfuture=keep\n");
            var config=new ConfigStore(file);
            var modules=new ModuleRegistry(config);
            var isolated = new ConfigStore(dir.resolve("dev.properties"));
            class TestFeature implements dev.u0addons.module.Feature {
                int ticks, starts, stops, resets;
                public List<dev.u0addons.config.Setting<?>> settings() { return List.of(); }
                public List<dev.u0addons.hud.HudWidget> widgets() { return List.of(); }
                public void tick() { ticks++; }
                public void start() { starts++; }
                public void stop() { stops++; }
                public void clearWorld() { resets++; }
            }
            var feature = new TestFeature();
            var dev = new ModuleRegistry(isolated, feature);
            var puzzle = dev.entries().stream().filter(e -> e.id().equals("puzzle")).findFirst().orElseThrow();
            dev.tick();
            require(!puzzle.active() && feature.ticks==0 && dev.widgets().size()==5, "disabled on first use");
            dev.toggle(puzzle);
            dev.tick();
            dev.clearWorld();
            dev.toggle(puzzle);
            dev.tick();
            require(feature.starts==1 && feature.ticks==1 && feature.resets==1 && feature.stops==1,"tick lifecycle");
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
            Files.deleteIfExists(dir.resolve("dev.properties"));
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }
}
