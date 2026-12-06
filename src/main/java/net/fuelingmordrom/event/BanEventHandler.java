package net.fuelingmordrom.event;

import net.fuelingmordrom.progression.ProgressionManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.text.Text;

public class BanEventHandler {
    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.getPlayer();
            var progression = ProgressionManager.get(player);
            if (progression.isBanned()) {
    String reason = progression.getBanReason().isEmpty() ? "You failed" : progression.getBanReason();
    player.networkHandler.disconnect(Text.literal(reason));
}
        });
    }
}

