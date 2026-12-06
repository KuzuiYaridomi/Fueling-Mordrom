package net.fuelingmordrom.entity;

import java.util.EnumSet;
import java.util.List;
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

public class FakeMrKuzuEntity extends PathfinderMob {

    public FakeMrKuzuEntity(EntityType<? extends PathfinderMob> entityType, Level world) {
        super(entityType, world);
        this.setPersistenceRequired();
        this.setNoAi(false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FollowPlayerGoal());
    }


    @Override
    public boolean isPushable() {
        return true; // Allow hitting/pushing
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false; // Will play animation but not lose health
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 1000.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.FOLLOW_RANGE, 100.0);
    }

    private class FollowPlayerGoal extends Goal {
        public FollowPlayerGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public void tick() {
            super.tick();
            Player closest = level().getNearestPlayer(FakeMrKuzuEntity.this, 70);
            if (closest != null) {
                lookAt(closest, 30.0F, 30.0F);
                getNavigation().moveTo(closest, 1.0);
            } else {
                // Fallback: teleport to closest player within 100 blocks
                List<? extends Player> players = level().players();
                double closestDistance = Double.MAX_VALUE;
                Player fallbackTarget = null;
                for (Player p : players) {
                    double d = FakeMrKuzuEntity.this.distanceToSqr(p);
                    if (d < 100 * 100 && d < closestDistance) {
                        closestDistance = d;
                        fallbackTarget = p;
                    }
                }
                if (fallbackTarget != null && level() instanceof ServerLevel) {
                    BlockPos tp = fallbackTarget.blockPosition().offset(1, 0, 1);
                    FakeMrKuzuEntity.this.randomTeleport(tp.getX(), tp.getY(), tp.getZ(), true);
                }
            }
            
        }
    }
}


