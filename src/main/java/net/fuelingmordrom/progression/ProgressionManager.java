package net.fuelingmordrom.progression;

import net.fuelingmordrom.progression.PlayerProgress;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class ProgressionManager {

    // Existing nested class (keep as-is)
    // ✅ STATIC METHODS to access player progress

    public static PlayerProgress get(ServerPlayer player) {
        return ProgressionState.get((ServerLevel) player.level()).get(player.getUUID());
    }

    public static void set(ServerPlayer player, PlayerProgress progress) {
        ProgressionState.get((ServerLevel) player.level()).set(player.getUUID(), progress);
    }

    public static int getProgressionDay(ServerPlayer player) {
        return get(player).progressionDay;
    }

    public static void setProgressionDay(ServerPlayer player, int day) {
        PlayerProgress progress = get(player);
        progress.progressionDay = day;
        set(player, progress);
    }

    public static void markWhisperSeen(ServerPlayer player) {
        PlayerProgress progress = get(player);
        progress.hasSeenWhisperOnce = true;
        set(player, progress);
    }

    public static void markSolutionSeen(ServerPlayer player) {
        PlayerProgress progress = get(player);
        progress.hasSeenSolutionOnce = true;
        set(player, progress);
    }

    public static void markMordromSeen(ServerPlayer player) {
    PlayerProgress progress = get(player);
    progress.hasEnteredMordrom = true;
    progress.hasSeenMordrom = true;
    set(player, progress);
 }


    public static void markMordromKilled(ServerPlayer player, boolean killed) {
        PlayerProgress progress = get(player);
        progress.mordromKilled = killed;
        set(player, progress);
    }

    public static boolean hasPlayerBeenKilledByMordrom(ServerPlayer player) {
        return get(player).killedByMordrom;
    }

    public static void markPlayerKilledByMordrom(ServerPlayer player, boolean killed) {
        PlayerProgress progress = get(player);
        progress.killedByMordrom = killed;
        set(player, progress);
    }

    public static void markFreeWillObtained(ServerPlayer player) {
        PlayerProgress progress = get(player);
        progress.hasFoundFreeWill = true;
        set(player, progress);
    }

    public static void incrementDreamCount(ServerPlayer player) {
        PlayerProgress progress = get(player);
        progress.dreamCount++;
        set(player, progress);
    }

     public static void markEnteredMordrom(ServerPlayer player) {
     PlayerProgress progress = get(player);
     progress.hasEnteredMordrom = true;
     set(player, progress);
     }

public static boolean hasEnteredMordrom(ServerPlayer player) {
    return get(player).hasEnteredMordrom;
}

}






