// src/main/java/com/enesmod/superop/ability/modes/DestructionMode.java
package com.enesmod.superop.ability.modes;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.abilities.destruction.*;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

public class DestructionMode implements GameMode {
    private final Map<Integer, AbstractAbility> abilities = new HashMap<>();

    public DestructionMode() {
        abilities.put(22, new DashAbility());       // Z
        abilities.put(23, new SeriousPunchAbility()); // X
        abilities.put(24, new UniverseSlashAbility()); // C
        abilities.put(25, new GreedAbility());      // V
    }

    @Override public String getName() { return "Yıkım Modu"; }
    @Override public AbstractAbility getAbility(int keyCode) { return abilities.get(keyCode); }
    @Override public List<String> getAbilityNames() {
        return Arrays.asList("Z: İleri Atılma", "X: Ağır Yumruk", "C: Evrenleri Kesen Kesik", "V: Aç Gözlülük");
    }
    @Override public void deactivateAll(ServerPlayer player) {
        abilities.values().forEach(a -> { if (a.isActive()) a.forceDeactivate(player); });
    }
    @Override public void tick(ServerPlayer player) {
        abilities.values().forEach(a -> { if (a.isActive()) a.tick(player); });
    }
}