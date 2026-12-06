package net.fuelingmordrom.progression;

import net.fuelingmordrom.progression.PlayerProgress; // ✅ Use your real class
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.*;

public class ProgressionState extends PersistentState {
    private final Map<UUID, PlayerProgress> playerProgress = new HashMap<>();

     
    public static ProgressionState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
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
        markDirty();
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList playerList = new NbtList();
        for (Map.Entry<UUID, PlayerProgress> entry : playerProgress.entrySet()) {
            NbtCompound tag = new NbtCompound();
            tag.putUuid("UUID", entry.getKey());
            tag.put("Progress", entry.getValue().toNbt());
            playerList.add(tag);
        }
        nbt.put("PlayerProgress", playerList);
        return nbt;
    }

    public ProgressionState() {}

    public ProgressionState(NbtCompound nbt) {
        NbtList list = nbt.getList("PlayerProgress", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound tag = list.getCompound(i);
            UUID uuid = tag.getUuid("UUID");
            PlayerProgress progress = new PlayerProgress();
            progress.fromNbt(tag.getCompound("Progress"));
            playerProgress.put(uuid, progress);
        }
    }

       


}


