// src/main/java/com/enesmod/superop/ability/abilities/destruction/SeriousPunchAbility.java
package com.enesmod.superop.ability.abilities.destruction;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;

public class SeriousPunchAbility extends AbstractAbility {

    public SeriousPunchAbility() {
        super("Ağır Yumruk");
    }

    @Override protected void onActivate(ServerPlayer player) {}
    @Override protected void onDeactivate(ServerPlayer player) {}
    @Override public void onUse(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 start = player.getEyePosition();
        double range = 20;
        int[] damageValues = {100, 75, 50, 25, 15, 10}; // kalpten hasar, HP = kalp*2
        double[] sizes = {1, 2, 4, 8, 16, 20};

        for (int i = 0; i < sizes.length; i++) {
            double size = sizes[i];
            Vec3 center = start.add(look.scale(i * 2 + 1));
            AABB area = new AABB(center.x - size/2, center.y - size/2, center.z - size/2,
                    center.x + size/2, center.y + size/2, center.z + size/2);
            // Blokları yok et (bedrock hariç)
            for (BlockPos pos : BlockPos.betweenClosed((int)area.minX, (int)area.minY, (int)area.minZ,
                    (int)area.maxX, (int)area.maxY, (int)area.maxZ)) {
                if (player.level().getBlockState(pos).getBlock() != Blocks.BEDROCK) {
                    player.level().destroyBlock(pos, true);
                }
            }
            // Entity hasarı
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player)) {
                target.hurt(player.damageSources().playerAttack(player), damageValues[i] * 2);
            }
        }
    }
    @Override protected void onTick(ServerPlayer player) {}
}