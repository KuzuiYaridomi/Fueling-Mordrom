package net.fuelingmordrom.util;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

public class CompassUtils {

    private static final long DISPLAY_INTERVAL_TICKS = 60;
    private static final Map<UUID, Long> lastDisplayTickMap = new HashMap<>();

    public static void tickCompassSubtitle(ServerPlayerEntity player, long worldTick, BlockPos chestPos) {
        if (chestPos == null) return;

        long lastTick = lastDisplayTickMap.getOrDefault(player.getUuid(), 0L);
        if (worldTick - lastTick < DISPLAY_INTERVAL_TICKS) return;

        lastDisplayTickMap.put(player.getUuid(), worldTick);

        showSubtitleNow(player, chestPos);
    }

    public static void showSubtitleNow(ServerPlayerEntity player, BlockPos chestPos) {
        if (chestPos == null) return;

        BlockPos playerPos = player.getBlockPos();
        int dx = chestPos.getX() - playerPos.getX();
        int dy = chestPos.getY() - playerPos.getY();
        int dz = chestPos.getZ() - playerPos.getZ();

        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        String subtitle = String.format("Chest at [%d, %d, %d] (You are %.0f blocks away from freedom)",
                chestPos.getX(), chestPos.getY(), chestPos.getZ(), distance);

        player.sendMessage(Text.literal(subtitle), true);
    }
}



