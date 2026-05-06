// src/main/java/com/enesmod/superop/ability/modes/ElementalMode.java
package com.enesmod.superop.ability.modes;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.abilities.elemental.*;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

public class ElementalMode implements GameMode {
    private final Map<Integer, AbstractAbility> abilities = new HashMap<>();

    public ElementalMode() {
        abilities.put(22, new FlameBreathAbility()); // Z
        abilities.put(23, new LightningAbility());   // X
        abilities.put(24, new IceAgeAbility());      // C
        abilities.put(25, new DecayAbility());       // V
    }

    @Override public String getName() { return "Elemental Modu"; }
    @Override public AbstractAbility getAbility(int keyCode) { return abilities.get(keyCode); }
    @Override public List<String> getAbilityNames() {
        return Arrays.asList("Z: Alev Nefesi", "X: Yıldırım", "C: Buzul Çağ", "V: Çürüme");
    }
    @Override public void deactivateAll(ServerPlayer player) {
        abilities.values().forEach(a -> { if (a.isActive()) a.forceDeactivate(player); });
    }
    @Override public void tick(ServerPlayer player) {
        abilities.values().forEach(a -> { if (a.isActive()) a.tick(player); });
    }
}