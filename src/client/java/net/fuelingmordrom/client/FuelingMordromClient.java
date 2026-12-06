package net.fuelingmordrom.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.client.renderer.FakeMrKuzuRenderer;
import net.fuelingmordrom.client.renderer.MordromRenderer;
import net.fuelingmordrom.client.renderer.OneEyeRenderer;
import net.fuelingmordrom.client.renderer.ScribbleRenderer;
import net.fuelingmordrom.client.renderer.TwoEyesRenderer;
import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.entity.ModEntities;
import software.bernie.geckolib.GeckoLib;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

@Environment(EnvType.CLIENT)
public class FuelingMordromClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        GeckoLib.initialize();
        EntityRendererRegistry.register(ModEntities.FAKE_MR_KUZU, FakeMrKuzuRenderer::new);
        EntityRendererRegistry.register(ModEntities.TWO_EYES, TwoEyesRenderer::new);
        EntityRendererRegistry.register(ModEntities.MORDROM, MordromRenderer::new);
        EntityRendererRegistry.register(ModEntities.ONE_EYE, OneEyeRenderer::new);
        EntityRendererRegistry.register(ModEntities.SCRIBBLE, ScribbleRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(EffectsManager.FAKE_CRASH_PACKET_ID, (client, handler, buf, responseSender) -> {
    client.execute(() -> EffectsManager.triggerFakeCrash = true);
});

        System.out.println("Fueling Mordröm client initialized.");
    
    ClientTickEvents.END_CLIENT_TICK.register(client -> {
    if (client.player != null && client.player.isDeadOrDying()) {
        net.fuelingmordrom.effects.EffectsManager.stopJumpscare();
    }
});
    }
}


