package net.fuelingmordrom.util;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

import java.util.*;

public class TickDelayHandler {
    private static final Map<MinecraftServer, Queue<ScheduledTask>> serverTasks = new HashMap<>();

    public static void schedule(MinecraftServer server, int delayTicks, Runnable task) {
        serverTasks.computeIfAbsent(server, s -> new LinkedList<>())
                   .add(new ScheduledTask(delayTicks, task));
    }

    public static void register() {
        ServerTickEvents.START_SERVER_TICK.register(server -> {
            Queue<ScheduledTask> tasks = serverTasks.get(server);
            if (tasks == null || tasks.isEmpty()) return;

            int size = tasks.size();
            for (int i = 0; i < size; i++) {
                ScheduledTask t = tasks.poll();
                if (t == null) continue;

                if (t.delayTicks <= 0) {
                    t.task.run();
                } else {
                    t.delayTicks--;
                    tasks.add(t);
                }
            }
        });
    }

    private static class ScheduledTask {
        int delayTicks;
        Runnable task;

        ScheduledTask(int delayTicks, Runnable task) {
            this.delayTicks = delayTicks;
            this.task = task;
        }
    }
}

