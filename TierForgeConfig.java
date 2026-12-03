package com.tierforge.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class TierForgeConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLACKLISTED_MODS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLACKLISTED_ITEMS;
    public static final ModConfigSpec.IntValue REFORGE_XP_COST;
    public static final ModConfigSpec.IntValue UPGRADE_BASE_XP_COST;
    public static final ModConfigSpec.BooleanValue ENABLE_INVENTORY_FALLBACK_SCAN;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("compatibility");
        BLACKLISTED_MODS = builder
                .comment("Tier sisteminden haric tutulacak mod ID listesi (orn: [\"tconstruct\"])")
                .defineListAllowEmpty("blacklistedMods", List.<String>of(), () -> "", o -> o instanceof String);

        BLACKLISTED_ITEMS = builder
                .comment("Haric tutulacak tekil item ID listesi (orn: [\"minecraft:wooden_sword\"])")
                .defineListAllowEmpty("blacklistedItems", List.<String>of(), () -> "", o -> o instanceof String);

        ENABLE_INVENTORY_FALLBACK_SCAN = builder
                .comment("Sandik, gorev odulu veya modlu makinelerden gelen esyalari saniyede 1 kez tarayarak otomatik Tier atar.")
                .define("enableInventoryFallbackScan", true);
        builder.pop();

        builder.push("anvil");
        REFORGE_XP_COST = builder
                .comment("Ors uzerinde Reforge Crystal ile yeniden stat cekmenin XP seviye maliyeti.")
                .defineInRange("reforgeXpCost", 5, 1, 100);

        UPGRADE_BASE_XP_COST = builder
                .comment("Ors uzerinde Ascension Core ile yukseltme taban XP maliyeti.")
                .defineInRange("upgradeBaseXpCost", 8, 1, 100);
        builder.pop();

        SPEC = builder.build();
    }
}
