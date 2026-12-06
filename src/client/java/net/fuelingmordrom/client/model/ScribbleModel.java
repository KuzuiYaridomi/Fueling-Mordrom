package net.fuelingmordrom.client.model;

import net.fuelingmordrom.entity.ScribbleEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ScribbleModel extends GeoModel<ScribbleEntity> {

    @Override
    public ResourceLocation getModelResource(ScribbleEntity entity) {
        return new ResourceLocation("fuelingmordrom", "geo/scribbleentity.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ScribbleEntity entity) {
        return new ResourceLocation("fuelingmordrom", "textures/entity/scribbleentity.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ScribbleEntity entity) {
        // Since ScribbleEntity has no animations, return a dummy or null animation file
        // if required.
        return new ResourceLocation("fuelingmordrom", "animations/empty.animation.json");
    }
}
