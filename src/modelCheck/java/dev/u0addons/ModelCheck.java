package dev.u0addons;

import dev.u0addons.config.ConfigStore;
import dev.u0addons.hud.HudLayout;
import dev.u0addons.module.ModuleRegistry;
import java.nio.file.*;
import java.util.*;

public final class ModelCheck {
    private static void require(boolean result, String name) {
        if (!result) throw new AssertionError(name);
    }

    public static void main(String[] args) throws Exception {
        dev.u0addons.puzzle.PuzzleChecks.run();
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
            require(!puzzle.active() && feature.ticks==0 && dev.widgets().size()==1, "disabled on first use");
            dev.toggle(puzzle);
            dev.tick();
            dev.clearWorld();
            dev.toggle(puzzle);
            dev.tick();
            require(feature.starts==1 && feature.ticks==1 && feature.resets==1 && feature.stops==1,"tick lifecycle");
            var list=new ArrayList<>(modules.entries());
            Collections.reverse(list);
            var mask=list.stream().filter(e->e.id().equals("mask")).findFirst().orElseThrow();
            require(!mask.active() && modules.widgets().size()==1,"old enabled");
            for (var e:list) {
                modules.toggle(e);
                require(e.active()==(e==mask),"placeholder");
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
