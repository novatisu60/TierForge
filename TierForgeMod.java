package com.tierforge;

import com.tierforge.config.TierForgeConfig;
import com.tierforge.data.ModComponents;
import com.tierforge.event.TierEvents;
import com.tierforge.item.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(TierForgeMod.MOD_ID)
public class TierForgeMod {
    public static final String MOD_ID = "tierforge";

    public TierForgeMod(IEventBus modEventBus, ModContainer modContainer) {
        ModComponents.COMPONENTS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, TierForgeConfig.SPEC);

        modEventBus.addListener(this::addCreative);
        NeoForge.EVENT_BUS.register(new TierEvents());
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.REFORGE_CRYSTAL);
            event.accept(ModItems.ASCENSION_CORE);
        }
    }
}
