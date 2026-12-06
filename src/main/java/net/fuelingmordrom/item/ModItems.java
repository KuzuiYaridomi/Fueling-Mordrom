package net.fuelingmordrom.item;

import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.Item;
import net.minecraft.registry.Registry;

public class ModItems {
    public static final String MOD_ID = "fuelingmordrom"; // Replace with your actual mod id

    public static final Item STRUCTURE_COMPASS = Registry.register(
        Registries.ITEM, new Identifier(MOD_ID, "structure_compass"),
        new StructureCompassItem(new Item.Settings().maxCount(1))
    );
   
    public static final Item FREE_WILL = registerItem("free_will",
        new FreeWillItem(new FabricItemSettings().maxCount(1).fireproof()));

    public static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(MOD_ID, name), item);
    }


public static void register() {
        // This method ensures class loading and static item registration
    }

}
