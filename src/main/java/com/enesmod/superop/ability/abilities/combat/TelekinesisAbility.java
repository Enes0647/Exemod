package com.enesmod.superop.ability.abilities.combat;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;

public class TelekinesisAbility extends AbstractAbility {
    private Entity heldEntity = null;
    private static final double MAX_DISTANCE = 5.0;
    private static final double MIN_DISTANCE = 1.0;
    private double currentDistance = 3.0;

    public TelekinesisAbility() {
        super("Telekeniz");
    }

    @Override
    protected void onActivate(ServerPlayer player) {}

    @Override
    protected void onDeactivate(ServerPlayer player) {
        releaseEntity(player);
    }

    @Override
    public void onUse(ServerPlayer player) {
        if (heldEntity == null) {
            // Hedef al ve kaldır
            grabEntity(player);
        }
    }

    @Override
    public void onHold(ServerPlayer player) {
        if (heldEntity != null) {
            updateEntityPosition(player);
        }
    }

    @Override
    public void onRelease(ServerPlayer player) {
        // Scroll ile fırlatma yapılır (client tarafında özel işlem)
        if (heldEntity != null) {
            launchEntity(player);
        }
    }

    private void grabEntity(ServerPlayer player) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle();
        Vec3 targetPos = eyePos.add(lookVec.scale(MAX_DISTANCE));

        AABB searchBox = new AABB(eyePos, targetPos).inflate(1.0);

        Entity closestEntity = null;
        double closestDistance = Double.MAX_VALUE;

        for (Entity entity : player.level().getEntities(player, searchBox)) {
            if (entity instanceof LivingEntity && entity != player) {
                double dist = entity.distanceToSqr(player);
                if (dist < closestDistance) {
                    closestDistance = dist;
                    closestEntity = entity;
                }
            }
        }

        if (closestEntity != null) {
            heldEntity = closestEntity;
            heldEntity.setNoGravity(true);

            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("§b§l✦ §f" +
                            heldEntity.getName().getString() + " §7kaldırıldı! Fare tekerleği ile mesafe ayarla.")
            );
        }
    }

    private void updateEntityPosition(ServerPlayer player) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle();
        Vec3 targetPos = eyePos.add(lookVec.scale(currentDistance));

        heldEntity.teleportTo(targetPos.x, targetPos.y, targetPos.z);
        heldEntity.setDeltaMovement(0, 0, 0);
    }

    private void launchEntity(ServerPlayer player) {
        Vec3 lookVec = player.getLookAngle();
        heldEntity.setNoGravity(false);
        heldEntity.setDeltaMovement(lookVec.scale(3.0));
        heldEntity = null;

        player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal("§e§l✦ §fFırlatıldı!")
        );
    }

    public void scrollDistance(double scrollDelta) {
        currentDistance = Math.max(MIN_DISTANCE,
                Math.min(MAX_DISTANCE, currentDistance - scrollDelta * 0.5));
    }

    private void releaseEntity(ServerPlayer player) {
        if (heldEntity != null) {
            heldEntity.setNoGravity(false);
            heldEntity = null;
        }
    }

    @Override
    protected void onTick(ServerPlayer player) {
        if (heldEntity != null && !heldEntity.isAlive()) {
            heldEntity = null;
        }
    }
}