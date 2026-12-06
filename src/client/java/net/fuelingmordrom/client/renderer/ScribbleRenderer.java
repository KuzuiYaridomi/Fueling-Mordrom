package net.fuelingmordrom.client.renderer;

import net.fuelingmordrom.client.model.ScribbleModel;
import net.fuelingmordrom.entity.ScribbleEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ScribbleRenderer extends GeoEntityRenderer<ScribbleEntity> {
    public ScribbleRenderer(EntityRendererProvider.Context context) {
        super(context, new ScribbleModel());
        this.shadowRadius = 0.0f;
    }

    @Override
    public ResourceLocation getTextureLocation(ScribbleEntity entity) {
        return new ResourceLocation("fuelingmordrom", "textures/entity/scribbleentity.png");
    }
}
