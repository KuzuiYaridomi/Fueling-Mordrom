package net.fuelingmordrom.client.model;

import net.fuelingmordrom.entity.TwoEyesEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TwoEyesModel extends GeoModel<TwoEyesEntity> {

    @Override
    public Identifier getModelResource(TwoEyesEntity entity) {
        return new Identifier("fuelingmordrom", "geo/twoeyes.geo.json");
    }

    @Override
    public Identifier getTextureResource(TwoEyesEntity entity) {
        return new Identifier("fuelingmordrom", "textures/entity/day2_textures.png");
    }

    @Override
    public Identifier getAnimationResource(TwoEyesEntity entity) {
        return new Identifier("fuelingmordrom", "animations/twoeyes.animation.json");
    }
}
