// src/main/java/com/enesmod/superop/ability/abilities/DivineProtectionAbility.java
package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.AbilityManager;
import com.enesmod.superop.ability.ToggleableAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class DivineProtectionAbility extends AbstractAbility implements ToggleableAbility {

    private static final double PROTECTION_RADIUS = 3.0;
    private static final double CRUSH_RADIUS = 0.5; // Wall check

    public DivineProtectionAbility() {
        super("İlahi Koruma");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§5§l☥ §fİlahi Koruma etkinleştirildi!"));
        // İlahi Gezgin'i ve Kudret'in sıvı yürüme etkisini kapat
        AbilityManager abilityManager = AbilityManager.getInstance();
        AbstractAbility traveler = abilityManager.getKeyAbilityMap().get(1); // J
        if (traveler != null && traveler.isActive()) {
            traveler.forceDeactivate(player);
        }
        // Kudret sıvı etkilerini geçici olarak kapat (onTick içinde kontrol edeceğiz)
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§8☥ İlahi Koruma devre dışı."));
    }

    @Override
    public void onUse(ServerPlayer player) {
        // toggle zaten handle ediliyor
    }

    @Override
    protected void onTick(ServerPlayer player) {
        // Her tick'te koruma alanı oluştur
        Vec3 playerPos = player.position();
        AABB protectionArea = new AABB(
                playerPos.x - PROTECTION_RADIUS, playerPos.y - PROTECTION_RADIUS, playerPos.z - PROTECTION_RADIUS,
                playerPos.x + PROTECTION_RADIUS, playerPos.y + PROTECTION_RADIUS, playerPos.z + PROTECTION_RADIUS
        );

        // 1) Entity'leri it ve sıkışanları ez
        List<Entity> entities = player.level().getEntities(player, protectionArea, e -> e != player && e.isAlive());
        for (Entity entity : entities) {
            // Projectile'lar sekerek ya da yok olarak
            if (entity instanceof Projectile) {
                // Sekme efekti (basit: yönünü ters çevir ve hızlandır)
                Vec3 currentMovement = entity.getDeltaMovement();
                entity.setDeltaMovement(currentMovement.reverse().scale(1.5));
                continue;
            }

            // Entity'i itmeye çalış
            Vec3 direction = entity.position().subtract(playerPos).normalize();
            Vec3 pushTarget = playerPos.add(direction.scale(PROTECTION_RADIUS + 0.5));
            entity.teleportTo(pushTarget.x, pushTarget.y, pushTarget.z);
            // Eğer entity bir duvar ile oyuncu arasında sıkışırsa (yani itilemediyse) hasar ver
            if (entity.position().distanceTo(playerPos) < PROTECTION_RADIUS - 0.2) {
                // Sıkışma hasarı – 10 vuruşta ölsün (her tick'te 1/10 can)
                if (entity instanceof LivingEntity living) {
                    float maxHealth = living.getMaxHealth();
                    float damage = maxHealth / 10.0F;
                    living.hurt(player.damageSources().generic(), damage);
                }
            }
        }

        // 2) Sıvı bloklarını yok et (yaklaşan su/lav)
        BlockPos.betweenClosedStream(
                new BlockPos((int)(playerPos.x - PROTECTION_RADIUS), (int)(playerPos.y - PROTECTION_RADIUS), (int)(playerPos.z - PROTECTION_RADIUS)),
                new BlockPos((int)(playerPos.x + PROTECTION_RADIUS), (int)(playerPos.y + PROTECTION_RADIUS), (int)(playerPos.z + PROTECTION_RADIUS))
        ).forEach(pos -> {
            BlockState state = player.level().getBlockState(pos);
            if (state.getBlock() == Blocks.WATER || state.getBlock() == Blocks.LAVA) {
                player.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
        });

        // 3) Düşme hızını azalt (5 blok kala yavaşla)
        if (player.fallDistance > 0 && !player.onGround()) {
            double groundDistance = 0;
            BlockPos below = player.blockPosition().below();
            while (below.getY() > player.level().getMinBuildHeight() && player.level().getBlockState(below).isAir()) {
                below = below.below();
                groundDistance++;
            }
            if (groundDistance <= 5) {
                player.setDeltaMovement(player.getDeltaMovement().multiply(0.3, 0.3, 0.3));
                player.fallDistance = 0;
            }
        }
        if (player.tickCount % 5 == 0) {
            for (int i = 0; i < 36; i++) {
                double angle = i * 10 * Math.PI / 180;
                double x = player.getX() + Math.cos(angle) * PROTECTION_RADIUS;
                double z = player.getZ() + Math.sin(angle) * PROTECTION_RADIUS;
                player.serverLevel().sendParticles(ParticleTypes.ENCHANTED_HIT,
                        x, player.getY() + 1, z, 1, 0, 0, 0, 0);
            }
        }
    }
}