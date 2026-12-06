package net.fuelingmordrom.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fuelingmordrom.FuelingMordromMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {

    public static EntityType<ScribbleEntity> SCRIBBLE;
    public static EntityType<OneEyeEntity> ONE_EYE;
    public static EntityType<TwoEyesEntity> TWO_EYES;
    public static EntityType<MordromEntity> MORDROM;


    public static void registerModEntities() {
        SCRIBBLE = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                new ResourceLocation(FuelingMordromMod.MOD_ID, "scribble"),
                FabricEntityTypeBuilder.create(MobCategory.MONSTER, ScribbleEntity::new)
                        .dimensions(EntityDimensions.fixed(0.7f, 1.9f))
                        .build()
        );

        ONE_EYE = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                new ResourceLocation(FuelingMordromMod.MOD_ID, "one_eye"),
                FabricEntityTypeBuilder.create(MobCategory.MONSTER, OneEyeEntity::new)
                        .dimensions(EntityDimensions.fixed(0.7f, 1.9f))
                        .build()
        );

        TWO_EYES = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                new ResourceLocation(FuelingMordromMod.MOD_ID, "two_eyes"),
                FabricEntityTypeBuilder.create(MobCategory.MONSTER, TwoEyesEntity::new)
                        .dimensions(EntityDimensions.fixed(0.8f, 2.8f))
                        .build()
        );

        MORDROM = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                new ResourceLocation(FuelingMordromMod.MOD_ID, "mordrom"),
                FabricEntityTypeBuilder.create(MobCategory.MONSTER, MordromEntity::new)
                        .dimensions(EntityDimensions.fixed(0.9f, 4.0f))
                        .build()
        );

FabricDefaultAttributeRegistry.register(SCRIBBLE, ScribbleEntity.createMobAttributes());
FabricDefaultAttributeRegistry.register(ONE_EYE, OneEyeEntity.createMobAttributes());
FabricDefaultAttributeRegistry.register(TWO_EYES, TwoEyesEntity.createMobAttributes());
FabricDefaultAttributeRegistry.register(MORDROM, MordromEntity.createMobAttributes());
        System.out.println("Fueling Mordröm: Registered all custom entities.");
    }

    public static final EntityType<FakeMrKuzuEntity> FAKE_MR_KUZU = Registry.register(
    BuiltInRegistries.ENTITY_TYPE,
    new ResourceLocation(FuelingMordromMod.MOD_ID, "fake_mr_kuzu"),
    FabricEntityTypeBuilder.create(MobCategory.MISC, FakeMrKuzuEntity::new)
        .dimensions(EntityDimensions.fixed(0.6F, 1.8F)) // Steve size
        .trackRangeBlocks(64)
        .build()
);

}
