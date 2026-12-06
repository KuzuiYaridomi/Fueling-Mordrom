package net.fuelingmordrom.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class FreeWillItem extends Item {
    public FreeWillItem(Properties settings) {
        super(settings);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false; // Can't be placed in bundles/shulker boxes
    }

    @Override
    public boolean isFireResistant() {
        return true; // Survives fire/lava
    }

    public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        return false; // Can't be dropped manually
    }
}

