// src/main/java/com/enesmod/superop/ability/abilities/SixthSenseAbility.java
package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import com.enesmod.superop.util.SafeTeleportUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.enesmod.superop.SuperOPMod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = SuperOPMod.MOD_ID)
public class SixthSenseAbility extends AbstractAbility implements ToggleableAbility {

    public SixthSenseAbility() {
        super("Altıncı His");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§3§l👁 §fAltıncı His etkin!"));
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§8Altıncı His kapatıldı."));
    }

    @Override
    public void onUse(ServerPlayer player) {}

    // Hasar olayını dinleyip dodge yap
    @SubscribeEvent
    public static void onPlayerHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AbilityManager abilityManager = AbilityManager.getInstance();
        if (!abilityManager.isPlayerAuthorized(player)) return;

        AbstractAbility ability = abilityManager.getKeyAbilityMap().get(4); // Ş key id
        if (ability instanceof SixthSenseAbility sixthSense && sixthSense.isActive()) {
            // Dodge at
            if (shouldDodge(event.getSource())) {
                event.setCanceled(true);
                dodge(player, event.getSource());
            }
        }
    }

    private static boolean shouldDodge(DamageSource source) {
        // Fiziksel olmayan (iksir, büyü, komut) hasarları dodge'lama
        if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC) ||
                source.is(DamageTypes.WITHER) || source.is(DamageTypes.DRAGON_BREATH) ||
                source.is(DamageTypes.OUT_OF_WORLD)) {
            return false;
        }
        return true;
    }

    private static void dodge(ServerPlayer player, DamageSource source) {
        Level level = player.level();
        Random random = new Random();
        Vec3 currentPos = player.position();
        Vec3 tpPos;

        // Hasar tipine göre ışınlanma alanı
        if (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)) {
            // Yakın menzil: 1 blok X/Z rastgele
            tpPos = new Vec3(currentPos.x + (random.nextDouble() * 2 - 1),
                    currentPos.y,
                    currentPos.z + (random.nextDouble() * 2 - 1));
        } else if (source.is(DamageTypes.ARROW) || source.is(DamageTypes.THROWN) || source.is(DamageTypes.FIREBALL)) {
            // Menzilli: 5x5x5 alan
            tpPos = new Vec3(currentPos.x + (random.nextDouble() * 5 - 2.5),
                    currentPos.y + (random.nextDouble() * 5 - 2.5),
                    currentPos.z + (random.nextDouble() * 5 - 2.5));
        } else if (source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.PLAYER_EXPLOSION)) {
            // Patlama: 10x5x10 alan
            tpPos = new Vec3(currentPos.x + (random.nextDouble() * 10 - 5),
                    currentPos.y + (random.nextDouble() * 5 - 2.5),
                    currentPos.z + (random.nextDouble() * 10 - 5));
        } else {
            tpPos = currentPos.add(random.nextDouble()*2-1, random.nextDouble()*1-0.5, random.nextDouble()*2-1);
        }

        // Güvenli pozisyon bul ve ışınla
        BlockPos safePos = SafeTeleportUtil.findSafePosition(level, tpPos);
        player.teleportTo(safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.5f);
    }

    @Override
    protected void onTick(ServerPlayer player) {}
}