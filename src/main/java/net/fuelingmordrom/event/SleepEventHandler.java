package net.fuelingmordrom.event;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fuelingmordrom.FuelingMordromMod;
import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.entity.ModEntities;
import net.fuelingmordrom.entity.ScribbleEntity;
import net.fuelingmordrom.progression.PlayerProgress;
import net.fuelingmordrom.progression.ProgressionManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Act 1: sleeping in a bed at night sends the player through Dream -> Whisper -> Solution -> Mordröm.
 * The dream state is saved in {@link PlayerProgress}, so a restart mid-dream still wakes the player.
 */
public class SleepEventHandler {
    public static final String DREAM = "dream";
    public static final String WHISPER = "nightmare_whisper";
    public static final String SOLUTION = "nightmare_solution";
    public static final String MORDROM = "nightmare_mordrom";

    /** Flat nightmare dimensions: one floor layer at y = -64, so players stand at y = -63. */
    private static final int NIGHTMARE_FLOOR_Y = -63;
    /** The lectern appears this many blocks in front of the player (inside the blindness fog). */
    private static final int LECTERN_DISTANCE = 5;
    /** After opening the book: jumpscare after 5 s, wake 2 s later. */
    private static final int LECTERN_JUMPSCARE_DELAY = 100;
    private static final int LECTERN_WAKE_DELAY = 140;
    /** The Scribble appears this many ticks before waking from the Mordröm nightmare. */
    private static final int SCRIBBLE_BEFORE_WAKE = 100;
    /** "Kuzu joined the game" this long after entering the Mordröm nightmare (2 min). */
    private static final int KUZU_DELAY = 2400;

    private static final String WAKE_MESSAGE =
        "89 111 117 32 119 97 110 116 32 116 111 32 107 110 111 119 32 119 104 97 116 32 99 97 110 32 104 97 112 112 101 110 63";

    // Short-lived, per-dream state (fine to lose on restart).
    private static final Map<UUID, Long> lecternOpenedAt = new HashMap<>();
    private static final Map<UUID, BlockPos> lecternPositions = new HashMap<>();
    private static final Map<UUID, UUID> scribbles = new HashMap<>();

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            BlockPos pos = hitResult.getBlockPos();

            // Reading the book in Nightmare: Solution ends the nightmare.
            if (isDream(world, SOLUTION) && world.getBlockState(pos).is(Blocks.LECTERN)) {
                onLecternOpened(serverPlayer);
                return InteractionResult.PASS; // let vanilla open the book
            }

            if (world.dimension() != Level.OVERWORLD || !(world.getBlockState(pos).getBlock() instanceof BedBlock)) {
                return InteractionResult.PASS;
            }
            if (!world.isDarkOutside()) return InteractionResult.PASS; // daytime: vanilla "you can only sleep at night"

            PlayerProgress data = ProgressionManager.get(serverPlayer);
            if (data.isDreaming()) return InteractionResult.FAIL;
            if (!data.canSleep()) {
                player.displayClientMessage(Component.literal("You're too afraid to sleep again...").withStyle(ChatFormatting.DARK_RED), false);
                return InteractionResult.FAIL;
            }

