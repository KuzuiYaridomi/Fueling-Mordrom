package net.fuelingmordrom.client.renderer;

import net.fuelingmordrom.entity.FakeMrKuzuEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;

/** Renders the fake "Kuzu" player as Steve, using the player model layer. */
public class FakeMrKuzuRenderer extends HumanoidMobRenderer<FakeMrKuzuEntity, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {

    public FakeMrKuzuRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5f);
    }

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }

    @Override
    public Identifier getTextureLocation(HumanoidRenderState state) {
        return DefaultPlayerSkin.getDefaultTexture(); // Default Steve texture
    }
}
