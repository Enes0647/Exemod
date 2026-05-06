package com.enesmod.superop.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import org.apache.commons.lang3.tuple.Pair;

public class ModConfig {
    public static final ForgeConfigSpec SERVER_CONFIG;
    public static final ServerConfig SERVER;

    static {
        final Pair<ServerConfig, ForgeConfigSpec> serverPair =
                new ForgeConfigSpec.Builder().configure(ServerConfig::new);
        SERVER_CONFIG = serverPair.getValue();
        SERVER = serverPair.getKey();
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.SERVER, SERVER_CONFIG);
    }

    public static class ServerConfig {
        public final ForgeConfigSpec.ConfigValue<String> PLAYER_NAME;
        public final ForgeConfigSpec.ConfigValue<String> SECRET_PASSWORD;

        ServerConfig(ForgeConfigSpec.Builder builder) {
            builder.push("authentication");

            PLAYER_NAME = builder
                    .comment("Özel yetenekleri kullanabilecek oyuncunun adı")
                    .define("playerName", "06Enes47");

            SECRET_PASSWORD = builder
                    .comment("Yeteneği aktif etmek için gereken şifre")
                    .define("secretPassword", "3ne$@rda");

            builder.pop();
        }
    }
}