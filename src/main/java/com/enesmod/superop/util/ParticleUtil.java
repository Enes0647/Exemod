package com.enesmod.superop.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ParticleUtil {

    /**
     * Bir entity'nin etrafında yatay daire şeklinde partikül çıkarır.
     */
    public static void spawnCircle(Entity entity, ParticleOptions particle, double radius, int count) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            double x = entity.getX() + Math.cos(angle) * radius;
            double z = entity.getZ() + Math.sin(angle) * radius;
            double y = entity.getY() + entity.getBbHeight() / 2;
            level.sendParticles(particle, x, y, z, 1, 0, 0, 0, 0);
        }
    }

    /**
     * İki nokta arasına çizgi boyunca partikül yerleştirir.
     */
    public static void spawnLine(ServerLevel level, ParticleOptions particle, Vec3 start, Vec3 end, double step) {
        Vec3 direction = end.subtract(start);
        double length = direction.length();
        direction = direction.normalize();
        for (double d = 0; d < length; d += step) {
            Vec3 pos = start.add(direction.scale(d));
            level.sendParticles(particle, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        }
    }

    /**
     * Belirtilen konumda yarıçaplı bir küre şeklinde partikül patlaması.
     */
    public static void spawnBurst(ServerLevel level, ParticleOptions particle, Vec3 center, double radius, int count) {
        for (int i = 0; i < count; i++) {
            double theta = Math.random() * Math.PI * 2;
            double phi = Math.random() * Math.PI;
            double r = radius * Math.cbrt(Math.random());
            double x = center.x + r * Math.sin(phi) * Math.cos(theta);
            double y = center.y + r * Math.sin(phi) * Math.sin(theta);
            double z = center.z + r * Math.cos(phi);
            level.sendParticles(particle, x, y, z, 1, 0, 0, 0, 0);
        }
    }

    /**
     * Bir oyuncunun ayaklarına veya göz hizasına hızlı partikül efekti.
     */
    public static void spawnAtPlayer(ServerPlayer player, ParticleOptions particle, int count) {
        if (!(player.level() instanceof ServerLevel level)) return;
        level.sendParticles(particle, player.getX(), player.getY() + 0.2, player.getZ(), count, 0, 0, 0, 0.1);
    }

    // Sık kullanılan özel efektler
    public static void spawnDivineAura(ServerPlayer player) {
        spawnCircle(player, ParticleTypes.ENCHANTED_HIT, 3.0, 20);
    }

    public static void spawnLaserBeam(ServerLevel level, Vec3 from, Vec3 to) {
        spawnLine(level, ParticleTypes.END_ROD, from, to, 0.2);
    }

    public static void spawnFireBreath(ServerLevel level, Vec3 from, Vec3 direction, double range) {
        for (double d = 0; d < range; d += 0.3) {
            Vec3 pos = from.add(direction.scale(d));
            level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 1, 0.05, 0.05, 0.05, 0.02);
        }
    }
}