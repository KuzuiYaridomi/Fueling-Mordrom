package net.fuelingmordrom.client.renderer;

import net.fuelingmordrom.client.model.OneEyeModel;
import net.fuelingmordrom.entity.OneEyeEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OneEyeRenderer extends GeoEntityRenderer<OneEyeEntity> {
    public OneEyeRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new OneEyeModel());
        this.shadowRadius = 0.3f;
    }

    @Override
    public Identifier getTextureLocation(OneEyeEntity entity) {
        return new Identifier("fuelingmordrom", "textures/entity/oneeye.png");
    }
}
