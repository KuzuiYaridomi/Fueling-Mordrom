package net.fuelingmordrom.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.FuelingMordromMod;
import net.fuelingmordrom.entity.MordromEntity;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

/**
 * GeckoLib 5 resolves these ids against assets/fuelingmordrom/geckolib/models/{id}.geo.json
 * and assets/fuelingmordrom/geckolib/animations/{id}.animation.json.
 */
@Environment(EnvType.CLIENT)
public class MordromModel extends GeoModel<MordromEntity> {
    private static final Identifier MODEL = FuelingMordromMod.id("mordrom");
    private static final Identifier TEXTURE = FuelingMordromMod.id("textures/entity/mordrom.png");
    private static final Identifier ANIMATION = FuelingMordromMod.id("mordrom");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(MordromEntity animatable) {
        return ANIMATION;
    }
}
