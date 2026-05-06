package com.enesmod.superop.ability.abilities.combat;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.ClipContext;

public class LaserBeamAbility extends AbstractAbility {
    private static final int LASER_RANGE = 30;
    private static final float LASER_DAMAGE = 4.0f;
    private static final int DAMAGE_INTERVAL = 6;  // 300ms = 6 tick

    public LaserBeamAbility() {
        super("Lazer Işını");
    }

    @Override
    protected void onActivate(ServerPlayer player) {}

    @Override
    protected void onDeactivate(ServerPlayer player) {}

    @Override
    public void onUse(ServerPlayer player) {
        fireLaser(player);
    }

    @Override
    public void onHold(ServerPlayer player) {
        // 300ms interval ile hasar ver
        if (player.tickCount % DAMAGE_INTERVAL == 0) {
            fireLaser(player);
        }
    }

    private void fireLaser(ServerPlayer player) {
        Vec3 startPos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle();
        Vec3 endPos = startPos.add(lookVec.scale(LASER_RANGE));

        // Ray trace - blokları ve entity'leri tespit et
        ClipContext blockContext = new ClipContext(
                startPos, endPos,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        );

        BlockHitResult blockHit = player.level().clip(blockContext);

        // En yakın hedefi bul
        Vec3 actualEnd = blockHit.getBlockPos().getCenter();
        EntityHitResult entityHit = getEntityHit(player, startPos, endPos);

        if (entityHit != null) {
            Entity target = entityHit.getEntity();
            if (target instanceof LivingEntity livingTarget) {
                // Hasar ver
                livingTarget.hurt(player.damageSources().playerAttack(player), LASER_DAMAGE);

                // Zehir 4 efekti
                livingTarget.addEffect(new MobEffectInstance(
                        MobEffects.POISON, 40, 3  // Seviye 4 = amplifier 3
                ));

                // Yakma efekti
                livingTarget.setSecondsOnFire(3);
            }
        }

        // Blok kırma
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            BlockPos hitPos = blockHit.getBlockPos();
            BlockState hitState = player.level().getBlockState(hitPos);

            // Netherite seviyesinde kazma gücü ile bloğu kır
            float hardness = hitState.getDestroySpeed(player.level(), hitPos);
            if (hardness >= 0 && hardness < 50) {  // Sadece kırılabilir bloklar
                player.level().destroyBlock(hitPos, true, player);
            }
        }

        // Partikül efekti - beacon benzeri ışın
        spawnLaserParticles(player, startPos,
                entityHit != null ? entityHit.getLocation() : blockHit.getLocation());

        // Ses efekti
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.3f, 2.0f);
    }

    private EntityHitResult getEntityHit(ServerPlayer player, Vec3 from, Vec3 to) {
        AABB searchBox = new AABB(from, to).inflate(0.5);

        for (Entity entity : player.level().getEntities(player, searchBox)) {
            if (entity instanceof LivingEntity && entity != player) {
                AABB entityBox = entity.getBoundingBox().inflate(0.3);
                if (entityBox.clip(from, to).isPresent()) {
                    return new EntityHitResult(entity, entityBox.clip(from, to).get());
                }
            }
        }

        return null;
    }

    private void spawnLaserParticles(ServerPlayer player, Vec3 from, Vec3 to) {
        Vec3 direction = to.subtract(from).normalize();
        double distance = from.distanceTo(to);

        for (double d = 0; d < distance; d += 0.5) {
            Vec3 particlePos = from.add(direction.scale(d));
            player.serverLevel().sendParticles(
                    ParticleTypes.END_ROD,
                    particlePos.x, particlePos.y, particlePos.z,
                    1, 0, 0, 0, 0
            );
        }
    }

    @Override
    protected void onTick(ServerPlayer player) {}
}