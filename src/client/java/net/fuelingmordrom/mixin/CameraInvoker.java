package net.fuelingmordrom.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface CameraInvoker {
    @Invoker("setRotation")
    void invokeSetRotation(float yaw, float pitch);

    @Invoker("setPosition")
    void invokeSetPos(double x, double y, double z);
}

