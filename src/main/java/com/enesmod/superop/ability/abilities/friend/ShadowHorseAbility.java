// src/main/java/com/enesmod/superop/ability/abilities/friend/ShadowHorseAbility.java
package com.enesmod.superop.ability.abilities.friend;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import com.enesmod.superop.entity.ModEntities;
import com.enesmod.superop.entity.custom.ShadowHorse;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

public class ShadowHorseAbility extends AbstractAbility implements ToggleableAbility {
    private ShadowHorse horse;

    public ShadowHorseAbility() {
        super("Gölge At");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        horse = new ShadowHorse(ModEntities.SHADOW_HORSE.get(), player.level());
        horse.setPos(player.getX(), player.getY()+1, player.getZ());
        horse.tameWithName(player);
        horse.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(1.0); // 20 blok/s
        horse.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH).setBaseValue(2.0);
        // Netherite at zırhı (koruma 10)
        ItemStack armor = new ItemStack(Items.DIAMOND_HORSE_ARMOR); // netherite at zırhı yok, diamond kullanalım ama koruma verelim
        armor.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 10);
        horse.setItemSlot(EquipmentSlot.CHEST, armor);
        horse.setCustomName(net.minecraft.network.chat.Component.literal("Gölge"));
        horse.setVariant(Variant.BLACK); // siyah renk
        player.level().addFreshEntity(horse);
        horse.setOwnerUUID(player.getUUID());
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§8🐎 Gölge At çağrıldı!"));
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        if (horse != null) horse.discard();
    }

    @Override public void onUse(ServerPlayer player) {}
    @Override protected void onTick(ServerPlayer player) {}
}