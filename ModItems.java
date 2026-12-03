package com.tierforge.item;

import com.tierforge.TierForgeMod;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TierForgeMod.MOD_ID);

    public static final DeferredItem<Item> REFORGE_CRYSTAL = ITEMS.registerSimpleItem(
            "reforge_crystal", new Item.Properties().rarity(Rarity.RARE));

    public static final DeferredItem<Item> ASCENSION_CORE = ITEMS.registerSimpleItem(
            "ascension_core", new Item.Properties().rarity(Rarity.EPIC));
}
