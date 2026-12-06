package net.fuelingmordrom.mixin;

import net.fuelingmordrom.util.ModTrackedData;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    // Register the tracked data safely in a static block
    static {
        ModTrackedData.SHOULD_SPAWN_FAKE_PLAYER = DataTracker.registerData(PlayerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    }

    @Inject(method = "initDataTracker", at = @At("HEAD"))
    private void fuelingmordrom$initTrackedData(CallbackInfo ci) {
        ((PlayerEntity) (Object) this).getDataTracker()
            .startTracking(ModTrackedData.SHOULD_SPAWN_FAKE_PLAYER, false);
    }

    // Optional utility methods
    @Unique
    public boolean isShouldSpawnFakePlayer() {
        return ((PlayerEntity) (Object) this).getDataTracker()
            .get(ModTrackedData.SHOULD_SPAWN_FAKE_PLAYER);
    }

    @Unique
    public void setShouldSpawnFakePlayer(boolean value) {
        ((PlayerEntity) (Object) this).getDataTracker()
            .set(ModTrackedData.SHOULD_SPAWN_FAKE_PLAYER, value);
    }
}



