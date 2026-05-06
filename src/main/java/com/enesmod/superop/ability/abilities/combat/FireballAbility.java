package com.enesmod.superop.ability.abilities.combat;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.phys.Vec3;

public class FireballAbility extends AbstractAbility {

    public FireballAbility() {
        super("Alev Topu");
    }

    @Override
    protected void onActivate(ServerPlayer player) {}

    @Override
    protected void onDeactivate(ServerPlayer player) {}

    @Override
    public void onUse(ServerPlayer player) {
        Vec3 lookVec = player.getLookAngle();
        Vec3 eyePos = player.getEyePosition();

        // Oyuncuya zarar vermeyen alev topu
        LargeFireball fireball = new LargeFireball(
                player.level(), player,
                lookVec.x * 2, lookVec.y * 2, lookVec.z * 2,
                2  // Patlama gücü
        );

        fireball.setPos(eyePos.x, eyePos.y, eyePos.z);

        player.level().addFreshEntity(fireball);

        // Ses efekti
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    @Override
    protected void onTick(ServerPlayer player) {}
}