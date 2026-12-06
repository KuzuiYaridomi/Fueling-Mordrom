package net.fuelingmordrom.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fuelingmordrom.FuelingMordromMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {

    public static final EntityType<ScribbleEntity> SCRIBBLE = register("scribble",
        EntityType.Builder.of(ScribbleEntity::new, MobCategory.MONSTER).sized(0.7f, 1.9f));

    public static final EntityType<OneEyeEntity> ONE_EYE = register("one_eye",
        EntityType.Builder.of(OneEyeEntity::new, MobCategory.MONSTER).sized(0.7f, 1.9f));

    public static final EntityType<TwoEyesEntity> TWO_EYES = register("two_eyes",
        EntityType.Builder.of(TwoEyesEntity::new, MobCategory.MONSTER).sized(0.8f, 2.8f));

    public static final EntityType<MordromEntity> MORDROM = register("mordrom",
        EntityType.Builder.of(MordromEntity::new, MobCategory.MONSTER).sized(0.9f, 4.0f)
            .clientTrackingRange(10)); // seen (and his boss bar shown) from ~160 blocks

    public static final EntityType<FakeMrKuzuEntity> FAKE_MR_KUZU = register("fake_mr_kuzu",
        EntityType.Builder.of(FakeMrKuzuEntity::new, MobCategory.MISC)
            .sized(0.6f, 1.8f) // Steve size
            .clientTrackingRange(4)); // 4 chunks = 64 blocks

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, FuelingMordromMod.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void registerModEntities() {
        FabricDefaultAttributeRegistry.register(SCRIBBLE, ScribbleEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(ONE_EYE, OneEyeEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(TWO_EYES, TwoEyesEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(MORDROM, MordromEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(FAKE_MR_KUZU, FakeMrKuzuEntity.createMobAttributes());
    }
}
