// src/main/java/com/enesmod/superop/ability/abilities/destruction/UniverseSlashAbility.java
package com.enesmod.superop.ability.abilities.destruction;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class UniverseSlashAbility extends AbstractAbility {

    public UniverseSlashAbility() {
        super("Evrenleri Kesen Kesik");
    }

    @Override protected void onActivate(ServerPlayer player) {}
    @Override protected void onDeactivate(ServerPlayer player) {}
    @Override public void onUse(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 start = player.getEyePosition();
        double range = 5;
        Vec3 end = start.add(look.scale(range));
        // Çizgi üzerindeki blokları ve entity'leri etkile
        for (double d = 0; d < range; d += 0.5) {
            Vec3 pos = start.add(look.scale(d));
            BlockPos blockPos = new BlockPos((int)pos.x, (int)pos.y, (int)pos.z);
            BlockState state = player.level().getBlockState(blockPos);
            // Her bloğu kır (bedrock dahil) ve item olarak düşür
            BlockEntity blockEntity = state.hasBlockEntity() ? player.level().getBlockEntity(blockPos) : null;
            Block.dropResources(state, player.level(), blockPos, blockEntity);
            player.level().setBlock(blockPos, Blocks.AIR.defaultBlockState(), 35);

            // Entity hasarı
            for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                    new net.minecraft.world.phys.AABB(blockPos).inflate(0.5), e -> e != player)) {
                target.hurt(player.damageSources().playerAttack(player), 120); // 60 kalp
            }
        }
    }
    @Override protected void onTick(ServerPlayer player) {}
}