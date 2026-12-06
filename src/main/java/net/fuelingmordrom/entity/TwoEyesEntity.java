package net.fuelingmordrom.entity;

import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.item.ModItems;
import net.fuelingmordrom.util.SpawnUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;

/**
 * Day 2, "the Zoomer". Stares at you. Look back at it and it charges. If it touches you: jumpscare,
 * instant death, wiped inventory, then the game crashes and leaves FromHim.txt behind.
 */
public class TwoEyesEntity extends PathfinderMob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final int LIFETIME = 60 * 20;
    /** Straight-line charge speed in blocks per tick (about 9 blocks/s, faster than sprinting). */
    private static final double CHARGE_SPEED = 0.45;
    private static final double SIGHT_RANGE = 40.0;

    private boolean hasAttacked = false;
    private int lifeTimeTicks = LIFETIME;

    public TwoEyesEntity(EntityType<? extends PathfinderMob> type, Level world) {
        super(type, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || hasAttacked) return;
        if (--lifeTimeTicks <= 0) discard();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ChargeAtPlayerGoal());
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 48.0f, 1.0f));
    }

    @Override
    public Component getName() {
        return Component.literal("Zoomer");
    }

    /**
     * The old goal pathfound at 15x player speed and re-planned the path every tick: it overshot
     * every path node and ran in circles. Now it charges in a straight line while it can see you,
     * and only uses (slower) pathfinding to get around obstacles.
     */
    private class ChargeAtPlayerGoal extends Goal {
        private Player target;
        private int repathCooldown = 0;

        ChargeAtPlayerGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (hasAttacked) return false;
            for (Player player : level().players()) {
                if (isStaredAtBy(player)) {
                    target = player;
                    return true;
                }
            }
            return false;
        }

        private boolean isStaredAtBy(Player player) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive()) return false;
            if (distanceTo(player) > SIGHT_RANGE) return false;
            Vec3 eye = player.getEyePosition();
            Vec3 end = eye.add(player.getViewVector(1.0f).scale(SIGHT_RANGE));
            return getBoundingBox().inflate(0.5).clip(eye, end).isPresent() && player.hasLineOfSight(TwoEyesEntity.this);
        }

        @Override
        public boolean canContinueToUse() {
            return !hasAttacked && target != null && target.isAlive() && !target.isSpectator() && !target.isCreative()
                && distanceTo(target) < SIGHT_RANGE * 1.5;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void stop() {
            target = null;
            getNavigation().stop();
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(target, 30.0f, 30.0f);
            float yaw = SpawnUtil.yawTowards(getX(), getZ(), target.getX(), target.getZ());
            setYRot(yaw);
            setYBodyRot(yaw);

            if (hasLineOfSight(target)) {
                getNavigation().stop();
                Vec3 dir = new Vec3(target.getX() - getX(), 0, target.getZ() - getZ()).normalize();
                setDeltaMovement(dir.x * CHARGE_SPEED, getDeltaMovement().y, dir.z * CHARGE_SPEED);
                if (horizontalCollision && onGround()) jumpFromGround();
            } else if (--repathCooldown <= 0) {
                getNavigation().moveTo(target, 1.3);
                repathCooldown = 10;
            }

            if (getBoundingBox().inflate(0.4).intersects(target.getBoundingBox()) && target instanceof ServerPlayer player) {
                catchPlayer(player);
            }
        }
    }

    private void catchPlayer(ServerPlayer player) {
        hasAttacked = true;
        ServerLevel level = player.level();

        EffectsManager.jumpscare(player);

        // Wipe the inventory before death, so nothing drops. The Free Will survives (lore).
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (!inventory.getItem(i).is(ModItems.FREE_WILL)) inventory.removeItemNoUpdate(i);
        }

        player.hurtServer(level, damageSources().mobAttack(this), Float.MAX_VALUE);
        if (player.isAlive()) player.kill(level); // e.g. a totem of undying
        player.displayClientMessage(Component.literal("You were killed by Zoomer").withStyle(net.minecraft.ChatFormatting.DARK_RED), false);

        // Let the jumpscare show for 2 s, then the game "crashes".
        EffectsManager.fakeCrash(player, 40);
        discard();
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
            .add(Attributes.MOVEMENT_SPEED, 0.3) // was 1.0: ~15x player speed, the cause of the circling
            .add(Attributes.STEP_HEIGHT, 1.0)
            .add(Attributes.FOLLOW_RANGE, 48.0);
    }
}
