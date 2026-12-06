package net.fuelingmordrom.network;

import io.netty.buffer.ByteBuf;
import net.fuelingmordrom.FuelingMordromMod;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server -> client: play a scare effect on this player's screen. Before the port, server code poked
 * client statics directly, which only worked for the host in singleplayer.
 *
 * @param action   one of the constants below
 * @param entityId entity to look at (CUTSCENE only)
 * @param ticks    duration (CUTSCENE, SHAKE) or delay before crashing (FAKE_CRASH)
 * @param strength shake strength (SHAKE only)
 */
public record ScarePayload(int action, int entityId, int ticks, float strength) implements CustomPacketPayload {
    public static final int JUMPSCARE = 0;
    public static final int STOP_JUMPSCARE = 1;
    public static final int CUTSCENE = 2;
    public static final int FAKE_CRASH = 3;
    public static final int SHAKE = 4;

    public static final Type<ScarePayload> TYPE = new Type<>(FuelingMordromMod.id("scare"));

    public static final StreamCodec<ByteBuf, ScarePayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ScarePayload::action,
        ByteBufCodecs.VAR_INT, ScarePayload::entityId,
        ByteBufCodecs.VAR_INT, ScarePayload::ticks,
        ByteBufCodecs.FLOAT, ScarePayload::strength,
        ScarePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
