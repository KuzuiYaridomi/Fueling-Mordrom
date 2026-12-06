package net.fuelingmordrom.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.util.Identifier;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registerable;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeEffects;
import net.minecraft.world.biome.GenerationSettings;
import net.minecraft.world.biome.SpawnSettings;

public class ModBiomes {

    public static final RegistryKey<Biome> DREAM = RegistryKey.of(RegistryKeys.BIOME, new Identifier("fuelingmordrom", "dream"));
    public static final RegistryKey<Biome> NIGHT_WHISPER = RegistryKey.of(RegistryKeys.BIOME, new Identifier("fuelingmordrom", "nightmare_whisper"));
    public static final RegistryKey<Biome> NIGHT_SOLUTION = RegistryKey.of(RegistryKeys.BIOME, new Identifier("fuelingmordrom", "nightmare_solution"));
    public static final RegistryKey<Biome> NIGHT_MORDROM = RegistryKey.of(RegistryKeys.BIOME, new Identifier("fuelingmordrom", "nightmare_mordrom"));

    public static void register() {
        BiomeModifications.create(new Identifier("fuelingmordrom", "biomes")).add(
            net.fabricmc.fabric.api.biome.v1.ModificationPhase.ADDITIONS,
            BiomeSelectors.foundInOverworld(), // not strictly needed for dimension-only
            (context) -> {}
        );
    }

    public static void bootstrap(Registerable<Biome> context) {

        context.register(DREAM, new Biome.Builder()
            .precipitation(true)
            .temperature(0.8f)
            .downfall(0.4f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0x789CEC)
                .waterColor(0x3F76E4)
                .waterFogColor(0x050533)
                .fogColor(0xC0D8FF)
                .grassColor(0x8DC63F)
                .foliageColor(0x55A630)
                .build())
            .spawnSettings(new SpawnSettings.Builder().build())
            .generationSettings(new GenerationSettings.Builder().build())
            .build());

        context.register(NIGHT_WHISPER, new Biome.Builder()
            .precipitation(false)
            .temperature(0.5f)
            .downfall(0f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0x404040)
                .waterColor(0x404040)
                .waterFogColor(0x404040)
                .fogColor(0x404040)
                .grassColor(0x404040)
                .foliageColor(0x404040)
                .build())
            .spawnSettings(new SpawnSettings.Builder().build())
            .generationSettings(new GenerationSettings.Builder().build())
            .build());

        context.register(NIGHT_SOLUTION, new Biome.Builder()
            .precipitation(false)
            .temperature(0.5f)
            .downfall(0f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0x000000)
                .waterColor(0x000000)
                .waterFogColor(0x000000)
                .fogColor(0x000000)
                .grassColor(0x000000)
                .foliageColor(0x000000)
                .build())
            .spawnSettings(new SpawnSettings.Builder().build())
            .generationSettings(new GenerationSettings.Builder().build())
            .build());

        context.register(NIGHT_MORDROM, new Biome.Builder()
            .precipitation(true)
            .temperature(0.2f)
            .downfall(1f)
            .effects(new BiomeEffects.Builder()
                .skyColor(0x000000)
                .waterColor(0x000000)
                .waterFogColor(0x000000)
                .fogColor(0x000000)
                .grassColor(0x000000)
                .foliageColor(0x000000)
                .build())
            .spawnSettings(new SpawnSettings.Builder().build())
            .generationSettings(new GenerationSettings.Builder().build())
            .build());
    }
}

