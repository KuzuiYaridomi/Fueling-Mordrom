package net.fuelingmordrom.item;

import net.fuelingmordrom.FuelingMordromMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ModItems {
    public static final String MOD_ID = FuelingMordromMod.MOD_ID;

    public static final Item STRUCTURE_COMPASS = registerItem("structure_compass",
        StructureCompassItem::new, new Item.Properties().stacksTo(1));

    public static final Item FREE_WILL = registerItem("free_will",
        FreeWillItem::new, new Item.Properties().stacksTo(1).fireResistant());

    // Since 1.21.2 an item must know its own registry key when it is constructed.
    public static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FuelingMordromMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    public static void register() {
        // This method ensures class loading and static item registration
    }
}
