package net.fuelingmordrom.client.model;

import net.fuelingmordrom.entity.ScribbleEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ScribbleModel extends GeoModel<ScribbleEntity> {

    @Override
    public Identifier getModelResource(ScribbleEntity entity) {
        return new Identifier("fuelingmordrom", "geo/scribbleentity.geo.json");
    }

    @Override
    public Identifier getTextureResource(ScribbleEntity entity) {
        return new Identifier("fuelingmordrom", "textures/entity/scribbleentity.png");
    }

    @Override
    public Identifier getAnimationResource(ScribbleEntity entity) {
        // Since ScribbleEntity has no animations, return a dummy or null animation file
        // if required.
        return new Identifier("fuelingmordrom", "animations/empty.animation.json");
    }
}
