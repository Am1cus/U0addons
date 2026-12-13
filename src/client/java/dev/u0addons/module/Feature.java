package dev.u0addons.module;

import dev.u0addons.config.Setting;
import dev.u0addons.hud.HudWidget;
import java.util.List;

public interface Feature {
    List<Setting<?>> settings();
    List<HudWidget> widgets();
    default void start() {}
    default void stop() {}
    default void clearWorld() {}
}
