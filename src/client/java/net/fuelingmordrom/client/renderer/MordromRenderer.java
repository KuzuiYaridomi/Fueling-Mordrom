package net.fuelingmordrom.client.renderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.client.model.MordromModel;
import net.fuelingmordrom.entity.MordromEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;

@Environment(EnvType.CLIENT)
public class MordromRenderer<R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<MordromEntity, R> {
    public MordromRenderer(EntityRendererProvider.Context context) {
        super(context, new MordromModel());
        this.shadowRadius = 1.25f; // big entity, big shadow
    }
}
