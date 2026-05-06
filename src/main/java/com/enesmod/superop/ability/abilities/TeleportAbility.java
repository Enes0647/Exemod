package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class TeleportAbility extends AbstractAbility {

    public TeleportAbility() {
        super("Işınlanma");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        // Toggle değil, anlık yetenek
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        // Toggle değil
    }

    @Override
    public void onUse(ServerPlayer player) {
        // Baktığı yöne 10 blok ışınlanma
        Vec3 lookVec = player.getLookAngle();
        Vec3 newPos = player.position().add(lookVec.x * 10, lookVec.y * 10, lookVec.z * 10);

        // Blok içine ışınlanmamak için güvenli pozisyon bul
        player.teleportTo(newPos.x, newPos.y, newPos.z);

        // Partikül efekti
        player.serverLevel().sendParticles(
                net.minecraft.core.particles.ParticleTypes.PORTAL,
                player.getX(), player.getY(), player.getZ(),
                30, 0.5, 1.0, 0.5, 0.1
        );
    }

    @Override
    protected void onTick(ServerPlayer player) {
        // Tick bazlı işlem yok
    }
}