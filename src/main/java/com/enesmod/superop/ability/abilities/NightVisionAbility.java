// src/main/java/com/enesmod/superop/ability/abilities/NightVisionAbility.java
package com.enesmod.superop.ability.abilities;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class NightVisionAbility extends AbstractAbility implements ToggleableAbility {

    public NightVisionAbility() {
        super("Gece Görüşü");
    }

    @Override
    protected void onActivate(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    protected void onDeactivate(ServerPlayer player) {
        player.removeEffect(MobEffects.NIGHT_VISION);
    }

    @Override
    public void onUse(ServerPlayer player) {}

    @Override
    protected void onTick(ServerPlayer player) {}
}