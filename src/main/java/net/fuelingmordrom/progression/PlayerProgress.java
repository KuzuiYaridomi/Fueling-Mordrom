package net.fuelingmordrom.progression;

import net.minecraft.nbt.CompoundTag;

/**
 * One player's story state. Saved in {@link ProgressionState}; keys from the 1.20.1 version are kept
 * so old worlds still load.
 */
public class PlayerProgress {

    // --- Act 1: the sleeps ---
    public boolean hasSeenDreamOnce = false;
    public boolean hasSeenWhisperOnce = false;
    public boolean hasSeenSolutionOnce = false;
    /** Entered the Mordröm nightmare. From then on the player can't sleep. */
    public boolean hasSeenMordrom = false;
    public boolean hasEnteredMordrom = false;
    public int dreamCount = 0;

    /** Dimension path of the dream the player is in right now ("" = awake). */
    public String currentDream = "";
    /** Game time at which the current dream ends. */
    public long wakeAt = 0;
    /** Where to put the player back when they wake (next to the bed they used). */
    public String returnDim = "";
    public double returnX, returnY, returnZ;
    public float returnYaw;

    /** Game time at which "Kuzu joined the game" happens; -1 = not scheduled / already happened. */
    public long kuzuSpawnAt = -1;

    // --- Act 2: the days ---
    /** 0 = still in the sleeps, 1-3 = story days, 4 = the ending day. */
    public int progressionDay = 0;
    /** Overworld day index (dayTime / 24000) when the current story day began. */
    public long dayStartedAt = 0;
    public boolean mordromSpawned = false;
    public boolean mordromKilled = false;
    public boolean killedByMordrom = false;
    public boolean endingReached = false;

    // --- Free Will ---
    public boolean hasFoundFreeWill = false;
    /** Free Will papers taken off the player at death, given back on respawn. */
    public int heldFreeWills = 0;

    // --- Ban (not used by the story yet) ---
    public boolean isBanned = false;
    public String banReason = "";

    public CompoundTag toNbt() {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("ProgressionDay", progressionDay);
        nbt.putBoolean("HasSeenWhisper", hasSeenWhisperOnce);
        nbt.putBoolean("HasSeenSolution", hasSeenSolutionOnce);
        nbt.putBoolean("HasSeenMordrom", hasSeenMordrom);
        nbt.putBoolean("MordromKilled", mordromKilled);
        nbt.putBoolean("HasEnteredMordrom", hasEnteredMordrom);
        nbt.putBoolean("KilledByMordrom", killedByMordrom);
        nbt.putBoolean("HasFoundFreeWill", hasFoundFreeWill);
        nbt.putBoolean("IsBanned", isBanned);
        nbt.putString("BanReason", banReason);
        nbt.putInt("DreamCount", dreamCount);
        nbt.putBoolean("hasSeenDreamOnce", hasSeenDreamOnce);
        // Added in the 1.21.11 port
        nbt.putString("CurrentDream", currentDream);
        nbt.putLong("WakeAt", wakeAt);
        nbt.putString("ReturnDim", returnDim);
        nbt.putDouble("ReturnX", returnX);
        nbt.putDouble("ReturnY", returnY);
        nbt.putDouble("ReturnZ", returnZ);
        nbt.putFloat("ReturnYaw", returnYaw);
        nbt.putLong("KuzuSpawnAt", kuzuSpawnAt);
        nbt.putLong("DayStartedAt", dayStartedAt);
        nbt.putBoolean("MordromSpawned", mordromSpawned);
        nbt.putBoolean("EndingReached", endingReached);
        nbt.putInt("HeldFreeWills", heldFreeWills);
        return nbt;
    }

    public void fromNbt(CompoundTag nbt) {
        progressionDay = nbt.getIntOr("ProgressionDay", 0);
        hasSeenWhisperOnce = nbt.getBooleanOr("HasSeenWhisper", false);
        hasSeenSolutionOnce = nbt.getBooleanOr("HasSeenSolution", false);
        hasSeenMordrom = nbt.getBooleanOr("HasSeenMordrom", false);
        mordromKilled = nbt.getBooleanOr("MordromKilled", false);
        hasEnteredMordrom = nbt.getBooleanOr("HasEnteredMordrom", false);
        killedByMordrom = nbt.getBooleanOr("KilledByMordrom", false);
        hasFoundFreeWill = nbt.getBooleanOr("HasFoundFreeWill", false);
        isBanned = nbt.getBooleanOr("IsBanned", false);
        banReason = nbt.getStringOr("BanReason", "");
        dreamCount = nbt.getIntOr("DreamCount", 0);
        hasSeenDreamOnce = nbt.getBooleanOr("hasSeenDreamOnce", false);
        currentDream = nbt.getStringOr("CurrentDream", "");
        wakeAt = nbt.getLongOr("WakeAt", 0);
        returnDim = nbt.getStringOr("ReturnDim", "");
        returnX = nbt.getDoubleOr("ReturnX", 0);
        returnY = nbt.getDoubleOr("ReturnY", 0);
        returnZ = nbt.getDoubleOr("ReturnZ", 0);
        returnYaw = nbt.getFloatOr("ReturnYaw", 0);
        kuzuSpawnAt = nbt.getLongOr("KuzuSpawnAt", -1);
        dayStartedAt = nbt.getLongOr("DayStartedAt", 0);
        mordromSpawned = nbt.getBooleanOr("MordromSpawned", false);
        endingReached = nbt.getBooleanOr("EndingReached", false);
        heldFreeWills = nbt.getIntOr("HeldFreeWills", 0);
    }

    public boolean isDreaming() {
        return !currentDream.isEmpty();
    }

    public boolean canSleep() {
        return !hasSeenMordrom && !isBanned;
    }

    public boolean isBanned() {
        return isBanned;
    }

    public String getBanReason() {
        return banReason;
    }

    public void setBanned(boolean banned) {
        this.isBanned = banned;
    }

    public void setBanReason(String reason) {
        this.banReason = reason;
    }
}
