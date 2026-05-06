package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import java.util.HashSet;
import java.util.Set;

public class DivineTravelerAbility extends AbstractAbility {

    private static final Set<Block> DAMAGING_BLOCKS = new HashSet<>();

    static {
        DAMAGING_BLOCKS.add(Blocks.MAGMA_BLOCK);
        DAMAGING_BLOCKS.add(Blocks.POINTED_DRIPSTONE);
        DAMAGING_BLOCKS.add(Blocks.CAMPFIRE);
        DAMAGING_BLOCKS.add(Blocks.SOUL_CAMPFIRE);
        DAMAGING_BLOCKS.add(Blocks.SOUL_SAND);
        DAMAGING_BLOCKS.add(Blocks.HONEY_BLOCK);
        DAMAGING_BLOCKS.add(Blocks.SLIME_BLOCK);
        DAMAGING_BLOCKS.add(Blocks.COBWEB);
    }

    public DivineTravelerAbility() {
        super("İlahi Gezgin");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal("§b§l✦ §fİlahi Gezgin etkinleştirildi!")
        );
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal("§8§l✦ İlahi Gezgin devre dışı bırakıldı.")
        );
    }

    @Override
    public void onUse(ServerPlayer player) {
        // Toggle ile açılıp kapanır
    }

    @Override
    protected void onTick(ServerPlayer player) {
        // Oyuncunun altındaki bloğu kontrol et
        BlockPos pos = player.blockPosition();
        BlockState belowState = player.level().getBlockState(pos.below());
        BlockState currentState = player.level().getBlockState(pos);

        // Su -> Buz
        if (belowState.getBlock() == Blocks.WATER || currentState.getBlock() == Blocks.WATER) {
            if (belowState.getFluidState().isSource()) {
                player.level().setBlock(pos.below(), Blocks.ICE.defaultBlockState(), 3);
            }
        }

        // Lav -> Obsidiyen
        if (belowState.getBlock() == Blocks.LAVA || currentState.getBlock() == Blocks.LAVA) {
            if (belowState.getFluidState().isSource()) {
                player.level().setBlock(pos.below(), Blocks.OBSIDIAN.defaultBlockState(), 3);
            }
        }

        // Hasar veren blok kontrolü
        BlockPos playerPos = player.blockPosition();
        BlockState blockAtPlayer = player.level().getBlockState(playerPos);

        if (DAMAGING_BLOCKS.contains(blockAtPlayer.getBlock())) {
            // Hasarı engelle (oyuncuyu biraz yukarı kaldır)
            player.setPos(player.getX(), playerPos.getY() + 0.1, player.getZ());
        }
    }
}