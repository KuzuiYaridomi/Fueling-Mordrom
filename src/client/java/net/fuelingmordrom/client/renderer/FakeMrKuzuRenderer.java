package net.fuelingmordrom.client.renderer;

import net.fuelingmordrom.entity.FakeMrKuzuEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;

public class FakeMrKuzuRenderer extends MobEntityRenderer<FakeMrKuzuEntity, PlayerEntityModel<FakeMrKuzuEntity>> {

    public FakeMrKuzuRenderer(EntityRendererFactory.Context context) {
        super(context, new PlayerEntityModel<>(context.getPart(EntityModelLayers.PLAYER), false), 0.5f);
    }

    @Override
    public Identifier getTexture(FakeMrKuzuEntity entity) {
        return new Identifier("minecraft", "textures/entity/steve.png"); // Default Steve texture
    }
}
