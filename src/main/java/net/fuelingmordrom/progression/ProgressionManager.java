package net.fuelingmordrom.progression;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.fuelingmordrom.progression.PlayerProgress;

public class ProgressionManager {

    // Existing nested class (keep as-is)
    // ✅ STATIC METHODS to access player progress

    public static PlayerProgress get(ServerPlayerEntity player) {
        return ProgressionState.get((ServerWorld) player.getWorld()).get(player.getUuid());
    }

    public static void set(ServerPlayerEntity player, PlayerProgress progress) {
        ProgressionState.get((ServerWorld) player.getWorld()).set(player.getUuid(), progress);
    }

    public static int getProgressionDay(ServerPlayerEntity player) {
        return get(player).progressionDay;
    }

    public static void setProgressionDay(ServerPlayerEntity player, int day) {
        PlayerProgress progress = get(player);
        progress.progressionDay = day;
        set(player, progress);
    }

    public static void markWhisperSeen(ServerPlayerEntity player) {
        PlayerProgress progress = get(player);
        progress.hasSeenWhisperOnce = true;
        set(player, progress);
    }

    public static void markSolutionSeen(ServerPlayerEntity player) {
        PlayerProgress progress = get(player);
        progress.hasSeenSolutionOnce = true;
        set(player, progress);
    }

    public static void markMordromSeen(ServerPlayerEntity player) {
    PlayerProgress progress = get(player);
    progress.hasEnteredMordrom = true;
    progress.hasSeenMordrom = true;
    set(player, progress);
 }


    public static void markMordromKilled(ServerPlayerEntity player, boolean killed) {
        PlayerProgress progress = get(player);
        progress.mordromKilled = killed;
        set(player, progress);
    }

    public static boolean hasPlayerBeenKilledByMordrom(ServerPlayerEntity player) {
        return get(player).killedByMordrom;
    }

    public static void markPlayerKilledByMordrom(ServerPlayerEntity player, boolean killed) {
        PlayerProgress progress = get(player);
        progress.killedByMordrom = killed;
        set(player, progress);
    }

    public static void markFreeWillObtained(ServerPlayerEntity player) {
        PlayerProgress progress = get(player);
        progress.hasFoundFreeWill = true;
        set(player, progress);
    }

    public static void incrementDreamCount(ServerPlayerEntity player) {
        PlayerProgress progress = get(player);
        progress.dreamCount++;
        set(player, progress);
    }

     public static void markEnteredMordrom(ServerPlayerEntity player) {
     PlayerProgress progress = get(player);
     progress.hasEnteredMordrom = true;
     set(player, progress);
     }

public static boolean hasEnteredMordrom(ServerPlayerEntity player) {
    return get(player).hasEnteredMordrom;
}

}






