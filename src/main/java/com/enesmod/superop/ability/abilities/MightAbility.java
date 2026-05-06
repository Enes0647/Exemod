package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class MightAbility extends AbstractAbility {

    private static final UUID MIGHT_HEALTH_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");
    private static final UUID MIGHT_ATTACK_UUID = UUID.fromString("b2c3d4e5-f6a7-8901-bcde-f12345678901");
    private static final UUID MIGHT_SPEED_UUID = UUID.fromString("c3d4e5f6-a7b8-9012-cdef-123456789012");
    private static final UUID MIGHT_JUMP_UUID = UUID.fromString("d4e5f6a7-b8c9-0123-defa-234567890123");
    private static final UUID MIGHT_DIG_UUID = UUID.fromString("e5f6a7b8-c9d0-1234-efab-345678901234");

    public MightAbility() {
        super("Kudret");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        applyMightBuffs(player);
        player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal("§4§l⚡ §fKudret modu etkinleştirildi!")
        );
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        removeMightBuffs(player);
        player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal("§8§l✦ Kudret modu devre dışı bırakıldı.")
        );
    }

    @Override
    public void onUse(ServerPlayer player) {
        // Toggle ile çalışır
    }

    private void applyMightBuffs(ServerPlayer player) {
        // Can artışı: 10 kalp = 20 HP normal, 50 kalp = 100 HP
        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.removeModifier(MIGHT_HEALTH_UUID);
            healthAttr.addPermanentModifier(
                    new AttributeModifier(MIGHT_HEALTH_UUID, "Might Health", 80.0,
                            AttributeModifier.Operation.ADDITION)
            );
            player.setHealth(player.getMaxHealth());  // Canı fulle
        }

        // Hasar artışı: 5x
        AttributeInstance attackAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            attackAttr.removeModifier(MIGHT_ATTACK_UUID);
            attackAttr.addPermanentModifier(
                    new AttributeModifier(MIGHT_ATTACK_UUID, "Might Attack", 4.0,
                            AttributeModifier.Operation.MULTIPLY_BASE)
            );
        }

        // Hız artışı: 3x (eğilme hariç)
        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(MIGHT_SPEED_UUID);
            speedAttr.addPermanentModifier(
                    new AttributeModifier(MIGHT_SPEED_UUID, "Might Speed", 2.0,
                            AttributeModifier.Operation.MULTIPLY_BASE)
            );
        }

        // Zıplama: 3x
        AttributeInstance jumpAttr = player.getAttribute(Attributes.JUMP_STRENGTH);
        if (jumpAttr != null) {
            jumpAttr.removeModifier(MIGHT_JUMP_UUID);
            jumpAttr.addPermanentModifier(
                    new AttributeModifier(MIGHT_JUMP_UUID, "Might Jump", 2.0,
                            AttributeModifier.Operation.MULTIPLY_BASE)
            );
        }

        // Kazma hızı: 3x
        AttributeInstance digAttr = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
        if (digAttr != null) {
            digAttr.removeModifier(MIGHT_DIG_UUID);
            digAttr.addPermanentModifier(
                    new AttributeModifier(MIGHT_DIG_UUID, "Might Dig", 2.0,
                            AttributeModifier.Operation.MULTIPLY_BASE)
            );
        }

        // Lavda yanmama
        player.getPersistentData().putBoolean("might_lava_immune", true);

        // Suda nefes alma
        player.getPersistentData().putBoolean("might_water_breathing", true);

        // Düşme hasarı bağışıklığı
        player.getPersistentData().putBoolean("might_fall_immune", true);

        // Geri tepme kaldırma
        player.getPersistentData().putBoolean("might_no_knockback", true);

        // Altın kalp bonusu
        player.setAbsorptionAmount(Math.min(player.getAbsorptionAmount() + 40, 40));
    }

    private void removeMightBuffs(ServerPlayer player) {
        // Tüm modifier'ları kaldır
        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.removeModifier(MIGHT_HEALTH_UUID);
            // Canı max cana göre düzelt
            if (player.getHealth() > player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        }

        player.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(MIGHT_ATTACK_UUID);
        player.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(MIGHT_SPEED_UUID);
        player.getAttribute(Attributes.JUMP_STRENGTH).removeModifier(MIGHT_JUMP_UUID);
        player.getAttribute(Attributes.BLOCK_BREAK_SPEED).removeModifier(MIGHT_DIG_UUID);

        player.getPersistentData().remove("might_lava_immune");
        player.getPersistentData().remove("might_water_breathing");
        player.getPersistentData().remove("might_fall_immune");
        player.getPersistentData().remove("might_no_knockback");

        player.setAbsorptionAmount(0);
    }

    @Override
    protected void onTick(ServerPlayer player) {
        // Eğilme kontrolü - eğilirken normal hız
        if (player.isCrouching()) {
            AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttr != null && speedAttr.getModifier(MIGHT_SPEED_UUID) != null) {
                speedAttr.removeModifier(MIGHT_SPEED_UUID);
            }
        } else {
            // Eğilme bırakıldığında hızı tekrar uygula
            AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttr != null && speedAttr.getModifier(MIGHT_SPEED_UUID) == null && isActive) {
                speedAttr.addPermanentModifier(
                        new AttributeModifier(MIGHT_SPEED_UUID, "Might Speed", 2.0,
                                AttributeModifier.Operation.MULTIPLY_BASE)
                );
            }
        }
    }
}