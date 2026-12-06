package net.fuelingmordrom.entity;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.sound.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TwoEyesEntity extends PathfinderMob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private boolean hasAttacked = false;
    private int lifeTimeTicks = 60 * 20;

    public TwoEyesEntity(EntityType<? extends PathfinderMob> type, Level world) {
        super(type, world);
        this.setNoAi(false);
    }

    @Override
public void tick() {
    super.tick();

    if (level().isClientSide() || hasAttacked) return;

    if (--lifeTimeTicks <= 0) {
        this.discard();
        return;
    }
}

    @Override
protected void registerGoals() {
    this.goalSelector.addGoal(1, new ChargeAtPlayerGoal());
}

private class ChargeAtPlayerGoal extends net.minecraft.world.entity.ai.goal.Goal {
    private Player target;

    @Override
    public boolean canUse() {
        for (Player player : level().players()) {
            Vec3 start = player.getEyePosition(1.0F);
            Vec3 direction = player.getViewVector(1.0F);
            Vec3 end = start.add(direction.scale(40.0));
            AABB box = getBoundingBox().inflate(0.5);
            if (box.clip(start, end).isPresent()) {
                this.target = player;
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        if (target != null && !hasAttacked) {
            getNavigation().moveTo(target, 1.5);
        }
    }

    @Override
public void tick() {
    super.tick(); // Don't forget the super call for AI, age, etc.

    if (target == null || !target.isAlive()) return;

    // Face and pathfind toward player (fixes spinning issue)
    lookAt(target, 30.0F, 30.0F);
    getNavigation().moveTo(target, 1.5);

    if (distanceTo(target) <= 1.5 && !hasAttacked) {
        hasAttacked = true;

        if (level() instanceof ServerLevel serverWorld && target instanceof ServerPlayer sp) {
            EffectsManager.triggerJumpscare();
            sp.playSound(ModSounds.JUMPSCARE2, 1.0F, 1.0F);

            serverWorld.getServer().execute(() -> {
                sp.hurtServer(serverWorld, sp.damageSources().mobAttack(TwoEyesEntity.this), Float.MAX_VALUE);
                sp.displayClientMessage(Component.literal("§4You were killed by Zoomer"), false);
                sp.getInventory().clearContent();
            });

            serverWorld.getServer().execute(EffectsManager::triggerCrash);
        }

        discard();
    }
}

    @Override
    public boolean canContinueToUse() {
        return !hasAttacked && target != null && target.isAlive();
    }
}

    
    @Override
    public Component getName() {
        return Component.literal("Zoomer");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("controller", 0,
                state -> state.setAndContinue(RawAnimation.begin().thenLoop("animation.model.twoeye"))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }
}




