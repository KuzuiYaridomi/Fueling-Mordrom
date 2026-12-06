package net.fuelingmordrom.story;

import net.fuelingmordrom.FuelingMordromMod;
import net.fuelingmordrom.entity.MordromEntity;
import net.fuelingmordrom.entity.ModEntities;
import net.fuelingmordrom.progression.PlayerProgress;
import net.fuelingmordrom.progression.ProgressionManager;
import net.fuelingmordrom.util.SpawnUtil;
import net.fuelingmordrom.world.StructureSpawner;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Act 2: runs the story days for every player, once per server tick.
 *
 * <ul>
 *   <li>Days advance with the overworld clock: a new story day starts at each dawn after waking
 *       from the Mordröm nightmare (you can't sleep any more, so days pass the slow way).</li>
 *   <li>Day 1 One Eye, Day 2 Two Eyes, Day 3 Mordröm after sunset.</li>
 *   <li>Day 3 is held, with the night frozen at midnight, until Mordröm is killed.</li>
 *   <li>Killed by Mordröm: the days reset to Day 1. Day 4: the ending, decided by the Free Will.</li>
 * </ul>
 */
public final class StoryDirector {
    private StoryDirector() {}

    private static final long DAY = 24000;
    private static final long SUNSET = 13000;   // Mordröm arrives
    private static final long MIDNIGHT = 18000; // the Day 3 night is frozen here

    /** Per-player spawn timers and Mordröm tracking (fine to lose on restart). */
    private static final class Timers {
        int oneEye = ticks(60, 120);
        int twoEyes = ticks(120, 240);
        int mordromMissing = 0;
        UUID mordrom = null;
    }

    private static final Map<UUID, Timers> timers = new HashMap<>();
    private static final RandomSource random = RandomSource.create();

    private static int ticks(int minSec, int maxSec) {
        return 20 * (minSec + random.nextInt(maxSec - minSec + 1));
    }

    public static void reset() {
        timers.clear();
    }

    /** True while some player is being hunted by this Mordröm. Others remove themselves. */
    public static boolean isActiveMordrom(UUID entityId) {
        return timers.values().stream().anyMatch(t -> entityId.equals(t.mordrom));
    }

    /** Called by {@link MordromEntity} when it dies: everyone it was hunting has survived Day 3. */
    public static void onMordromKilled(MordromEntity mordrom, MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Timers t = timers.get(player.getUUID());
            if (t != null && mordrom.getUUID().equals(t.mordrom)) {
                PlayerProgress data = ProgressionManager.get(player);
                data.mordromKilled = true;
                t.mordrom = null;
                // Canonical Morse from the author's first lore notes (meaning deliberately undecided).
                player.displayClientMessage(Component.literal(".. --- / -. .-.. .. --. .... - / .. ... / . - . .-. -. .- .-.."), false);
            }
        }
    }

    /** Called by {@link MordromEntity} when it kills a player. The kick happens there. */
    public static void onKilledByMordrom(ServerPlayer player) {
        ProgressionManager.get(player).killedByMordrom = true;
        Timers t = timers.get(player.getUUID());
        if (t != null) t.mordrom = null;
    }

    public static void tick(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        long dayTime = overworld.getDayTime();
        long dayIndex = dayTime / DAY;
        long timeOfDay = dayTime % DAY;
        boolean freezeNight = false;
        boolean anyoneSawMordrom = false;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PlayerProgress data = ProgressionManager.get(player);
            Timers t = timers.computeIfAbsent(player.getUUID(), k -> new Timers());
            if (data.hasSeenMordrom) anyoneSawMordrom = true;

            if (data.isDreaming()) continue;

            // Old saves (or a crash mid-nightmare) could leave the player stuck before Day 1.
            if (data.hasSeenMordrom && data.progressionDay == 0) {
                data.progressionDay = 1;
                data.dayStartedAt = dayIndex;
            }

            if (data.killedByMordrom) {
                resetToDayOne(player, data, overworld);
                continue;
            }

            tickKuzu(player, data);

            if (data.progressionDay <= 0 || data.endingReached) continue;

            // --- Day advance ---
            if (data.dayStartedAt > dayIndex) data.dayStartedAt = dayIndex; // clock was set back
            if (dayIndex > data.dayStartedAt) {
                boolean heldOnDay3 = data.progressionDay == 3 && !data.mordromKilled;
                if (!heldOnDay3) {
                    data.progressionDay++;
                    data.dayStartedAt = dayIndex;
                    if (data.progressionDay <= 3) {
                        player.displayClientMessage(Component.literal("Day " + data.progressionDay + ".").withStyle(ChatFormatting.DARK_GRAY), false);
                    }
                }
            }

            boolean inStoryWorld = !player.level().dimension().identifier().getNamespace().equals(FuelingMordromMod.MOD_ID)
                && !player.isSpectator() && player.isAlive();

            switch (data.progressionDay) {
                case 1 -> {
                    if (inStoryWorld && --t.oneEye <= 0) {
                        // In front of the player, at a distance they can notice it from.
                        spawnNear(player, ModEntities.ONE_EYE, 6, 14, 120);
                        t.oneEye = ticks(240, 480);
                    }
                }
                case 2 -> {
                    if (inStoryWorld && --t.twoEyes <= 0 && !hasNearby(player, ModEntities.TWO_EYES, 64)) {
                        spawnNear(player, ModEntities.TWO_EYES, 14, 22, 360);
                        t.twoEyes = ticks(120, 240);
                    }
                }
                case 3 -> {
                    if (!data.mordromKilled && (data.mordromSpawned || timeOfDay >= SUNSET)) {
                        freezeNight |= data.mordromSpawned;
                        if (inStoryWorld) tickMordrom(player, data, t);
                    }
                }
                case 4 -> runEnding(player, data);
                default -> {}
            }
        }

        // Day 3 is held: the night stops at midnight until Mordröm is dead ("no night is eternal"...).
        if (freezeNight && timeOfDay >= MIDNIGHT) {
            overworld.setDayTime(dayIndex * DAY + MIDNIGHT);
        }

        // Before anyone meets Mordröm, the overworld clock runs about 2.25x fast, pushing players to sleep.
        if (!anyoneSawMordrom) {
            overworld.setDayTime(overworld.getDayTime() + (overworld.getGameTime() % 4 == 0 ? 2 : 1));
        }

        if (server.getTickCount() % 20 == 0) syncCompasses(server);
    }

    /** Finds Mordröm for this player, or (re)spawns him if he's gone (unloaded, outrun, or never spawned). */
    private static void tickMordrom(ServerPlayer player, PlayerProgress data, Timers t) {
        ServerLevel level = player.level();
        Entity current = t.mordrom != null ? level.getEntity(t.mordrom) : null;
        if (current instanceof MordromEntity m && m.isAlive() && m.distanceTo(player) < 192) {
            t.mordromMissing = 0;
            return;
        }

        // Another player's Mordröm close by? He hunts both of you.
        for (MordromEntity other : level.getEntitiesOfClass(MordromEntity.class, player.getBoundingBox().inflate(128))) {
            if (other.isAlive()) {
                t.mordrom = other.getUUID();
                data.mordromSpawned = true;
                return;
            }
        }

        // First arrival happens straight away; after that, give him 10 s before coming back.
        if (data.mordromSpawned && ++t.mordromMissing < 200) return;

        MordromEntity mordrom = spawnNear(player, ModEntities.MORDROM, 30, 50, 360);
        if (mordrom != null) {
            t.mordrom = mordrom.getUUID();
            t.mordromMissing = 0;
            data.mordromSpawned = true;
        }
    }

    /** "Kuzu joined the game": a fake player that follows you, 2 minutes after the Mordröm nightmare. */
    private static void tickKuzu(ServerPlayer player, PlayerProgress data) {
        if (data.kuzuSpawnAt < 0 || player.level().getGameTime() < data.kuzuSpawnAt) return;
        if (player.level().dimension().identifier().getNamespace().equals(FuelingMordromMod.MOD_ID)) return;
        if (!player.isAlive() || player.isSpectator()) return;

        if (spawnNear(player, ModEntities.FAKE_MR_KUZU, 3, 6, 360) != null) {
            data.kuzuSpawnAt = -1;
            player.level().getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("Kuzu joined the game").withStyle(ChatFormatting.YELLOW), false);
        }
    }

    /** Day 4: without the Free Will you're cast into the abyss; with it, the good ending. */
    private static void runEnding(ServerPlayer player, PlayerProgress data) {
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) return;
        data.endingReached = true;
        if (!data.hasFoundFreeWill) {
            ServerLevel level = player.level();
            player.teleportTo(player.getX(), level.getMinY() - 10, player.getZ());
            player.kill(level);
            player.connection.disconnect(Component.literal("You can never escape the abyss. Now sleep forever"));
        } else {
            player.displayClientMessage(Component.literal("You chose to live the life you always wanted."), false);
        }
    }

    /** Killed by Mordröm: the days start over from Day 1 (the "cycle of fear"). */
    private static void resetToDayOne(ServerPlayer player, PlayerProgress data, ServerLevel overworld) {
        data.killedByMordrom = false;
        data.mordromSpawned = false;
        data.mordromKilled = false;
        data.progressionDay = 1;
        // Day 1 starts again at the next dawn.
        long nextDawn = (overworld.getDayTime() / DAY + 1) * DAY;
        overworld.setDayTime(nextDawn);
        data.dayStartedAt = nextDawn / DAY;
        timers.put(player.getUUID(), new Timers());
        player.displayClientMessage(Component.literal("Day 1.").withStyle(ChatFormatting.DARK_GRAY), false);
    }

    /** Vanilla compasses point at the Free Will chest too. */
    private static void syncCompasses(MinecraftServer server) {
        BlockPos chest = StructureSpawner.freeWillChestPos;
        if (chest == null) return;
        LodestoneTracker target = new LodestoneTracker(Optional.of(GlobalPos.of(Level.OVERWORLD, chest)), false);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
                if (stack.is(Items.COMPASS) && !target.equals(stack.get(DataComponents.LODESTONE_TRACKER))) {
                    stack.set(DataComponents.LODESTONE_TRACKER, target);
                }
            }
        }
    }

    private static boolean hasNearby(ServerPlayer player, EntityType<?> type, double radius) {
        return !player.level().getEntities(type, player.getBoundingBox().inflate(radius), e -> true).isEmpty();
    }

    private static <T extends Entity> T spawnNear(ServerPlayer player, EntityType<T> type, double min, double max, float arc) {
        BlockPos pos = SpawnUtil.findSpotNear(player.level(), player, type, min, max, arc);
        return pos == null ? null : FuelingMordromMod.spawnAt(player.level(), type, pos);
    }
}
