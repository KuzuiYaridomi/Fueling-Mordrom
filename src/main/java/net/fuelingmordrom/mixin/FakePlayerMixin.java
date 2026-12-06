package net.fuelingmordrom.mixin;

import net.fuelingmordrom.entity.FakeMrKuzuEntity;
import net.fuelingmordrom.entity.ModEntities;
import net.fuelingmordrom.event.SleepEventHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(ServerLevel.class)
public class FakePlayerMixin {
    private static ServerPlayer fakePlayer = null;

    @Inject(method = "tick", at = @At("HEAD"))
    private void spawnOrControlFakePlayer(CallbackInfo ci) {
        ServerLevel world = (ServerLevel)(Object)this;
    
        if (!SleepEventHandler.spawnFakePlayer.isEmpty() && fakePlayer == null ) {
            ServerPlayer target = world.players().stream().findFirst().orElse(null);
            if (target != null) {
FakeMrKuzuEntity kuzu = ModEntities.FAKE_MR_KUZU.create(world, EntitySpawnReason.MOB_SUMMONED);
if (fakePlayer != null && fakePlayer.connection != null) {
Vec3 pos = target.position().add(1, 0, 1);
kuzu.snapTo(pos.x(), pos.y(), pos.z(), 0, 0);
world.addFreshEntity(kuzu);

                fakePlayer.snapTo(pos.x(), pos.y(), pos.z(), 0, 0);
                world.addFreshEntity(fakePlayer);
                SleepEventHandler.spawnFakePlayer.remove(target.getUUID());
            }
        }
        
        if (fakePlayer != null) {
            Player nearest = world.getNearestPlayer(fakePlayer.getX(), fakePlayer.getY(), fakePlayer.getZ(), 100, false);
            if (nearest != null) {
                Vec3 to = nearest.position().subtract(fakePlayer.position()).normalize().scale(0.3);
                fakePlayer.setDeltaMovement(to);
                fakePlayer.hurtMarked = true;
            }
        }
    }

}
}
// This mixin is used to prevent the fake player from being damaged by any source.