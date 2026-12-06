// File: net.fuelingmordrom.item.StructureCompassItem.java

package net.fuelingmordrom.item;

import net.fuelingmordrom.world.StructureSpawner;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.fuelingmordrom.util.CompassUtils;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StructureCompassItem extends CompassItem {

    public StructureCompassItem(Properties settings) {
        super(settings);
    }

    // Tooltip shows current target
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        BlockPos pos = StructureSpawner.freeWillChestPos != null
    ? StructureSpawner.freeWillChestPos
    : StructureSpawner.lastStructurePos;

if (pos != null) {
    tooltip.add(Component.literal("Leads to the house at: ").withStyle(ChatFormatting.GRAY));
    tooltip.add(Component.literal(pos.getX() + ", " + pos.getY() + ", " + pos.getZ()).withStyle(ChatFormatting.YELLOW));
} else {
    tooltip.add(Component.literal("Structure not found.").withStyle(ChatFormatting.RED));
}

    }

    // Called when player right-clicks the item (can change to automatic if preferred)
    @Override
public InteractionResultHolder<ItemStack> use(Level world, net.minecraft.world.entity.player.Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (!world.isClientSide && world instanceof ServerLevel serverWorld && player instanceof ServerPlayer serverPlayer) {
        
        System.out.println("[Compass] freeWillChestPos = " + StructureSpawner.freeWillChestPos);
        BlockPos target = StructureSpawner.freeWillChestPos != null
            ? StructureSpawner.freeWillChestPos
            : StructureSpawner.lastStructurePos;

        if (target == null) {
            serverPlayer.displayClientMessage(Component.literal("Structure not found yet.").withStyle(ChatFormatting.RED), false);
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }

        CompoundTag nbt = stack.getOrCreateTag();
        nbt.putBoolean("LodestoneTracked", true);

        CompoundTag posNbt = new CompoundTag();
        posNbt.putInt("X", target.getX());
        posNbt.putInt("Y", target.getY());
        posNbt.putInt("Z", target.getZ());

        nbt.put("LodestonePos", posNbt);
        nbt.putString("LodestoneDimension", serverWorld.dimension().location().toString());


        // ✅ NEW — Show subtitle with coordinates and distance
        CompassUtils.showSubtitleNow(serverPlayer, target);

        serverPlayer.displayClientMessage(Component.literal("Compass now points to the Free Will house.").withStyle(ChatFormatting.GREEN), true);
    }

    return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
}


    // Optional: prevent placing it like a block
    @Override
    public net.minecraft.world.InteractionResult useOn(UseOnContext context) {
        return net.minecraft.world.InteractionResult.FAIL;
    }
}



