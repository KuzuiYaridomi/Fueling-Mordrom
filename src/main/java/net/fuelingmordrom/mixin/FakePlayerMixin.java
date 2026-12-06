package net.fuelingmordrom.mixin;

import net.fuelingmordrom.entity.FakeMrKuzuEntity;
import net.fuelingmordrom.entity.ModEntities;
import net.fuelingmordrom.event.SleepEventHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(ServerWorld.class)
public class FakePlayerMixin {
    private static ServerPlayerEntity fakePlayer = null;

    @Inject(method = "tick", at = @At("HEAD"))
    private void spawnOrControlFakePlayer(CallbackInfo ci) {
        ServerWorld world = (ServerWorld)(Object)this;
    
        if (!SleepEventHandler.spawnFakePlayer.isEmpty() && fakePlayer == null && !world.isClient) {
            ServerPlayerEntity target = world.getPlayers().stream().findFirst().orElse(null);
            if (target != null) {
FakeMrKuzuEntity kuzu = ModEntities.FAKE_MR_KUZU.create(world);
if (fakePlayer != null && fakePlayer.networkHandler != null) {
Vec3d pos = target.getPos().add(1, 0, 1);
kuzu.refreshPositionAndAngles(pos.getX(), pos.getY(), pos.getZ(), 0, 0);
world.spawnEntity(kuzu);

                fakePlayer.refreshPositionAndAngles(pos.getX(), pos.getY(), pos.getZ(), 0, 0);
                world.spawnEntity(fakePlayer);
                SleepEventHandler.spawnFakePlayer.remove(target.getUuid());
            }
        }
        
        if (fakePlayer != null) {
            PlayerEntity nearest = world.getClosestPlayer(fakePlayer.getX(), fakePlayer.getY(), fakePlayer.getZ(), 100, false);
            if (nearest != null) {
                Vec3d to = nearest.getPos().subtract(fakePlayer.getPos()).normalize().multiply(0.3);
                fakePlayer.setVelocity(to);
                fakePlayer.velocityModified = true;
            }
        }
    }

}
}
// This mixin is used to prevent the fake player from being damaged by any source.