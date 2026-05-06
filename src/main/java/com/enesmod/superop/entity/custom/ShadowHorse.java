// src/main/java/com/enesmod/superop/entity/custom/ShadowHorse.java
package com.enesmod.superop.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class ShadowHorse extends Horse {
    public ShadowHorse(EntityType<? extends Horse> type, Level level) {
        super(type, level);
        // Netherite at zırhı (diamond'u temsilen)
        ItemStack armor = new ItemStack(Items.DIAMOND_HORSE_ARMOR);
        armor.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 10);
        this.setItemSlot(EquipmentSlot.CHEST, armor);
        this.setVariant(Variant.BLACK);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Horse.createAttributes()
                .add(Attributes.MAX_HEALTH, 80.0)
                .add(Attributes.MOVEMENT_SPEED, 1.0)    // çok hızlı
                .add(Attributes.JUMP_STRENGTH, 2.0);    // 6 blok zıplar
    }

    @Override
    public void tick() {
        super.tick();
        // Suyu buza, lavı obsidiyene çevir
        if (!this.level().isClientSide && this.isAlive()) {
            BlockPos below = this.blockPosition().below();
            if (this.level().getBlockState(below).is(Blocks.WATER)) {
                this.level().setBlock(below, Blocks.ICE.defaultBlockState(), 3);
            } else if (this.level().getBlockState(below).is(Blocks.LAVA)) {
                this.level().setBlock(below, Blocks.OBSIDIAN.defaultBlockState(), 3);
            }
        }
    }
}