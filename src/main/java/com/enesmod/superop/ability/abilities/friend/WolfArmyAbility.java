// src/main/java/com/enesmod/superop/ability/abilities/friend/WolfArmyAbility.java
package com.enesmod.superop.ability.abilities.friend;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import com.enesmod.superop.entity.ModEntities;
import com.enesmod.superop.entity.custom.SuperWolf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WolfArmyAbility extends AbstractAbility implements ToggleableAbility {
    private List<Wolf> summonedWolves = new ArrayList<>();
    private static final UUID WOLF_HEALTH = UUID.randomUUID();
    private static final UUID WOLF_DAMAGE = UUID.randomUUID();

    public WolfArmyAbility() {
        super("Kangal Ordusu");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        for (int i = 0; i < 30; i++) {
            SuperWolf wolf = new SuperWolf(ModEntities.SUPER_WOLF.get(), player.level());
            wolf.setPos(player.getX() + (Math.random()-0.5)*5, player.getY(), player.getZ() + (Math.random()-0.5)*5);
            wolf.tame(player);
            wolf.setOwnerUUID(player.getUUID());
            // Attribute'leri güçlendir
            wolf.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(WOLF_HEALTH, "Bonus", 40, AttributeModifier.Operation.ADDITION));
            wolf.setHealth(wolf.getMaxHealth());
            wolf.getAttribute(Attributes.ATTACK_DAMAGE).addPermanentModifier(new AttributeModifier(WOLF_DAMAGE, "Bonus", 6, AttributeModifier.Operation.ADDITION));
            // Direnç, yenilenme, hız efektleri
            wolf.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 2, false, false));
            wolf.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, Integer.MAX_VALUE, 2, false, false));
            wolf.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, Integer.MAX_VALUE, 1, false, false));
            wolf.setCustomName(net.minecraft.network.chat.Component.literal("Kangal " + (i+1)));
            player.level().addFreshEntity(wolf);
            summonedWolves.add(wolf);
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§6🐺 30 Kangal çağrıldı!"));
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        for (Wolf wolf : summonedWolves) {
            if (wolf.isAlive()) wolf.discard();
        }
        summonedWolves.clear();
    }

    @Override public void onUse(ServerPlayer player) {}
    @Override protected void onTick(ServerPlayer player) {}
}