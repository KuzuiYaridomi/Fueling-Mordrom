package net.fuelingmordrom.client.renderer;

import net.fuelingmordrom.client.model.TwoEyesModel;
import net.fuelingmordrom.entity.TwoEyesEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TwoEyesRenderer extends GeoEntityRenderer<TwoEyesEntity> {

    public TwoEyesRenderer(EntityRendererProvider.Context context) {
        super(context, new TwoEyesModel());
        this.shadowRadius = 0.5f;
    }
}
