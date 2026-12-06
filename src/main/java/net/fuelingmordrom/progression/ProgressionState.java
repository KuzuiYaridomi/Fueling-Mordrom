package net.fuelingmordrom.progression;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** World-wide story save data: every player's progress, plus where the Free Will house was built. */
public class ProgressionState extends SavedData {
    // Saved with the same NBT layout as the 1.20.1 version, so old progress still loads.
    private static final Codec<ProgressionState> CODEC =
        CompoundTag.CODEC.xmap(ProgressionState::new, ProgressionState::save);

    // null DataFixTypes is fine: Fabric API skips datafixing for mod data.
    private static final SavedDataType<ProgressionState> TYPE =
        new SavedDataType<>("fuelingmordrom_progression", ProgressionState::new, CODEC, null);

    private final Map<UUID, PlayerProgress> playerProgress = new HashMap<>();
    private @Nullable BlockPos freeWillChestPos = null;
    private @Nullable BlockPos freeWillHousePos = null;

    /** Progress is stored once, in the overworld, no matter which dimension a player is in. */
    public static ProgressionState get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    /**
     * Returns the live progress object. Callers change its fields directly, so this marks the data
     * dirty every time (the file is tiny, and it guarantees nothing is lost on save).
     */
    public PlayerProgress get(UUID uuid) {
        setDirty();
        return playerProgress.computeIfAbsent(uuid, k -> new PlayerProgress());
    }

    public void set(UUID uuid, PlayerProgress progress) {
        playerProgress.put(uuid, progress);
        setDirty();
    }

    public @Nullable BlockPos getFreeWillChestPos() {
        return freeWillChestPos;
    }

    public void setFreeWillChestPos(@Nullable BlockPos pos) {
        freeWillChestPos = pos;
        setDirty();
    }

    public @Nullable BlockPos getFreeWillHousePos() {
        return freeWillHousePos;
    }

    public void setFreeWillHousePos(@Nullable BlockPos pos) {
        freeWillHousePos = pos;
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
        if (freeWillChestPos != null) nbt.putLong("FreeWillChestPos", freeWillChestPos.asLong());
        if (freeWillHousePos != null) nbt.putLong("FreeWillHousePos", freeWillHousePos.asLong());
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
        nbt.getLong("FreeWillChestPos").ifPresent(l -> freeWillChestPos = BlockPos.of(l));
        nbt.getLong("FreeWillHousePos").ifPresent(l -> freeWillHousePos = BlockPos.of(l));
    }
}