            serverPlayer.level().getServer().execute(() -> startDream(serverPlayer, pos));
            return InteractionResult.SUCCESS;
        });
    }

    /** Clears per-dream state when a world is closed (singleplayer keeps statics between worlds). */
    public static void reset() {
        lecternOpenedAt.clear();
        lecternPositions.clear();
        scribbles.clear();
    }

    private static boolean isDream(Level level, String dream) {
        Identifier id = level.dimension().identifier();
        return id.getNamespace().equals(FuelingMordromMod.MOD_ID) && id.getPath().equals(dream);
    }

    private static String nextDream(PlayerProgress data) {
        if (!data.hasSeenDreamOnce) return DREAM;
        if (!data.hasSeenWhisperOnce) return WHISPER;
        if (!data.hasSeenSolutionOnce) return SOLUTION;
        return MORDROM;
    }

    private static void startDream(ServerPlayer player, BlockPos bedPos) {
        MinecraftServer server = player.level().getServer();
        PlayerProgress data = ProgressionManager.get(player);
        String dream = nextDream(data);

        ServerLevel target = server.getLevel(ResourceKey.create(Registries.DIMENSION, FuelingMordromMod.id(dream)));
        if (target == null) {
            FuelingMordromMod.LOGGER.error("Dream dimension {} is missing", dream);
            return;
        }

        // Like vanilla sleeping: the bed becomes the respawn point.
        player.setRespawnPosition(new ServerPlayer.RespawnConfig(
            LevelData.RespawnData.of(Level.OVERWORLD, bedPos, player.getYRot(), 0), false), false);

        // Remember where to put the player back.
        data.returnDim = player.level().dimension().identifier().toString();
        data.returnX = player.getX();
        data.returnY = player.getY();
        data.returnZ = player.getZ();
        data.returnYaw = player.getYRot();

        // The night is skipped: it's morning when you wake up.
        ServerLevel overworld = server.overworld();
        overworld.setDayTime((overworld.getDayTime() / 24000 + 1) * 24000);

        float yaw = player.getYRot(); // keep the player's facing, so "in front of them" stays in front
        double x = player.getX();
        double z = player.getZ();
        double y;
        if (dream.equals(DREAM)) {
            y = target.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            if (y <= target.getMinY() + 1) y = 100;
        } else {
            y = NIGHTMARE_FLOOR_Y;
        }

        player.teleportTo(target, x, y, z, Set.of(), yaw, 0, true);

        if (dream.equals(DREAM)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, Integer.MAX_VALUE, 100, false, false, true));
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, Integer.MAX_VALUE, 1, false, false, false));
        }

        long now = target.getGameTime();
        data.currentDream = dream;
        data.wakeAt = now + switch (dream) {
            case DREAM, WHISPER -> 1800; // 90 s
            case SOLUTION -> 1600;       // 80 s
            default -> 600;              // 30 s
        };

        switch (dream) {
            case DREAM -> {
                data.hasSeenDreamOnce = true;
                data.dreamCount++;
            }
            case WHISPER -> data.hasSeenWhisperOnce = true;
            case SOLUTION -> {
                data.hasSeenSolutionOnce = true;
                placeLectern(player, target, x, z, yaw);
            }
            case MORDROM -> {
                data.hasSeenMordrom = true;
                data.hasEnteredMordrom = true;
                data.kuzuSpawnAt = now + KUZU_DELAY;
            }
            default -> {}
        }
    }

    /** Puts the lectern {@link #LECTERN_DISTANCE} blocks straight ahead, its reading side facing the player. */
    private static void placeLectern(ServerPlayer player, ServerLevel level, double x, double z, float yaw) {
        double dx = -Mth.sin(yaw * Mth.DEG_TO_RAD) * LECTERN_DISTANCE;
        double dz = Mth.cos(yaw * Mth.DEG_TO_RAD) * LECTERN_DISTANCE;
        BlockPos pos = BlockPos.containing(x + dx, NIGHTMARE_FLOOR_Y, z + dz);
        Direction towardsPlayer = Direction.fromYRot(yaw).getOpposite();

        level.setBlockAndUpdate(pos, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, towardsPlayer));

        Component page = Component.literal("You must obtain the will from the house located in the flower forest.. or you will never be free.. if you fail. The moment you entered this dimension, I have granted you the compass. You must use the compass to locate that house if you want to stay in this world.");
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
            Filterable.passThrough("Warning"), "Well.", 0, List.of(Filterable.passThrough(page)), true));

        if (level.getBlockEntity(pos) instanceof LecternBlockEntity lectern) {
            lectern.setBook(book);
            level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(LecternBlock.HAS_BOOK, true));
        }
        lecternPositions.put(player.getUUID(), pos);
    }

    public static void onLecternOpened(ServerPlayer player) {
        lecternOpenedAt.putIfAbsent(player.getUUID(), player.level().getGameTime());
    }

    /** Called every server tick. */
    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PlayerProgress data = ProgressionManager.get(player);
            if (!data.isDreaming()) continue;

            // Died or was moved out of the dream some other way: the dream is over.
            if (!isDream(player.level(), data.currentDream)) {
                endDream(player, data, false);
                continue;
            }

            long now = player.level().getGameTime();
            UUID uuid = player.getUUID();

            if (data.currentDream.equals(MORDROM) && now >= data.wakeAt - SCRIBBLE_BEFORE_WAKE && !scribbles.containsKey(uuid)) {
                spawnScribble(player);
            }

            Long opened = lecternOpenedAt.get(uuid);
            if (opened != null) {
                if (now == opened + LECTERN_JUMPSCARE_DELAY) EffectsManager.jumpscare(player);
                if (now >= opened + LECTERN_WAKE_DELAY) {
                    endDream(player, data, true);
                    continue;
                }
            }

            if (now >= data.wakeAt) endDream(player, data, true);
        }
    }

    /** "Your nightmare" appears right in front of the player's face, looking at them. */
    private static void spawnScribble(ServerPlayer player) {
        float yaw = player.getYRot();
        double x = player.getX() - Mth.sin(yaw * Mth.DEG_TO_RAD) * 1.5;
        double z = player.getZ() + Mth.cos(yaw * Mth.DEG_TO_RAD) * 1.5;
        ScribbleEntity scribble = ModEntities.SCRIBBLE.create(player.level(), net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        if (scribble == null) return;
        scribble.snapTo(x, player.getY(), z, yaw + 180, 0);
        scribble.setYHeadRot(yaw + 180);
        scribble.setYBodyRot(yaw + 180);
        player.level().addFreshEntity(scribble);
        scribbles.put(player.getUUID(), scribble.getUUID());
    }

    /**
     * Wakes the player: back next to their bed, effects cleared, and the story moves on.
     *
     * @param teleport false if the player already left the dream (e.g. died and respawned)
     */
    private static void endDream(ServerPlayer player, PlayerProgress data, boolean teleport) {
        String dream = data.currentDream;
        ServerLevel dreamLevel = player.level().getServer()
            .getLevel(ResourceKey.create(Registries.DIMENSION, FuelingMordromMod.id(dream)));

        UUID scribbleId = scribbles.remove(player.getUUID());
        BlockPos lectern = lecternPositions.remove(player.getUUID());
        lecternOpenedAt.remove(player.getUUID());
        if (dreamLevel != null) {
            if (scribbleId != null) {
                var scribble = dreamLevel.getEntity(scribbleId);
                if (scribble != null) scribble.discard();
            }
            if (lectern != null) dreamLevel.removeBlock(lectern, false);
        }

        data.currentDream = "";
        if (teleport) {
            player.removeAllEffects();
            returnPlayer(player, data);
        }

        switch (dream) {
            case DREAM -> player.displayClientMessage(Component.literal(WAKE_MESSAGE), false);
            case MORDROM -> {
                ServerLevel overworld = player.level().getServer().overworld();
                data.progressionDay = 1;
                data.dayStartedAt = overworld.getDayTime() / 24000;
                player.displayClientMessage(Component.literal("You wake up... and it's already Day 1."), false);
            }
            default -> {}
        }
    }

    private static void returnPlayer(ServerPlayer player, PlayerProgress data) {
        MinecraftServer server = player.level().getServer();
        ServerLevel level = data.returnDim.isEmpty() ? null
            : server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(data.returnDim)));
        if (level != null) {
            player.teleportTo(level, data.returnX, data.returnY, data.returnZ, Set.of(), data.returnYaw, 0, true);
            return;
        }
        // No saved position (old save): use the respawn point, or the world spawn.
        ServerPlayer.RespawnConfig respawn = player.getRespawnConfig();
        LevelData.RespawnData spawn = respawn != null ? respawn.respawnData() : server.getRespawnData();
        ServerLevel spawnLevel = server.getLevel(spawn.dimension());
        if (spawnLevel == null) spawnLevel = server.overworld();
        BlockPos pos = spawn.pos();
        player.teleportTo(spawnLevel, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, Set.of(), spawn.yaw(), 0, true);
    }
}
