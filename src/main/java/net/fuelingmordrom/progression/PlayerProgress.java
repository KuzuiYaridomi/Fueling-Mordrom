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
    progressionDay = nbt.getInt("ProgressionDay");
    hasSeenWhisperOnce = nbt.getBoolean("HasSeenWhisper");
    hasSeenSolutionOnce = nbt.getBoolean("HasSeenSolution");
    hasSeenMordrom = nbt.getBoolean("HasSeenMordrom");
    mordromKilled = nbt.getBoolean("MordromKilled");
    hasEnteredMordrom = nbt.getBoolean("HasEnteredMordrom");
    killedByMordrom = nbt.getBoolean("KilledByMordrom");
    hasFoundFreeWill = nbt.getBoolean("HasFoundFreeWill");
    isBanned = nbt.getBoolean("IsBanned");
    banReason = nbt.getString("BanReason");
    dreamCount = nbt.getInt("DreamCount");
    hasSeenDreamOnce = nbt.getBoolean("hasSeenDreamOnce");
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
