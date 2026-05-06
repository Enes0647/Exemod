// src/main/java/com/enesmod/superop/ability/abilities/elemental/FlameBreathAbility.java
package com.enesmod.superop.ability.abilities.elemental;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FlameBreathAbility extends AbstractAbility {

    public FlameBreathAbility() {
        super("Alev Nefesi");
    }

    @Override
    protected void onActivate(ServerPlayer player) {}
    @Override
    protected void onDeactivate(ServerPlayer player) {}
    @Override
    public void onUse(ServerPlayer player) {
        breatheFire(player);
    }

    @Override
    public void onHold(ServerPlayer player) {
        breatheFire(player);
    }

    private void breatheFire(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 start = player.getEyePosition().add(look.scale(1.5));
        double range = 3.0;
        Vec3 end = start.add(look.scale(range));

        // AABB taraması
        AABB area = new AABB(start, end).inflate(0.5);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player);
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().onFire(), 4.0f);
            target.setSecondsOnFire(3);
            // Geriye fırlat
            Vec3 knockback = player.position().subtract(target.position()).normalize().scale(0.8);
            target.setDeltaMovement(knockback.x, 0.4, knockback.z);
        }

        // Partikül efekti
        for (double t = 0; t < range; t += 0.2) {
            Vec3 pos = start.add(look.scale(t));
            player.serverLevel().sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 1, 0.1, 0.1, 0.1, 0.05);
            player.level().playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.5f, 1.5f);
        }
    }

    @Override
    protected void onTick(ServerPlayer player) {}
}