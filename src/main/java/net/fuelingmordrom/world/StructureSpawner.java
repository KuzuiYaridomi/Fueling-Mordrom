// File: net.fuelingmordrom.world.StructureSpawner.java

package net.fuelingmordrom.world;

import net.fuelingmordrom.item.ModItems;
import net.fuelingmordrom.progression.PlayerProgress;
import net.fuelingmordrom.progression.ProgressionManager;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.text.Text;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.random.Random;
import java.util.concurrent.TimeUnit;

public class StructureSpawner {

    private static boolean spawned = false;
    public static BlockPos freeWillChestPos = null;
    public static BlockPos lastStructurePos = null; // <- For compass access

    private static final Identifier STRUCTURE_ID = new Identifier("fuelingmordrom", "freewillhouse");

    public static void trySpawnStructure(MinecraftServer server) {
        if (spawned) return;

        ServerWorld world = server.getOverworld();
        BlockPos structurePos = findFlowerForest(world);
        if (structurePos == null) return;

        StructureTemplateManager templateManager = world.getStructureTemplateManager();
        System.out.println("Available templates:");
       for (Identifier id : templateManager.streamTemplates().toList()) {
       System.out.println(" - " + id);
         }
         StructureTemplate template = templateManager.getTemplate(STRUCTURE_ID).orElse(null);
         BlockPos chestOffsetInStructure = new BlockPos(4, 1, 4); // Adjust to your .nbt

 if (template == null) {
    System.out.println("Template not found: " + STRUCTURE_ID);
    return;
 }

       StructurePlacementData placementData = new StructurePlacementData()
    .setIgnoreEntities(false)
    .setMirror(BlockMirror.NONE)
    .setRotation(BlockRotation.NONE)
    .setPlaceFluids(false);

    template.place(world, structurePos, structurePos, placementData, world.getRandom(), 2);
 System.out.println("✅ Structure spawned at: " + structurePos);
 lastStructurePos = structurePos;


// Delay chest placement by 1 tick to ensure chest block entity is available
placeChestAndItem(world, structurePos, null); // Place chest and item
// TickHandler.scheduleFreeWillInjection(world, structurePos.add(4, 1, 4), 200); // Inject item at tick delay



 spawned = true;
    }

    // 🔹 NEW — Called once on server load
    public static void spawnStructureOnLoad(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        BlockPos structurePos = findFlowerForest(world);
        if (structurePos != null) {
            trySpawnStructure(server);
        }
    }

    // 🔹 NEW — Used in mod init to create consistent Free Will item
    public static ItemStack createFreeWillStack() {
    ItemStack item = new ItemStack(ModItems.FREE_WILL); // ✅ Use your real custom item
    NbtCompound tag = item.getOrCreateNbt();
    tag.putBoolean("Unthrowable", true);
    tag.putBoolean("DeathProof", true);
    return item;
}


    private static BlockPos findFlowerForest(ServerWorld world) {
    int radius = 1024; // Search radius
    for (int x = -radius; x <= radius; x += 16) {
        for (int z = -radius; z <= radius; z += 16) {
            BlockPos flat = new BlockPos(x, 64, z); // arbitrary Y to query biome
            if (world.getBiome(flat).getKey().isPresent()) {
                Identifier id = world.getBiome(flat).getKey().get().getValue();
                if (id.getPath().equals("flower_forest")) {
                    // Force Y to 91 for spawning
                    return new BlockPos(x, 91, z);
                }
            }
        }
    }
    return null;
 }


    private static void placeChestAndItem(ServerWorld world, BlockPos structurePos, Vec3i size) {
    BlockPos chestOffsetInStructure = new BlockPos(4, 1, 4); // Adjust this to match your desired chest position
    BlockPos chestPos = structurePos.add(chestOffsetInStructure);

    // Place the chest block manually
    world.setBlockState(chestPos, Blocks.CHEST.getDefaultState().with(HorizontalFacingBlock.FACING, Direction.NORTH));
    System.out.println("✅ Chest manually placed at: " + chestPos);

    // Delay Free Will item insertion by 2 seconds (40 ticks)
    // If you do not have a tick handler, insert the item immediately for now:
    BlockEntity be = world.getBlockEntity(chestPos);
    if (be instanceof ChestBlockEntity chest) {
        System.out.println("✅ ChestBlockEntity found at: " + chestPos);

        int playerCount = world.getServer().getPlayerManager().getPlayerList().size();
        ItemStack freeWill = createFreeWillStack();

        for (int slot = 0; slot < Math.min(playerCount, chest.size()); slot++) {
            chest.setStack(slot, freeWill.copy());
            System.out.println("🟩 Injected Free Will item into slot " + slot);
        }

        chest.markDirty();
        world.updateListeners(chestPos, world.getBlockState(chestPos), world.getBlockState(chestPos), 3);
        freeWillChestPos = chestPos;
        StructureSpawner.lastStructurePos = chestPos;

        System.out.println("✅ Finished placing Free Will item at: " + chestPos);
    } else {
        System.err.println("❌ BlockEntity at chestPos is not a ChestBlockEntity: " + be);
    }
}
    
 public static void checkFreeWillItem(ServerPlayerEntity player) {
    if (player == null) return;

    PlayerProgress progress = ProgressionManager.get(player);
    if (progress.hasFoundFreeWill) return; // Already granted

    for (ItemStack stack : player.getInventory().main) {
        if (stack != null && stack.isOf(ModItems.FREE_WILL)) {
            player.getServer().getCommandManager().executeWithPrefix(
                player.getCommandSource(),
                "advancement grant @s only fuelingmordrom:freedom_to_exist"
            );

            player.sendMessage(Text.literal("You might be ").append(
                Text.literal("spared").formatted(Formatting.RED)).append("... hopefully."),
                false);

            ProgressionManager.markFreeWillObtained(player);
            return;
        }
    }
}

}
