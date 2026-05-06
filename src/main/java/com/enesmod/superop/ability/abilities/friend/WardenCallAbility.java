// src/main/java/com/enesmod/superop/ability/abilities/friend/WardenCallAbility.java
package com.enesmod.superop.ability.abilities.friend;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import com.enesmod.superop.entity.ModEntities;
import com.enesmod.superop.entity.custom.LoyalWarden;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;

public class WardenCallAbility extends AbstractAbility implements ToggleableAbility {
    private LoyalWarden warden;

    public WardenCallAbility() {
        super("Warden");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        warden = new LoyalWarden(ModEntities.LOYAL_WARDEN.get(), player.level());
        warden.setPos(player.getX(), player.getY(), player.getZ());
        // Oyuncuya saldırmaması için target null
        warden.setTarget(null);
        // Özel AI: oyuncuyu koru
        player.level().addFreshEntity(warden);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§0🔊 Warden çağrıldı!"));
        // Karanlık efekti (isteğe bağlı)
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        if (warden != null) {
            warden.discard();
        }
    }

    @Override public void onUse(ServerPlayer player) {}
    @Override protected void onTick(ServerPlayer player) {
        if (warden != null && warden.isAlive()) {
            warden.getNavigation().moveTo(player, 1.0);
        }
    }
}