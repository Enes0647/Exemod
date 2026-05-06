// src/main/java/com/enesmod/superop/ability/abilities/IntuitionAbility.java
package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

public class IntuitionAbility extends AbstractAbility implements ToggleableAbility {

    private static final int SCAN_RADIUS_XZ = 10;
    private static final int SCAN_RADIUS_Y = 10;

    public IntuitionAbility() {
        super("Sezgi Modu");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§9§l👁 §fSezgi Modu açıldı."));
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        // Tüm entity'lerden glowing'i kaldır (tick'te zaten kontrol edilecek)
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§8Sezgi Modu kapandı."));
    }

    @Override
    public void onUse(ServerPlayer player) {}

    @Override
    protected void onTick(ServerPlayer player) {
        // 5 tick interval kontrol
        if (player.tickCount % 5 != 0) return;

        AABB area = new AABB(
                player.getX() - SCAN_RADIUS_XZ, player.getY() - SCAN_RADIUS_Y, player.getZ() - SCAN_RADIUS_XZ,
                player.getX() + SCAN_RADIUS_XZ, player.getY() + SCAN_RADIUS_Y, player.getZ() + SCAN_RADIUS_XZ
        );

        for (Entity entity : player.level().getEntities(player, area, e -> e instanceof LivingEntity && e != player)) {
            if (entity instanceof LivingEntity living) {
                // Glowing efekti uygula, sürekli tazele
                living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
            }
        }

        // Alan dışındaki entity'lerin glowing etkisi zamanla kaybolur (zaten süreli)
    }
}