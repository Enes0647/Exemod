// src/main/java/com/enesmod/superop/ability/abilities/elemental/IceAgeAbility.java
package com.enesmod.superop.ability.abilities.elemental;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class IceAgeAbility extends AbstractAbility {

    public IceAgeAbility() {
        super("Buzul Çağ");
    }

    @Override
    protected void onActivate(ServerPlayer player) {}
    @Override
    protected void onDeactivate(ServerPlayer player) {}
    @Override
    public void onUse(ServerPlayer player) {
        AABB area = new AABB(player.blockPosition()).inflate(15);
        List<LivingEntity> entities = player.level().getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player);
        for (LivingEntity entity : entities) {
            // 3x3x3 buz hapishanesi
            BlockPos center = entity.blockPosition();
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        BlockPos pos = center.offset(x, y, z);
                        if (player.level().getBlockState(pos).isAir()) {
                            player.level().setBlock(pos, Blocks.BLUE_ICE.defaultBlockState(), 3);
                        }
                    }
                }
            }
            // Entity'yi dondur
            if (entity instanceof Mob mob) {
                mob.setNoAi(true);
                mob.setDeltaMovement(0,0,0);
            }
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§b❄ Buzul Çağ!"));
    }

    @Override
    protected void onTick(ServerPlayer player) {}
}