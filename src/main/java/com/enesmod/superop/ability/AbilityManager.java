package com.enesmod.superop.ability;

import com.enesmod.superop.config.ModConfig;
import com.enesmod.superop.ability.abilities.*;
import com.enesmod.superop.ability.modes.ModeManager;
import com.enesmod.superop.network.ModNetwork;
import com.enesmod.superop.network.packets.SyncAbilityDataPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.enesmod.superop.SuperOPMod;

import java.util.*;

@Mod.EventBusSubscriber(modid = SuperOPMod.MOD_ID)
public class AbilityManager {
    private static AbilityManager instance;

    // Her oyuncu için yetenek durumu
    private final Map<UUID, PlayerAbilityData> playerData = new HashMap<>();

    // Yetenek eşlemeleri
    private final Map<Integer, AbstractAbility> keyAbilityMap = new HashMap<>();

    // Mod yöneticisi
    private final ModeManager modeManager;

    // Oyuncu adları seti (yetki kontrolü için)
    private final Set<String> authorizedPlayers = new HashSet<>();

    private AbilityManager() {
        modeManager = new ModeManager();
        registerAbilities();
        authorizedPlayers.add(ModConfig.SERVER.PLAYER_NAME.get().toLowerCase());
    }

    public static AbilityManager getInstance() {
        if (instance == null) {
            instance = new AbilityManager();
        }
        return instance;
    }

    public Map<Integer, AbstractAbility> getKeyAbilityMap() {
        return keyAbilityMap;
    }

    private void registerAbilities() {
        keyAbilityMap.put(0, new TeleportAbility());             // G
        keyAbilityMap.put(1, new DivineTravelerAbility());      // J
        keyAbilityMap.put(2, new MightAbility());               // K
        keyAbilityMap.put(3, new DivineProtectionAbility());    // L
        keyAbilityMap.put(4, new SixthSenseAbility());          // Ş
        keyAbilityMap.put(5, new IntuitionAbility());           // İ
        keyAbilityMap.put(6, new TimeStopAbility());            // Virgül
        keyAbilityMap.put(7, new ActivationAbility());          // Enter
        keyAbilityMap.put(8, new NightVisionAbility());         // *
        keyAbilityMap.put(11, new LastDeathTPAbility());        // 0
    }

    public void handleKeyPress(ServerPlayer player, int keyCode, boolean isPressed, boolean isHolding) {
        if (!isPlayerAuthorized(player)) return;

        PlayerAbilityData data = getPlayerData(player);
        if (!data.abilitiesActivated && keyCode != 7) return;   // Enter hariç kilitli

        // Waypoint işlemleri
        if (keyCode == 9 && isHolding) {
            handleWaypointSet(player);
            return;
        }
        if (keyCode == 10 && isHolding) {
            handleWaypointTP(player);
            return;
        }

        // Mod yetenekleri (Z,X,C,V)
        if (keyCode >= 22) {
            modeManager.handleModeAbility(player, keyCode, isPressed, isHolding);
            syncToClient(player);   // Mod yetenekleri her kullanımda güncelle
            return;
        }

        // Mod değiştir (B)
        if (keyCode == 21) {
            modeManager.switchMode(player);
            syncToClient(player);   // Mod değişince HUD güncelle
            return;
        }

        // Normal yetenek işleme
        AbstractAbility ability = keyAbilityMap.get(keyCode);
        if (ability == null) return;

        if (isHolding) {
            if (isPressed) {
                ability.hold(player);
            } else {
                ability.release(player);
            }
        } else if (isPressed) {
            if (ability instanceof ToggleableAbility) {
                ability.toggle(player);
            } else {
                ability.use(player);
            }
            syncToClient(player);   // Herhangi bir yetenek kullanıldığında HUD güncelle
        }
    }

    private void handleWaypointSet(ServerPlayer player) {
        // İstemciden WaypointPacket ile alınacak, şimdilik boş
    }

    private void handleWaypointTP(ServerPlayer player) {
        // İstemciden WaypointPacket ile alınacak, şimdilik boş
    }

    public boolean isPlayerAuthorized(Player player) {
        return authorizedPlayers.contains(player.getName().getString().toLowerCase());
    }

