package net.fuelingmordrom.mixin;

import net.fuelingmordrom.effects.EffectsManager;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {

    @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
    private void fuelingmordrom$lockToCutsceneEntity(
        BlockGetter area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {

        if (EffectsManager.cutsceneTarget != null && EffectsManager.cutsceneTicks > 0) {
            Camera self = (Camera)(Object) this;
            Entity target = EffectsManager.cutsceneTarget;

            // Lock camera position 3 blocks behind the target facing it
            Vec3 targetPos = target.position().add(0, 1.8, 0);
            Vec3 cameraPos = targetPos.add(-3, 1.5, 0); // offset for dramatic view
            ((CameraInvoker) self).invokeSetPos(cameraPos.x, cameraPos.y, cameraPos.z);

            // Calculate yaw and pitch to face target
            Vec3 direction = targetPos.subtract(cameraPos).normalize();
            float yaw = (float)(Mth.atan2(direction.z, direction.x) * (180F / Math.PI)) - 90.0F;
            float pitch = (float)-(Mth.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * (180F / Math.PI));

            ((CameraInvoker) self).invokeSetRotation(yaw, pitch);

            // Decrement the cutscene timer
            EffectsManager.cutsceneTicks--;
            if (EffectsManager.cutsceneTicks <= 0) {
                EffectsManager.cutsceneTarget = null; // End cutscene
            }

            ci.cancel(); // Cancel normal camera behavior
        }
    }
}



