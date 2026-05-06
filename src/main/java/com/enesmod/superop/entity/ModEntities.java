// src/main/java/com/enesmod/superop/entity/ModEntities.java
package com.enesmod.superop.entity;

import com.enesmod.superop.SuperOPMod;
import com.enesmod.superop.entity.custom.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SuperOPMod.MOD_ID);

    public static final RegistryObject<EntityType<SuperWolf>> SUPER_WOLF =
            ENTITY_TYPES.register("super_wolf", () ->
                    EntityType.Builder.of(SuperWolf::new, MobCategory.CREATURE)
                            .sized(0.7f, 0.85f).build("super_wolf"));

    public static final RegistryObject<EntityType<SuperAxolotl>> SUPER_AXOLOTL =
            ENTITY_TYPES.register("super_axolotl", () ->
                    EntityType.Builder.of(SuperAxolotl::new, MobCategory.AXOLOTLS)
                            .sized(0.75f, 0.42f).build("super_axolotl"));

    public static final RegistryObject<EntityType<ShadowHorse>> SHADOW_HORSE =
            ENTITY_TYPES.register("shadow_horse", () ->
                    EntityType.Builder.of(ShadowHorse::new, MobCategory.CREATURE)
                            .sized(1.4f, 1.6f).build("shadow_horse"));

    public static final RegistryObject<EntityType<LoyalWarden>> LOYAL_WARDEN =
            ENTITY_TYPES.register("loyal_warden", () ->
                    EntityType.Builder.of(LoyalWarden::new, MobCategory.MONSTER)
                            .sized(0.9f, 2.9f).build("loyal_warden"));
}