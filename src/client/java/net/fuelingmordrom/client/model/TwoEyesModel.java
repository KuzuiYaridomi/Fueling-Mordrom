package net.fuelingmordrom.client.model;

import net.fuelingmordrom.entity.TwoEyesEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TwoEyesModel extends GeoModel<TwoEyesEntity> {

    @Override
    public ResourceLocation getModelResource(TwoEyesEntity entity) {
        return new ResourceLocation("fuelingmordrom", "geo/twoeyes.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(TwoEyesEntity entity) {
        return new ResourceLocation("fuelingmordrom", "textures/entity/day2_textures.png");
    }

    @Override
    public ResourceLocation getAnimationResource(TwoEyesEntity entity) {
        return new ResourceLocation("fuelingmordrom", "animations/twoeyes.animation.json");
    }
}
