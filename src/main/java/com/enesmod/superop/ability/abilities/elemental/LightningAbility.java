// src/main/java/com/enesmod/superop/ability/abilities/elemental/LightningAbility.java
package com.enesmod.superop.ability.abilities.elemental;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class LightningAbility extends AbstractAbility {

    public LightningAbility() {
        super("Yıldırım");
    }

    @Override
    protected void onActivate(ServerPlayer player) {}
    @Override
    protected void onDeactivate(ServerPlayer player) {}
    @Override
    public void onUse(ServerPlayer player) {
        // Baktığı yere yıldırım çağır
        HitResult hit = player.pick(50, 0, false);
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hit;
            net.minecraft.world.entity.LightningBolt bolt = new net.minecraft.world.entity.LightningBolt(
                    net.minecraft.world.entity.EntityType.LIGHTNING_BOLT, player.level());
            bolt.moveTo(blockHit.getBlockPos().getX() + 0.5, blockHit.getBlockPos().getY(), blockHit.getBlockPos().getZ() + 0.5);
            player.level().addFreshEntity(bolt);
        }
    }

    @Override
    protected void onTick(ServerPlayer player) {}
}