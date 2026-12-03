package com.tierforge.event;

import com.tierforge.TierForgeMod;
import com.tierforge.config.TierForgeConfig;
import com.tierforge.data.ItemTierData;
import com.tierforge.data.ModComponents;
import com.tierforge.data.StatAffix;
import com.tierforge.data.TierQuality;
import com.tierforge.item.ModItems;
import com.tierforge.logic.TierDetector;
import com.tierforge.logic.TierGenerator;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class TierEvents {

    @SubscribeEvent
    public void onItemAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        ItemTierData data = stack.get(ModComponents.TIER_DATA.get());
        if (data == null || data.affixes().isEmpty()) return;

        TierDetector.ItemCategory category = TierDetector.detectCategory(stack);
        if (category == TierDetector.ItemCategory.NONE) return;

        EquipmentSlotGroup slotGroup = TierDetector.resolveSlotGroup(stack, category);
        String slotKey = slotGroup.getSerializedName();

        for (int i = 0; i < data.affixes().size(); i++) {
            StatAffix affix = data.affixes().get(i);
            int idx = i;
            BuiltInRegistries.ATTRIBUTE.getHolder(affix.attributeId()).ifPresent(attrHolder -> {
                double finalAmount = data.scaleAmount(affix.amount());
                ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                        TierForgeMod.MOD_ID, "affix_" + slotKey + "_" + idx);
                event.addModifier(attrHolder, new AttributeModifier(modifierId, finalAmount, affix.operation()), slotGroup);
            });
        }
    }

    @SubscribeEvent
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            tryRollTier(event.getCrafting(), event.getEntity().getRandom());
        }
    }

    @SubscribeEvent
    public void onItemPickup(ItemEntityPickupEvent.Pre event) {
        if (!event.getPlayer().level().isClientSide()) {
            tryRollTier(event.getItemEntity().getItem(), event.getPlayer().getRandom());
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !TierForgeConfig.ENABLE_INVENTORY_FALLBACK_SCAN.get()) return;
        if (player.tickCount % 20 != 0) return;

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && !stack.has(ModComponents.TIER_DATA.get())) {
                tryRollTier(stack, player.getRandom());
            }
        }
    }

    @SubscribeEvent
    public void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.isEmpty() || right.isEmpty()) return;

        TierDetector.ItemCategory category = TierDetector.detectCategory(left);
        if (category == TierDetector.ItemCategory.NONE) return;

        ItemTierData current = left.get(ModComponents.TIER_DATA.get());
        Player player = event.getPlayer();

        if (right.is(ModItems.REFORGE_CRYSTAL.get())) {
            int nextReforge = (current != null ? current.reforgeCount() : 0) + 1;
            long seed = computeDeterministicSeed(player, left, nextReforge);
            ItemTierData rolled = TierGenerator.generateRandom(category, RandomSource.create(seed), nextReforge);

            ItemStack output = left.copy();
            output.set(ModComponents.TIER_DATA.get(), rolled);
            event.setOutput(output);
            event.setCost(TierForgeConfig.REFORGE_XP_COST.get());
            event.setMaterialCost(1);
            return;
        }

        if (right.is(ModItems.ASCENSION_CORE.get()) && current != null) {
            ItemStack output = left.copy();
            int baseXp = TierForgeConfig.UPGRADE_BASE_XP_COST.get();

            if (current.upgradeLevel() < ItemTierData.MAX_UPGRADE_LEVEL) {
                int newLevel = current.upgradeLevel() + 1;
                ItemTierData upgraded = new ItemTierData(
                        current.quality(), newLevel, current.reforgeCount(), current.affixes());
                output.set(ModComponents.TIER_DATA.get(), upgraded);
                event.setOutput(output);
                event.setCost(baseXp + newLevel * 3);
                event.setMaterialCost(1);
            } else if (!current.quality().isMaxTier()) {
                TierQuality promoted = current.quality().nextTier();
                long seed = computeDeterministicSeed(player, left, current.reforgeCount() + 999);
                ItemTierData evolved = TierGenerator.generateForQuality(
                        category, promoted, 0, current.reforgeCount() + 1, RandomSource.create(seed));
                output.set(ModComponents.TIER_DATA.get(), evolved);
                event.setOutput(output);
                event.setCost(baseXp + (promoted.ordinal() + 1) * 6);
                event.setMaterialCost(1);
            }
        }
    }

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        ItemTierData data = event.getItemStack().get(ModComponents.TIER_DATA.get());
        if (data == null) return;

        TierQuality q = data.quality();
        Component tierName = Component.translatable("tierforge.tier." + q.getSerializedName())
                .withStyle(q.getColor(), ChatFormatting.BOLD);

        String stars = data.upgradeLevel() > 0
                ? " " + "★".repeat(data.upgradeLevel()) + "☆".repeat(ItemTierData.MAX_UPGRADE_LEVEL - data.upgradeLevel())
                : "";

        Component header = Component.literal("[")
                .withStyle(ChatFormatting.DARK_GRAY)
                .append(tierName)
                .append(Component.literal("]").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(stars).withStyle(ChatFormatting.YELLOW));

        int insertIndex = Math.min(1, event.getToolTip().size());
        event.getToolTip().add(insertIndex, header);

        if (data.upgradeLevel() == ItemTierData.MAX_UPGRADE_LEVEL && !q.isMaxTier()) {
            event.getToolTip().add(Math.min(insertIndex + 1, event.getToolTip().size()),
                    Component.translatable("tierforge.tooltip.ready_to_evolve")
                            .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
        }
    }

    private void tryRollTier(ItemStack stack, RandomSource random) {
        if (stack.has(ModComponents.TIER_DATA.get())) return;
        TierDetector.ItemCategory category = TierDetector.detectCategory(stack);
        if (category == TierDetector.ItemCategory.NONE) return;
        stack.set(ModComponents.TIER_DATA.get(), TierGenerator.generateRandom(category, random, 0));
    }

    private long computeDeterministicSeed(Player player, ItemStack stack, int salt) {
        long pHash = player != null ? player.getUUID().getMostSignificantBits() : 42L;
        long itemHash = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().hashCode();
        return pHash ^ (itemHash * 31L) ^ (salt * 9973L);
    }
}
