// src/main/java/com/enesmod/superop/ability/abilities/friend/AxolotlWorldAbility.java
package com.enesmod.superop.ability.abilities.friend;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import com.enesmod.superop.entity.ModEntities;
import com.enesmod.superop.entity.custom.SuperAxolotl;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AxolotlWorldAbility extends AbstractAbility implements ToggleableAbility {
    private List<Axolotl> axolotls = new ArrayList<>();

    public AxolotlWorldAbility() {
        super("Axsolot Dünyası");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        for (int i = 0; i < 30; i++) {
            SuperAxolotl axo = new SuperAxolotl(ModEntities.SUPER_AXOLOTL.get(), player.level());
            axo.setPos(player.getX() + (Math.random()-0.5)*5, player.getY()+1, player.getZ() + (Math.random()-0.5)*5);
            axo.setCustomName(net.minecraft.network.chat.Component.literal("Axo " + i));
            // Uçma ve sadakat: NoGravity true, ve AI olarak takipçi (basitçe)
            axo.setNoGravity(true);
            axo.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(UUID.randomUUID(), "HP", 20, AttributeModifier.Operation.ADDITION));
            axo.setHealth(axo.getMaxHealth());
            axo.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 2));
            axo.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, Integer.MAX_VALUE, 2));
            // Takip AI (her tick'te owner'a doğru hareket)
            player.level().addFreshEntity(axo);
            axolotls.add(axo);
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§d🌸 Axolotl ordusu hazır!"));
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        axolotls.forEach(a -> a.discard());
        axolotls.clear();
    }

    @Override
    public void onUse(ServerPlayer player) {}

    @Override
    protected void onTick(ServerPlayer player) {
        // Her tick'te oyuncuyu takip etmelerini sağla
        for (Axolotl axo : axolotls) {
            if (axo.isAlive()) {
                axo.getNavigation().moveTo(player, 1.2);
            }
        }
    }
}