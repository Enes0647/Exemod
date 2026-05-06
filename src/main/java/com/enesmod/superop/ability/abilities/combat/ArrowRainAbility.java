package com.enesmod.superop.ability.abilities.combat;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;

public class ArrowRainAbility extends AbstractAbility {
    private static final int ARROWS_PER_BURST = 5;
    private static final double SPREAD = 0.5;

    public ArrowRainAbility() {
        super("Ok Yağmuru");
    }

    @Override
    protected void onActivate(ServerPlayer player) {}

    @Override
    protected void onDeactivate(ServerPlayer player) {}

    @Override
    public void onUse(ServerPlayer player) {
        spawnArrows(player);
    }

    @Override
    public void onHold(ServerPlayer player) {
        // Basılı tutunca daha hızlı ok yağdır
        if (player.tickCount % 2 == 0) {  // Her 2 tick'te bir
            spawnArrows(player);
        }
    }

    private void spawnArrows(ServerPlayer player) {
        Vec3 lookVec = player.getLookAngle();
        Vec3 playerPos = player.position();

        for (int i = 0; i < ARROWS_PER_BURST; i++) {
            // Okların spawn konumları - oyuncunun etrafında
            double offsetX = (Math.random() - 0.5) * SPREAD;
            double offsetY = 1.0 + (Math.random() * 2.0);
            double offsetZ = (Math.random() - 0.5) * SPREAD;

            Arrow arrow = new Arrow(player.level(), player);
            arrow.setPos(
                    playerPos.x + offsetX,
                    playerPos.y + offsetY,
                    playerPos.z + offsetZ
            );

            // Ok yönü
            Vec3 arrowDir = lookVec.add(
                    (Math.random() - 0.5) * 0.2,
                    (Math.random() - 0.5) * 0.2,
                    (Math.random() - 0.5) * 0.2
            ).normalize();

            arrow.shoot(arrowDir.x, arrowDir.y, arrowDir.z, 2.0f, 1.0f);
            arrow.setCritArrow(true);
            arrow.setPierceLevel((byte) 2);

            // 3 saniye sonra yok ol
            arrow.setNoPhysics(false);

            player.level().addFreshEntity(arrow);
        }

        // Ses efekti
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0f, 1.5f);
    }

    @Override
    protected void onTick(ServerPlayer player) {}
}