// src/main/java/com/enesmod/superop/ability/abilities/divine/TheRealEndingAbility.java
package com.enesmod.superop.ability.abilities.divine;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;

public class TheRealEndingAbility extends AbstractAbility {

    private boolean isActiveEnding = false;
    private int duration = 600; // 30 saniye * 20 tick
    private int tickCounter = 0;

    public TheRealEndingAbility() {
        super("Gerçek Son");
    }

    @Override protected void onActivate(ServerPlayer player) {}
    @Override protected void onDeactivate(ServerPlayer player) {}

    @Override
    public void onUse(ServerPlayer player) {
        if (!isActiveEnding) {
            startEnding(player);
        }
    }

    private void startEnding(ServerPlayer player) {
        isActiveEnding = true;
        tickCounter = 0;
        // Taht oluştur (netherite bloklardan basit)
        BlockPos below = player.blockPosition().below();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                player.level().setBlock(below.offset(x, 0, z), Blocks.NETHERITE_BLOCK.defaultBlockState(), 3);
            }
        }
        // Mesaj
        player.sendSystemMessage(Component.literal("§4§l✦ Bu Dünyada bana mutluluk yoksa... §kve benim yaşamamak için bir sebebim yoksa, bu dünyada kimse yaşayamaz, Bu Dünyanın GERÇEK SONUNU GETİRECEM.✦"));
        // Ölümsüzlük ver
        player.getAbilities().invulnerable = true;
        player.onUpdateAbilities();
    }

    @Override
    protected void onTick(ServerPlayer player) {
        if (!isActiveEnding) return;
        tickCounter++;
        if (tickCounter >= 40 && tickCounter % 2 == 0) { // 2 saniye sonra başla
            // 100x100 alana rastgele alev topları
            for (int i = 0; i < 5; i++) {
                double x = player.getX() + (Math.random() - 0.5) * 100;
                double z = player.getZ() + (Math.random() - 0.5) * 100;
                double y = player.getY() + 50 + Math.random() * 30;
                LargeFireball fireball = new LargeFireball(player.level(), player, 0, -1, 0, 4);
                fireball.setPos(x, y, z);
                player.level().addFreshEntity(fireball);
            }
        }
        if (tickCounter >= duration) {
            // Sonlandır
            isActiveEnding = false;
            player.getAbilities().invulnerable = false;
            player.onUpdateAbilities();
            player.sendSystemMessage(Component.literal("§8Son buldu..."));
        }
    }
}