package net.fuelingmordrom.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.List;

public class FakeMrKuzuEntity extends PathAwareEntity {

    public FakeMrKuzuEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setPersistent();
        this.setAiDisabled(false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new FollowPlayerGoal());
    }


    @Override
    public boolean isPushable() {
        return true; // Allow hitting/pushing
    }

    @Override
public boolean damage(DamageSource source, float amount) {
    return false; // Will play animation but not lose health
}

    public static DefaultAttributeContainer.Builder createMobAttributes() {
        return PathAwareEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 1000.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 100.0);
    }

    private class FollowPlayerGoal extends Goal {
        public FollowPlayerGoal() {
            this.setControls(EnumSet.of(Control.MOVE));
        }

        @Override
        public boolean canStart() {
            return true;
        }

        @Override
        public void tick() {
            super.tick();
            PlayerEntity closest = getWorld().getClosestPlayer(FakeMrKuzuEntity.this, 70);
            if (closest != null) {
                lookAtEntity(closest, 30.0F, 30.0F);
                getNavigation().startMovingTo(closest, 1.0);
            } else {
                // Fallback: teleport to closest player within 100 blocks
                List<? extends PlayerEntity> players = getWorld().getPlayers();
                double closestDistance = Double.MAX_VALUE;
                PlayerEntity fallbackTarget = null;
                for (PlayerEntity p : players) {
                    double d = FakeMrKuzuEntity.this.squaredDistanceTo(p);
                    if (d < 100 * 100 && d < closestDistance) {
                        closestDistance = d;
                        fallbackTarget = p;
                    }
                }
                if (fallbackTarget != null && getWorld() instanceof ServerWorld) {
                    BlockPos tp = fallbackTarget.getBlockPos().add(1, 0, 1);
                    FakeMrKuzuEntity.this.teleport(tp.getX(), tp.getY(), tp.getZ(), true);
                }
            }
            
        }
    }
}


