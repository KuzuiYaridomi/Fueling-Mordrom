package net.fuelingmordrom.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.effects.EffectsManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "bobView", at = @At("HEAD"))
    private void injectScreenShake(PoseStack matrices, float tickDelta, CallbackInfo ci) {
        if (EffectsManager.shakeTicks > 0) {
            float s = EffectsManager.shakeStrength;
            // random X/Y offsets
            float x = (float) ((Math.random() * 2 - 1) * s);
            float y = (float) ((Math.random() * 2 - 1) * s);
            matrices.translate(x, y, 0);
            EffectsManager.shakeTicks--;
        }
    }
@Inject(method = "renderLevel", at = @At("HEAD"))
    private void lockCameraForCutscene(DeltaTracker deltaTracker, CallbackInfo ci) {
        if (EffectsManager.cutsceneTicks > 0 && EffectsManager.cutsceneTarget != null) {
            Minecraft client = Minecraft.getInstance();
            Entity camera = client.getCameraEntity();

            if (camera != null) {
                Vec3 target = EffectsManager.cutsceneTarget.position();
                Vec3 camPos = camera.position();

                double dx = target.x - camPos.x;
                double dy = target.y - camPos.y;
                double dz = target.z - camPos.z;

                double yaw = Math.toDegrees(Math.atan2(-dx, dz));
                double pitch = Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

                camera.setYRot((float) yaw);
                camera.setXRot((float) pitch);

                EffectsManager.cutsceneTicks--;
            }
        }
    }

}