    public PlayerAbilityData getPlayerData(Player player) {
        return playerData.computeIfAbsent(player.getUUID(), k -> new PlayerAbilityData());
    }

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (getInstance().isPlayerAuthorized(player)) {
                // Hoşgeldin mesajı
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            getInstance().tickPlayer(player);
        }
    }

    private void tickPlayer(ServerPlayer player) {
        if (!isPlayerAuthorized(player)) return;
        PlayerAbilityData data = getPlayerData(player);
        if (!data.abilitiesActivated) return;

        for (AbstractAbility ability : keyAbilityMap.values()) {
            if (ability.isActive()) {
                ability.tick(player);
            }
        }
        modeManager.tick(player);
    }

    @SubscribeEvent
    public static void onChatMessage(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        String message = event.getMessage().getString();

        if (getInstance().isPlayerAuthorized(player)) {
            PlayerAbilityData data = getInstance().getPlayerData(player);
            if (!data.passwordVerified && message.equals(ModConfig.SERVER.SECRET_PASSWORD.get())) {
                data.passwordVerified = true;
                event.setCanceled(true);
                player.sendSystemMessage(Component.literal("§6§l✦ §e§lŞİFRE DOĞRULANDI! §6§l✦"));
                player.sendSystemMessage(Component.literal("§7ENTER tuşuna basarak yetenekleri etkinleştirebilirsin."));
            }
        }
    }

    // ---------- Yardımcı Metotlar ----------

    public void deactivateAll(ServerPlayer player) {
        for (AbstractAbility ability : keyAbilityMap.values()) {
            if (ability.isActive()) {
                ability.forceDeactivate(player);
            }
        }
        modeManager.deactivateCurrentMode(player);
        syncToClient(player);
    }

    public void setWaypoint(ServerPlayer player, int index) {
        PlayerAbilityData data = getPlayerData(player);
        data.waypoints.put(String.valueOf(index), new WaypointData(
                player.level().dimension().location().toString(),
                player.blockPosition()
        ));
        player.sendSystemMessage(Component.literal("§a📍 Waypoint " + index + " kaydedildi."));
        syncToClient(player);  // isteğe bağlı
    }

    public void tpToWaypoint(ServerPlayer player, int index) {
        PlayerAbilityData data = getPlayerData(player);
        WaypointData wp = data.waypoints.get(String.valueOf(index));
        if (wp == null) {
            player.sendSystemMessage(Component.literal("§cWaypoint " + index + " bulunamadı."));
            return;
        }
        player.teleportTo(player.serverLevel(), wp.position.getX() + 0.5, wp.position.getY(),
                wp.position.getZ() + 0.5, player.getYRot(), player.getXRot());
    }

    // ---------- Client Senkronizasyon ----------

    private void syncToClient(ServerPlayer player) {
        PlayerAbilityData data = getPlayerData(player);
        boolean authorized = isPlayerAuthorized(player) && data.abilitiesActivated;
        int mode = data.currentMode;
        String modeName = modeManager.getModeName(mode);
        List<String> abilityNames = modeManager.getAbilityNames(mode);

        List<String> activeToggles = new ArrayList<>();
        for (AbstractAbility ab : keyAbilityMap.values()) {
            if (ab.isActive()) {
                activeToggles.add("§a✔ " + ab.getName());
            }
        }

        boolean intuition = keyAbilityMap.get(5) != null && keyAbilityMap.get(5).isActive();

        SyncAbilityDataPacket packet = new SyncAbilityDataPacket(
                authorized,
                data.abilitiesActivated,
                mode,
                modeName,
                abilityNames,
                activeToggles,
                intuition
        );
        ModNetwork.sendToPlayer(packet, player);
    }

    // ---------- İç Sınıflar ----------

    public static class PlayerAbilityData {
        public boolean passwordVerified = false;
        public boolean abilitiesActivated = false;
        public int currentMode = 1;
        public Map<String, WaypointData> waypoints = new HashMap<>();
        public BlockPos lastDeathPos = null;
    }

    public static class WaypointData {
        public final String dimension;
        public final BlockPos position;

        public WaypointData(String dimension, BlockPos position) {
            this.dimension = dimension;
            this.position = position;
        }
    }

}