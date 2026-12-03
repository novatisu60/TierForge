package com.tierforge.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public record ItemTierData(
        TierQuality quality,
        int upgradeLevel,
        int reforgeCount,
        List<StatAffix> affixes
) {
    public static final int MAX_UPGRADE_LEVEL = 5;

    public static final Codec<ItemTierData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            TierQuality.CODEC.fieldOf("quality").forGetter(ItemTierData::quality),
            Codec.INT.fieldOf("upgrade_level").forGetter(ItemTierData::upgradeLevel),
            Codec.INT.optionalFieldOf("reforge_count", 0).forGetter(ItemTierData::reforgeCount),
            StatAffix.CODEC.listOf().fieldOf("affixes").forGetter(ItemTierData::affixes)
    ).apply(inst, ItemTierData::new));

    public static final StreamCodec<ByteBuf, ItemTierData> STREAM_CODEC = StreamCodec.composite(
            TierQuality.STREAM_CODEC, ItemTierData::quality,
            ByteBufCodecs.VAR_INT, ItemTierData::upgradeLevel,
            ByteBufCodecs.VAR_INT, ItemTierData::reforgeCount,
            StatAffix.STREAM_CODEC.apply(ByteBufCodecs.list()), ItemTierData::affixes,
            ItemTierData::new
    );

    public double scaleAmount(double baseAmount) {
        if (upgradeLevel <= 0) return baseAmount;
        if (baseAmount >= 0) {
            return baseAmount * (1.0 + upgradeLevel * 0.10);
        } else {
            return baseAmount * Math.max(0.2, 1.0 - upgradeLevel * 0.12);
        }
    }
}
