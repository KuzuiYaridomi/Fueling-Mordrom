package net.fuelingmordrom.progression;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ProgressionState extends SavedData {
    // Saved with the same NBT layout as the 1.20.1 version, so old progress still loads.
    private static final Codec<ProgressionState> CODEC =
        CompoundTag.CODEC.xmap(ProgressionState::new, ProgressionState::save);

    // null DataFixTypes is fine: Fabric API skips datafixing for mod data.
    private static final SavedDataType<ProgressionState> TYPE =
        new SavedDataType<>("fuelingmordrom_progression", ProgressionState::new, CODEC, null);

    private final Map<UUID, PlayerProgress> playerProgress = new HashMap<>();

    /** Progress is stored once, in the overworld, no matter which dimension a player is in. */
    public static ProgressionState get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public PlayerProgress get(UUID uuid) {
        return playerProgress.computeIfAbsent(uuid, k -> new PlayerProgress());
    }

    public void set(UUID uuid, PlayerProgress progress) {
        playerProgress.put(uuid, progress);
        setDirty();
    }

    private CompoundTag save() {
        CompoundTag nbt = new CompoundTag();
        ListTag playerList = new ListTag();
        for (Map.Entry<UUID, PlayerProgress> entry : playerProgress.entrySet()) {
            CompoundTag tag = new CompoundTag();
            tag.store("UUID", UUIDUtil.CODEC, entry.getKey());
            tag.put("Progress", entry.getValue().toNbt());
            playerList.add(tag);
        }
        nbt.put("PlayerProgress", playerList);
        return nbt;
    }

    public ProgressionState() {}

    private ProgressionState(CompoundTag nbt) {
        ListTag list = nbt.getListOrEmpty("PlayerProgress");
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompoundOrEmpty(i);
            tag.read("UUID", UUIDUtil.CODEC).ifPresent(uuid -> {
                PlayerProgress progress = new PlayerProgress();
                progress.fromNbt(tag.getCompoundOrEmpty("Progress"));
                playerProgress.put(uuid, progress);
            });
        }
    }
}
