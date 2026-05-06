// src/main/java/com/enesmod/superop/ability/abilities/destruction/DashAbility.java
package com.enesmod.superop.ability.abilities.destruction;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;

public class DashAbility extends AbstractAbility {

    public DashAbility() {
        super("İleri Atılma");
    }

    @Override protected void onActivate(ServerPlayer player) {}
    @Override protected void onDeactivate(ServerPlayer player) {}
    @Override public void onUse(ServerPlayer player) {
        Vec3 direction = new Vec3(player.getLookAngle().x, 0, player.getLookAngle().z).normalize();
        Vec3 start = player.position();

        // 3x3 blok kırma + ilerleme
        for (int i = 1; i <= 15; i++) {
            Vec3 checkPos = start.add(direction.scale(i));
            // Blok kır
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos pos = new BlockPos((int) checkPos.x + dx, (int) player.getY() + dy, (int) checkPos.z + dx);
                    if (player.level().getBlockState(pos).getBlock() != Blocks.BEDROCK) {
                        player.level().destroyBlock(pos, true);
                    }
                }
            }
            // Entity çarpma kontrolü
            AABB collisionBox = new AABB(checkPos.x-0.5, checkPos.y, checkPos.z-0.5, checkPos.x+0.5, checkPos.y+2, checkPos.z+0.5);
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, collisionBox, e -> e != player)) {
                target.hurt(player.damageSources().playerAttack(player), 45 * 2); // 45 kalp = 90 HP
                // Savurma
                target.setDeltaMovement(direction.scale(3).add(0, 0.5, 0));
            }
        }

        // Sonunda çarpma olmadıysa patla
        Vec3 end = start.add(direction.scale(15));
        if (player.level().getEntitiesOfClass(LivingEntity.class, new AABB(end.x-1, end.y, end.z-1, end.x+1, end.y+2, end.z+1), e -> e != player).isEmpty()) {
            // Patlama hasarı
            player.level().explode(player, end.x, end.y, end.z, 4.0f, Level.ExplosionInteraction.NONE);
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, new AABB(end).inflate(4), e -> e != player)) {
                target.hurt(player.damageSources().playerAttack(player), 50); // 25 kalp
            }
        }

        player.teleportTo(end.x, end.y, end.z);
    }
    @Override protected void onTick(ServerPlayer player) {}
}