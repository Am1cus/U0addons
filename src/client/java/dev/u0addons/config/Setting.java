package dev.u0addons.config;

import java.util.List;
import java.util.function.Function;

public final class Setting<T> {
    public enum Kind { SWITCH, RANGE, CHOICE, COLOR, POSITION }
    public final String key, label;
    public final Kind kind;
    public final int min, max, step;
    public final List<String> choices;
    private java.util.Map<String,String> names = java.util.Map.of();
    public Setting<T> labels(java.util.Map<String,String> labels) {
        names = java.util.Map.copyOf(labels);
        return this;
    }
    public String display(String option) { return names.getOrDefault(option,option); }

    private final ConfigStore config;
    private final T initial;
    private T value;

    private Setting(ConfigStore config, String key, String label, Kind kind, T initial,
                    Function<String,T> parse, int min, int max, int step, List<String> choices) {
        this.config = config;
        this.key = key;
        this.label = label;
        this.kind = kind;
        this.initial = initial;
        this.min = min;
        this.max = max;
        this.step = step;
        this.choices = choices;
        try {
            value = parse.apply(config.get(key, initial.toString()));
        } catch (NumberFormatException ex) {
            value = initial;
        }
    }

    public T get() { return value; }
    public void set(T next) { value = next; config.put(key, next); }
    public void reset() { set(initial); }

    public static Setting<Boolean> toggle(ConfigStore c, String key, String label, boolean initial) {
        return new Setting<>(c,key,label,Kind.SWITCH,initial,
            s -> s.equalsIgnoreCase("true") || (!s.equalsIgnoreCase("false") && initial),0,0,0,List.of());
    }

    public static Setting<Integer> range(ConfigStore c,String key,String label,int initial,int min,int max,int step) {
        return new Setting<>(c,key,label,Kind.RANGE,initial,
            s -> Math.clamp(Integer.parseInt(s),min,max),min,max,step,List.of());
    }

    public static Setting<Double> position(ConfigStore c,String key,double initial) {
        return new Setting<>(c,key,"",Kind.POSITION,initial,s -> {
            double v = Double.parseDouble(s);
            return Double.isFinite(v) ? Math.clamp(v,0,1) : initial;
        },0,0,0,List.of());
    }

    public static Setting<String> choice(ConfigStore c,String key,String label,String... values) {
        var options = List.of(values);
        return new Setting<>(c,key,label,Kind.CHOICE,values[0],
            s -> options.contains(s) ? s : values[0],0,0,0,options);
    }

    public static Setting<String> color(ConfigStore c,String key,String label,String initial) {
        return new Setting<>(c,key,label,Kind.COLOR,initial,
            s -> s.matches("#[a-fA-F0-9]{6}") ? s : initial,0,0,0,List.of());
    }
}
