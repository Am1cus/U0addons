package dev.u0addons.ui;

import dev.u0addons.config.ConfigStore;
import dev.u0addons.config.Setting;
import java.nio.file.Files;

public final class AppearanceChecks {
    private static void require(boolean ok,String reason) {
        if (!ok) throw new AssertionError(reason);
    }

    public static void run() throws Exception {
        var file=Files.createTempFile("appearance",".properties");
        try {
            var config=new ConfigStore(file);
            config.put("mask.color","#abcdef");
            var style=new Appearance(config);
            require(style.animations.get() && style.radius(1)==5 && style.radius(0)==0,"defaults");
            var clock=new Motion();
            clock.frame(1,style);
            clock.start("test",0);
            clock.frame(100000001,style);
            float normal=clock.to("test",1,.2);
            style.speed.set(200);
            clock.start("fast",0);
            clock.frame(150000001,style);
            require(Math.abs(normal-clock.to("fast",1,.2))<1e-5,"clock speed");
            style.animations.set(false);
            clock.frame(160000001,style);
            require(clock.to("test",0,.2)==0 && style.radius(1)==5,"instant with blur");
            style.blur.set(false);
            style.accent.set("#87BFFF");
            require(config.save(),"save");
            var restored=new Appearance(new ConfigStore(file));
            require(!restored.animations.get() && restored.radius(1)==0 && restored.accent()==0xff87bfff,"reload");
            restored.animations.set(true);
            require(restored.radius(1)==0,"motion without blur");
            style.settings.forEach(Setting::reset);
            require(style.accent()==0xff65e4cd && style.speed.get()==100 && style.opacity.get()==86,"reset");
            require(config.get("mask.color","").equals("#abcdef"),"HUD isolation");

            var one=new Motion.Spring(0,0);
            var many=new Motion.Spring(0,0);
            one.advance(1,.1,.3);
            for (int i=0;i<12;i++) many.advance(1,.1/12,.3);
            require(Math.abs(one.value-many.value)<1e-6,"framerate independence");
            double value=one.value, velocity=one.velocity;
            one.advance(0,0,.3);
            require(one.value==value && Math.abs(one.velocity-velocity)<1e-6,"reverse continuity");
        } finally {
            Files.delete(file);
        }
    }
}
