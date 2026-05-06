// src/main/java/com/enesmod/superop/ability/abilities/divine/DomainExpansionAbility.java
package com.enesmod.superop.ability.abilities.divine;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DomainExpansionAbility extends AbstractAbility implements ToggleableAbility {

    private static final int RADIUS = 15;

    public DomainExpansionAbility() {
        super("Sonsuzluk Rüyası");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        // Küre duvarları ör (bedrock)
        Vec3 center = player.position();
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = -RADIUS; y <= RADIUS; y++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    if (x*x + y*y + z*z <= RADIUS*RADIUS && x*x + y*y + z*z > (RADIUS-3)*(RADIUS-3)) {
                        BlockPos pos = new BlockPos((int)center.x + x, (int)center.y + y, (int)center.z + z);
                        if (player.level().getBlockState(pos).isAir()) {
                            player.level().setBlock(pos, Blocks.BEDROCK.defaultBlockState(), 3);
                        }
                    }
                }
            }
        }
        // İçerdeki entity'leri dondur
        AABB inside = new AABB(center.add(-RADIUS, -RADIUS, -RADIUS), center.add(RADIUS, RADIUS, RADIUS));
        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, inside, e -> e != player)) {
            if (entity instanceof Mob mob) {
                mob.setNoAi(true);
            }
            entity.setDeltaMovement(0,0,0);
        }
        // Oyuncuya full can ve temizlik
        player.setHealth(player.getMaxHealth());
        player.removeAllEffects();
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§5🔮 Domain Expansion: Infinity Dream!"));
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        // Küre duvarlarını kaldır (RADIUS kadar döngü pahalı olabilir, ama yapalım)
        Vec3 center = player.position();
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = -RADIUS; y <= RADIUS; y++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    BlockPos pos = new BlockPos((int)center.x + x, (int)center.y + y, (int)center.z + z);
                    if (player.level().getBlockState(pos).getBlock() == Blocks.BEDROCK) {
                        player.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        // Entity'leri serbest bırak
        AABB inside = new AABB(center.add(-RADIUS, -RADIUS, -RADIUS), center.add(RADIUS, RADIUS, RADIUS));
        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, inside, e -> e != player)) {
            if (entity instanceof Mob mob) {
                mob.setNoAi(false);
            }
        }
    }

    @Override public void onUse(ServerPlayer player) {}

    @Override
    protected void onTick(ServerPlayer player) {
        // Her tick'te yeni entity'leri dondur (performans için 10 tick'te bir)
        if (player.tickCount % 10 == 0) {
            Vec3 center = player.position();
            AABB inside = new AABB(center.add(-RADIUS, -RADIUS, -RADIUS), center.add(RADIUS, RADIUS, RADIUS));
            for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, inside, e -> e != player)) {
                if (entity instanceof Mob mob && mob.isNoAi()) {
                    // Zaten dondurulmuş, ama tekrar kontrol
                    mob.setNoAi(true);
                } else if (entity instanceof Mob mob) {
                    mob.setNoAi(true);
                }
                entity.setDeltaMovement(0, 0, 0);
            }
        }
    }
}