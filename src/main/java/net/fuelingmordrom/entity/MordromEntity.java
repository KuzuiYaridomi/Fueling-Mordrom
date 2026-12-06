package net.fuelingmordrom.entity;

import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.sound.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

import java.util.*;

public class MordromEntity extends Monster implements GeoAnimatable {
    private final AnimatableInstanceCache cache = new software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache(this);
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("threeeyes");

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("MORDROM"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private final Set<UUID> attackedPlayers = new HashSet<>();
    private final Set<UUID> playersInRange = new HashSet<>();

    private boolean initialized = false;
    private boolean cutsceneStarted = false;
    private boolean aiEnabled = false;
    private int spawnTicks = 0;

    public MordromEntity(EntityType<? extends Monster> entityType, Level world) {
        super(entityType, world);
        this.xpReward = 5000;
        this.setPersistenceRequired();
    }

@Override
public boolean killedEntity(ServerLevel world, LivingEntity victim) {
    boolean result = super.killedEntity(world, victim);

    if (victim instanceof ServerPlayer serverPlayer) {
        world.getServer().execute(() -> {
            world.getServer().submit(() -> {
                if (serverPlayer.connection != null) {
                    serverPlayer.connection.disconnect(
                        Component.literal("§cYour Death is certain. Your soul has been claimed by him. Now restart.")
                    );
                }
            });
        });
    }
    return result;
}


    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true, p -> !(p instanceof Player player) || !player.isCreative()));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        spawnTicks++;

        if (!initialized) {
            initialized = true;
            if (level() instanceof ServerLevel serverWorld) {
                for (ServerPlayer player : serverWorld.players()) {
                    bossBar.addPlayer(player);
                }
            }
        }

        bossBar.setProgress(this.getHealth() / this.getMaxHealth());

        // Countdown phase (first 10 seconds)
        if (spawnTicks <= 200) {
            if (spawnTicks % 20 == 0) {
                int secondsLeft = 10 - (spawnTicks / 20);
                for (Player player : level().players()) {
                    player.displayClientMessage(Component.literal("§cHe is here. RUN! [" + secondsLeft + "]"), true);
                }
            }
            this.setNoAi(true);
            return;
        }

        // Cutscene phase (4 seconds)
        if (spawnTicks == 201 && !cutsceneStarted) {
            cutsceneStarted = true;
            EffectsManager.cutsceneTarget = this;
            EffectsManager.cutsceneTicks = 80;
        }
        if (spawnTicks <= 280) {
            this.setNoAi(true);
            return;
        }

        // Enable AI after cutscene
        if (!aiEnabled) {
            this.setNoAi(false);
            aiEnabled = true;
        }

        // Jumpscare + Damage Handling
        AABB hitbox = this.getBoundingBox().inflate(3.0); // Range for jumpscare
        List<ServerPlayer> playersInHitbox = level().getEntitiesOfClass(ServerPlayer.class, hitbox, p -> !p.isCreative());

        for (Player playerEntity : level().players()) {
            if (playerEntity instanceof ServerPlayer player) {
                boolean inRange = playersInHitbox.contains(player);

                if (inRange && !playersInRange.contains(player.getUUID())) {
                    EffectsManager.triggerJumpscare();
                    player.playSound(ModSounds.JUMPSCARE2, 1.0f, 1.0f);
                    playersInRange.add(player.getUUID());
                } else if (!inRange && playersInRange.contains(player.getUUID())) {
                    EffectsManager.stopJumpscare();
                    playersInRange.remove(player.getUUID());
                }
            }
        }

        for (ServerPlayer player : playersInHitbox) {
            if (!attackedPlayers.contains(player.getUUID())) {
                attackedPlayers.add(player.getUUID());

                float damage = 14.0F;
                player.hurt(damageSources().mobAttack(this), damage);
            }
        }

        // Despawn after all non-creative players are dead
        if (level().players().stream().noneMatch(p -> !p.isCreative() && !p.isSpectator() && p.isAlive())) {
            this.discard();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!level().isClientSide && this.getHealth() <= 0 && source.getEntity() instanceof Player player) {
            player.displayClientMessage(Component.literal(".. --- / -. .-.. .. --. .... - / .. ... / . - .-. -. .- .-.."), false);
        }
        return result;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        bossBar.removeAllPlayers();
        EffectsManager.stopJumpscare();
        playersInRange.clear();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state -> {
            state.setAnimation(IDLE_ANIM);
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object animatable) {
        return tickCount;
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.ATTACK_DAMAGE, 17.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.FOLLOW_RANGE, 80.0)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0);
    }
}
