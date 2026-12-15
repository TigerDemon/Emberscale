package com.silenttiger85.emberscale;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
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

    /** Called when the server sends its config signature. Warns in chat if the two configs differ. */
    public static void onConfigSync(String serverSignature) {
        if (serverSignature.equals(Config.signature())) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.translatable("message.emberscale.config_mismatch"), false);
        }
    }
}
