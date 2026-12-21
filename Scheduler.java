package com.elementaltomes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.MinecraftServer;

/** Runs things a few ticks later, so spells can unfold over time (eruptions, waves, falling rocks...). */
final class Scheduler {
    private static final class Task {
        int remaining;
        final Runnable run;

        Task(int remaining, Runnable run) {
            this.remaining = remaining;
            this.run = run;
        }
    }

    private static final List<Task> TASKS = new ArrayList<>();

    private Scheduler() {}

    static void later(int ticks, Runnable run) {
        TASKS.add(new Task(Math.max(0, ticks), run));
    }

    static void clear() {
        TASKS.clear();
    }

    static void tick(MinecraftServer server) {
        if (TASKS.isEmpty()) {
            return;
        }
        List<Task> due = new ArrayList<>();
        for (Iterator<Task> it = TASKS.iterator(); it.hasNext();) {
            Task t = it.next();
            if (--t.remaining <= 0) {
                due.add(t);
                it.remove();
            }
        }
        for (Task t : due) {
            try {
                t.run.run();
            } catch (Exception e) {
                ElementalTomes.LOGGER.warn("A scheduled spell effect failed", e);
            }
        }
    }
}
