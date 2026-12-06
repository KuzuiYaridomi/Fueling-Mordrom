package net.fuelingmordrom;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fuelingmordrom.entity.ModEntities;
import net.fuelingmordrom.event.BanEventHandler;
import net.fuelingmordrom.event.SleepEventHandler;
import net.fuelingmordrom.item.ModItems;
import net.fuelingmordrom.item.StructureCompassItem;
import net.fuelingmordrom.network.FakeCrashPayload;
import net.fuelingmordrom.progression.ProgressionManager;
import net.fuelingmordrom.sound.ModSounds;
import net.fuelingmordrom.util.CompassUtils;
import net.fuelingmordrom.world.StructureSpawner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import java.util.Optional;
import java.util.Random;

public class FuelingMordromMod implements ModInitializer {
    public static final String MOD_ID = "fuelingmordrom";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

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
        return origin.offset(dx, 0, dz);
    }

    /** Spawns an entity directly (replaces the old "/summon" commands, which needed op permissions). */
    public static void spawnAt(ServerLevel level, EntityType<?> type, BlockPos pos) {
        type.spawn(level, pos, EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    public void onInitialize() {
        System.out.println("Fueling MordrÖm initialized");
        PayloadTypeRegistry.playS2C().register(FakeCrashPayload.TYPE, FakeCrashPayload.CODEC);
        SleepEventHandler.register();
        ModSounds.register();
        ModItems.register();
        BanEventHandler.register();
        ModEntities.registerModEntities();

        ServerLifecycleEvents.SERVER_STARTED.register(StructureSpawner::spawnStructureOnLoad);

        ServerTickEvents.END_SERVER_TICK.register(srv -> {
            for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
                StructureSpawner.checkFreeWillItem(p);
            }

            for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
                if (player.getMainHandItem().getItem() instanceof StructureCompassItem ||
                    player.getOffhandItem().getItem() instanceof StructureCompassItem) {
                    CompassUtils.tickCompassSubtitle(player, player.level().getGameTime(), StructureSpawner.freeWillChestPos);
                }
            }
        });

        resetOneEyeTimer();
        resetTwoEyesTimer();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            StructureSpawner.spawnStructureOnLoad(server);
            if (StructureSpawner.freeWillChestPos != null) {
                ServerLevel world = server.overworld();
                BlockEntity be = world.getBlockEntity(StructureSpawner.freeWillChestPos);
                if (be instanceof ChestBlockEntity chest) {
                    int current = 0;
                    for (int i = 0; i < chest.getContainerSize(); i++) {
                        ItemStack stack = chest.getItem(i);
                        if (stack.is(ModItems.FREE_WILL)) {
                            current += stack.getCount();
                        }
                    }
                    int onlinePlayers = server.getPlayerList().getPlayers().size();
                    if (current < onlinePlayers) {
                        chest.setItem(0, StructureSpawner.createFreeWillStack());
                    }
                }
            }
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayer player : world.players()) {
                int progressionDay = ProgressionManager.getProgressionDay(player);

                // === OneEye Spawn (Day 1) ===
                if (progressionDay == 1 && --oneEyeSpawnTimer <= 0) {
                    spawnAt(world, ModEntities.ONE_EYE, offsetPos(player.blockPosition(), 5));
                    resetOneEyeTimer();
                }

                // === TwoEyes Spawn (Day 2) ===
                if (progressionDay == 2 && --twoEyesSpawnTimer <= 0 && !twoEyesActive) {
                    spawnAt(world, ModEntities.TWO_EYES, offsetPos(player.blockPosition(), 20));
                    resetTwoEyesTimer();
                    twoEyesActive = true;
                    twoEyesLifetime = 20 * 60;
                }

                if (twoEyesActive && --twoEyesLifetime <= 0) {
                    world.getEntities(ModEntities.TWO_EYES, entity -> true).forEach(entity -> entity.discard());
                    twoEyesActive = false;
                }

                // === Mordrom Spawn (Day 3 sunset) ===
                long timeOfDay = world.getDayTime() % 24000;
                if (progressionDay == 3 && timeOfDay >= 18000 && !mordromSpawned) {
                    spawnAt(world, ModEntities.MORDROM, offsetPos(player.blockPosition(), 50));
                    mordromSpawned = true;
                    System.out.println("MordromEntity spawned.");
                }

                // === Day 4 Ban Logic ===
                if (progressionDay == 4 && mordromKilled) {
                    if (!player.isCreative()) {
                        if (!ProgressionManager.get(player).hasFoundFreeWill) {
                            player.teleportTo(player.getX(), -65, player.getZ());
                            player.kill(world);
                            player.connection.disconnect(Component.literal("You can never escape the abyss. Now sleep forever"));
                        } else {
                            player.displayClientMessage(Component.literal("You chose to live the life you always wanted."), false);
                        }
                    }
                    mordromKilled = false;
                }

                if (++logTimer >= 1200) {
                    System.out.println(player.getName().getString() + " is on progressionDay: " + progressionDay);
                    logTimer = 0;
                }

                // === Compass Sync: vanilla compasses point at the Free Will chest ===
                if (StructureSpawner.freeWillChestPos != null) {
                    LodestoneTracker target = new LodestoneTracker(
                        Optional.of(GlobalPos.of(Level.OVERWORLD, StructureSpawner.freeWillChestPos)), false);
                    for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
                        if (stack.is(Items.COMPASS) && !target.equals(stack.get(DataComponents.LODESTONE_TRACKER))) {
                            stack.set(DataComponents.LODESTONE_TRACKER, target);
                        }
                    }
                }

                // === Freeze Day 3 if Mordrom not killed ===
                boolean mordromSeen = ProgressionManager.get(player).hasSeenMordrom;
                boolean mordromDead = ProgressionManager.get(player).mordromKilled;
                if (progressionDay == 3 && mordromSeen && !mordromDead) {
                    world.setDayTime(world.getDayTime());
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

    public static void resetDayCycle(ServerLevel world, ServerPlayer player) {
        mordromSpawned = false;
        mordromKilled = false;
        world.setDayTime(0);
        ProgressionManager.setProgressionDay(player, 0);
        ProgressionManager.markPlayerKilledByMordrom(player, false);
        System.out.println("Mordrom cycle reset. Time set to Day 0.");
    }
}
