package net.fuelingmordrom.item;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class ModItems {
    public static final String MOD_ID = "fuelingmordrom"; // Replace with your actual mod id

    public static final Item STRUCTURE_COMPASS = Registry.register(
        BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, "structure_compass"),
        new StructureCompassItem(new Item.Properties().stacksTo(1))
    );
   
    public static final Item FREE_WILL = registerItem("free_will",
        new FreeWillItem(new FabricItemSettings().stacksTo(1).fireResistant()));

    public static Item registerItem(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(MOD_ID, name), item);
    }


public static void register() {
        // This method ensures class loading and static item registration
    }

}
