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

    /** Shows how far the house is. Never the chest itself: finding the right one is the point. */
    public static void showSubtitleNow(ServerPlayer player, BlockPos housePos) {
        if (housePos == null) return;

        double distance = Math.sqrt(player.blockPosition().distSqr(housePos));
        String subtitle = distance < 12
            ? "Your freedom is here... somewhere."
            : String.format("You are %.0f blocks away from freedom", distance);

        player.displayClientMessage(Component.literal(subtitle), true);
    }
}



