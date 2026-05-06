package com.enesmod.superop.keybind;

import com.enesmod.superop.SuperOPMod;
import com.enesmod.superop.network.ModNetwork;
import com.enesmod.superop.network.packets.KeyPressPacket;
import com.enesmod.superop.network.packets.WaypointPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = SuperOPMod.MOD_ID, value = Dist.CLIENT)
public class ModKeyBindings {
    // Temel tuşlar
    public static final KeyMapping KEY_G = new KeyMapping("key.superop.g", GLFW.GLFW_KEY_G, "key.categories.superop");
    public static final KeyMapping KEY_J = new KeyMapping("key.superop.j", GLFW.GLFW_KEY_J, "key.categories.superop");
    public static final KeyMapping KEY_K = new KeyMapping("key.superop.k", GLFW.GLFW_KEY_K, "key.categories.superop");
    public static final KeyMapping KEY_L = new KeyMapping("key.superop.l", GLFW.GLFW_KEY_L, "key.categories.superop");
    public static final KeyMapping KEY_S = new KeyMapping("key.superop.s", GLFW.GLFW_KEY_SEMICOLON, "key.categories.superop");
    public static final KeyMapping KEY_I = new KeyMapping("key.superop.i", GLFW.GLFW_KEY_I, "key.categories.superop");
    public static final KeyMapping KEY_COMMA = new KeyMapping("key.superop.comma", GLFW.GLFW_KEY_COMMA, "key.categories.superop");
    public static final KeyMapping KEY_ENTER = new KeyMapping("key.superop.enter", GLFW.GLFW_KEY_ENTER, "key.categories.superop");

