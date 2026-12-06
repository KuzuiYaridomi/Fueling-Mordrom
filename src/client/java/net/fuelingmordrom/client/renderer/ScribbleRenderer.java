package net.fuelingmordrom.client.renderer;

import net.fuelingmordrom.client.model.ScribbleModel;
import net.fuelingmordrom.entity.ScribbleEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ScribbleRenderer extends GeoEntityRenderer<ScribbleEntity> {
    public ScribbleRenderer(EntityRendererFactory.Context context) {
        super(context, new ScribbleModel());
        this.shadowRadius = 0.0f;
    }

    @Override
    public Identifier getTextureLocation(ScribbleEntity entity) {
        return new Identifier("fuelingmordrom", "textures/entity/scribbleentity.png");
    }
}
