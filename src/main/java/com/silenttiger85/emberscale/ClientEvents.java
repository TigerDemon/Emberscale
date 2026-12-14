package com.silenttiger85.emberscale;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client-only game-bus events. */
@EventBusSubscriber(modid = EmberscaleMod.MODID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (ClientSetup.TOGGLE_FLIGHT.consumeClick()) {
            PacketDistributor.sendToServer(new ToggleFlightPayload());
        }
    }
}
