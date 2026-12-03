package com.tierforge.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public record StatAffix(
        ResourceLocation attributeId,
        double amount,
        AttributeModifier.Operation operation
) {
    private static final StreamCodec<ByteBuf, AttributeModifier.Operation> OP_STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> AttributeModifier.Operation.values()[i], Enum::ordinal);

    public static final Codec<StatAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ResourceLocation.CODEC.fieldOf("attribute").forGetter(StatAffix::attributeId),
            Codec.DOUBLE.fieldOf("amount").forGetter(StatAffix::amount),
            AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(StatAffix::operation)
    ).apply(inst, StatAffix::new));

    public static final StreamCodec<ByteBuf, StatAffix> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, StatAffix::attributeId,
            ByteBufCodecs.DOUBLE, StatAffix::amount,
            OP_STREAM_CODEC, StatAffix::operation,
            StatAffix::new
    );
}
