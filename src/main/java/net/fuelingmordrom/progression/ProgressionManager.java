package net.fuelingmordrom.progression;

import net.minecraft.server.level.ServerPlayer;

/** Shortcuts for reading and changing a player's {@link PlayerProgress}. */
public class ProgressionManager {

    /** The live progress object: change its fields directly, it is saved automatically. */
    public static PlayerProgress get(ServerPlayer player) {
        return ProgressionState.get(player.level().getServer()).get(player.getUUID());
    }

    public static void set(ServerPlayer player, PlayerProgress progress) {
        ProgressionState.get(player.level().getServer()).set(player.getUUID(), progress);
    }

    public static int getProgressionDay(ServerPlayer player) {
        return get(player).progressionDay;
    }

    public static void markFreeWillObtained(ServerPlayer player) {
        get(player).hasFoundFreeWill = true;
    }
}
