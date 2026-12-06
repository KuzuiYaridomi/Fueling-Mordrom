package net.fuelingmordrom.client.model;

import net.fuelingmordrom.entity.MordromEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MordromModel extends GeoModel<MordromEntity> {

    @Override
    public Identifier getModelResource(MordromEntity entity) {
        return new Identifier("fuelingmordrom", "geo/mordrom.geo.json");
    }

    @Override
    public Identifier getTextureResource(MordromEntity entity) {
        return new Identifier("fuelingmordrom", "textures/entity/mordrom.png");
    }

    @Override
    public Identifier getAnimationResource(MordromEntity entity) {
        return new Identifier("fuelingmordrom", "animations/mordrom.animation.json");
    }
}

