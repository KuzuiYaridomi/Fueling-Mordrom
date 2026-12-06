// File: net.fuelingmordrom.item.StructureCompassItem.java

package net.fuelingmordrom.item;

import net.fuelingmordrom.world.StructureSpawner;
import net.fuelingmordrom.util.CompassUtils;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.CompassItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StructureCompassItem extends CompassItem {

    public StructureCompassItem(Settings settings) {
        super(settings);
    }

    // Tooltip shows current target
    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        BlockPos pos = StructureSpawner.freeWillChestPos != null
    ? StructureSpawner.freeWillChestPos
    : StructureSpawner.lastStructurePos;

if (pos != null) {
    tooltip.add(Text.literal("Leads to the house at: ").formatted(Formatting.GRAY));
    tooltip.add(Text.literal(pos.getX() + ", " + pos.getY() + ", " + pos.getZ()).formatted(Formatting.YELLOW));
} else {
    tooltip.add(Text.literal("Structure not found.").formatted(Formatting.RED));
}

    }

    // Called when player right-clicks the item (can change to automatic if preferred)
    @Override
public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity player, Hand hand) {
    ItemStack stack = player.getStackInHand(hand);
    if (!world.isClient && world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer) {
        
        System.out.println("[Compass] freeWillChestPos = " + StructureSpawner.freeWillChestPos);
        BlockPos target = StructureSpawner.freeWillChestPos != null
            ? StructureSpawner.freeWillChestPos
            : StructureSpawner.lastStructurePos;

        if (target == null) {
            serverPlayer.sendMessage(Text.literal("Structure not found yet.").formatted(Formatting.RED), false);
            return TypedActionResult.fail(player.getStackInHand(hand));
        }

        NbtCompound nbt = stack.getOrCreateNbt();
        nbt.putBoolean("LodestoneTracked", true);

        NbtCompound posNbt = new NbtCompound();
        posNbt.putInt("X", target.getX());
        posNbt.putInt("Y", target.getY());
        posNbt.putInt("Z", target.getZ());

        nbt.put("LodestonePos", posNbt);
        nbt.putString("LodestoneDimension", serverWorld.getRegistryKey().getValue().toString());


        // ✅ NEW — Show subtitle with coordinates and distance
        CompassUtils.showSubtitleNow(serverPlayer, target);

        serverPlayer.sendMessage(Text.literal("Compass now points to the Free Will house.").formatted(Formatting.GREEN), true);
    }

    return TypedActionResult.success(stack, world.isClient());
}


    // Optional: prevent placing it like a block
    @Override
    public net.minecraft.util.ActionResult useOnBlock(ItemUsageContext context) {
        return net.minecraft.util.ActionResult.FAIL;
    }
}



