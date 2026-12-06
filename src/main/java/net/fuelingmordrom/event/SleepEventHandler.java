// SleepEventHandler.java - Updated to support individual dimension logic, safe spawn heights,
// wake-up behavior, lectern placement, time advancement, and dimension return logic

package net.fuelingmordrom.event;

import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.progression.ProgressionManager;
import net.fuelingmordrom.world.ModBiomes;
import net.fuelingmordrom.progression.PlayerProgress;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LecternBlockEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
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


    public static PlayerProgress get(ServerPlayerEntity player) {
    return playerProgressMap.computeIfAbsent(player.getUuid(), uuid -> new PlayerProgress());
}

public static void set(ServerPlayerEntity player, PlayerProgress data) {
    playerProgressMap.put(player.getUuid(), data);
}
    
    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;

            if (world.getBlockState(hitResult.getBlockPos()).getBlock() instanceof BedBlock) {
    if (!world.isNight()) return ActionResult.PASS;

    PlayerProgress data = ProgressionManager.get(serverPlayer);
    if (!data.canSleep()) {
        player.sendMessage(Text.literal("You're too afraid to sleep again...").formatted(Formatting.DARK_RED), false);
        return ActionResult.FAIL; // 💥 Prevent sleep from going through
    }

    world.getServer().execute(() -> {
        String biomeType = lastChosenBiomeMap.computeIfAbsent(world.getServer(), s -> getNextBiome(serverPlayer));
        advanceTime((ServerWorld) world);
        teleportToDimension(serverPlayer, biomeType);
    });

    return ActionResult.SUCCESS; // ✅ You handled it
}

            return ActionResult.PASS;
        });


        ServerTickEvents.END_SERVER_TICK.register(server -> {
    for (ServerWorld world : server.getWorlds()) {
        checkWakeTimes(world);

        // Speed up time ONLY if no player has seen Mordrom
        boolean shouldSpeedUp = server.getPlayerManager().getPlayerList().stream()
            .map(ProgressionManager::get)
            .noneMatch(progress -> progress.hasSeenMordrom);

        if (world.getRegistryKey() == World.OVERWORLD && shouldSpeedUp) {
    long tickCount = world.getTime();
    world.setTimeOfDay(world.getTimeOfDay() + (tickCount % 4 == 0 ? 2 : 1));
 // speed by 3 ticks
}

        fakePlayerSpawnDelays.entrySet().removeIf(entry -> {
            UUID uuid = entry.getKey();
            long scheduledTime = entry.getValue();
            if (world.getTime() >= scheduledTime) {
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
                if (player != null && player.networkHandler != null && player.isAlive()) {
                if (player != null && !player.isSpectator()) {
    BlockPos pos = player.getBlockPos().add(2, 0, 2); // Slight offset to prevent overlap
    String cmd = String.format("summon fuelingmordrom:fake_mr_kuzu %d %d %d", pos.getX(), pos.getY(), pos.getZ());
    server.getCommandManager().executeWithPrefix(player.getCommandSource().withLevel(4), cmd);

    server.getPlayerManager().broadcast(Text.literal("§eKuzu joined the game"), false); // Yellow join message
}

            }
                return true;
            }
            return false;
        });
    }
});

    }

    private static void advanceTime(ServerWorld world) {
    long currentTime = world.getTimeOfDay();
    long day = currentTime / 24000;
    world.setTimeOfDay((day + 1) * 24000);


    // ✅ Update progressionDay for each player
    for (ServerPlayerEntity player : world.getPlayers()) {
        PlayerProgress data = ProgressionManager.get(player);
 if (data.hasSeenMordrom && data.progressionDay >= 1) {
    data.progressionDay++;
    System.out.println(player.getName().getString() + " is now on progressionDay: " + data.progressionDay);
 }
    }
 }


    private static void teleportToDimension(ServerPlayerEntity player, String biomeType) {
        RegistryKey<net.minecraft.world.World> targetDimKey = RegistryKey.of(RegistryKeys.WORLD, new Identifier("fuelingmordrom:" + biomeType));
        ServerWorld targetWorld = player.getServer().getWorld(targetDimKey);
        if (targetWorld == null) return;

        UUID uuid = player.getUuid();
        lastBiomeEnteredMap.put(uuid, biomeType);  // 🔁 Track last biome entered
        BlockPos targetPos;

        if (!biomeType.equals("dream")) {
    player.getServer().execute(() -> {
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 999999, 1, false, false, false));
    });
}


        if (biomeType.equals("dream")) {
            targetPos = targetWorld.getTopPosition(Heightmap.Type.WORLD_SURFACE, player.getBlockPos());
            if (targetPos.getY() <= 10) targetPos = new BlockPos(targetPos.getX(), 100, targetPos.getZ());
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, Integer.MAX_VALUE, 100, false, false, true));
        } else {
            targetPos = new BlockPos(player.getBlockX(), -62, player.getBlockZ());
        }

        player.teleport(targetWorld, targetPos.getX(), targetPos.getY(), targetPos.getZ(), 0, 0);

        long now = targetWorld.getTime();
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
            fakePlayerSpawnDelays.put(uuid, targetWorld.getTime() + 2400);
        }
        if (biomeType.equals("dream")) ProgressionManager.incrementDreamCount(player);

        if (biomeType.equals("nightmare_solution")) {
            Vec3d facing = player.getRotationVec(1.0f);
            BlockPos lecternPos = player.getBlockPos().offset(player.getHorizontalFacing(), 10).withY(-63);
            placeLecternWithBook(targetWorld, lecternPos, player.getYaw());
            lecternPositions.put(uuid, lecternPos);
        }

        ServerWorld overworld = player.getServer().getOverworld();
        if (overworld != null) overworld.setTimeOfDay(1000);
    }

    private static void placeLecternWithBook(ServerWorld world, BlockPos pos, float playerYaw) {
    Direction facing = Direction.fromRotation(playerYaw);
    world.setBlockState(pos, Blocks.LECTERN.getDefaultState().with(LecternBlock.FACING, facing));

    NbtList pages = new NbtList();
    pages.add(NbtString.of("{\"text\":\"You must obtain the will from the house located in the flower forest.. or you will never be free.. if you fail. The moment you entered this dimension, I have granted you the compass. You must use the compass to locate that house if you want to stay in this world.\"}"));

    NbtCompound tag = new NbtCompound();
    tag.putString("title", "Warning");
    tag.putString("author", "Well.");
    tag.put("pages", pages);

    ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
    book.setNbt(tag);

    BlockEntity blockEntity = world.getBlockEntity(pos);
    if (blockEntity instanceof LecternBlockEntity lecternEntity) {
        lecternEntity.setBook(book);
        world.setBlockState(pos, world.getBlockState(pos).with(LecternBlock.HAS_BOOK, true));
        world.markDirty(pos);

    }
}


    public static void checkWakeTimes(ServerWorld world) {
        long now = world.getTime();
        List<UUID> toWake = new ArrayList<>();

        for (UUID uuid : wakeUpTime.keySet()) {
            ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(uuid);
            if (player == null) continue;

         if (player.getWorld().getRegistryKey().getValue().getPath().equals("nightmare_mordrom")) {
            long enteredAt = wakeUpTime.get(uuid) - 600; // 30s = 600 ticks
            if (now >= enteredAt + 500 && !scribbleSpawned.contains(uuid)) {
                Vec3d forward = player.getRotationVec(1.0F).normalize().multiply(1);
                BlockPos spawnPos = new BlockPos(
                    (int) Math.floor(player.getX() + forward.x),
                    (int) Math.floor(player.getY()),
                    (int) Math.floor(player.getZ() + forward.z)
                );

                String summonCmd = String.format("summon fuelingmordrom:scribble %d %d %d", 
                    spawnPos.getX(), spawnPos.getY(), spawnPos.getZ());
                player.getServer().getCommandManager()
                    .executeWithPrefix(player.getCommandSource().withLevel(4), summonCmd);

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


        ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(uuid);
      if (player != null) {
    PlayerProgress data = ProgressionManager.get(player);
    String lastBiome = lastBiomeEnteredMap.getOrDefault(uuid, "");

    if (!data.hasSeenMordrom && lastBiome.equals("nightmare_mordrom")) {
        data.hasSeenMordrom = true;
        data.progressionDay = 1;

        player.sendMessage(Text.literal("You wake up... and it's already Day 1."), false);
        player.getServer().getCommandManager().executeWithPrefix(player.getCommandSource().withLevel(4), "time set 24000");
    } else {
        data.progressionDay++;
        player.sendMessage(Text.literal("89 111 117 32 119 97 110 116 32 116 111 32 107 110 111 119 32 119 104 97 116 32 99 97 110 32 104 97 112 112 101 110 63"), false);
    }

    ProgressionManager.set(player, data);
}


    }
 }

    public static void onLecternOpened(ServerPlayerEntity player) {
        overrideWakeTime.put(player.getUuid(), player.getWorld().getTime() + 200);
    }

    private static void teleportBackToSpawn(ServerWorld world, ServerPlayerEntity player) {
        BlockPos spawn = player.getSpawnPointPosition();
        if (spawn != null) {
            player.teleport(world, spawn.getX(), spawn.getY(), spawn.getZ(), 0, 0);
            player.clearStatusEffects();
        }
    }


   private static String getNextBiome(ServerPlayerEntity player) {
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