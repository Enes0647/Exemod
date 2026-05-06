// src/main/java/com/enesmod/superop/ability/abilities/TimeStopAbility.java
package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class TimeStopAbility extends AbstractAbility implements ToggleableAbility {

    public TimeStopAbility() {
        super("Zaman Durdurma");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§b§l⏸ §fZaman durduruldu!"));
        freezeAll(player.serverLevel(), player);
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        unfreezeAll(player.serverLevel(), player);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§7⏵ Zaman devam ediyor."));
    }

    @Override
    public void onUse(ServerPlayer player) {}

    private void freezeAll(Level level, Player exceptPlayer) {
        for (Entity entity : level.getEntities(null, new AABB(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE))) {
            if (entity == exceptPlayer || entity.is(exceptPlayer)) continue;
            if (entity instanceof Mob mob) {
                mob.setNoAi(true);
                mob.setDeltaMovement(0, 0, 0);
            } else if (entity instanceof LivingEntity) {
                entity.setDeltaMovement(0, 0, 0);
                entity.hurtMarked = true; // hareket etmez
            }
        }
    }

    private void unfreezeAll(Level level, Player exceptPlayer) {
        for (Entity entity : level.getEntities(null, new AABB(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE))) {
            if (entity == exceptPlayer) continue;
            if (entity instanceof Mob mob) {
                mob.setNoAi(false);
            }
        }
    }

    @Override
    protected void onTick(ServerPlayer player) {
        // Her tick'te tekrar dondurmayı garanti et (yeni entity'ler için)
        if (player.tickCount % 10 == 0) {
            freezeAll(player.serverLevel(), player);
        }
    }
}