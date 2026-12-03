package com.tierforge.data;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum TierQuality implements StringRepresentable {
    CURSED("cursed", ChatFormatting.DARK_RED, -0.20, 1, true, 8),
    FLAWED("flawed", ChatFormatting.GRAY, -0.10, 0, true, 18),
    COMMON("common", ChatFormatting.WHITE, 0.00, 0, false, 32),
    UNCOMMON("uncommon", ChatFormatting.GREEN, 0.08, 1, false, 20),
    RARE("rare", ChatFormatting.BLUE, 0.16, 1, false, 12),
    EPIC("epic", ChatFormatting.DARK_PURPLE, 0.26, 2, false, 6),
    LEGENDARY("legendary", ChatFormatting.GOLD, 0.40, 2, false, 3),
    MYTHIC("mythic", ChatFormatting.LIGHT_PURPLE, 0.58, 3, false, 1);

    public static final Codec<TierQuality> CODEC = StringRepresentable.fromEnum(TierQuality::values);
    public static final StreamCodec<ByteBuf, TierQuality> STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> values()[i], Enum::ordinal);

    private final String id;
    private final ChatFormatting color;
    private final double baseMultiplier;
    private final int affixCount;
    private final boolean negative;
    private final int defaultWeight;

    TierQuality(String id, ChatFormatting color, double baseMultiplier, int affixCount, boolean negative, int defaultWeight) {
        this.id = id;
        this.color = color;
        this.baseMultiplier = baseMultiplier;
        this.affixCount = affixCount;
        this.negative = negative;
        this.defaultWeight = defaultWeight;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public ChatFormatting getColor() {
        return color;
    }

    public double getBaseMultiplier() {
        return baseMultiplier;
    }

    public int getAffixCount() {
        return affixCount;
    }

    public boolean isNegative() {
        return negative;
    }

    public int getDefaultWeight() {
        return defaultWeight;
    }

    public TierQuality nextTier() {
        int next = this.ordinal() + 1;
        return next < values().length ? values()[next] : this;
    }

    public boolean isMaxTier() {
        return this == MYTHIC;
    }
}
