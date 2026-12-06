package net.fuelingmordrom.client.model;

import net.fuelingmordrom.entity.MordromEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MordromModel extends GeoModel<MordromEntity> {

    @Override
    public ResourceLocation getModelResource(MordromEntity entity) {
        return new ResourceLocation("fuelingmordrom", "geo/mordrom.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MordromEntity entity) {
        return new ResourceLocation("fuelingmordrom", "textures/entity/mordrom.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MordromEntity entity) {
        return new ResourceLocation("fuelingmordrom", "animations/mordrom.animation.json");
    }
}

