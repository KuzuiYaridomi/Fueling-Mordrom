package net.fuelingmordrom.client.model;

import net.fuelingmordrom.entity.OneEyeEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OneEyeModel extends GeoModel<OneEyeEntity> {

    @Override
    public Identifier getModelResource(OneEyeEntity animatable) {
        return new Identifier("fuelingmordrom", "geo/oneeye.geo.json");
    }

    @Override
    public Identifier getTextureResource(OneEyeEntity animatable) {
        return new Identifier("fuelingmordrom", "textures/entity/oneeye.png");
    }

    @Override
    public Identifier getAnimationResource(OneEyeEntity animatable) {
        return new Identifier("fuelingmordrom", "animations/none.animation.json"); // dummy
    }
}
