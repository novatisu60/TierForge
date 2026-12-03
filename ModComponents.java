package com.tierforge.data;

import com.tierforge.TierForgeMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, TierForgeMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemTierData>> TIER_DATA =
            COMPONENTS.registerComponentType("tier_data", builder -> builder
                    .persistent(ItemTierData.CODEC)
                    .networkSynchronized(ItemTierData.STREAM_CODEC));
}
