package com.enesmod.superop.ability.modes;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.ToggleableAbility;
import com.enesmod.superop.ability.abilities.combat.*;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class CombatMode implements GameMode {
    private final Map<Integer, AbstractAbility> abilities;

    public CombatMode() {
        abilities = new HashMap<>();
        abilities.put(22, new ArrowRainAbility());  // Z
        abilities.put(23, new FireballAbility());    // X
        abilities.put(24, new LaserBeamAbility());   // C
        abilities.put(25, new TelekinesisAbility()); // V
    }

    @Override
    public String getName() {
        return "Savaş Modu";
    }

    @Override
    public AbstractAbility getAbility(int keyCode) {
        return abilities.get(keyCode);
    }

    @Override
    public List<String> getAbilityNames() {
        return Arrays.asList(
                "Z: Ok Yağmuru",
                "X: Alev Topu",
                "C: Lazer Işını",
                "V: Telekeniz"
        );
    }

    @Override
    public void deactivateAll(ServerPlayer player) {
        for (AbstractAbility ability : abilities.values()) {
            if (ability.isActive()) {
                ability.forceDeactivate(player);
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        for (AbstractAbility ability : abilities.values()) {
            if (ability.isActive()) {
                ability.tick(player);
            }
        }
    }
}