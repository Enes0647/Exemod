// src/main/java/com/enesmod/superop/entity/ModEntityRenderers.java (client altına)
package com.enesmod.superop.entity;

import com.enesmod.superop.SuperOPMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.AxolotlRenderer;
import net.minecraft.client.renderer.entity.HorseRenderer;
import net.minecraft.client.renderer.entity.WardenRenderer;
import net.minecraft.client.model.geom.ModelLayers;

@Mod.EventBusSubscriber(modid = SuperOPMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModEntityRenderers {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SUPER_WOLF.get(), WolfRenderer::new);
        event.registerEntityRenderer(ModEntities.SUPER_AXOLOTL.get(), AxolotlRenderer::new);
        event.registerEntityRenderer(ModEntities.SHADOW_HORSE.get(), HorseRenderer::new);
        event.registerEntityRenderer(ModEntities.LOYAL_WARDEN.get(), WardenRenderer::new);
    }
}