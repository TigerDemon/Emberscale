package com.silenttiger85.emberscale;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: toggle Emberscale flight on/off. */
public record ToggleFlightPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ToggleFlightPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(EmberscaleMod.MODID, "toggle_flight"));
    public static final StreamCodec<ByteBuf, ToggleFlightPayload> STREAM_CODEC = StreamCodec.unit(new ToggleFlightPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ToggleFlightPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ModEvents.toggleFlight(ctx.player()));
    }
}
