package net.fuelingmordrom.effects;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class EffectsManager {
    
    public static int shakeTicks = 0;
    public static float shakeStrength = 0.0f;
    

    public static boolean triggerFakeCrash = false;
public static final ResourceLocation FAKE_CRASH_PACKET_ID = new ResourceLocation("fuelingmordrom", "trigger_fake_crash");

    public static void startShake(int ticks, float strength) {
        shakeTicks = ticks;
        shakeStrength = strength;
    }

    public static void triggerCrash() {
        triggerFakeCrash = true;
    }

    public static void triggerJumpscare() {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            try {
                Class.forName("net.fuelingmordrom.hud.JumpscareHUD")
                    .getMethod("trigger")
                    .invoke(null);
            } catch (Exception ignored) {}
        }
    }

    public static boolean isJumpscareActive() {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            try {
                return (boolean) Class.forName("net.fuelingmordrom.hud.JumpscareHUD")
                    .getMethod("isActive")
                    .invoke(null);
            } catch (Exception ignored) {}
        }
        return false;
    }

    public static void stopJumpscare() {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            try {
                Class.forName("net.fuelingmordrom.hud.JumpscareHUD")
                    .getMethod("stop")
                    .invoke(null);
            } catch (Exception ignored) {}
        }
    }

    public static Entity cutsceneTarget = null;
    public static int cutsceneTicks = 0;

    public static void triggerCutscene(Entity target, int durationTicks) {
        cutsceneTicks = durationTicks;
        cutsceneTarget = target;
    }
}
