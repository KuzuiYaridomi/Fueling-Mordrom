package net.fuelingmordrom.entity;

import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.sound.ModSounds;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

import java.util.*;

public class MordromEntity extends HostileEntity implements GeoAnimatable {
    private final AnimatableInstanceCache cache = new software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache(this);
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("threeeyes");

    private final ServerBossBar bossBar = new ServerBossBar(Text.literal("MORDROM"), BossBar.Color.RED, BossBar.Style.PROGRESS);
    private final Set<UUID> attackedPlayers = new HashSet<>();
    private final Set<UUID> playersInRange = new HashSet<>();

    private boolean initialized = false;
    private boolean cutsceneStarted = false;
    private boolean aiEnabled = false;
    private int spawnTicks = 0;

    public MordromEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 5000;
        this.setPersistent();
    }

@Override
public boolean onKilledOther(ServerWorld world, LivingEntity victim) {
    boolean result = super.onKilledOther(world, victim);

    if (victim instanceof ServerPlayerEntity serverPlayer) {
        world.getServer().execute(() -> {
            world.getServer().submit(() -> {
                if (serverPlayer.networkHandler != null) {
                    serverPlayer.networkHandler.disconnect(
                        Text.literal("§cYour Death is certain. Your soul has been claimed by him. Now restart.")
                    );
                }
            });
        });
    }
    return result;
}


    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.2D, true));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true, p -> !(p instanceof PlayerEntity player) || !player.isCreative()));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 1.0));
        this.goalSelector.add(3, new LookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;

        spawnTicks++;

        if (!initialized) {
            initialized = true;
            if (getWorld() instanceof ServerWorld serverWorld) {
                for (ServerPlayerEntity player : serverWorld.getPlayers()) {
                    bossBar.addPlayer(player);
                }
            }
        }

        bossBar.setPercent(this.getHealth() / this.getMaxHealth());

        // Countdown phase (first 10 seconds)
        if (spawnTicks <= 200) {
            if (spawnTicks % 20 == 0) {
                int secondsLeft = 10 - (spawnTicks / 20);
                for (PlayerEntity player : getWorld().getPlayers()) {
                    player.sendMessage(Text.literal("§cHe is here. RUN! [" + secondsLeft + "]"), true);
                }
            }
            this.setAiDisabled(true);
            return;
        }

        // Cutscene phase (4 seconds)
        if (spawnTicks == 201 && !cutsceneStarted) {
            cutsceneStarted = true;
            EffectsManager.cutsceneTarget = this;
            EffectsManager.cutsceneTicks = 80;
        }
        if (spawnTicks <= 280) {
            this.setAiDisabled(true);
            return;
        }

        // Enable AI after cutscene
        if (!aiEnabled) {
            this.setAiDisabled(false);
            aiEnabled = true;
        }

        // Jumpscare + Damage Handling
        Box hitbox = this.getBoundingBox().expand(3.0); // Range for jumpscare
        List<ServerPlayerEntity> playersInHitbox = getWorld().getEntitiesByClass(ServerPlayerEntity.class, hitbox, p -> !p.isCreative());

        for (PlayerEntity playerEntity : getWorld().getPlayers()) {
            if (playerEntity instanceof ServerPlayerEntity player) {
                boolean inRange = playersInHitbox.contains(player);

                if (inRange && !playersInRange.contains(player.getUuid())) {
                    EffectsManager.triggerJumpscare();
                    player.playSound(ModSounds.JUMPSCARE2, 1.0f, 1.0f);
                    playersInRange.add(player.getUuid());
                } else if (!inRange && playersInRange.contains(player.getUuid())) {
                    EffectsManager.stopJumpscare();
                    playersInRange.remove(player.getUuid());
                }
            }
        }

        for (ServerPlayerEntity player : playersInHitbox) {
            if (!attackedPlayers.contains(player.getUuid())) {
                attackedPlayers.add(player.getUuid());

                float damage = 14.0F;
                player.damage(getDamageSources().mobAttack(this), damage);
            }
        }

        // Despawn after all non-creative players are dead
        if (getWorld().getPlayers().stream().noneMatch(p -> !p.isCreative() && !p.isSpectator() && p.isAlive())) {
            this.discard();
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean result = super.damage(source, amount);
        if (!getWorld().isClient && this.getHealth() <= 0 && source.getAttacker() instanceof PlayerEntity player) {
            player.sendMessage(Text.literal(".. --- / -. .-.. .. --. .... - / .. ... / . - .-. -. .- .-.."), false);
        }
        return result;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        bossBar.clearPlayers();
        EffectsManager.stopJumpscare();
        playersInRange.clear();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_WITHER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WITHER_DEATH;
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
        return age;
    }

    public static DefaultAttributeContainer.Builder createMobAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 500.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 17.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.35)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 80.0)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 2.0);
    }
}
