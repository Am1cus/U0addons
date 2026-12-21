package dev.u0addons.ui;

import java.util.HashMap;
import java.util.Map;

/** Screen-local clock. Retarget a critically damped spring without losing its velocity. */
final class Motion {
    private final Map<String,Spring> springs = new HashMap<>();
    private long last;
    private double time;
    boolean enabled;

    void frame(long now, Appearance style) {
        enabled = style.animations.get();
        if (last != 0) time += (now-last)*1e-9*style.speed.get()/100;
        last=now;
        if (!enabled) springs.clear();
    }

    void reset() {
        last=0;
        springs.clear();
    }

    void start(String key, float from) {
        Spring existing=springs.get(key);
        if (existing==null) springs.put(key,new Spring(from,time));
        else {
            existing.value=from;
            existing.velocity=0;
            existing.time=time;
        }
    }

    float to(String key, float target, double seconds) {
        if (!enabled) return target;
        Spring spring=springs.get(key);
        if (spring==null) {
            start(key,target);
            return target;
        }
        double dt=time-spring.time;
        spring.time=time;
        return spring.advance(target,dt,seconds);
    }

    static float easeOut(float t) { return 1-(1-t)*(1-t)*(1-t); }
    static float easeInOut(float t) { return t<.5f ? 4*t*t*t : 1-4*(1-t)*(1-t)*(1-t); }

    static final class Spring {
        double value, velocity, time;
        Spring(double value,double time) { this.value=value; this.time=time; }
        float advance(double target,double dt,double seconds) {
            if (value==target && velocity==0) return (float)value;
            double omega=6.64/seconds, d=value-target, c=velocity+omega*d;
            double decay=Math.exp(-omega*dt);
            value=target+(d+c*dt)*decay;
            velocity=(velocity-omega*c*dt)*decay;
            if (Math.abs(value-target)<.001 && Math.abs(velocity)<.05) {
                value=target;
                velocity=0;
            }
            return (float)value;
        }
    }
}
