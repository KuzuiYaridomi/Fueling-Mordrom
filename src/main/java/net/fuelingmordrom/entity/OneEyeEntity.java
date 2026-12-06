package net.fuelingmordrom.entity;

import net.fuelingmordrom.util.SpawnUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Day 1, the watcher. Stands still and stares at the nearest player. Once a player has really looked
 * at it (half a second, with clear line of sight), or after 30 s, it vanishes and leaves a sign.
 */
public class OneEyeEntity extends PathfinderMob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final int LIFETIME = 30 * 20;
    private static final int SEEN_TICKS = 10;
    private static final double SIGHT_RANGE = 40.0;

    private static final String[] SIGN_MESSAGES = {
        "What time is it? type it down",
        "You can never escape",
        "how many hours do you sleep?",
        "like dreaming eh?"
    };

    private int age = 0;
    private int seenFor = 0;

    public OneEyeEntity(EntityType<? extends PathfinderMob> entityType, Level world) {
        super(entityType, world);
        this.xpReward = 0;
        this.setNoAi(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;

        ServerPlayer watched = (ServerPlayer) level.getNearestPlayer(this, SIGHT_RANGE);
        if (watched != null) faceTowards(watched);

        boolean seen = false;
        for (ServerPlayer player : level.players()) {
            if (isLookedAtBy(player)) {
                seen = true;
                watched = player;
                break;
            }
        }
        seenFor = seen ? seenFor + 1 : 0;

        if (seenFor >= SEEN_TICKS || ++age >= LIFETIME) {
            leaveSign(level, watched);
            discard();
        }
    }

    private boolean isLookedAtBy(ServerPlayer player) {
        if (player.isSpectator() || distanceTo(player) > SIGHT_RANGE) return false;
        Vec3 eye = player.getEyePosition();
        Vec3 view = player.getViewVector(1.0f);
        Vec3 end = eye.add(view.scale(SIGHT_RANGE));
        // Aimed at it (not just near it), and not through a wall.
        return getBoundingBox().inflate(0.3).clip(eye, end).isPresent() && player.hasLineOfSight(this);
    }

    private void faceTowards(ServerPlayer player) {
        float yaw = SpawnUtil.yawTowards(getX(), getZ(), player.getX(), player.getZ());
        setYRot(yaw);
        setYHeadRot(yaw);
        setYBodyRot(yaw);
    }

    /** Leaves an oak sign where it stood, its text facing the player. Never replaces an existing block. */
    private void leaveSign(ServerLevel level, ServerPlayer facing) {
        BlockPos pos = blockPosition();
        if (!level.getBlockState(pos).canBeReplaced() || !level.getFluidState(pos).isEmpty()) return;
        if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) return;

        float yawToPlayer = facing != null ? SpawnUtil.yawTowards(getX(), getZ(), facing.getX(), facing.getZ()) : getYRot();
        level.setBlockAndUpdate(pos, Blocks.OAK_SIGN.defaultBlockState()
            .setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(yawToPlayer + 180.0f)));

        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            String message = SIGN_MESSAGES[getRandom().nextInt(SIGN_MESSAGES.length)];
            SignText text = sign.getFrontText();
            List<String> lines = wrap(message, 15);
            int first = (4 - lines.size()) / 2; // centre vertically
            for (int i = 0; i < lines.size(); i++) {
                text = text.setMessage(first + i, Component.literal(lines.get(i)));
            }
            sign.setText(text, true); // true = front side (it used to write on the back)
        }
    }

    /** Word-wraps text into at most 4 sign lines. */
    private static List<String> wrap(String text, int width) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > width) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines.size() > 4 ? lines.subList(0, 4) : lines;
    }

    @Override
    protected void registerGoals() {
        // Scripted in tick(): it never moves.
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("controller", 0, state -> PlayState.STOP));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 30.0)
            .add(Attributes.MOVEMENT_SPEED, 0.25)
            .add(Attributes.FOLLOW_RANGE, 40.0);
    }
}
