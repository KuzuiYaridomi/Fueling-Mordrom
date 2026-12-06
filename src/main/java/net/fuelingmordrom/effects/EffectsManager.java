package net.fuelingmordrom.effects;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fuelingmordrom.network.ScarePayload;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Server side: sends scare effects to one player's client (see {@link ScarePayload}). Works in
 * singleplayer, LAN and on dedicated servers. The client half lives in {@code client/ClientEffects}.
 */
public final class EffectsManager {
    private EffectsManager() {}

    public static void jumpscare(ServerPlayer player) {
        send(player, new ScarePayload(ScarePayload.JUMPSCARE, 0, 0, 0));
    }

    public static void stopJumpscare(ServerPlayer player) {
        send(player, new ScarePayload(ScarePayload.STOP_JUMPSCARE, 0, 0, 0));
    }

    /** Pulls the player's view onto {@code target} for {@code ticks} ticks. */
    public static void cutscene(ServerPlayer player, Entity target, int ticks) {
        send(player, new ScarePayload(ScarePayload.CUTSCENE, target.getId(), ticks, 0));
    }

    public static void shake(ServerPlayer player, int ticks, float strength) {
        send(player, new ScarePayload(ScarePayload.SHAKE, 0, ticks, strength));
    }

    /** Writes FromHim.txt to the player's Downloads and crashes their game after {@code delayTicks}. */
    public static void fakeCrash(ServerPlayer player, int delayTicks) {
        send(player, new ScarePayload(ScarePayload.FAKE_CRASH, 0, delayTicks, 0));
    }

    /** Big text in the middle of the screen. */
    public static void title(ServerPlayer player, Component text, int fadeIn, int stay, int fadeOut) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut));
        player.connection.send(new ClientboundSetTitleTextPacket(text));
    }

    private static void send(ServerPlayer player, ScarePayload payload) {
        if (ServerPlayNetworking.canSend(player, ScarePayload.TYPE)) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
