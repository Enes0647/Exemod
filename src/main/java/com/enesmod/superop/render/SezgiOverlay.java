package com.enesmod.superop.render;

import com.enesmod.superop.SuperOPMod;
import com.enesmod.superop.client.ClientAbilityData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SuperOPMod.MOD_ID, value = Dist.CLIENT)
public class SezgiOverlay {

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        // Sezgi modu açık mı? (Client verisine bak)
        ClientAbilityData data = ClientAbilityData.getInstance();
        if (!data.isIntuitionActive()) return;

        GuiGraphics guiGraphics = event.getGuiGraphics();
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        AABB area = new AABB(
                player.getX() - 10, player.getY() - 5, player.getZ() - 10,
                player.getX() + 10, player.getY() + 5, player.getZ() + 10
        );

        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player)) {
            double dx = entity.getX() - player.getX();
            double dy = entity.getY() + entity.getEyeHeight() - player.getEyeHeight();
            double dz = entity.getZ() - player.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > 20 || distance < 0.1) continue;

            // Basit projeksiyon (gelişmiş değil ama iş görür)
            double yaw = Math.toRadians(player.getYRot());
            double cosYaw = Math.cos(yaw);
            double sinYaw = Math.sin(yaw);
            double relX = dx * cosYaw - dz * sinYaw;
            double relZ = dx * sinYaw + dz * cosYaw;

            int screenX = (int) (screenWidth / 2 + (relX / relZ) * (screenWidth / 2));
            int screenY = (int) (screenHeight / 2 - (dy / relZ) * (screenHeight / 2));

            // Ekran dışına taşanları kırp
            if (screenX < 0 || screenX > screenWidth || screenY < 0 || screenY > screenHeight) continue;

            // Yarı saydam parlama (beyaz kare)
            guiGraphics.fill(screenX - 4, screenY - 4, screenX + 4, screenY + 4, 0x80FFFFFF);
        }
    }
}