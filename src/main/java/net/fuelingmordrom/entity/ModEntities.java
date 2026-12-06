package net.fuelingmordrom.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.fuelingmordrom.FuelingMordromMod;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {

    public static EntityType<ScribbleEntity> SCRIBBLE;
    public static EntityType<OneEyeEntity> ONE_EYE;
    public static EntityType<TwoEyesEntity> TWO_EYES;
    public static EntityType<MordromEntity> MORDROM;


    public static void registerModEntities() {
        SCRIBBLE = Registry.register(
                Registries.ENTITY_TYPE,
                new Identifier(FuelingMordromMod.MOD_ID, "scribble"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, ScribbleEntity::new)
                        .dimensions(EntityDimensions.fixed(0.7f, 1.9f))
                        .build()
        );

        ONE_EYE = Registry.register(
                Registries.ENTITY_TYPE,
                new Identifier(FuelingMordromMod.MOD_ID, "one_eye"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, OneEyeEntity::new)
                        .dimensions(EntityDimensions.fixed(0.7f, 1.9f))
                        .build()
        );

        TWO_EYES = Registry.register(
                Registries.ENTITY_TYPE,
                new Identifier(FuelingMordromMod.MOD_ID, "two_eyes"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, TwoEyesEntity::new)
                        .dimensions(EntityDimensions.fixed(0.8f, 2.8f))
                        .build()
        );

        MORDROM = Registry.register(
                Registries.ENTITY_TYPE,
                new Identifier(FuelingMordromMod.MOD_ID, "mordrom"),
                FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, MordromEntity::new)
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
    Registries.ENTITY_TYPE,
    new Identifier(FuelingMordromMod.MOD_ID, "fake_mr_kuzu"),
    FabricEntityTypeBuilder.create(SpawnGroup.MISC, FakeMrKuzuEntity::new)
        .dimensions(EntityDimensions.fixed(0.6F, 1.8F)) // Steve size
        .trackRangeBlocks(64)
        .build()
);

}
