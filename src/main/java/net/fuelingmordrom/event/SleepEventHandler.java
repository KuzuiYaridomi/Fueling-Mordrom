// SleepEventHandler.java - Updated to support individual dimension logic, safe spawn heights,
// wake-up behavior, lectern placement, time advancement, and dimension return logic

package net.fuelingmordrom.event;

import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.progression.ProgressionManager;
import net.fuelingmordrom.progression.PlayerProgress;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.storage.LevelData;
import net.fuelingmordrom.FuelingMordromMod;
import net.fuelingmordrom.entity.ModEntities;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import java.util.*;

public class SleepEventHandler {
    private static final Map<MinecraftServer, String> lastChosenBiomeMap = new HashMap<>();
    private static final Map<UUID, Long> fakePlayerSpawnDelays = new HashMap<>();
    private static final Map<UUID, Long> wakeUpTime = new HashMap<>();
    public static final Set<UUID> spawnFakePlayer = new HashSet<>();
    private static final Map<UUID, Long> overrideWakeTime = new HashMap<>();
    private static final Set<UUID> overrideTriggered = new HashSet<>();
    private static final Set<UUID> scribbleSpawned = new HashSet<>();
    private static final Map<UUID, PlayerProgress> playerProgressMap = new HashMap<>();
    private static final Map<UUID, BlockPos> lecternPositions = new HashMap<>();
    private static final Map<UUID, String> lastBiomeEnteredMap = new HashMap<>();


    public static PlayerProgress get(ServerPlayer player) {
    return playerProgressMap.computeIfAbsent(player.getUUID(), uuid -> new PlayerProgress());
}

public static void set(ServerPlayer player, PlayerProgress data) {
    playerProgressMap.put(player.getUUID(), data);
}
    
    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;

            if (world.getBlockState(hitResult.getBlockPos()).getBlock() instanceof BedBlock) {
    if (!world.isDarkOutside()) return InteractionResult.PASS;

    PlayerProgress data = ProgressionManager.get(serverPlayer);
    if (!data.canSleep()) {
        player.displayClientMessage(Component.literal("You're too afraid to sleep again...").withStyle(ChatFormatting.DARK_RED), false);
        return InteractionResult.FAIL; // 💥 Prevent sleep from going through
    }

    world.getServer().execute(() -> {
        String biomeType = lastChosenBiomeMap.computeIfAbsent(world.getServer(), s -> getNextBiome(serverPlayer));
        advanceTime((ServerLevel) world);
        teleportToDimension(serverPlayer, biomeType);
    });

    return InteractionResult.SUCCESS; // ✅ You handled it
}

