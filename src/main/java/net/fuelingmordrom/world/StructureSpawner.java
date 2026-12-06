package net.fuelingmordrom.world;

import com.mojang.datafixers.util.Pair;
import net.fuelingmordrom.FuelingMordromMod;
import net.fuelingmordrom.item.ModItems;
import net.fuelingmordrom.progression.PlayerProgress;
import net.fuelingmordrom.progression.ProgressionManager;
import net.fuelingmordrom.progression.ProgressionState;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * Builds the secret birch house in the Flower Forest nearest to the world spawn, once per world, and
 * keeps one Free Will in its chest for each player who hasn't found theirs.
 */
public class StructureSpawner {

    /** The Free Will chest, or null if the house couldn't be built. Read by the compasses. */
    public static @Nullable BlockPos freeWillChestPos = null;

    private static final Identifier STRUCTURE_ID = FuelingMordromMod.id("freewillhouse");
    private static final Identifier FREEDOM_ADVANCEMENT = FuelingMordromMod.id("freedom_to_exist");
    /** Where the chest goes inside the 8x8x6 house template (the template has no chest of its own). */
    private static final BlockPos CHEST_OFFSET = new BlockPos(4, 1, 4);
    private static final int SEARCH_RADIUS = 2048;

    public static void reset() {
        freeWillChestPos = null;
    }

    /** On world load: reuse the saved house, or build it the first time. */
    public static void spawnStructureOnLoad(MinecraftServer server) {
        ProgressionState state = ProgressionState.get(server);
        BlockPos saved = state.getFreeWillChestPos();
        if (saved != null) {
            freeWillChestPos = saved;
            return;
        }

        ServerLevel world = server.overworld();
        BlockPos origin = server.getRespawnData().pos();
        Pair<BlockPos, Holder<Biome>> found = world.findClosestBiome3d(
            biome -> biome.is(Biomes.FLOWER_FOREST), origin, SEARCH_RADIUS, 32, 64);
        if (found == null) {
            FuelingMordromMod.LOGGER.warn("No Flower Forest within {} blocks of spawn: the Free Will house was not built", SEARCH_RADIUS);
            return;
        }

        StructureTemplate template = world.getStructureManager().get(STRUCTURE_ID).orElse(null);
        if (template == null) {
            FuelingMordromMod.LOGGER.error("Structure template {} is missing", STRUCTURE_ID);
            return;
        }

        // Sit the house on the ground (it used to be forced to y = 91, floating or buried).
        BlockPos corner = found.getFirst();
        int centerX = corner.getX() + template.getSize().getX() / 2;
        int centerZ = corner.getZ() + template.getSize().getZ() / 2;
        int groundY = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, centerX, centerZ);
        BlockPos housePos = new BlockPos(corner.getX(), groundY, corner.getZ());

        StructurePlaceSettings settings = new StructurePlaceSettings()
            .setIgnoreEntities(false)
            .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        template.placeInWorld(world, housePos, housePos, settings, world.getRandom(), 2);

        BlockPos chestPos = housePos.offset(CHEST_OFFSET);
        world.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            int papers = Math.max(1, server.getPlayerList().getPlayerCount());
            for (int slot = 0; slot < papers && slot < chest.getContainerSize(); slot++) {
                chest.setItem(slot, createFreeWillStack());
            }
            chest.setChanged();
        }

        freeWillChestPos = chestPos;
        state.setFreeWillChestPos(chestPos);
        FuelingMordromMod.LOGGER.info("Free Will house built at {}", housePos);
    }

    /** "One Free Will per player": when someone joins who hasn't found theirs, make sure there's one for them. */
    public static void restockForPlayer(ServerPlayer joining) {
        if (freeWillChestPos == null || ProgressionManager.get(joining).hasFoundFreeWill) return;
        ServerLevel world = joining.level().getServer().overworld();
        if (!(world.getBlockEntity(freeWillChestPos) instanceof ChestBlockEntity chest)) return;

        int inChest = 0;
        for (int i = 0; i < chest.getContainerSize(); i++) {
            if (chest.getItem(i).is(ModItems.FREE_WILL)) inChest += chest.getItem(i).getCount();
        }
        int stillNeeded = 0;
        for (ServerPlayer p : joining.level().getServer().getPlayerList().getPlayers()) {
            if (!ProgressionManager.get(p).hasFoundFreeWill) stillNeeded++;
        }
        for (int i = 0; i < chest.getContainerSize() && inChest < stillNeeded; i++) {
            if (chest.getItem(i).isEmpty()) {
                chest.setItem(i, createFreeWillStack());
                inChest++;
            }
        }
        chest.setChanged();
    }

    public static ItemStack createFreeWillStack() {
        ItemStack item = new ItemStack(ModItems.FREE_WILL);
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Unthrowable", true);
        tag.putBoolean("DeathProof", true);
        CustomData.set(DataComponents.CUSTOM_DATA, item, tag);
        return item;
    }

    /** First time a player holds a Free Will: "Freedom to exist" and a message. */
    public static void checkFreeWillItem(ServerPlayer player) {
        PlayerProgress progress = ProgressionManager.get(player);
        if (progress.hasFoundFreeWill) return;

        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.is(ModItems.FREE_WILL)) {
                AdvancementHolder advancement = player.level().getServer().getAdvancements().get(FREEDOM_ADVANCEMENT);
                if (advancement != null) {
                    for (String criterion : advancement.value().criteria().keySet()) {
                        player.getAdvancements().award(advancement, criterion);
                    }
                }
                player.displayClientMessage(Component.literal("You might be ").append(
                    Component.literal("spared").withStyle(ChatFormatting.RED)).append("... hopefully."), false);
                progress.hasFoundFreeWill = true;
                return;
            }
        }
    }
}
