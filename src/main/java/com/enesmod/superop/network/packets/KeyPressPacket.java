package com.enesmod.superop.network.packets;

import com.enesmod.superop.ability.AbilityManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class KeyPressPacket {
    private final int keyCode;
    private final boolean isPressed;
    private final boolean isHolding;

    public KeyPressPacket(int keyCode, boolean isPressed, boolean isHolding) {
        this.keyCode = keyCode;
        this.isPressed = isPressed;
        this.isHolding = isHolding;
    }

    public KeyPressPacket(FriendlyByteBuf buf) {
        this.keyCode = buf.readInt();
        this.isPressed = buf.readBoolean();
        this.isHolding = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(keyCode);
        buf.writeBoolean(isPressed);
        buf.writeBoolean(isHolding);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                AbilityManager.getInstance().handleKeyPress(player, keyCode, isPressed, isHolding);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}