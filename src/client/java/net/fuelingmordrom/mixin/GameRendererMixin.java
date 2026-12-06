package net.fuelingmordrom.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.client.ClientEffects;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(GameRenderer.class)
public class GameRendererMixin {

    /** Screen shake: a small random offset every frame while it lasts (timer runs in ClientEffects). */
    @Inject(method = "bobView", at = @At("HEAD"))
    private void fuelingmordrom$screenShake(PoseStack matrices, float tickDelta, CallbackInfo ci) {
        if (ClientEffects.shakeTicks > 0) {
            float s = ClientEffects.shakeStrength;
            matrices.translate((Math.random() * 2 - 1) * s, (Math.random() * 2 - 1) * s, 0);
        }
    }

    /**
     * Cutscene: turns the player's view onto Mordröm every frame. This replaces the old pair of
     * camera mixins, which fought each other and both counted the timer down once per frame.
     */
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void fuelingmordrom$cutsceneLook(DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        Entity target = ClientEffects.cutsceneTarget(client);
        Entity camera = client.getCameraEntity();
        if (target == null || camera == null) return;

        Vec3 eye = camera.getEyePosition();
        Vec3 aim = target.position().add(0, target.getBbHeight() * 0.8, 0); // his face, not his feet
        double dx = aim.x - eye.x, dy = aim.y - eye.y, dz = aim.z - eye.z;
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
        float pitch = (float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);

        camera.setYRot(yaw);
        camera.setXRot(pitch);
        camera.yRotO = yaw;
        camera.xRotO = pitch;
    }
}
