package dev.diamond.tappaa.kit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;


public record KitAttributeModifier(Holder<Attribute> attribute, AttributeModifier modifier) {
    public static final Codec<KitAttributeModifier> CODEC = RecordCodecBuilder.create(i -> i.group(
            Attribute.CODEC.fieldOf("attribute").forGetter(KitAttributeModifier::attribute),
            AttributeModifier.CODEC.fieldOf("modifier").forGetter(KitAttributeModifier::modifier)
    ).apply(i, KitAttributeModifier::new));
}