            return InteractionResult.PASS;
        });


        ServerTickEvents.END_SERVER_TICK.register(server -> {
    for (ServerLevel world : server.getAllLevels()) {
        checkWakeTimes(world);

        // Speed up time ONLY if no player has seen Mordrom
        boolean shouldSpeedUp = server.getPlayerList().getPlayers().stream()
            .map(ProgressionManager::get)
            .noneMatch(progress -> progress.hasSeenMordrom);

        if (world.dimension() == Level.OVERWORLD && shouldSpeedUp) {
    long tickCount = world.getGameTime();
    world.setDayTime(world.getDayTime() + (tickCount % 4 == 0 ? 2 : 1));
 // speed by 3 ticks
}

        fakePlayerSpawnDelays.entrySet().removeIf(entry -> {
            UUID uuid = entry.getKey();
            long scheduledTime = entry.getValue();
            if (world.getGameTime() >= scheduledTime) {
                ServerPlayer player = server.getPlayerList().getPlayer(uuid);
                if (player != null && player.connection != null && player.isAlive()) {
                if (player != null && !player.isSpectator()) {
    BlockPos pos = player.blockPosition().offset(2, 0, 2); // Slight offset to prevent overlap
    FuelingMordromMod.spawnAt(player.level(), ModEntities.FAKE_MR_KUZU, pos);

    server.getPlayerList().broadcastSystemMessage(Component.literal("§eKuzu joined the game"), false); // Yellow join message
}

            }
                return true;
            }
            return false;
        });
    }
});

    }

    private static void advanceTime(ServerLevel world) {
    long currentTime = world.getDayTime();
    long day = currentTime / 24000;
    world.setDayTime((day + 1) * 24000);


    // ✅ Update progressionDay for each player
    for (ServerPlayer player : world.players()) {
        PlayerProgress data = ProgressionManager.get(player);
 if (data.hasSeenMordrom && data.progressionDay >= 1) {
    data.progressionDay++;
    System.out.println(player.getName().getString() + " is now on progressionDay: " + data.progressionDay);
 }
    }
 }


    private static void teleportToDimension(ServerPlayer player, String biomeType) {
        ResourceKey<net.minecraft.world.level.Level> targetDimKey = ResourceKey.create(Registries.DIMENSION, FuelingMordromMod.id(biomeType));
        ServerLevel targetWorld = player.level().getServer().getLevel(targetDimKey);
        if (targetWorld == null) return;

        UUID uuid = player.getUUID();
        lastBiomeEnteredMap.put(uuid, biomeType);  // 🔁 Track last biome entered
        BlockPos targetPos;

        if (!biomeType.equals("dream")) {
    player.level().getServer().execute(() -> {
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 999999, 1, false, false, false));
    });
}


        if (biomeType.equals("dream")) {
            targetPos = targetWorld.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, player.blockPosition());
            if (targetPos.getY() <= 10) targetPos = new BlockPos(targetPos.getX(), 100, targetPos.getZ());
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, Integer.MAX_VALUE, 100, false, false, true));
        } else {
            targetPos = new BlockPos(player.getBlockX(), -62, player.getBlockZ());
        }

        player.teleportTo(targetWorld, targetPos.getX(), targetPos.getY(), targetPos.getZ(), Set.of(), 0, 0, true);

        long now = targetWorld.getGameTime();
        long timeToWake = switch (biomeType) {
            case "dream", "nightmare_whisper" -> now + 1800;
            case "nightmare_solution" -> now + 1600;
            default -> now + 600;
        };
        wakeUpTime.put(uuid, timeToWake);
