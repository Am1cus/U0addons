// SPDX-License-Identifier: LGPL-3.0-or-later
// Adapted from Skyblocker MessageScheduler, 2026-12-19. Only manual Garden actions.
package dev.u0addons.feature.skyblock;

import java.util.ArrayDeque;
import java.util.function.Consumer;

public final class PlotCommands {
    private final ArrayDeque<String> pending=new ArrayDeque<>();
    private long last=-201;

    public void click(String command,long now,Consumer<String> send) {
        pending.addLast(command);
        tick(now,send);
    }

    public void tick(long now,Consumer<String> send) {
        if (!pending.isEmpty() && now-last>200) {
            last=now;
            send.accept(pending.removeFirst());
        }
    }

    public void clear() { pending.clear(); }
}
