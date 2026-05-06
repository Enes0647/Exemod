// src/main/java/com/enesmod/superop/network/packets/WaypointPacket.java
package com.enesmod.superop.network.packets;

import com.enesmod.superop.SuperOPMod;
import com.enesmod.superop.ability.AbilityManager;
import com.enesmod.superop.network.ModNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public class WaypointPacket {
    private final int numpadIndex; // 1-9
    private final boolean setMode; // true = set, false = tp

    public WaypointPacket(int numpadIndex, boolean setMode) {
        this.numpadIndex = numpadIndex;
        this.setMode = setMode;
    }

    public WaypointPacket(FriendlyByteBuf buf) {
        numpadIndex = buf.readInt();
        setMode = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(numpadIndex);
        buf.writeBoolean(setMode);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                AbilityManager manager = AbilityManager.getInstance();
                if (setMode) {
                    manager.setWaypoint(player, numpadIndex);
                } else {
                    manager.tpToWaypoint(player, numpadIndex);
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public static void register() {
        ModNetwork.CHANNEL.messageBuilder(WaypointPacket.class, ModNetwork.nextPacketId(), NetworkDirection.PLAY_TO_SERVER)
                .encoder(WaypointPacket::encode)
                .decoder(WaypointPacket::new)
                .consumerMainThread(WaypointPacket::handle)
                .add();
    }
}