// src/main/java/com/enesmod/superop/ability/abilities/elemental/DecayAbility.java
package com.enesmod.superop.ability.abilities.elemental;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class DecayAbility extends AbstractAbility {

    public DecayAbility() {
        super("Çürüme");
    }

    @Override
    protected void onActivate(ServerPlayer player) {}
    @Override
    protected void onDeactivate(ServerPlayer player) {}
    @Override
    public void onUse(ServerPlayer player) {
        int radius = 20;
        BlockPos center = player.blockPosition();
        AABB area = new AABB(center).inflate(radius);

        // Mob'lara wither efekti
        List<LivingEntity> entities = player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player);
        for (LivingEntity entity : entities) {
            entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 3)); // 10 saniye wither 4
        }

        // Blok dönüşümleri
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            BlockState state = player.level().getBlockState(pos);
            Block block = state.getBlock();
            if (block instanceof GrassBlock) {
                player.level().setBlock(pos, Blocks.DIRT.defaultBlockState(), 3);
            } else if (block instanceof LeavesBlock) {
                player.level().removeBlock(pos, false);
            } else if (block == Blocks.OAK_LOG || block == Blocks.BIRCH_LOG || block == Blocks.SPRUCE_LOG) {
                player.level().setBlock(pos, Blocks.STRIPPED_OAK_LOG.defaultBlockState(), 3);
            } else if (block == Blocks.WATER) {
                player.level().setBlock(pos, Blocks.GRAY_STAINED_GLASS.defaultBlockState(), 3);
            } else if (block instanceof SnowLayerBlock || block == Blocks.SNOW) {
                player.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            } else if (block == Blocks.ICE || block == Blocks.FROSTED_ICE) {
                player.level().setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
            } else if (block instanceof TorchBlock || block instanceof WallTorchBlock) {
                player.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            } else if (block instanceof RedStoneWireBlock || block instanceof RepeaterBlock) {
                player.level().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
        }

        // Partiküller
        player.serverLevel().sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY()+1, player.getZ(),
                100, radius/2, radius/2, radius/2, 0.05);
    }

    @Override
    protected void onTick(ServerPlayer player) {}
}