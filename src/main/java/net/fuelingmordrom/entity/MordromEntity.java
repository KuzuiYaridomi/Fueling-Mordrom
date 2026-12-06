package net.fuelingmordrom.entity;

import net.fuelingmordrom.effects.EffectsManager;
import net.fuelingmordrom.story.StoryDirector;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Day 3. Arrives after sunset: "He is here. RUN!" counts down, then "...", then a short cutscene pulls
 * your view onto him, then the chase. When he reaches you: "Only death." Spawned and tracked by
 * {@link StoryDirector}.
 */
public class MordromEntity extends Monster implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("threeeyes");

    private static final int COUNTDOWN_END = 200;   // 10 s countdown
    private static final int CUTSCENE_TICKS = 80;   // 4 s cutscene
    private static final int INTRO_END = COUNTDOWN_END + CUTSCENE_TICKS;
    private static final double AUDIENCE_RANGE = 100;
    private static final double REACH_RANGE = 3.0;
    private static final int REACH_COOLDOWN = 200;  // "Only death." at most every 10 s per player

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("MORDROM"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private final Map<UUID, Integer> lastReached = new HashMap<>();
    private int spawnTicks = 0;

    public MordromEntity(EntityType<? extends Monster> entityType, Level world) {
        super(entityType, world);
        this.xpReward = 5000;
        this.setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 64.0f));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false,
            (target, level) -> !(target instanceof Player player) || !player.isCreative()));
    }

    private boolean inIntro() {
        return spawnTicks <= INTRO_END;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        spawnTicks++;
        bossBar.setProgress(getHealth() / getMaxHealth());

        // Left over from an old session, or no longer hunting anyone: vanish.
        if (spawnTicks % 20 == 0 && !StoryDirector.isActiveMordrom(getUUID())) {
            discard();
            return;
        }

        List<ServerPlayer> audience = level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(AUDIENCE_RANGE),
            p -> !p.isSpectator());

        if (spawnTicks <= COUNTDOWN_END) {
            setNoAi(true);
            if (spawnTicks % 20 == 0) {
                int secondsLeft = 10 - spawnTicks / 20;
                Component text = secondsLeft > 0
                    ? Component.literal("He is here. RUN! [" + secondsLeft + "]").withStyle(ChatFormatting.RED)
                    : Component.literal("...").withStyle(ChatFormatting.DARK_RED);
                for (ServerPlayer p : audience) p.displayClientMessage(text, true);
            }
            if (spawnTicks == COUNTDOWN_END) {
                for (ServerPlayer p : audience) EffectsManager.cutscene(p, this, CUTSCENE_TICKS);
            }
            return;
        }
        if (inIntro()) return; // cutscene: still frozen

        if (isNoAi()) setNoAi(false);

        // He reaches you: jumpscare, "Only death.", and a heavy hit.
        for (ServerPlayer player : audience) {
            if (player.isCreative() || !player.isAlive() || distanceTo(player) > REACH_RANGE + getBbWidth() / 2) continue;
            Integer last = lastReached.get(player.getUUID());
            if (last != null && spawnTicks - last < REACH_COOLDOWN) continue;
            lastReached.put(player.getUUID(), spawnTicks);

            EffectsManager.jumpscare(player);
            EffectsManager.shake(player, 40, 0.3f);
            EffectsManager.title(player, Component.literal("Only death.").withStyle(ChatFormatting.DARK_RED), 5, 40, 20);
            player.hurtServer(level, damageSources().mobAttack(this), 14.0f);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // Can't be cheesed during the countdown and cutscene (/kill and the void still work).
        if (inIntro() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim, DamageSource damageSource) {
        boolean result = super.killedEntity(level, victim, damageSource);
        if (victim instanceof ServerPlayer player) {
            StoryDirector.onKilledByMordrom(player); // the days reset to Day 1 (lore)
            level.getServer().execute(() -> player.connection.disconnect(
                Component.literal("Your Death is certain. Your soul has been claimed by him. Now restart.").withStyle(ChatFormatting.RED)));
        }
        return result;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        bossBar.removeAllPlayers();
        if (level() instanceof ServerLevel level) {
            StoryDirector.onMordromKilled(this, level.getServer());
        }
    }

    // The boss bar is shown to whoever can see him, like the Wither's.
    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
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
        controllers.add(new AnimationController<>("controller", 0, state -> {
            state.setAnimation(IDLE_ANIM);
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 500.0)
            .add(Attributes.ATTACK_DAMAGE, 17.0)
            // About as fast as a sprinting player: a chase you can survive, but not by walking.
            .add(Attributes.MOVEMENT_SPEED, 0.32)
            .add(Attributes.STEP_HEIGHT, 1.0)
            .add(Attributes.FOLLOW_RANGE, 80.0)
            .add(Attributes.ATTACK_KNOCKBACK, 2.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }
}