if (biomeType.equals("nightmare_whisper")) {
    ProgressionManager.markWhisperSeen(player);
    ProgressionManager.get(player).hasSeenWhisperOnce = true;
}
if (biomeType.equals("nightmare_solution")) {
    ProgressionManager.markSolutionSeen(player);
    ProgressionManager.get(player).hasSeenSolutionOnce = true;
}

        if (biomeType.equals("nightmare_mordrom")) {
            ProgressionManager.markMordromSeen(player);
            spawnFakePlayer.add(uuid);
            fakePlayerSpawnDelays.put(uuid, targetWorld.getGameTime() + 2400);
        }
        if (biomeType.equals("dream")) ProgressionManager.incrementDreamCount(player);

        if (biomeType.equals("nightmare_solution")) {
            Vec3 facing = player.getViewVector(1.0f);
            BlockPos lecternPos = player.blockPosition().relative(player.getDirection(), 10).atY(-63);
            placeLecternWithBook(targetWorld, lecternPos, player.getYRot());
            lecternPositions.put(uuid, lecternPos);
        }

        ServerLevel overworld = player.level().getServer().overworld();
        if (overworld != null) overworld.setDayTime(1000);
    }

    private static void placeLecternWithBook(ServerLevel world, BlockPos pos, float playerYaw) {
    Direction facing = Direction.fromYRot(playerYaw);
    world.setBlockAndUpdate(pos, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, facing));

    Component page = Component.literal("You must obtain the will from the house located in the flower forest.. or you will never be free.. if you fail. The moment you entered this dimension, I have granted you the compass. You must use the compass to locate that house if you want to stay in this world.");

    ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
    book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
        Filterable.passThrough("Warning"), "Well.", 0, List.of(Filterable.passThrough(page)), true));

    BlockEntity blockEntity = world.getBlockEntity(pos);
    if (blockEntity instanceof LecternBlockEntity lecternEntity) {
        lecternEntity.setBook(book);
        world.setBlockAndUpdate(pos, world.getBlockState(pos).setValue(LecternBlock.HAS_BOOK, true));
        world.blockEntityChanged(pos);

    }
}


    public static void checkWakeTimes(ServerLevel world) {
        long now = world.getGameTime();
        List<UUID> toWake = new ArrayList<>();

        for (UUID uuid : wakeUpTime.keySet()) {
            ServerPlayer player = world.getServer().getPlayerList().getPlayer(uuid);
            if (player == null) continue;

         if (player.level().dimension().identifier().getPath().equals("nightmare_mordrom")) {
            long enteredAt = wakeUpTime.get(uuid) - 600; // 30s = 600 ticks
            if (now >= enteredAt + 500 && !scribbleSpawned.contains(uuid)) {
                Vec3 forward = player.getViewVector(1.0F).normalize().scale(1);
                BlockPos spawnPos = new BlockPos(
                    (int) Math.floor(player.getX() + forward.x),
                    (int) Math.floor(player.getY()),
                    (int) Math.floor(player.getZ() + forward.z)
                );

                FuelingMordromMod.spawnAt(player.level(), ModEntities.SCRIBBLE, spawnPos);

                scribbleSpawned.add(uuid);
                lastBiomeEnteredMap.remove(uuid);
            }
        }


            if (overrideWakeTime.containsKey(uuid)) {
    if (!overrideTriggered.contains(uuid) && now >= overrideWakeTime.get(uuid) - 100) {
        EffectsManager.triggerJumpscare();
        overrideTriggered.add(uuid);
    }
    if (now >= overrideWakeTime.get(uuid)) {
        teleportBackToSpawn(world, player);
        toWake.add(uuid);
    }
}
             else if (now >= wakeUpTime.get(uuid)) {
                teleportBackToSpawn(world, player);
                toWake.add(uuid);
            }
        }

    for (UUID uuid : toWake) {
        wakeUpTime.remove(uuid);
        overrideWakeTime.remove(uuid);
        overrideTriggered.remove(uuid);
        lecternPositions.remove(uuid);
        scribbleSpawned.remove(uuid);

          // Clear shared biome after all players have woken up
          if (wakeUpTime.isEmpty() && overrideWakeTime.isEmpty()) {
           lastChosenBiomeMap.remove(world.getServer());
         }


        ServerPlayer player = world.getServer().getPlayerList().getPlayer(uuid);
      if (player != null) {
    PlayerProgress data = ProgressionManager.get(player);
    String lastBiome = lastBiomeEnteredMap.getOrDefault(uuid, "");

    if (!data.hasSeenMordrom && lastBiome.equals("nightmare_mordrom")) {
        data.hasSeenMordrom = true;
        data.progressionDay = 1;

        player.displayClientMessage(Component.literal("You wake up... and it's already Day 1."), false);
        // was "/time set 24000", which sets the time in every dimension
        for (ServerLevel level : player.level().getServer().getAllLevels()) level.setDayTime(24000);
    } else {
        data.progressionDay++;
        player.displayClientMessage(Component.literal("89 111 117 32 119 97 110 116 32 116 111 32 107 110 111 119 32 119 104 97 116 32 99 97 110 32 104 97 112 112 101 110 63"), false);
    }

    ProgressionManager.set(player, data);
}


    }
 }

    public static void onLecternOpened(ServerPlayer player) {
        overrideWakeTime.put(player.getUUID(), player.level().getGameTime() + 200);
    }

    private static void teleportBackToSpawn(ServerLevel world, ServerPlayer player) {
        MinecraftServer server = world.getServer();
        ServerPlayer.RespawnConfig respawn = player.getRespawnConfig();
        // No bed/anchor spawn set: fall back to world spawn instead of leaving the player stuck in the dream.
        LevelData.RespawnData data = respawn != null ? respawn.respawnData() : server.getRespawnData();
        ServerLevel target = server.getLevel(data.dimension());
        if (target == null) target = server.overworld();
        BlockPos spawn = data.pos();
        player.teleportTo(target, spawn.getX(), spawn.getY(), spawn.getZ(), Set.of(), 0, 0, true);
        player.removeAllEffects();
    }


   private static String getNextBiome(ServerPlayer player) {
    PlayerProgress data = ProgressionManager.get(player);

    if (!data.hasSeenDreamOnce) {
        data.hasSeenDreamOnce = true; // You don’t have a markDreamSeen(), so this is fine
        return "dream";
    }

    if (!data.hasSeenWhisperOnce) {
        ProgressionManager.markWhisperSeen(player);
        return "nightmare_whisper";
    }

    if (!data.hasSeenSolutionOnce) {
        ProgressionManager.markSolutionSeen(player);
        return "nightmare_solution";
    }

    if (!data.hasSeenMordrom) {
        return "nightmare_mordrom"; // ✅ Marked in wake-up
    }

    return "dream"; // Fallback
}

}