// src/main/java/com/enesmod/superop/ability/modes/DivineMode.java
package com.enesmod.superop.ability.modes;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.abilities.divine.*;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

public class DivineMode implements GameMode {
    private final Map<Integer, AbstractAbility> abilities = new HashMap<>();

    public DivineMode() {
        abilities.put(22, new MadeInHeavenAbility());          // Z
        abilities.put(23, new DomainExpansionAbility());       // X
        abilities.put(24, new ThisIsMyEmpireAbility());        // C
        abilities.put(25, new TheRealEndingAbility());         // V
    }

    @Override public String getName() { return "İlahi Mod"; }
    @Override public AbstractAbility getAbility(int keyCode) { return abilities.get(keyCode); }
    @Override public List<String> getAbilityNames() {
        return Arrays.asList("Z: Made In Heaven", "X: Infinity Dream", "C: This is my Empire", "V: The Real Ending");
    }
    @Override public void deactivateAll(ServerPlayer player) {
        abilities.values().forEach(a -> { if (a.isActive()) a.forceDeactivate(player); });
    }
    @Override public void tick(ServerPlayer player) {
        abilities.values().forEach(a -> { if (a.isActive()) a.tick(player); });
    }
}