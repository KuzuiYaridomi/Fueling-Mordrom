package net.fuelingmordrom.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

/** Finds safe spots to spawn story entities: on solid ground, with room to stand, never inside walls. */
public final class SpawnUtil {
    private SpawnUtil() {}

    /**
     * Finds a standing spot between {@code minDist} and {@code maxDist} blocks from the player.
     *
     * @param arcDegrees 360 = any direction; smaller values keep the spot within that arc of where
     *                   the player is looking (e.g. 120 = roughly on screen).
     */
    public static @Nullable BlockPos findSpotNear(ServerLevel level, Player player, EntityType<?> type,
                                                  double minDist, double maxDist, float arcDegrees) {
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 24; attempt++) {
            float yaw = player.getYRot() + (random.nextFloat() - 0.5f) * arcDegrees;
            double dist = minDist + random.nextDouble() * (maxDist - minDist);
            double x = player.getX() - Mth.sin(yaw * Mth.DEG_TO_RAD) * dist;
            double z = player.getZ() + Mth.cos(yaw * Mth.DEG_TO_RAD) * dist;
            BlockPos pos = findGround(level, type, Mth.floor(x), player.getBlockY(), Mth.floor(z));
            if (pos != null) return pos;
        }
        return null;
    }

    /** Searches a little above and below {@code y} for ground the entity can stand on. */
    public static @Nullable BlockPos findGround(ServerLevel level, EntityType<?> type, int x, int y, int z) {
        for (int dy = 6; dy >= -10; dy--) {
            BlockPos feet = new BlockPos(x, y + dy, z);
            if (canStandAt(level, type, feet)) return feet;
        }
        // Fall back to the surface (e.g. the player is underground and there's no room nearby).
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos feet = new BlockPos(x, surface, z);
        return Math.abs(surface - y) <= 24 && canStandAt(level, type, feet) ? feet : null;
    }

    public static boolean canStandAt(ServerLevel level, EntityType<?> type, BlockPos feet) {
        BlockPos below = feet.below();
        return level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP)
            && level.getFluidState(feet).isEmpty()
            && level.noCollision(type.getSpawnAABB(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5));
    }

    /** Yaw (degrees) that makes something at {@code from} face {@code to}. */
    public static float yawTowards(double fromX, double fromZ, double toX, double toZ) {
        return (float) (Mth.atan2(toZ - fromZ, toX - fromX) * Mth.RAD_TO_DEG) - 90.0f;
    }
}
