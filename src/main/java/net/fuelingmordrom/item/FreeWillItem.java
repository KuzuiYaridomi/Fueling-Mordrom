package net.fuelingmordrom.item;

import net.fuelingmordrom.progression.PlayerProgress;
import net.fuelingmordrom.progression.ProgressionManager;
import net.fuelingmordrom.world.StructureSpawner;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

/**
 * "Your only chance to survive." Can't burn, can't go in bundles or shulkers, can't be thrown away,
 * and survives death (the last two are enforced by {@code FreeWillDropMixin}).
 */
public class FreeWillItem extends Item {
    public FreeWillItem(Properties settings) {
        super(settings);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    /** Gives back the Free Will papers taken off the player when they died. */
    public static void returnHeld(ServerPlayer player) {
        PlayerProgress data = ProgressionManager.get(player);
        for (; data.heldFreeWills > 0; data.heldFreeWills--) {
            player.getInventory().placeItemBackInInventory(StructureSpawner.createFreeWillStack());
        }
    }
}
