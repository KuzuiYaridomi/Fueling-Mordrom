package net.fuelingmordrom.entity;

import net.fuelingmordrom.util.SpawnUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

/** "Kuzu joined the game": a fake player that follows you around, can't be hurt, and won't be left behind. */
public class FakeMrKuzuEntity extends PathfinderMob {

    public FakeMrKuzuEntity(EntityType<? extends PathfinderMob> entityType, Level world) {
        super(entityType, world);
        this.setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FollowPlayerGoal());
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 1000.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.STEP_HEIGHT, 1.0)
            .add(Attributes.FOLLOW_RANGE, 100.0);
    }

    /**
     * Walks after the nearest player and stops a few blocks away to stare. If left behind (too far,
     * or no path), it reappears next to them. The old goal re-planned its path every tick, walked into
     * the player, and could only teleport when the player was between 70 and 100 blocks away.
     */
    private class FollowPlayerGoal extends Goal {
        private static final double STOP_DISTANCE = 3.0;
        private static final double TELEPORT_DISTANCE = 40.0;
        private Player target;
        private int repathCooldown = 0;
        private int stuckTicks = 0;

        FollowPlayerGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            target = level().getNearestPlayer(FakeMrKuzuEntity.this, 256);
            return target != null && !target.isSpectator();
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && target.isAlive() && !target.isSpectator() && target.level() == level();
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(target, 30.0f, 30.0f);
            double distance = distanceTo(target);

            if (distance > TELEPORT_DISTANCE || stuckTicks > 100) {
                teleportNear(target);
                return;
            }
            if (distance <= STOP_DISTANCE) {
                getNavigation().stop();
                stuckTicks = 0;
                return;
            }
            if (--repathCooldown <= 0) {
                repathCooldown = 10;
                boolean hasPath = getNavigation().moveTo(target, 1.0);
                stuckTicks = hasPath ? 0 : stuckTicks + 10;
            }
        }

        private void teleportNear(Player player) {
            stuckTicks = 0;
            if (!(level() instanceof ServerLevel level)) return;
            BlockPos spot = SpawnUtil.findSpotNear(level, player, getType(), 4, 8, 360);
            if (spot != null) {
                getNavigation().stop();
                teleportTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
            }
        }
    }
}
