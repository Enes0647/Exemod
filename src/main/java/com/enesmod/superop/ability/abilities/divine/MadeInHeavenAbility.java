// src/main/java/com/enesmod/superop/ability/abilities/divine/MadeInHeavenAbility.java
package com.enesmod.superop.ability.abilities.divine;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MadeInHeavenAbility extends AbstractAbility {

    public MadeInHeavenAbility() {
        super("Made In Heaven");
    }

    @Override protected void onActivate(ServerPlayer player) {}
    @Override protected void onDeactivate(ServerPlayer player) {}
    @Override public void onUse(ServerPlayer player) {
        // Baktığı entity'i al
        Vec3 look = player.getLookAngle();
        Vec3 eye = player.getEyePosition();
        AABB area = new AABB(eye, eye.add(look.scale(30))).inflate(1);
        LivingEntity target = player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player)
                .stream().findFirst().orElse(null);
        if (target != null) {
            // Bedrock altına ışınla
            target.teleportTo(target.getX(), -64, target.getZ());
            // Beyaz ışık efekti
            player.serverLevel().sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY(), target.getZ(), 20, 1,1,1,0.1);
        }
    }
    @Override protected void onTick(ServerPlayer player) {}
}