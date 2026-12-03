package com.tierforge.logic;

import com.tierforge.config.TierForgeConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class TierDetector {

    public enum ItemCategory {
        WEAPON, ARMOR, TOOL, RANGED, NONE
    }

    public static ItemCategory detectCategory(ItemStack stack) {
        if (stack.isEmpty() || stack.getMaxStackSize() > 1) return ItemCategory.NONE;

        Item item = stack.getItem();
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
        if (TierForgeConfig.BLACKLISTED_MODS.get().contains(itemId.getNamespace())) return ItemCategory.NONE;
        if (TierForgeConfig.BLACKLISTED_ITEMS.get().contains(itemId.toString())) return ItemCategory.NONE;

        if (item instanceof ArmorItem || stack.is(ItemTags.HEAD_ARMOR) || stack.is(ItemTags.CHEST_ARMOR)
                || stack.is(ItemTags.LEG_ARMOR) || stack.is(ItemTags.FOOT_ARMOR)) {
            return ItemCategory.ARMOR;
        }
        if (item instanceof ProjectileWeaponItem || item instanceof ShieldItem || item instanceof TridentItem) {
            return ItemCategory.RANGED;
        }
        if (item instanceof SwordItem || stack.is(ItemTags.SWORDS)) {
            return ItemCategory.WEAPON;
        }
        if (item instanceof DiggerItem || stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES)
                || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES)) {
            return ItemCategory.TOOL;
        }

        ItemAttributeModifiers defaultMods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (ItemAttributeModifiers.Entry entry : defaultMods.modifiers()) {
            if (entry.attribute().equals(Attributes.ARMOR)) return ItemCategory.ARMOR;
            if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)) return ItemCategory.WEAPON;
        }
        return ItemCategory.NONE;
    }

    public static EquipmentSlotGroup resolveSlotGroup(ItemStack stack, ItemCategory category) {
        Item item = stack.getItem();
        if (item instanceof ArmorItem armor) {
            return EquipmentSlotGroup.bySlot(armor.getEquipmentSlot());
        }
        if (item instanceof ShieldItem) {
            return EquipmentSlotGroup.OFFHAND;
        }
        ItemAttributeModifiers defaultMods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        if (!defaultMods.modifiers().isEmpty()) {
            return defaultMods.modifiers().getFirst().slot();
        }
        return category == ItemCategory.ARMOR ? EquipmentSlotGroup.ARMOR : EquipmentSlotGroup.MAINHAND;
    }
}
