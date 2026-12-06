package net.fuelingmordrom.item;

import net.minecraft.world.item.Item;

public class FreeWillItem extends Item {
    // Fire/lava resistance now comes from Item.Properties#fireResistant() in ModItems.
    public FreeWillItem(Properties settings) {
        super(settings);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false; // Can't be placed in bundles/shulker boxes
    }
}
