// src/main/java/com/enesmod/superop/ability/abilities/LastDeathTPAbility.java
package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.AbilityManager;
import com.enesmod.superop.ability.ToggleableAbility;
import net.minecraft.server.level.ServerPlayer;

public class LastDeathTPAbility extends AbstractAbility {

    public LastDeathTPAbility() {
        super("Son Ölüme Işınlan");
    }

    @Override
    protected void onActivate(ServerPlayer player) {}

    @Override
    protected void onDeactivate(ServerPlayer player) {}

    @Override
    public void onUse(ServerPlayer player) {
        AbilityManager.PlayerAbilityData data = AbilityManager.getInstance().getPlayerData(player);
        if (data.lastDeathPos != null) {
            player.teleportTo(player.serverLevel(),
                    data.lastDeathPos.getX()+0.5, data.lastDeathPos.getY(), data.lastDeathPos.getZ()+0.5,
                    player.getYRot(), player.getXRot());
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§e⚰ Son ölüm noktasına ışınlandın."));
        } else {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§cHenüz bir ölüm kaydı yok."));
        }
    }

    @Override
    protected void onTick(ServerPlayer player) {}
}