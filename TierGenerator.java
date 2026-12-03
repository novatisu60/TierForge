package com.tierforge.logic;

import com.tierforge.data.ItemTierData;
import com.tierforge.data.StatAffix;
import com.tierforge.data.TierQuality;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TierGenerator {

    private record AffixTemplate(Holder<Attribute> attribute, double min, double max, Operation op) {}

    private static final List<AffixTemplate> WEAPON_POOL = List.of(
            new AffixTemplate(Attributes.ATTACK_DAMAGE, 0.05, 0.20, Operation.ADD_MULTIPLIED_BASE),
            new AffixTemplate(Attributes.ATTACK_SPEED, 0.04, 0.16, Operation.ADD_MULTIPLIED_BASE),
            new AffixTemplate(Attributes.ENTITY_INTERACTION_RANGE, 0.25, 1.00, Operation.ADD_VALUE),
            new AffixTemplate(Attributes.MOVEMENT_SPEED, 0.03, 0.10, Operation.ADD_MULTIPLIED_BASE),
            new AffixTemplate(Attributes.MAX_HEALTH, 1.0, 4.0, Operation.ADD_VALUE)
    );

    private static final List<AffixTemplate> ARMOR_POOL = List.of(
            new AffixTemplate(Attributes.ARMOR, 1.0, 3.5, Operation.ADD_VALUE),
            new AffixTemplate(Attributes.ARMOR_TOUGHNESS, 0.5, 2.5, Operation.ADD_VALUE),
            new AffixTemplate(Attributes.MAX_HEALTH, 1.0, 5.0, Operation.ADD_VALUE),
            new AffixTemplate(Attributes.KNOCKBACK_RESISTANCE, 0.05, 0.20, Operation.ADD_VALUE),
            new AffixTemplate(Attributes.MOVEMENT_SPEED, 0.02, 0.08, Operation.ADD_MULTIPLIED_BASE),
            new AffixTemplate(Attributes.SAFE_FALL_DISTANCE, 1.0, 4.0, Operation.ADD_VALUE)
    );

    private static final List<AffixTemplate> TOOL_POOL = List.of(
            new AffixTemplate(Attributes.BLOCK_BREAK_SPEED, 0.08, 0.30, Operation.ADD_MULTIPLIED_BASE),
            new AffixTemplate(Attributes.BLOCK_INTERACTION_RANGE, 0.4, 1.5, Operation.ADD_VALUE),
            new AffixTemplate(Attributes.ATTACK_SPEED, 0.05, 0.15, Operation.ADD_MULTIPLIED_BASE),
            new AffixTemplate(Attributes.MOVEMENT_SPEED, 0.03, 0.10, Operation.ADD_MULTIPLIED_BASE)
    );

    private static final List<AffixTemplate> RANGED_POOL = List.of(
            new AffixTemplate(Attributes.MOVEMENT_SPEED, 0.04, 0.12, Operation.ADD_MULTIPLIED_BASE),
            new AffixTemplate(Attributes.MAX_HEALTH, 1.0, 4.0, Operation.ADD_VALUE),
            new AffixTemplate(Attributes.ARMOR, 1.0, 3.0, Operation.ADD_VALUE),
            new AffixTemplate(Attributes.KNOCKBACK_RESISTANCE, 0.05, 0.15, Operation.ADD_VALUE)
    );

    public static ItemTierData generateRandom(TierDetector.ItemCategory category, RandomSource random, int reforgeCount) {
        TierQuality quality = rollQuality(random);
        return generateForQuality(category, quality, 0, reforgeCount, random);
    }

    public static ItemTierData generateForQuality(
            TierDetector.ItemCategory category,
            TierQuality quality,
            int upgradeLevel,
            int reforgeCount,
            RandomSource random
    ) {
        List<StatAffix> affixes = new ArrayList<>();

        if (quality.getBaseMultiplier() != 0.0) {
            Holder<Attribute> primary = switch (category) {
                case WEAPON -> Attributes.ATTACK_DAMAGE;
                case ARMOR -> Attributes.ARMOR;
                case TOOL -> Attributes.BLOCK_BREAK_SPEED;
                case RANGED -> Attributes.MOVEMENT_SPEED;
                default -> null;
            };
            if (primary != null) {
                double val = (category == TierDetector.ItemCategory.RANGED)
                        ? quality.getBaseMultiplier() * 0.35
                        : quality.getBaseMultiplier();
                affixes.add(new StatAffix(attrId(primary), round2(val), Operation.ADD_MULTIPLIED_BASE));
            }
        }

        List<AffixTemplate> pool = switch (category) {
            case WEAPON -> WEAPON_POOL;
            case ARMOR -> ARMOR_POOL;
            case TOOL -> TOOL_POOL;
            case RANGED -> RANGED_POOL;
            default -> List.of();
        };

        Set<ResourceLocation> usedAttributes = new HashSet<>();
        if (!affixes.isEmpty()) usedAttributes.add(affixes.getFirst().attributeId());

        double tierStrength = quality.isNegative() ? -0.8 : (0.5 + quality.ordinal() * 0.15);
        int targetCount = quality.getAffixCount();

        for (int tries = 0; tries < 12 && (affixes.size() - (quality.getBaseMultiplier() != 0 ? 1 : 0)) < targetCount; tries++) {
            if (pool.isEmpty()) break;
            AffixTemplate pick = pool.get(random.nextInt(pool.size()));
            ResourceLocation id = attrId(pick.attribute());
            if (usedAttributes.contains(id)) continue;

            double raw = pick.min() + random.nextDouble() * (pick.max() - pick.min());
            double scaled = round2(raw * tierStrength);
            if (scaled == 0.0) continue;

            affixes.add(new StatAffix(id, scaled, pick.op()));
            usedAttributes.add(id);
        }

        return new ItemTierData(quality, upgradeLevel, reforgeCount, affixes);
    }

    private static TierQuality rollQuality(RandomSource random) {
        int totalWeight = 0;
        for (TierQuality q : TierQuality.values()) totalWeight += q.getDefaultWeight();
        int roll = random.nextInt(totalWeight);
        int acc = 0;
        for (TierQuality q : TierQuality.values()) {
            acc += q.getDefaultWeight();
            if (roll < acc) return q;
        }
        return TierQuality.COMMON;
    }

    private static ResourceLocation attrId(Holder<Attribute> holder) {
        return holder.unwrapKey().orElseThrow().location();
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
