package net.fuelingmordrom.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.FuelingMordromMod;
import net.fuelingmordrom.entity.TwoEyesEntity;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

/**
 * GeckoLib 5 resolves these ids against assets/fuelingmordrom/geckolib/models/{id}.geo.json
 * and assets/fuelingmordrom/geckolib/animations/{id}.animation.json.
 */
@Environment(EnvType.CLIENT)
public class TwoEyesModel extends GeoModel<TwoEyesEntity> {
    private static final Identifier MODEL = FuelingMordromMod.id("twoeyes");
    private static final Identifier TEXTURE = FuelingMordromMod.id("textures/entity/day2_textures.png");
    private static final Identifier ANIMATION = FuelingMordromMod.id("twoeyes");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(TwoEyesEntity animatable) {
        return ANIMATION;
    }
}
