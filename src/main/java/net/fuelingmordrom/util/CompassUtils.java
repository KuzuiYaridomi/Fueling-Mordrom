package net.fuelingmordrom.util;

import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class CompassUtils {

    private static final long DISPLAY_INTERVAL_TICKS = 60;
    private static final Map<UUID, Long> lastDisplayTickMap = new HashMap<>();

    public static void tickCompassSubtitle(ServerPlayer player, long worldTick, BlockPos chestPos) {
        if (chestPos == null) return;

        long lastTick = lastDisplayTickMap.getOrDefault(player.getUUID(), 0L);
        if (worldTick - lastTick < DISPLAY_INTERVAL_TICKS) return;

        lastDisplayTickMap.put(player.getUUID(), worldTick);

        showSubtitleNow(player, chestPos);
    }

    public static void showSubtitleNow(ServerPlayer player, BlockPos chestPos) {
        if (chestPos == null) return;

        BlockPos playerPos = player.blockPosition();
        int dx = chestPos.getX() - playerPos.getX();
        int dy = chestPos.getY() - playerPos.getY();
        int dz = chestPos.getZ() - playerPos.getZ();

        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        String subtitle = String.format("Chest at [%d, %d, %d] (You are %.0f blocks away from freedom)",
                chestPos.getX(), chestPos.getY(), chestPos.getZ(), distance);

        player.displayClientMessage(Component.literal(subtitle), true);
    }
}



