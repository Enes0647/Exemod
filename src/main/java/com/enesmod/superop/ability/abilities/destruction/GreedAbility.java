// src/main/java/com/enesmod/superop/ability/abilities/destruction/GreedAbility.java
package com.enesmod.superop.ability.abilities.destruction;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.phys.AABB;

public class GreedAbility extends AbstractAbility {

    public GreedAbility() {
        super("Aç Gözlülük");
    }

    @Override protected void onActivate(ServerPlayer player) {}
    @Override protected void onDeactivate(ServerPlayer player) {}
    @Override public void onUse(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(15);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player)) {
            EvokerFangs fangs = new EvokerFangs(player.level(), target.getX(), target.getY(), target.getZ(), 0, 0, player);
            player.level().addFreshEntity(fangs);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1));
            target.hurt(player.damageSources().magic(), 20); // 10 kalp
        }
    }
    @Override protected void onTick(ServerPlayer player) {}
}