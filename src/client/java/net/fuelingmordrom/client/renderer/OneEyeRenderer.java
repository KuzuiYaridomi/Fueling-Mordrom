package net.fuelingmordrom.client.renderer;

import net.fuelingmordrom.client.model.OneEyeModel;
import net.fuelingmordrom.entity.OneEyeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OneEyeRenderer extends GeoEntityRenderer<OneEyeEntity> {
    public OneEyeRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new OneEyeModel());
        this.shadowRadius = 0.3f;
    }

    @Override
    public ResourceLocation getTextureLocation(OneEyeEntity entity) {
        return new ResourceLocation("fuelingmordrom", "textures/entity/oneeye.png");
    }
}
