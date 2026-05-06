// src/main/java/com/enesmod/superop/entity/custom/LoyalWarden.java
package com.enesmod.superop.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class LoyalWarden extends Warden {
    @Nullable
    private UUID ownerUUID;

    public LoyalWarden(EntityType<? extends Warden> type, Level level) {
        super(type, level);
        this.setTarget(null);
    }

    public void setOwner(Player player) {
        this.ownerUUID = player.getUUID();
    }

    @Nullable
    public UUID getOwnerUUID() {
        return ownerUUID;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FollowOwnerGoal(this, 1.0, 10.0f, 2.0f, false));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        // Warden'ın kendi hedef belirleme AI'sını devre dışı bırakmak için ek goal'leri temizle veya override
    }

    @Override
    public boolean canTargetLiving(LivingEntity target) {
        // Zararsız moblara saldırmaz (opsiyonel)
        return super.canTargetLiving(target) && !(target instanceof net.minecraft.world.entity.animal.Animal);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Warden.createAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.ATTACK_DAMAGE, 30.0);
    }
}