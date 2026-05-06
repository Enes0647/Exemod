// src/main/java/com/enesmod/superop/ability/modes/FriendMode.java
package com.enesmod.superop.ability.modes;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.abilities.friend.*;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

public class FriendMode implements GameMode {
    private final Map<Integer, AbstractAbility> abilities = new HashMap<>();

    public FriendMode() {
        abilities.put(22, new WolfArmyAbility());      // Z
        abilities.put(23, new AxolotlWorldAbility());  // X
        abilities.put(24, new ShadowHorseAbility());   // C
        abilities.put(25, new WardenCallAbility());    // V
    }

    @Override public String getName() { return "Dost Modu"; }
    @Override public AbstractAbility getAbility(int keyCode) { return abilities.get(keyCode); }
    @Override public List<String> getAbilityNames() {
        return Arrays.asList("Z: Kangal Ordusu", "X: Axsolot Dünyası", "C: Gölge At", "V: Warden");
    }
    @Override public void deactivateAll(ServerPlayer player) {
        abilities.values().forEach(a -> { if (a.isActive()) a.forceDeactivate(player); });
    }
    @Override public void tick(ServerPlayer player) {
        abilities.values().forEach(a -> { if (a.isActive()) a.tick(player); });
    }
}