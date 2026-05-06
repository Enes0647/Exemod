// src/main/java/com/enesmod/superop/network/packets/SyncAbilityDataPacket.java
package com.enesmod.superop.network.packets;

import com.enesmod.superop.client.ClientAbilityData;
import com.enesmod.superop.network.ModNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SyncAbilityDataPacket {
    private final boolean authorized;
    private final boolean abilitiesActivated;
    private final int currentMode;
    private final String modeName;
    private final List<String> abilityNames;
    private final List<String> activeToggles;
    private final boolean intuitionActive;

    public SyncAbilityDataPacket(boolean authorized, boolean abilitiesActivated, int currentMode,
                                 String modeName, List<String> abilityNames,
                                 List<String> activeToggles, boolean intuitionActive) {
        this.authorized = authorized;
        this.abilitiesActivated = abilitiesActivated;
        this.currentMode = currentMode;
        this.modeName = modeName;
        this.abilityNames = abilityNames;
        this.activeToggles = activeToggles;
        this.intuitionActive = intuitionActive;
    }

    public SyncAbilityDataPacket(FriendlyByteBuf buf) {
        authorized = buf.readBoolean();
        abilitiesActivated = buf.readBoolean();
        currentMode = buf.readInt();
        modeName = buf.readUtf();
        int size = buf.readInt();
        abilityNames = new ArrayList<>();
        for (int i = 0; i < size; i++) abilityNames.add(buf.readUtf());
        size = buf.readInt();
        activeToggles = new ArrayList<>();
        for (int i = 0; i < size; i++) activeToggles.add(buf.readUtf());
        intuitionActive = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(authorized);
        buf.writeBoolean(abilitiesActivated);
        buf.writeInt(currentMode);
        buf.writeUtf(modeName);
        buf.writeInt(abilityNames.size());
        for (String s : abilityNames) buf.writeUtf(s);
        buf.writeInt(activeToggles.size());
        for (String s : activeToggles) buf.writeUtf(s);
        buf.writeBoolean(intuitionActive);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // Sadece client tarafında işlenir
            ClientAbilityData.getInstance().updateFromServer(
                    authorized, abilitiesActivated, currentMode, modeName,
                    abilityNames, activeToggles, intuitionActive
            );
        });
        ctx.get().setPacketHandled(true);
    }

    public static void register() {
        ModNetwork.CHANNEL.messageBuilder(SyncAbilityDataPacket.class, ModNetwork.nextPacketId(), NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncAbilityDataPacket::encode)
                .decoder(SyncAbilityDataPacket::new)
                .consumerMainThread(SyncAbilityDataPacket::handle)
                .add();
    }
}