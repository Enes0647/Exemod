// src/main/java/com/enesmod/superop/ability/abilities/divine/ThisIsMyEmpireAbility.java
package com.enesmod.superop.ability.abilities.divine;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.AbilityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.enesmod.superop.SuperOPMod;

public class ThisIsMyEmpireAbility extends AbstractAbility {

    public LivingEntity currentTarget = null;

    public ThisIsMyEmpireAbility() {
        super("This is my Empire");
    }

    @Override protected void onActivate(ServerPlayer player) {}
    @Override protected void onDeactivate(ServerPlayer player) { currentTarget = null; }

    @Override
    public void onUse(ServerPlayer player) {
        // Baktığı entity'i seç
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        AABB area = new AABB(eye, eye.add(look.scale(20))).inflate(1);
        LivingEntity target = player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player)
                .stream().findFirst().orElse(null);
        if (target != null) {
            currentTarget = target;
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§e⚡ Hedef seçildi: " + target.getName().getString()));
            // Yüzü oyuncuya dönsün, hareket etmesin
            if (target instanceof net.minecraft.world.entity.Mob mob) {
                mob.setNoAi(true); // geçici
            }
        }
    }

    // Oyuncunun sağ tıklamasını dinle (eğilme + sağ tık vs.)
    // Ama bu yetenek aktif değilken çalışmamalı. Global event dinleyelim.
    @Mod.EventBusSubscriber(modid = SuperOPMod.MOD_ID)
    public static class EmpireHandler {
        @SubscribeEvent
        public static void onPlayerInteract(PlayerInteractEvent.EntityInteract event) {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            AbilityManager abilityManager = AbilityManager.getInstance();
            if (!abilityManager.isPlayerAuthorized(player)) return;

            AbstractAbility empire = abilityManager.getKeyAbilityMap().get(24); // C tuşu (Divine mod C)
            if (!(empire instanceof ThisIsMyEmpireAbility empireAbility)) return;
            if (!empire.isActive()) return;

            if (event.getTarget() instanceof LivingEntity target && target == empireAbility.currentTarget && target.isAlive()) {
                // Sağ tık: Gönlünü al veya affet
                if (player.isCrouching()) {
                    // Eğil + sağ tık: Affet (AI'yi serbest bırak)
                    if (target instanceof net.minecraft.world.entity.Mob mob) {
                        mob.setNoAi(false);
                    }
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§7⚡ " + target.getName().getString() + " affedildi."));
                } else {
                    // Normal sağ tık: Gönlünü kazan (evcilleştir veya öldür)
                    if (target instanceof TamableAnimal tamable) {
                        tamable.tame(player);
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§a❤ " + target.getName().getString() + "'ın gönlü alındı!"));
                    } else {
                        // Evcilleştirilemezse öldür ve mesaj ver
                        target.hurt(player.damageSources().playerAttack(player), target.getMaxHealth());
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§c💀 " + target.getName().getString() + ", " + player.getName().getString() + "'ın gönlünü kazanamadı ve sonsuz acıya gönderildi…"));
                    }
                }
                empireAbility.currentTarget = null;
                event.setCanceled(true);
            }
        }
    }

    // Bu yeteneğin tam implementasyonu oldukça karmaşık, temel hatlarıyla bırakıp, şimdilik sadece hedefi seçme ve öldürme yapalım:
    // Eski metod kaldırıldı, event ile hallediliyor

    @Override protected void onTick(ServerPlayer player) {}
}