package com.dfined.minecraft.create.network;

import com.dfined.minecraft.create.TinyCreate;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = TinyCreate.MODID, bus = EventBusSubscriber.Bus.MOD)
public class TinyCreateNetworkHandler {

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(TinyCreate.MODID).versioned("1.0");

        // Client → Server packets
        registrar.playToServer(
                LinkSyncPacket.TYPE, LinkSyncPacket.STREAM_CODEC, LinkSyncPacket::handle
        );
        registrar.playToServer(
                InductorTickSync.TYPE, InductorTickSync.STREAM_CODEC, InductorTickSync::handle
        );
        registrar.playToServer(
                AccumulatorTickSync.TYPE, AccumulatorTickSync.STREAM_CODEC, AccumulatorTickSync::handle
        );
        registrar.playToServer(
                PulseLengthenerTickSync.TYPE, PulseLengthenerTickSync.STREAM_CODEC, PulseLengthenerTickSync::handle
        );
        registrar.playToServer(
                PulseTimerSync.TYPE, PulseTimerSync.STREAM_CODEC, PulseTimerSync::handle
        );
    }

    public static void sendToClient(CustomPacketPayload packet, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    public static void sendToServer(CustomPacketPayload packet) {
        PacketDistributor.sendToServer(packet);
    }
}
