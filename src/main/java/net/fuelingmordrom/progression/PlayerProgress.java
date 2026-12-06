package net.fuelingmordrom.progression;

import net.minecraft.nbt.CompoundTag;

public class PlayerProgress {

    public int progressionDay = 0;
        public boolean hasSeenWhisperOnce = false;
        public boolean hasSeenSolutionOnce = false;
        public boolean hasSeenMordrom = false;
        public boolean hasEnteredMordrom = false;
        public boolean hasSeenDreamOnce = false;
        public boolean mordromKilled = false;
        public boolean killedByMordrom = false;
        public boolean isBanned = false;
        public String banReason = "";
        public boolean hasFoundFreeWill = false;
        public int dreamCount = 0;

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
