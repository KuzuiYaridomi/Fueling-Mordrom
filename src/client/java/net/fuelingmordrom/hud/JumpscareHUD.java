package net.fuelingmordrom.hud;

import net.fuelingmordrom.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.Random;

@Environment(EnvType.CLIENT)
public class JumpscareHUD {
    private static final ResourceLocation IMAGE_1 = new ResourceLocation("fuelingmordrom", "textures/gui/jumpscaremordrom.png");
    private static final ResourceLocation IMAGE_2 = new ResourceLocation("fuelingmordrom", "textures/gui/redvisualglitch.png");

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

    /** Render the jumpscare each frame */
    public static void render(GuiGraphics context, float tickDelta) {
        if (!active) return;

        // Check real‐world timer
        if (System.currentTimeMillis() > showUntilMillis) {
            stop();
            return;
        }

        Minecraft client = Minecraft.getInstance();
        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();

        // Alternate between two images every few game ticks for glitch effect
        ResourceLocation texture = ((client.level != null ? client.level.getGameTime() : 0) % 6 < 3)
                ? IMAGE_1
                : IMAGE_2;

        // Center + a small vertical jitter
        int x = (width / 2) - 128;
        int y = (height / 2) - 128 + random.nextInt(5) - 2;

        context.blit(texture, x, y, 0, 0, 256, 256, 256, 256);

        // Play the jumpscare sound once
        if (!playedSound) {
            client.getSoundManager()
                  .play(SimpleSoundInstance.forUI(ModSounds.JUMPSCARE2, 1.0F));
            playedSound = true;
        }
    }
}

