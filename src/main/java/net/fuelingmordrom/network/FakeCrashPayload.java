package net.fuelingmordrom.network;

import net.fuelingmordrom.FuelingMordromMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> client: tells the client to run the fake crash. Carries no data. */
public record FakeCrashPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<FakeCrashPayload> TYPE =
        new CustomPacketPayload.Type<>(FuelingMordromMod.id("trigger_fake_crash"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FakeCrashPayload> CODEC =
        StreamCodec.unit(new FakeCrashPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
