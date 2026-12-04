package net.minecraft.world.entity.ai.attributes;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/attributes/Attribute.class */
public class Attribute {
    public static final Codec<Holder<Attribute>> CODEC = BuiltInRegistries.ATTRIBUTE.holderByNameCodec();
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Attribute>> STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.ATTRIBUTE);
    private final double defaultValue;
    private boolean syncable;
    private final String descriptionId;
    private Sentiment sentiment = Sentiment.POSITIVE;

    /* JADX INFO: Access modifiers changed from: protected */
    public Attribute(final String descriptionId, final double defaultValue) {
        this.defaultValue = defaultValue;
        this.descriptionId = descriptionId;
    }

    public double getDefaultValue() {
        return this.defaultValue;
    }

    public boolean isClientSyncable() {
        return this.syncable;
    }

    public Attribute setSyncable(final boolean syncable) {
        this.syncable = syncable;
        return this;
    }

    public Attribute setSentiment(final Sentiment sentiment) {
        this.sentiment = sentiment;
        return this;
    }

    public double sanitizeValue(final double value) {
        return value;
    }

    public String getDescriptionId() {
        return this.descriptionId;
    }

    public ChatFormatting getStyle(final boolean valueIncrease) {
        return this.sentiment.getStyle(valueIncrease);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/attributes/Attribute$Sentiment.class */
    public enum Sentiment {
        POSITIVE,
        NEUTRAL,
        NEGATIVE;

        public ChatFormatting getStyle(final boolean valueIncrease) {
            switch (ordinal()) {
                case 0:
                    return valueIncrease ? ChatFormatting.BLUE : ChatFormatting.RED;
                case 1:
                    return ChatFormatting.GRAY;
                case 2:
                    return valueIncrease ? ChatFormatting.RED : ChatFormatting.BLUE;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
        }
    }
}
