package net.fuelingmordrom.world;

import net.fuelingmordrom.FuelingMordromMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

/**
 * Keys for the mod's biomes. The biomes themselves are defined in JSON under
 * data/fuelingmordrom/worldgen/biome/. (The old unused Java "bootstrap" copy was removed:
 * it was never called and had drifted out of sync with the JSON.)
 */
public class ModBiomes {
    public static final ResourceKey<Biome> DREAM = ResourceKey.create(Registries.BIOME, FuelingMordromMod.id("dream"));
    public static final ResourceKey<Biome> NIGHT_WHISPER = ResourceKey.create(Registries.BIOME, FuelingMordromMod.id("nightmare_whisper"));
    public static final ResourceKey<Biome> NIGHT_SOLUTION = ResourceKey.create(Registries.BIOME, FuelingMordromMod.id("nightmare_solution"));
    public static final ResourceKey<Biome> NIGHT_MORDROM = ResourceKey.create(Registries.BIOME, FuelingMordromMod.id("nightmare_mordrom"));
}
