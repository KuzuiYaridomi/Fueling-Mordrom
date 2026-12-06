package net.fuelingmordrom;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fuelingmordrom.entity.FakeMrKuzuEntity;
import net.fuelingmordrom.entity.ModEntities;
import net.fuelingmordrom.event.BanEventHandler; 
import net.fuelingmordrom.event.SleepEventHandler;
import net.fuelingmordrom.item.ModItems;
import net.fuelingmordrom.item.StructureCompassItem;
import net.fuelingmordrom.progression.ProgressionManager;
import net.fuelingmordrom.sound.ModSounds;
import net.fuelingmordrom.util.CompassUtils;
import net.fuelingmordrom.world.ModBiomes;
import net.fuelingmordrom.world.StructureSpawner;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

public class FuelingMordromMod implements ModInitializer {
    public static final String MOD_ID = "fuelingmordrom";

    private static int twoEyesLifetime = 0;
    private static boolean twoEyesActive = false;
    private static boolean mordromSpawned = false;
    public static boolean mordromKilled = false;
    private int oneEyeSpawnTimer = getRandomTicks(60, 120); // 1–2 min
    private int twoEyesSpawnTimer = getRandomTicks(120, 240); // 2–4 min
private static int logTimer = 0;

    private static final Random random = new Random();

    private int getRandomTicks(int minSec, int maxSec) {
        return (20 * (minSec + random.nextInt(maxSec - minSec + 1)));
    }

    private BlockPos offsetPos(BlockPos origin, int distance) {
        int dx = (random.nextBoolean() ? 1 : -1) * (random.nextInt(distance) + 1);
        int dz = (random.nextBoolean() ? 1 : -1) * (random.nextInt(distance) + 1);
        return origin.add(dx, 0, dz);
    }

