package net.fuelingmordrom.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.effects.EffectsManager;

@Environment(EnvType.CLIENT)
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "bobView", at = @At("HEAD"))
    private void injectScreenShake(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (EffectsManager.shakeTicks > 0) {
            float s = EffectsManager.shakeStrength;
            // random X/Y offsets
            float x = (float) ((Math.random() * 2 - 1) * s);
            float y = (float) ((Math.random() * 2 - 1) * s);
            matrices.translate(x, y, 0);
            EffectsManager.shakeTicks--;
        }
    }
@Inject(method = "renderWorld", at = @At("HEAD"))
    private void lockCameraForCutscene(float tickDelta, long limitTime, MatrixStack matrices, CallbackInfo ci) {
        if (EffectsManager.cutsceneTicks > 0 && EffectsManager.cutsceneTarget != null) {
            MinecraftClient client = MinecraftClient.getInstance();
            Entity camera = client.getCameraEntity();

            if (camera != null) {
                Vec3d target = EffectsManager.cutsceneTarget.getPos();
                Vec3d camPos = camera.getPos();

                double dx = target.x - camPos.x;
                double dy = target.y - camPos.y;
                double dz = target.z - camPos.z;

                double yaw = Math.toDegrees(Math.atan2(-dx, dz));
                double pitch = Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

                camera.setYaw((float) yaw);
                camera.setPitch((float) pitch);

                EffectsManager.cutsceneTicks--;
            }
        }
    }

}
