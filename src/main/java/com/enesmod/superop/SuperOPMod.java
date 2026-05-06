package com.enesmod.superop;

import com.enesmod.superop.ability.AbilityManager;
import com.enesmod.superop.config.ModConfig;
import com.enesmod.superop.keybind.ModKeyBindings;
import com.enesmod.superop.network.ModNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(SuperOPMod.MOD_ID)
public class SuperOPMod {
    public static final String MOD_ID = "superopmod";
    public static final Logger LOGGER = LogManager.getLogger();

    public static SuperOPMod instance;

    public SuperOPMod() {
        instance = this;
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Ağ sistemini başlat
        ModNetwork.register();

        // Yetenek yöneticisini başlat
        AbilityManager.getInstance();

        // Config'i yükle
        ModConfig.register();

        // Event listener'ları kaydet
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(ModKeyBindings.class);

        LOGGER.info("Super OP Mod başarıyla yüklendi!");
    }
}