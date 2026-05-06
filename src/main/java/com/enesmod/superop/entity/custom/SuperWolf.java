// src/main/java/com/enesmod/superop/entity/custom/SuperWolf.java
package com.enesmod.superop.entity.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class SuperWolf extends Wolf {
    public SuperWolf(EntityType<? extends Wolf> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false; // Kangallar bağlanamaz
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Wolf.createAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)       // 50 kalp
                .add(Attributes.MOVEMENT_SPEED, 0.4)
                .add(Attributes.ATTACK_DAMAGE, 10.0)     // 5 kalp
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0);
    }

    // Yavaşlatma etkisi, saldırı olayını LivingHurtEvent ile ekleyeceğiz
}