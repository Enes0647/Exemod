// src/main/java/com/enesmod/superop/network/packets/AbilityTogglePacket.java
package com.enesmod.superop.network.packets;

import com.enesmod.superop.client.ClientAbilityData;
import com.enesmod.superop.network.ModNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class AbilityTogglePacket {
    private final String abilityName;
    private final boolean active;

    public AbilityTogglePacket(String abilityName, boolean active) {
        this.abilityName = abilityName;
        this.active = active;
    }

    public AbilityTogglePacket(FriendlyByteBuf buf) {
        abilityName = buf.readUtf();
        active = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(abilityName);
        buf.writeBoolean(active);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Client tarafında toggle durumunu güncelle
            ClientAbilityData.getInstance().updateAbilityToggle(abilityName, active);
        });
        ctx.get().setPacketHandled(true);
    }

    public static void register() {
        ModNetwork.CHANNEL.messageBuilder(AbilityTogglePacket.class, ModNetwork.nextPacketId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(AbilityTogglePacket::encode)
                .decoder(AbilityTogglePacket::new)
                .consumerMainThread(AbilityTogglePacket::handle)
                .add();
    }
}