    @Override
    public void onInitialize() {
        System.out.println("Fueling MordrÖm initialized");
        FabricDefaultAttributeRegistry.register(ModEntities.FAKE_MR_KUZU, FakeMrKuzuEntity.createMobAttributes());
        SleepEventHandler.register();
        ModSounds.register();
        ModItems.register();
        BanEventHandler.register(); // ✅ registered correctly
        ModEntities.registerModEntities();
        ModBiomes.register();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            StructureSpawner.spawnStructureOnLoad(server);
        });

         ServerTickEvents.END_SERVER_TICK.register(srv -> {
    for (ServerPlayerEntity p : srv.getPlayerManager().getPlayerList()) {
        StructureSpawner.checkFreeWillItem(p);
    }

    for (ServerPlayerEntity player : srv.getPlayerManager().getPlayerList()) {
        if (player.getMainHandStack().getItem() instanceof StructureCompassItem ||
            player.getOffHandStack().getItem() instanceof StructureCompassItem) {
            CompassUtils.tickCompassSubtitle(player, player.getServerWorld().getTime(), StructureSpawner.freeWillChestPos);
        }
    }
});

        resetOneEyeTimer();
        resetTwoEyesTimer();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            StructureSpawner.spawnStructureOnLoad(server);
            if (StructureSpawner.freeWillChestPos != null) {
                ServerWorld world = server.getOverworld();
                BlockEntity be = world.getBlockEntity(StructureSpawner.freeWillChestPos);
                if (be instanceof ChestBlockEntity chest) {
                    int current = 0;
                    for (int i = 0; i < chest.size(); i++) {
                        ItemStack stack = chest.getStack(i);
                        if (stack.getItem() == Items.PAPER && stack.hasCustomName()
                                && stack.getName().getString().equals("Free Will")) {
                            current += stack.getCount();
                        }
                    }
                    int onlinePlayers = server.getPlayerManager().getPlayerList().size();
                    if (current < onlinePlayers) {
                        chest.setStack(0, StructureSpawner.createFreeWillStack());
                    }
                }
            }
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.isClient) return;

            for (ServerPlayerEntity player : world.getPlayers()) {
                int progressionDay = ProgressionManager.getProgressionDay(player);
                   
                MinecraftServer server = world.getServer();

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {       
       }

                

                // === OneEye Spawn (Day 1) ===
                if (progressionDay == 1 && --oneEyeSpawnTimer <= 0) {
                    BlockPos pos = offsetPos(player.getBlockPos(), 5);
                    String cmd = String.format("summon fuelingmordrom:one_eye %d %d %d", pos.getX(), pos.getY(), pos.getZ());
                    player.getServer().getCommandManager().executeWithPrefix(player.getCommandSource().withLevel(4), cmd);
                    resetOneEyeTimer(); // ✅ use reset method
                }

                // === TwoEyes Spawn (Day 2) ===
                if (progressionDay == 2 && --twoEyesSpawnTimer <= 0 && !twoEyesActive) {
                    BlockPos pos = offsetPos(player.getBlockPos(), 20);
                    String cmd = String.format("summon fuelingmordrom:two_eyes %d %d %d", pos.getX(), pos.getY(), pos.getZ());
                    player.getServer().getCommandManager().executeWithPrefix(player.getCommandSource().withLevel(4), cmd);
                    resetTwoEyesTimer(); // ✅ use reset method
                    twoEyesActive = true;
                    twoEyesLifetime = 20 * 60;
                }

                if (twoEyesActive && --twoEyesLifetime <= 0) {
                    world.getEntitiesByType(ModEntities.TWO_EYES, entity -> true).forEach(entity -> entity.discard());
                    twoEyesActive = false;
                }

                // === Mordrom Spawn (Day 3 sunset) ===
                long timeOfDay = world.getTimeOfDay() % 24000;
                if (progressionDay == 3 && timeOfDay >= 18000 && !mordromSpawned) {
                    BlockPos pos = offsetPos(player.getBlockPos(), 50);
                    String cmd = String.format("summon fuelingmordrom:mordrom %d %d %d", pos.getX(), pos.getY(), pos.getZ());
                    player.getServer().getCommandManager().executeWithPrefix(player.getCommandSource().withLevel(4), cmd);
                    mordromSpawned = true;
                    System.out.println("MordromEntity summoned via command.");
                }

                // === Day 4 Ban Logic ===
                if (progressionDay == 4 && mordromKilled) {
                    if (!player.isCreative()) {
                        if (!ProgressionManager.get(player).hasFoundFreeWill) {
                            player.teleport(player.getX(), -65, player.getZ());
                            player.kill();
                            player.networkHandler.disconnect(Text.literal("You can never escape the abyss. Now sleep forever"));
                        } else {
                            player.sendMessage(Text.literal("You chose to live the life you always wanted."), false);
                        }
                    }
                    mordromKilled = false; // ✅ reset global flag
                }

                if (++logTimer >= 1200) {
    System.out.println(player.getName().getString() + " is on progressionDay: " + progressionDay);
    logTimer = 0;
}


                // === Compass Sync ===
                if (StructureSpawner.freeWillChestPos != null) {
                    for (ItemStack stack : player.getInventory().main) {
                        if (stack.getItem() == Items.COMPASS) {
                            NbtCompound nbt = stack.getOrCreateNbt();
                            nbt.putBoolean("LodestoneTracked", true);
                            nbt.put("LodestonePos", NbtHelper.fromBlockPos(StructureSpawner.freeWillChestPos));
                            nbt.putString("LodestoneDimension", "\"minecraft:overworld\"");
                        }
                    }
                }

                // === Freeze Day 3 if Mordrom not killed ===
                boolean mordromSeen = ProgressionManager.get(player).hasSeenMordrom;
                boolean mordromDead = ProgressionManager.get(player).mordromKilled;
                if (progressionDay == 3 && mordromSeen && !mordromDead) {
                    world.setTimeOfDay(world.getTimeOfDay());
                }

                // === Reset cycle if killed by Mordrom ===
                if (ProgressionManager.hasPlayerBeenKilledByMordrom(player)) {
                    resetDayCycle(world, player);
                }
            }
        });
    }

    private void resetOneEyeTimer() {
        oneEyeSpawnTimer = getRandomTicks(240, 480);
    }

    private void resetTwoEyesTimer() {
        twoEyesSpawnTimer = getRandomTicks(120, 240);
    }


    public static void resetDayCycle(ServerWorld world, ServerPlayerEntity player) {
        mordromSpawned = false;
        mordromKilled = false;
        world.setTimeOfDay(0);
        ProgressionManager.setProgressionDay(player, 0);
        ProgressionManager.markPlayerKilledByMordrom(player, false);
        System.out.println("Mordrom cycle reset. Time set to Day 0.");
    }
}
