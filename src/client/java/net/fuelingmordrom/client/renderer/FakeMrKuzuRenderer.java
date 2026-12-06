package net.fuelingmordrom.client.renderer;

import net.fuelingmordrom.entity.FakeMrKuzuEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class FakeMrKuzuRenderer extends MobRenderer<FakeMrKuzuEntity, PlayerModel<FakeMrKuzuEntity>> {

    public FakeMrKuzuRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(FakeMrKuzuEntity entity) {
        return new ResourceLocation("minecraft", "textures/entity/steve.png"); // Default Steve texture
    }
}
