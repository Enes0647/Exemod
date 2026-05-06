package com.enesmod.superop.network;

import com.enesmod.superop.SuperOPMod;
import com.enesmod.superop.network.packets.KeyPressPacket;
import com.enesmod.superop.network.packets.WaypointPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SuperOPMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static int nextPacketId() {
        return packetId++;
    }

    public static void register() {
        CHANNEL.messageBuilder(KeyPressPacket.class, nextPacketId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(KeyPressPacket::encode)
                .decoder(KeyPressPacket::new)
                .consumerMainThread(KeyPressPacket::handle)
                .add();
        WaypointPacket.register();
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToPlayer(Object packet, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

}