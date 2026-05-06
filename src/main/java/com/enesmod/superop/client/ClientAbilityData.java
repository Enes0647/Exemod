// src/main/java/com/enesmod/superop/client/ClientAbilityData.java
package com.enesmod.superop.client;

import java.util.*;

public class ClientAbilityData {
    private static final ClientAbilityData INSTANCE = new ClientAbilityData();

    private String playerName = "";
    private boolean authorized = false;
    private boolean abilitiesActivated = false;
    private int currentMode = 1;
    private String currentModeName = "Savaş Modu";
    private List<String> modeAbilityNames = Arrays.asList("Z: Ok Yağmuru", "X: Alev Topu", "C: Lazer Işını", "V: Telekeniz");
    private List<String> activeToggleAbilities = new ArrayList<>();
    private boolean intuitionActive = false;

    public static ClientAbilityData getInstance() {
        return INSTANCE;
    }

    // ClientAbilityData içine:
    public void updateAbilityToggle(String abilityName, boolean active) {
        // Eğer aktif toggle listesinde varsa güncelle, yoksa ekle/çıkar
        if (active) {
            if (!activeToggleAbilities.contains("§a✔ " + abilityName)) {
                activeToggleAbilities.add("§a✔ " + abilityName);
            }
        } else {
            activeToggleAbilities.remove("§a✔ " + abilityName);
        }
    }


    // Sunucudan gelen paketle çağrılacak
    public void updateFromServer(boolean authorized, boolean abilitiesActivated, int mode,
                                 String modeName, List<String> abilityNames,
                                 List<String> activeToggles, boolean intuition) {
        this.authorized = authorized;
        this.abilitiesActivated = abilitiesActivated;
        this.currentMode = mode;
        this.currentModeName = modeName;
        this.modeAbilityNames = abilityNames;
        this.activeToggleAbilities = activeToggles;
        this.intuitionActive = intuition;
    }

    public boolean isPlayerAuthorized() { return authorized && abilitiesActivated; }
    public String getCurrentModeName() { return currentModeName; }
    public String[] getCurrentModeAbilityNames() { return modeAbilityNames.toArray(new String[0]); }
    public List<String> getActiveToggleAbilities() { return activeToggleAbilities; }
    public boolean isIntuitionActive() { return intuitionActive; }
}