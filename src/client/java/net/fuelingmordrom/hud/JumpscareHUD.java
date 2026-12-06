package net.fuelingmordrom.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.FuelingMordromMod;
import net.fuelingmordrom.sound.ModSounds;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;

import java.util.Random;

@Environment(EnvType.CLIENT)
public class JumpscareHUD {
    private static final Identifier IMAGE_1 = FuelingMordromMod.id("textures/gui/jumpscaremordrom.png");
    private static final Identifier IMAGE_2 = FuelingMordromMod.id("textures/gui/redvisualglitch.png");

    private static boolean active = false;
    private static boolean playedSound = false;
    private static long showUntilMillis = 0;
    private static final Random random = new Random();

    /** Trigger the jumpscare HUD for 8 seconds of real time */
    public static void trigger() {
        active = true;
        playedSound = false;
        showUntilMillis = System.currentTimeMillis() + 8_000L; // 8,000 ms = 8 seconds
    }

    /** Immediately hide the HUD */
    public static void stop() {
        active = false;
    }

    /** Check if HUD is currently active */
    public static boolean isActive() {
        return active;
    }

    /** Render the jumpscare each frame (registered as a HUD element in FuelingMordromClient) */
    public static void render(GuiGraphics context, DeltaTracker tickCounter) {
        if (!active) return;

        // Check real-world timer
        if (System.currentTimeMillis() > showUntilMillis) {
            stop();
            return;
        }

        Minecraft client = Minecraft.getInstance();
        int width = context.guiWidth();
        int height = context.guiHeight();

        // Alternate between two images every few game ticks for glitch effect
        Identifier texture = ((client.level != null ? client.level.getGameTime() : 0) % 6 < 3)
                ? IMAGE_1
                : IMAGE_2;

        // Center + a small vertical jitter
        int x = (width / 2) - 128;
        int y = (height / 2) - 128 + random.nextInt(5) - 2;

        context.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0f, 0f, 256, 256, 256, 256);

        // Play the jumpscare sound once
        if (!playedSound) {
            client.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.JUMPSCARE2, 1.0F));
            playedSound = true;
        }
    }
}
