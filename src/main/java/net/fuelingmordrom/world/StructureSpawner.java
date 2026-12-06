// File: net.fuelingmordrom.world.StructureSpawner.java

package net.fuelingmordrom.world;

import net.fuelingmordrom.item.ModItems;
import net.fuelingmordrom.progression.PlayerProgress;
import net.fuelingmordrom.progression.ProgressionManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import java.util.concurrent.TimeUnit;

public class StructureSpawner {

    private static boolean spawned = false;
    public static BlockPos freeWillChestPos = null;
    public static BlockPos lastStructurePos = null; // <- For compass access

    private static final Identifier STRUCTURE_ID = Identifier.fromNamespaceAndPath("fuelingmordrom", "freewillhouse");
    private static final Identifier FREEDOM_ADVANCEMENT = Identifier.fromNamespaceAndPath("fuelingmordrom", "freedom_to_exist");

    public static void trySpawnStructure(MinecraftServer server) {
        if (spawned) return;

        ServerLevel world = server.overworld();
        BlockPos structurePos = findFlowerForest(world);
        if (structurePos == null) return;

        StructureTemplateManager templateManager = world.getStructureManager();
        System.out.println("Available templates:");
       for (Identifier id : templateManager.listTemplates().toList()) {
       System.out.println(" - " + id);
         }
         StructureTemplate template = templateManager.get(STRUCTURE_ID).orElse(null);
         BlockPos chestOffsetInStructure = new BlockPos(4, 1, 4); // Adjust to your .nbt

 if (template == null) {
    System.out.println("Template not found: " + STRUCTURE_ID);
    return;
 }

       StructurePlaceSettings placementData = new StructurePlaceSettings()
    .setIgnoreEntities(false)
    .setMirror(Mirror.NONE)
    .setRotation(Rotation.NONE)
    .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING); // was setKeepLiquids(false)

    template.placeInWorld(world, structurePos, structurePos, placementData, world.getRandom(), 2);
 System.out.println("✅ Structure spawned at: " + structurePos);
 lastStructurePos = structurePos;


// Delay chest placement by 1 tick to ensure chest block entity is available
placeChestAndItem(world, structurePos, null); // Place chest and item
// TickHandler.scheduleFreeWillInjection(world, structurePos.add(4, 1, 4), 200); // Inject item at tick delay



 spawned = true;
    }

    // 🔹 NEW — Called once on server load
    public static void spawnStructureOnLoad(MinecraftServer server) {
        ServerLevel world = server.overworld();
        BlockPos structurePos = findFlowerForest(world);
        if (structurePos != null) {
            trySpawnStructure(server);
        }
    }

    // 🔹 NEW — Used in mod init to create consistent Free Will item
    public static ItemStack createFreeWillStack() {
    ItemStack item = new ItemStack(ModItems.FREE_WILL); // ✅ Use your real custom item
    CompoundTag tag = new CompoundTag();
    tag.putBoolean("Unthrowable", true);
    tag.putBoolean("DeathProof", true);
    CustomData.set(DataComponents.CUSTOM_DATA, item, tag);
    return item;
}


    private static BlockPos findFlowerForest(ServerLevel world) {
    int radius = 1024; // Search radius
    for (int x = -radius; x <= radius; x += 16) {
        for (int z = -radius; z <= radius; z += 16) {
            BlockPos flat = new BlockPos(x, 64, z); // arbitrary Y to query biome
            if (world.getBiome(flat).unwrapKey().isPresent()) {
                Identifier id = world.getBiome(flat).unwrapKey().get().identifier();
                if (id.getPath().equals("flower_forest")) {
                    // Force Y to 91 for spawning
                    return new BlockPos(x, 91, z);
                }
            }
        }
    }
    return null;
 }


    private static void placeChestAndItem(ServerLevel world, BlockPos structurePos, Vec3i size) {
    BlockPos chestOffsetInStructure = new BlockPos(4, 1, 4); // Adjust this to match your desired chest position
    BlockPos chestPos = structurePos.offset(chestOffsetInStructure);

    // Place the chest block manually
    world.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
    System.out.println("✅ Chest manually placed at: " + chestPos);

    // Delay Free Will item insertion by 2 seconds (40 ticks)
    // If you do not have a tick handler, insert the item immediately for now:
    BlockEntity be = world.getBlockEntity(chestPos);
    if (be instanceof ChestBlockEntity chest) {
        System.out.println("✅ ChestBlockEntity found at: " + chestPos);

        int playerCount = world.getServer().getPlayerList().getPlayers().size();
        ItemStack freeWill = createFreeWillStack();

        for (int slot = 0; slot < Math.min(playerCount, chest.getContainerSize()); slot++) {
            chest.setItem(slot, freeWill.copy());
            System.out.println("🟩 Injected Free Will item into slot " + slot);
        }

        chest.setChanged();
        world.sendBlockUpdated(chestPos, world.getBlockState(chestPos), world.getBlockState(chestPos), 3);
        freeWillChestPos = chestPos;
        StructureSpawner.lastStructurePos = chestPos;

        System.out.println("✅ Finished placing Free Will item at: " + chestPos);
    } else {
        System.err.println("❌ BlockEntity at chestPos is not a ChestBlockEntity: " + be);
    }
}
    
 public static void checkFreeWillItem(ServerPlayer player) {
    if (player == null) return;

    PlayerProgress progress = ProgressionManager.get(player);
    if (progress.hasFoundFreeWill) return; // Already granted

    for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
        if (stack != null && stack.is(ModItems.FREE_WILL)) {
            // was "/advancement grant", which silently failed for players without op
            AdvancementHolder advancement = player.level().getServer().getAdvancements().get(FREEDOM_ADVANCEMENT);
            if (advancement != null) {
                for (String criterion : advancement.value().criteria().keySet()) {
                    player.getAdvancements().award(advancement, criterion);
                }
            }

            player.displayClientMessage(Component.literal("You might be ").append(
                Component.literal("spared").withStyle(ChatFormatting.RED)).append("... hopefully."),
                false);

            ProgressionManager.markFreeWillObtained(player);
            return;
        }
    }
}

}
