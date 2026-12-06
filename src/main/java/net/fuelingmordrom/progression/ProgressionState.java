package net.fuelingmordrom.progression;

import net.fuelingmordrom.progression.PlayerProgress; // ✅ Use your real class
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

public class ProgressionState extends SavedData {
    private final Map<UUID, PlayerProgress> playerProgress = new HashMap<>();

     
    public static ProgressionState get(ServerLevel world) {
        return world.getDataStorage().computeIfAbsent(
    nbt -> new ProgressionState(nbt),
    ProgressionState::new,
    "fuelingmordrom_progression"
);

    }

    public PlayerProgress get(UUID uuid) {
        return playerProgress.computeIfAbsent(uuid, k -> new PlayerProgress());
    }

    public void set(UUID uuid, PlayerProgress progress) {
        playerProgress.put(uuid, progress);
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        ListTag playerList = new ListTag();
        for (Map.Entry<UUID, PlayerProgress> entry : playerProgress.entrySet()) {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("UUID", entry.getKey());
            tag.put("Progress", entry.getValue().toNbt());
            playerList.add(tag);
        }
        nbt.put("PlayerProgress", playerList);
        return nbt;
    }

    public ProgressionState() {}

    public ProgressionState(CompoundTag nbt) {
        ListTag list = nbt.getList("PlayerProgress", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            UUID uuid = tag.getUUID("UUID");
            PlayerProgress progress = new PlayerProgress();
            progress.fromNbt(tag.getCompound("Progress"));
            playerProgress.put(uuid, progress);
        }
    }

       


}


