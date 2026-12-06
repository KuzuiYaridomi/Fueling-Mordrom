package net.fuelingmordrom.entity;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Random;
import java.util.Optional;

public class OneEyeEntity extends PathAwareEntity implements GeoAnimatable {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int lifeTicks = 100; // 5 seconds
    private static final Random random = new Random();

    private static final String[] SIGN_MESSAGES = {
            "What time is it? type it down",
            "You can never escape",
            "how many hours do you sleep?",
            "like dreaming eh?"
    };

    public OneEyeEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 0;
        this.setAiDisabled(true);
        this.setPersistent();
    }

    @Override
public void tick() {
    super.tick();

    if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld serverWorld) {
        List<ServerPlayerEntity> players = serverWorld.getPlayers();

        for (ServerPlayerEntity player : players) {
            Vec3d start = player.getCameraPosVec(1.0F);
            Vec3d direction = player.getRotationVec(1.0F);
            Vec3d end = start.add(direction.multiply(40.0)); // 40-block reach

            Box box = this.getBoundingBox().expand(0.5);
            Optional<Vec3d> hit = box.raycast(start, end);
            if (hit.isPresent()) {
                placeSignAtPosition(serverWorld, this.getBlockPos());
                this.discard();
                return;
            }
        }

        if (--lifeTicks <= 0) {
            placeSignAtPosition(serverWorld, this.getBlockPos());
            this.discard();
        }
    }
}

    private void placeSignAtPosition(ServerWorld world, BlockPos pos) {
        BlockPos signPos = pos.up();
        world.setBlockState(signPos, Blocks.OAK_SIGN.getDefaultState());

        BlockEntity blockEntity = world.getBlockEntity(signPos);
        if (blockEntity instanceof SignBlockEntity signBlock) {
            String msg = SIGN_MESSAGES[random.nextInt(SIGN_MESSAGES.length)];
            var signText = signBlock.getFrontText().withMessage(1, Text.literal(msg));
            signBlock.setText(signText, false);
        }
    }

    @Override
    protected void initGoals() {
        // No AI goals
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state -> PlayState.STOP));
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
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0);
    }
}



