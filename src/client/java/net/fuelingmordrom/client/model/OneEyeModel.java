package net.fuelingmordrom.client.model;

import net.fuelingmordrom.entity.OneEyeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OneEyeModel extends GeoModel<OneEyeEntity> {

    @Override
    public ResourceLocation getModelResource(OneEyeEntity animatable) {
        return new ResourceLocation("fuelingmordrom", "geo/oneeye.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(OneEyeEntity animatable) {
        return new ResourceLocation("fuelingmordrom", "textures/entity/oneeye.png");
    }

    @Override
    public ResourceLocation getAnimationResource(OneEyeEntity animatable) {
        return new ResourceLocation("fuelingmordrom", "animations/none.animation.json"); // dummy
    }
}
