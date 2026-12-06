package net.fuelingmordrom.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.hud.JumpscareHUD;
import net.fuelingmordrom.network.ScarePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * Client half of the scare effects: receives {@link ScarePayload}s from the server and holds the
 * state the mixins read. Timers count down once per client tick (not per frame), so effects last the
 * same time at any FPS.
 */
@Environment(EnvType.CLIENT)
public final class ClientEffects {
    private ClientEffects() {}

    public static int shakeTicks = 0;
    public static float shakeStrength = 0.0f;

    private static int cutsceneEntityId = -1;
    private static int cutsceneTicks = 0;

    /** Ticks until the fake crash; -1 = none pending. */
    private static int crashInTicks = -1;
    /** Read (and cleared) by MinecraftClientMixin, which throws the crash. */
    public static boolean crashNow = false;

    public static void handle(ScarePayload payload) {
        switch (payload.action()) {
            case ScarePayload.JUMPSCARE -> JumpscareHUD.trigger();
            case ScarePayload.STOP_JUMPSCARE -> JumpscareHUD.stop();
            case ScarePayload.CUTSCENE -> {
                cutsceneEntityId = payload.entityId();
                cutsceneTicks = payload.ticks();
            }
            case ScarePayload.SHAKE -> {
                shakeTicks = payload.ticks();
                shakeStrength = payload.strength();
            }
            case ScarePayload.FAKE_CRASH -> crashInTicks = Math.max(0, payload.ticks());
            default -> {}
        }
    }

    public static void tick(Minecraft client) {
        if (shakeTicks > 0) shakeTicks--;
        if (cutsceneTicks > 0 && --cutsceneTicks == 0) cutsceneEntityId = -1;
        if (crashInTicks >= 0 && crashInTicks-- == 0) crashNow = true;
        if (client.level == null) {
            cutsceneTicks = 0;
            cutsceneEntityId = -1;
        }
    }

    /** The entity the camera should look at right now, or null. */
    public static @Nullable Entity cutsceneTarget(Minecraft client) {
        ClientLevel level = client.level;
        if (cutsceneTicks <= 0 || level == null) return null;
        return level.getEntity(cutsceneEntityId);
    }
}
