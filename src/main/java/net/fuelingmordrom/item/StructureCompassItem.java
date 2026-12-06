package net.fuelingmordrom.item;

import net.fuelingmordrom.util.CompassUtils;
import net.fuelingmordrom.world.StructureSpawner;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.function.Consumer;

public class StructureCompassItem extends CompassItem {

    public StructureCompassItem(Properties settings) {
        super(settings);
    }

    // Tooltip shows current target
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        BlockPos pos = StructureSpawner.freeWillChestPos != null
            ? StructureSpawner.freeWillChestPos
            : StructureSpawner.lastStructurePos;

        if (pos != null) {
            tooltip.accept(Component.literal("Leads to the house at: ").withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.literal(pos.getX() + ", " + pos.getY() + ", " + pos.getZ()).withStyle(ChatFormatting.YELLOW));
        } else {
            tooltip.accept(Component.literal("Structure not found.").withStyle(ChatFormatting.RED));
        }
    }

    // Called when player right-clicks the item
    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            System.out.println("[Compass] freeWillChestPos = " + StructureSpawner.freeWillChestPos);
            BlockPos target = StructureSpawner.freeWillChestPos != null
                ? StructureSpawner.freeWillChestPos
                : StructureSpawner.lastStructurePos;

            if (target == null) {
                serverPlayer.displayClientMessage(Component.literal("Structure not found yet.").withStyle(ChatFormatting.RED), false);
                return InteractionResult.FAIL;
            }

            // The house is always placed in the overworld. "tracked = false" means no real lodestone block is needed.
            stack.set(DataComponents.LODESTONE_TRACKER,
                new LodestoneTracker(Optional.of(GlobalPos.of(Level.OVERWORLD, target)), false));

            CompassUtils.showSubtitleNow(serverPlayer, target);

            serverPlayer.displayClientMessage(Component.literal("Compass now points to the Free Will house.").withStyle(ChatFormatting.GREEN), true);
        }

        return InteractionResult.SUCCESS;
    }

    // Prevent the vanilla "use on lodestone" behaviour
    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.FAIL;
    }
}
