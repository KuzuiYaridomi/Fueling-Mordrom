package net.fuelingmordrom.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;

public class FreeWillItem extends Item {
    public FreeWillItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean canBeNested() {
        return false; // Can't be placed in bundles/shulker boxes
    }

    @Override
    public boolean isFireproof() {
        return true; // Survives fire/lava
    }

    public boolean onDroppedByPlayer(ItemStack stack, PlayerEntity player) {
        return false; // Can't be dropped manually
    }
}

