package net.fuelingmordrom.client.renderer;

import net.fuelingmordrom.client.model.MordromModel;
import net.fuelingmordrom.entity.MordromEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MordromRenderer extends GeoEntityRenderer<MordromEntity> {

    public MordromRenderer(EntityRendererProvider.Context context) {
        super(context, new MordromModel());
        this.shadowRadius = 1.25f; // larger shadow since Mordrom is a big entity
    }
}

