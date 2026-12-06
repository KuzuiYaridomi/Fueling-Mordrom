package net.fuelingmordrom.entity;

import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.sound.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TwoEyesEntity extends PathAwareEntity implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private boolean hasAttacked = false;
    private int lifeTimeTicks = 60 * 20;

    public TwoEyesEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setAiDisabled(false);
    }

    @Override
public void tick() {
    super.tick();

    if (getWorld().isClient || hasAttacked) return;

    if (--lifeTimeTicks <= 0) {
        this.discard();
        return;
    }
}

    @Override
protected void initGoals() {
    this.goalSelector.add(1, new ChargeAtPlayerGoal());
}

private class ChargeAtPlayerGoal extends net.minecraft.entity.ai.goal.Goal {
    private PlayerEntity target;

    @Override
    public boolean canStart() {
        for (PlayerEntity player : getWorld().getPlayers()) {
            Vec3d start = player.getCameraPosVec(1.0F);
            Vec3d direction = player.getRotationVec(1.0F);
            Vec3d end = start.add(direction.multiply(40.0));
            Box box = getBoundingBox().expand(0.5);
            if (box.raycast(start, end).isPresent()) {
                this.target = player;
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        if (target != null && !hasAttacked) {
            getNavigation().startMovingTo(target, 1.5);
        }
    }

    @Override
public void tick() {
    super.tick(); // Don't forget the super call for AI, age, etc.

    if (target == null || !target.isAlive()) return;

    // Face and pathfind toward player (fixes spinning issue)
    lookAtEntity(target, 30.0F, 30.0F);
    getNavigation().startMovingTo(target, 1.5);

    if (distanceTo(target) <= 1.5 && !hasAttacked) {
        hasAttacked = true;

        if (getWorld() instanceof ServerWorld serverWorld && target instanceof ServerPlayerEntity sp) {
            EffectsManager.triggerJumpscare();
            sp.playSound(ModSounds.JUMPSCARE2, 1.0F, 1.0F);

            serverWorld.getServer().execute(() -> {
                sp.damage(sp.getDamageSources().mobAttack(TwoEyesEntity.this), Float.MAX_VALUE);
                sp.sendMessage(Text.literal("§4You were killed by Zoomer"), false);
                sp.getInventory().clear();
            });

            serverWorld.getServer().execute(EffectsManager::triggerCrash);
        }

        discard();
    }
}

    @Override
    public boolean shouldContinue() {
        return !hasAttacked && target != null && target.isAlive();
    }
}

    
    @Override
    public Text getName() {
        return Text.literal("Zoomer");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0,
                state -> state.setAndContinue(RawAnimation.begin().thenLoop("animation.model.twoeye"))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static DefaultAttributeContainer.Builder createMobAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 1.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0);
    }
}




