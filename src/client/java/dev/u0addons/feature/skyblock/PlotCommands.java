// SPDX-License-Identifier: LGPL-3.0-or-later
// Adapted from Skyblocker MessageScheduler, 2026-12-19. Shared by Garden and navigation, 2026-12-20.
package dev.u0addons.feature.skyblock;

import java.util.ArrayDeque;
import java.util.function.Consumer;

public final class PlotCommands {
    public static final PlotCommands SHARED=new PlotCommands();
    private record Pending(Object owner,String command,java.util.function.BooleanSupplier valid) {}
    private final ArrayDeque<Pending> pending=new ArrayDeque<>();
    private long last=-201;

    public void click(String command,long now,Consumer<String> send) {
        click(this,command,now,()->true,send);
    }

    public void click(Object owner,String command,long now,java.util.function.BooleanSupplier valid,Consumer<String> send) {
        pending.addLast(new Pending(owner,command,valid));
        tick(now,send);
    }

    public void tick(long now,Consumer<String> send) {
        while (!pending.isEmpty() && !pending.getFirst().valid.getAsBoolean()) pending.removeFirst();
        if (!pending.isEmpty() && now-last>200) {
            last=now;
            send.accept(pending.removeFirst().command);
        }
    }

    public void cancel(Object owner) { pending.removeIf(p->p.owner==owner); }
    public void clear() { pending.clear(); }
}
