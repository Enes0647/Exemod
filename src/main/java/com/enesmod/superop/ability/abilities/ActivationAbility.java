// src/main/java/com/enesmod/superop/ability/abilities/ActivationAbility.java
package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.AbilityManager;
import com.enesmod.superop.ability.ToggleableAbility;
import net.minecraft.server.level.ServerPlayer;

public class ActivationAbility extends AbstractAbility implements ToggleableAbility {

    public ActivationAbility() {
        super("Güç Etkinleştirme");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        AbilityManager.PlayerAbilityData data = AbilityManager.getInstance().getPlayerData(player);
        if (!data.passwordVerified) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§cÖnce şifre doğrulaması yapmalısın!"));
            this.isActive = false;
            return;
        }
        data.abilitiesActivated = true;
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§a§l✅ §fTüm yetenekler aktif!"));
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        AbilityManager.PlayerAbilityData data = AbilityManager.getInstance().getPlayerData(player);
        data.abilitiesActivated = false;
        // Tüm aktif yetenekleri kapat
        AbilityManager.getInstance().deactivateAll(player);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c§l⛔ §fGüçler devre dışı."));
    }

    @Override
    public void onUse(ServerPlayer player) {}

    @Override
    protected void onTick(ServerPlayer player) {}
}