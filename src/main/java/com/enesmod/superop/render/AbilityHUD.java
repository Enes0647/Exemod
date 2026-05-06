package com.enesmod.superop.render;

import com.enesmod.superop.SuperOPMod;
import com.enesmod.superop.ability.AbilityManager;
import com.enesmod.superop.ability.modes.ModeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = SuperOPMod.MOD_ID, value = Dist.CLIENT)
public class AbilityHUD {

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null) return;

        // Yetenek durumu verisini al
        // Not: Client tarafı veriyi sunucudan alman gerekir
        // Bu örnekte basitleştirilmiş

        GuiGraphics guiGraphics = event.getGuiGraphics();
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        // Sol orta kısımda yetenek isimleri
        int x = 10;
        int y = screenHeight / 3;

        // Mod adı
        String modeName = "§6§lMod: §fSavaş Modu";  // Veri sunucudan gelmeli
        guiGraphics.drawString(mc.font, Component.literal(modeName), x, y, 0xFFFFFF);
        y += 15;

        // Yetenek isimleri
        String[] abilities = {"§bZ: §fOk Yağmuru", "§bX: §fAlev Topu",
                "§bC: §fLazer Işını", "§bV: §fTelekeniz"};

        for (String ability : abilities) {
            guiGraphics.drawString(mc.font, Component.literal(ability), x, y, 0xCCCCCC);
            y += 12;
        }

        // Aktif toggle yetenekler
        y += 5;
        guiGraphics.drawString(mc.font, Component.literal("§7§oAktif Yetenekler:"), x, y, 0xAAAAAA);
        y += 12;

        // Örnek aktif yetenekler
        String[] activeAbilities = {"§a✓ İlahi Gezgin", "§c✗ Kudret (Kapalı)"};
        for (String active : activeAbilities) {
            guiGraphics.drawString(mc.font, Component.literal(active), x, y, 0xAAAAAA);
            y += 10;
        }
    }
}