    // Numpad tuşları
    public static final KeyMapping KEY_NUMPAD_MULTIPLY = new KeyMapping("key.superop.numpad_multiply", GLFW.GLFW_KEY_KP_MULTIPLY, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_SUBTRACT = new KeyMapping("key.superop.numpad_subtract", GLFW.GLFW_KEY_KP_SUBTRACT, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_ADD = new KeyMapping("key.superop.numpad_add", GLFW.GLFW_KEY_KP_ADD, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_0 = new KeyMapping("key.superop.numpad_0", GLFW.GLFW_KEY_KP_0, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_1 = new KeyMapping("key.superop.numpad_1", GLFW.GLFW_KEY_KP_1, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_2 = new KeyMapping("key.superop.numpad_2", GLFW.GLFW_KEY_KP_2, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_3 = new KeyMapping("key.superop.numpad_3", GLFW.GLFW_KEY_KP_3, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_4 = new KeyMapping("key.superop.numpad_4", GLFW.GLFW_KEY_KP_4, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_5 = new KeyMapping("key.superop.numpad_5", GLFW.GLFW_KEY_KP_5, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_6 = new KeyMapping("key.superop.numpad_6", GLFW.GLFW_KEY_KP_6, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_7 = new KeyMapping("key.superop.numpad_7", GLFW.GLFW_KEY_KP_7, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_8 = new KeyMapping("key.superop.numpad_8", GLFW.GLFW_KEY_KP_8, "key.categories.superop");
    public static final KeyMapping KEY_NUMPAD_9 = new KeyMapping("key.superop.numpad_9", GLFW.GLFW_KEY_KP_9, "key.categories.superop");

    // Yetenek tuşları
    public static final KeyMapping KEY_B = new KeyMapping("key.superop.b", GLFW.GLFW_KEY_B, "key.categories.superop");
    public static final KeyMapping KEY_Z = new KeyMapping("key.superop.z", GLFW.GLFW_KEY_Z, "key.categories.superop");
    public static final KeyMapping KEY_X = new KeyMapping("key.superop.x", GLFW.GLFW_KEY_X, "key.categories.superop");
    public static final KeyMapping KEY_C = new KeyMapping("key.superop.c", GLFW.GLFW_KEY_C, "key.categories.superop");
    public static final KeyMapping KEY_V = new KeyMapping("key.superop.v", GLFW.GLFW_KEY_V, "key.categories.superop");

    private static final Map<KeyMapping, Integer> KEY_TO_ID = new HashMap<>();
    private static final List<KeyMapping> HOLDABLE_KEYS = new ArrayList<>();

    static {
        int id = 0;
        KEY_TO_ID.put(KEY_G, id++);
        KEY_TO_ID.put(KEY_J, id++);
        KEY_TO_ID.put(KEY_K, id++);
        KEY_TO_ID.put(KEY_L, id++);
        KEY_TO_ID.put(KEY_S, id++);  // Ş tuşu için
        KEY_TO_ID.put(KEY_I, id++);
        KEY_TO_ID.put(KEY_COMMA, id++);
        KEY_TO_ID.put(KEY_ENTER, id++);
        KEY_TO_ID.put(KEY_NUMPAD_MULTIPLY, id++);
        KEY_TO_ID.put(KEY_NUMPAD_SUBTRACT, id++);
        KEY_TO_ID.put(KEY_NUMPAD_ADD, id++);
        KEY_TO_ID.put(KEY_NUMPAD_0, id++);
        KEY_TO_ID.put(KEY_NUMPAD_1, id++);
        KEY_TO_ID.put(KEY_NUMPAD_2, id++);
        KEY_TO_ID.put(KEY_NUMPAD_3, id++);
        KEY_TO_ID.put(KEY_NUMPAD_4, id++);
        KEY_TO_ID.put(KEY_NUMPAD_5, id++);
        KEY_TO_ID.put(KEY_NUMPAD_6, id++);
        KEY_TO_ID.put(KEY_NUMPAD_7, id++);
        KEY_TO_ID.put(KEY_NUMPAD_8, id++);
        KEY_TO_ID.put(KEY_NUMPAD_9, id++);
        KEY_TO_ID.put(KEY_B, id++);
        KEY_TO_ID.put(KEY_Z, id++);
        KEY_TO_ID.put(KEY_X, id++);
        KEY_TO_ID.put(KEY_C, id++);
        KEY_TO_ID.put(KEY_V, id++);

        // Basılı tutulabilen tuşlar
        HOLDABLE_KEYS.add(KEY_G);
        HOLDABLE_KEYS.add(KEY_Z);
        HOLDABLE_KEYS.add(KEY_X);
        HOLDABLE_KEYS.add(KEY_C);
        HOLDABLE_KEYS.add(KEY_V);
        HOLDABLE_KEYS.add(KEY_NUMPAD_SUBTRACT);
        HOLDABLE_KEYS.add(KEY_NUMPAD_ADD);
    }

    private static boolean isKeyDown(KeyMapping key) {
        long window = Minecraft.getInstance().getWindow().getWindow();
        return GLFW.glfwGetKey(window, key.getKey().getValue()) == GLFW.GLFW_PRESS;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        for (Map.Entry<KeyMapping, Integer> entry : KEY_TO_ID.entrySet()) {
            KeyMapping key = entry.getKey();
            int keyId = entry.getValue();

            if (key.consumeClick()) {
                // Tuş basıldı
                ModNetwork.sendToServer(new KeyPressPacket(keyId, true, false));
            }

            if (HOLDABLE_KEYS.contains(key) && isKeyDown(key)) {
                // Tuş basılı tutuluyor - her 5 tick'te bir gönder
                if (mc.player.tickCount % 5 == 0) {
                    ModNetwork.sendToServer(new KeyPressPacket(keyId, true, true));
                }
            }

            if (HOLDABLE_KEYS.contains(key) && !isKeyDown(key)) {
                // Basılı tutma bırakıldı
                if (mc.player.tickCount % 5 == 0) {
                    ModNetwork.sendToServer(new KeyPressPacket(keyId, false, true));
                }
            }
        }

        // Numpad kombinasyonu için
        if (isKeyDown(KEY_NUMPAD_SUBTRACT) || isKeyDown(KEY_NUMPAD_ADD)) {
            int numpadNumber = -1;
            KeyMapping[] numpadKeys = {KEY_NUMPAD_1, KEY_NUMPAD_2, KEY_NUMPAD_3, KEY_NUMPAD_4,
                    KEY_NUMPAD_5, KEY_NUMPAD_6, KEY_NUMPAD_7, KEY_NUMPAD_8, KEY_NUMPAD_9};
            for (int i = 0; i < numpadKeys.length; i++) {
                if (numpadKeys[i].consumeClick()) {
                    numpadNumber = i + 1;
                    break;
                }
            }
            if (numpadNumber != -1) {
                boolean setMode = isKeyDown(KEY_NUMPAD_SUBTRACT);
                ModNetwork.sendToServer(new WaypointPacket(numpadNumber, setMode));
            }
        }
    }

    @Mod.EventBusSubscriber(modid = SuperOPMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModBusEvents {
        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            for (KeyMapping key : KEY_TO_ID.keySet()) {
                event.register(key);
            }
        }
    }
}