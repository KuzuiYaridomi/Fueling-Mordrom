package net.fuelingmordrom.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.client.model.TwoEyesModel;
import net.fuelingmordrom.entity.TwoEyesEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@Environment(EnvType.CLIENT)
public class TwoEyesRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<TwoEyesEntity, R> {
    public TwoEyesRenderer(EntityRendererProvider.Context context) {
        super(context, new TwoEyesModel());
        this.shadowRadius = 0.5f;
    }
}
