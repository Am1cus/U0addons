package dev.u0addons.module;

import dev.u0addons.config.*;
import dev.u0addons.feature.skyblock.*;
import dev.u0addons.feature.mask.CurrentMask;
import dev.u0addons.hud.HudWidget;
import java.util.*;

public final class ModuleRegistry {
    public final ConfigStore config;
    private final Map<String,Entry> entries = new LinkedHashMap<>();
    private final Set<String> favorites = new LinkedHashSet<>();

    public record Entry(String id,String name,String category,String description,
                        Feature feature,Setting<Boolean> enabled) {
        public boolean active() { return feature != null && enabled.get(); }
        public boolean available() { return feature != null; }
    }

    public ModuleRegistry(ConfigStore config) {
        this(config, null);
    }

    public ModuleRegistry(ConfigStore config, Feature puzzle) {
        this.config = config;
        for (String id : config.get("ui.favorites","").split(",")) if (!id.isBlank()) favorites.add(id);
        register("mask","Current Mask","装备","显示自己的头盔图标和名称，空槽时隐藏。",new CurrentMask(config));
        for (var stat:Stats.values()) register(stat.id(),stat.title,"属性",stat.description(),new StatWidget(config,stat));
        register("plots","Garden Plots","花园","左键传送 · 右键图标 · 拖动标题",new GardenPlots(config));
        register("quicknav","Quick Navigation","导航","快速导航 · 点击标签发送指令",new dev.u0addons.feature.nav.Navigation(false));
        register("buttons","Custom Buttons","导航","自定义按钮 · 自由布局与单条指令",new dev.u0addons.feature.nav.Navigation(true));
        if (puzzle == null) register("puzzle","Puzzle Skipped","地牢","水房提醒 · 需要 NA 1.3.7（26.3）",null);
        else register("puzzle","Puzzle Skipped","地牢","水房跳过提醒 · 仅本地聊天",puzzle);
        placeholder("py","PY Helper","紫柱最高点与站位提示");
        placeholder("healer","Healer M7R","M7 P3 治疗职业任务");
        placeholder("storm","Storm Leap","Storm 阶段法师 Leap 提醒");
        placeholder("iroha","P5 Iroha","P5 凋零王伊吕波外观");
    }

    private void placeholder(String id,String name,String description) {
        register(id,name,"地牢",description+" · 仅占位，尚未实现",null);
    }

    private void register(String id,String name,String category,String description,Feature feature) {
        var entry = new Entry(id,name,category,description,feature,
            feature == null ? null : Setting.toggle(config,id+".enabled","启用",feature.enabledByDefault()));
        if (entries.putIfAbsent(id,entry)!=null) throw new IllegalArgumentException(id);
        if (entry.active()) feature.start();
    }

    public Collection<Entry> entries() { return Collections.unmodifiableCollection(entries.values()); }
    public boolean favorite(Entry entry) { return favorites.contains(entry.id()); }
    public void star(Entry entry) {
        if (!favorites.remove(entry.id())) favorites.add(entry.id());
        config.put("ui.favorites",String.join(",",favorites));
        config.save();
    }

    public void toggle(Entry entry) {
        if (!entry.available()) return;
        entry.enabled().set(!entry.active());
        if (entry.active()) entry.feature().start();
        else entry.feature().stop();
        config.save();
    }

    public List<HudWidget> widgets() {
        return entries.values().stream().filter(Entry::available)
            .flatMap(e -> e.feature().widgets().stream()).toList();
    }

    public boolean active(HudWidget widget) {
        return entries.values().stream().anyMatch(e -> e.active() && e.feature().widgets().contains(widget));
    }

    public void tick() {
        for (var entry : entries.values()) if (entry.active()) entry.feature().tick();
    }

    public void clearWorld() {
        for (var entry : entries.values()) if (entry.active()) entry.feature().clearWorld();
    }
}
