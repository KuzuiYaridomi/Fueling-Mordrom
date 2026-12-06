package net.fuelingmordrom.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fuelingmordrom.FuelingMordromMod;
import net.fuelingmordrom.client.renderer.FakeMrKuzuRenderer;
import net.fuelingmordrom.client.renderer.MordromRenderer;
import net.fuelingmordrom.client.renderer.OneEyeRenderer;
import net.fuelingmordrom.client.renderer.ScribbleRenderer;
import net.fuelingmordrom.client.renderer.TwoEyesRenderer;
import net.fuelingmordrom.entity.ModEntities;
import net.fuelingmordrom.hud.FakeTabListHud;
import net.fuelingmordrom.hud.JumpscareHUD;
import net.fuelingmordrom.network.ScarePayload;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;

@Environment(EnvType.CLIENT)
public class FuelingMordromClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // GeckoLib 5 initialises itself; GeckoLib.initialize() no longer exists.
        EntityRendererRegistry.register(ModEntities.FAKE_MR_KUZU, FakeMrKuzuRenderer::new);
        EntityRendererRegistry.register(ModEntities.TWO_EYES, TwoEyesRenderer::new);
        EntityRendererRegistry.register(ModEntities.MORDROM, MordromRenderer::new);
        EntityRendererRegistry.register(ModEntities.ONE_EYE, OneEyeRenderer::new);
        EntityRendererRegistry.register(ModEntities.SCRIBBLE, ScribbleRenderer::new);

        // Scares sent by the server: jumpscare, cutscene, shake, fake crash.
        ClientPlayNetworking.registerGlobalReceiver(ScarePayload.TYPE, (payload, context) -> ClientEffects.handle(payload));

        // Drawn last, on top of the vanilla HUD (was a mixin at the TAIL of Gui.render).
        HudElementRegistry.addLast(FuelingMordromMod.id("jumpscare"), JumpscareHUD::render);
        HudElementRegistry.addLast(FuelingMordromMod.id("fake_tab_list"), FakeTabListHud::render);

        // After being disconnected, jump to the multiplayer screen after ~2 seconds (was GameOverMixin).
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof DisconnectedScreen) {
                int[] ticks = {0};
                ScreenEvents.afterTick(screen).register(s -> {
                    if (++ticks[0] == 40 && client.screen == s) {
                        client.setScreen(new JoinMultiplayerScreen(new TitleScreen()));
                    }
                });
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(ClientEffects::tick);
    }
}
