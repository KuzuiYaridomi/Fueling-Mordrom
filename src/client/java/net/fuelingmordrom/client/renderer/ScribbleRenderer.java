package net.fuelingmordrom.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.client.model.ScribbleModel;
import net.fuelingmordrom.entity.ScribbleEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@Environment(EnvType.CLIENT)
public class ScribbleRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<ScribbleEntity, R> {
    public ScribbleRenderer(EntityRendererProvider.Context context) {
        super(context, new ScribbleModel());
        this.shadowRadius = 0.0f;
    }
}
