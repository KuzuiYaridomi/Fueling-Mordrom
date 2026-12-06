package net.fuelingmordrom.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;

public class ModBiomes {

    public static final ResourceKey<Biome> DREAM = ResourceKey.create(Registries.BIOME, new ResourceLocation("fuelingmordrom", "dream"));
    public static final ResourceKey<Biome> NIGHT_WHISPER = ResourceKey.create(Registries.BIOME, new ResourceLocation("fuelingmordrom", "nightmare_whisper"));
    public static final ResourceKey<Biome> NIGHT_SOLUTION = ResourceKey.create(Registries.BIOME, new ResourceLocation("fuelingmordrom", "nightmare_solution"));
    public static final ResourceKey<Biome> NIGHT_MORDROM = ResourceKey.create(Registries.BIOME, new ResourceLocation("fuelingmordrom", "nightmare_mordrom"));

    public static void register() {
        BiomeModifications.create(new ResourceLocation("fuelingmordrom", "biomes")).add(
            net.fabricmc.fabric.api.biome.v1.ModificationPhase.ADDITIONS,
            BiomeSelectors.foundInOverworld(), // not strictly needed for dimension-only
            (context) -> {}
        );
    }

    public static void bootstrap(BootstapContext<Biome> context) {

        context.register(DREAM, new Biome.BiomeBuilder()
            .hasPrecipitation(true)
            .temperature(0.8f)
            .downfall(0.4f)
            .specialEffects(new BiomeSpecialEffects.Builder()
                .skyColor(0x789CEC)
                .waterColor(0x3F76E4)
                .waterFogColor(0x050533)
                .fogColor(0xC0D8FF)
                .grassColorOverride(0x8DC63F)
                .foliageColorOverride(0x55A630)
                .build())
            .mobSpawnSettings(new MobSpawnSettings.Builder().build())
            .generationSettings(new BiomeGenerationSettings.PlainBuilder().build())
            .build());

        context.register(NIGHT_WHISPER, new Biome.BiomeBuilder()
            .hasPrecipitation(false)
            .temperature(0.5f)
            .downfall(0f)
            .specialEffects(new BiomeSpecialEffects.Builder()
                .skyColor(0x404040)
                .waterColor(0x404040)
                .waterFogColor(0x404040)
                .fogColor(0x404040)
                .grassColorOverride(0x404040)
                .foliageColorOverride(0x404040)
                .build())
            .mobSpawnSettings(new MobSpawnSettings.Builder().build())
            .generationSettings(new BiomeGenerationSettings.PlainBuilder().build())
            .build());

        context.register(NIGHT_SOLUTION, new Biome.BiomeBuilder()
            .hasPrecipitation(false)
            .temperature(0.5f)
            .downfall(0f)
            .specialEffects(new BiomeSpecialEffects.Builder()
                .skyColor(0x000000)
                .waterColor(0x000000)
                .waterFogColor(0x000000)
                .fogColor(0x000000)
                .grassColorOverride(0x000000)
                .foliageColorOverride(0x000000)
                .build())
            .mobSpawnSettings(new MobSpawnSettings.Builder().build())
            .generationSettings(new BiomeGenerationSettings.PlainBuilder().build())
            .build());

        context.register(NIGHT_MORDROM, new Biome.BiomeBuilder()
            .hasPrecipitation(true)
            .temperature(0.2f)
            .downfall(1f)
            .specialEffects(new BiomeSpecialEffects.Builder()
                .skyColor(0x000000)
                .waterColor(0x000000)
                .waterFogColor(0x000000)
                .fogColor(0x000000)
                .grassColorOverride(0x000000)
                .foliageColorOverride(0x000000)
                .build())
            .mobSpawnSettings(new MobSpawnSettings.Builder().build())
            .generationSettings(new BiomeGenerationSettings.PlainBuilder().build())
            .build());
    }
}

