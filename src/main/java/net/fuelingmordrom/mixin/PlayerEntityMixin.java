package net.fuelingmordrom.mixin;

import net.fuelingmordrom.util.ModTrackedData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerEntityMixin {

    // Register the tracked data safely in a static block
    static {
        ModTrackedData.SHOULD_SPAWN_FAKE_PLAYER = SynchedEntityData.defineId(Player.class, EntityDataSerializers.BOOLEAN);
    }

    @Inject(method = "defineSynchedData", at = @At("HEAD"))
    private void fuelingmordrom$initTrackedData(CallbackInfo ci) {
        ((Player) (Object) this).getEntityData()
            .define(ModTrackedData.SHOULD_SPAWN_FAKE_PLAYER, false);
    }

    // Optional utility methods
    @Unique
    public boolean isShouldSpawnFakePlayer() {
        return ((Player) (Object) this).getEntityData()
            .get(ModTrackedData.SHOULD_SPAWN_FAKE_PLAYER);
    }

    @Unique
    public void setShouldSpawnFakePlayer(boolean value) {
        ((Player) (Object) this).getEntityData()
            .set(ModTrackedData.SHOULD_SPAWN_FAKE_PLAYER, value);
    }
}



