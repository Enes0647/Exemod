package com.enesmod.superop.ability.modes;

import com.enesmod.superop.ability.AbstractAbility;
import com.enesmod.superop.ability.AbilityManager;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class ModeManager {
    private final List<GameMode> modes;

    // 22=Z, 23=X, 24=C, 25=V tuş ID'leri
    private static final int KEY_Z = 22;
    private static final int KEY_X = 23;
    private static final int KEY_C = 24;
    private static final int KEY_V = 25;

    public ModeManager() {
        modes = new ArrayList<>();
        modes.add(new CombatMode());      // 1. Mod
        modes.add(new ElementalMode());   // 2. Mod
        modes.add(new DestructionMode()); // 3. Mod
        modes.add(new FriendMode());      // 4. Mod
        modes.add(new DivineMode());      // 5. Mod
    }

    public void switchMode(ServerPlayer player) {
        AbilityManager.PlayerAbilityData data =
                AbilityManager.getInstance().getPlayerData(player);

        // Önceki modun yeteneklerini deaktif et
        GameMode prevMode = modes.get(data.currentMode - 1);
        prevMode.deactivateAll(player);

        // Modu değiştir
        data.currentMode = (data.currentMode % 5) + 1;

        // Yeni modu bildir
        GameMode newMode = modes.get(data.currentMode - 1);
        player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal(
                        "§e§l⬡ §fMod " + data.currentMode + ": §6§l" + newMode.getName() + " §e§l⬡"
                )
        );
    }

    public void deactivateCurrentMode(ServerPlayer player) {
        AbilityManager.PlayerAbilityData data = AbilityManager.getInstance().getPlayerData(player);
        GameMode mode = modes.get(data.currentMode - 1);
        mode.deactivateAll(player);
    }

    public void handleModeAbility(ServerPlayer player, int keyCode, boolean isPressed, boolean isHolding) {
        AbilityManager.PlayerAbilityData data =
                AbilityManager.getInstance().getPlayerData(player);

        GameMode currentMode = modes.get(data.currentMode - 1);
        AbstractAbility ability = currentMode.getAbility(keyCode);

        if (ability == null) return;

        if (isHolding) {
            if (isPressed) {
                ability.hold(player);
            } else {
                ability.release(player);
            }
        } else if (isPressed) {
            if (ability instanceof com.enesmod.superop.ability.ToggleableAbility) {
                ability.toggle(player);
            } else {
                ability.use(player);
            }
        }
    }

    public void tick(ServerPlayer player) {
        AbilityManager.PlayerAbilityData data =
                AbilityManager.getInstance().getPlayerData(player);

        GameMode currentMode = modes.get(data.currentMode - 1);
        currentMode.tick(player);
    }

    public String getModeName(int modeId) {
        if (modeId < 1 || modeId > modes.size()) return "Bilinmeyen";
        return modes.get(modeId - 1).getName();
    }

    public List<String> getAbilityNames(int modeId) {
        if (modeId < 1 || modeId > modes.size()) return Collections.emptyList();
        return modes.get(modeId - 1).getAbilityNames();
    }
}

interface GameMode {
    String getName();
    AbstractAbility getAbility(int keyCode);
    List<String> getAbilityNames();
    void deactivateAll(ServerPlayer player);
    void tick(ServerPlayer player);
}