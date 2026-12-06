package net.fuelingmordrom.entity;

import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;

public class OneEyeEntity extends PathfinderMob implements GeoAnimatable {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int lifeTicks = 100; // 5 seconds
    private static final Random random = new Random();

    private static final String[] SIGN_MESSAGES = {
            "What time is it? type it down",
            "You can never escape",
            "how many hours do you sleep?",
            "like dreaming eh?"
    };

    public OneEyeEntity(EntityType<? extends PathfinderMob> entityType, Level world) {
        super(entityType, world);
        this.xpReward = 0;
        this.setNoAi(true);
        this.setPersistenceRequired();
    }

    @Override
public void tick() {
    super.tick();

    if (!this.level().isClientSide && this.level() instanceof ServerLevel serverWorld) {
        List<ServerPlayer> players = serverWorld.players();

        for (ServerPlayer player : players) {
            Vec3 start = player.getEyePosition(1.0F);
            Vec3 direction = player.getViewVector(1.0F);
            Vec3 end = start.add(direction.scale(40.0)); // 40-block reach

            AABB box = this.getBoundingBox().inflate(0.5);
            Optional<Vec3> hit = box.clip(start, end);
            if (hit.isPresent()) {
                placeSignAtPosition(serverWorld, this.blockPosition());
                this.discard();
                return;
            }
        }

        if (--lifeTicks <= 0) {
            placeSignAtPosition(serverWorld, this.blockPosition());
            this.discard();
        }
    }
}

    private void placeSignAtPosition(ServerLevel world, BlockPos pos) {
        BlockPos signPos = pos.above();
        world.setBlockAndUpdate(signPos, Blocks.OAK_SIGN.defaultBlockState());

        BlockEntity blockEntity = world.getBlockEntity(signPos);
        if (blockEntity instanceof SignBlockEntity signBlock) {
            String msg = SIGN_MESSAGES[random.nextInt(SIGN_MESSAGES.length)];
            var signText = signBlock.getFrontText().setMessage(1, Component.literal(msg));
            signBlock.setText(signText, false);
        }
    }

    @Override
    protected void registerGoals() {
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
        return tickCount;
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }
}



