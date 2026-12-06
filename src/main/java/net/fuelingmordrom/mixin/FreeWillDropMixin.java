package net.fuelingmordrom.mixin;

import net.fuelingmordrom.item.ModItems;
import net.fuelingmordrom.progression.ProgressionManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Free Will can't be thrown away and survives death. Every way a player drops an item (Q, throwing
 * it out of an inventory screen, the death drop) goes through {@code ServerPlayer.drop(ItemStack, boolean, boolean)}.
 */
@Mixin(ServerPlayer.class)
public abstract class FreeWillDropMixin {

    @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("HEAD"), cancellable = true)
    private void fuelingmordrom$keepFreeWill(ItemStack stack, boolean throwRandomly, boolean retainOwnership,
                                             CallbackInfoReturnable<ItemEntity> cir) {
        if (stack.isEmpty() || !stack.is(ModItems.FREE_WILL)) return;
        ServerPlayer player = (ServerPlayer) (Object) this;

        if (player.isDeadOrDying()) {
            // Death drop: keep it aside and give it back on respawn.
            ProgressionManager.get(player).heldFreeWills += stack.getCount();
            stack.setCount(0);
            cir.setReturnValue(null);
        } else if (player.getInventory().add(stack)) {
            // Thrown away: put it straight back (if the inventory is full, let the drop happen).
            cir.setReturnValue(null);
        }
    }
}
