package net.minecraft.world.level.levelgen.feature.featuresize;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.registries.BuiltInRegistries;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/featuresize/FeatureSize.class */
public abstract class FeatureSize {
    public static final Codec<FeatureSize> CODEC = BuiltInRegistries.FEATURE_SIZE_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.type();
    }, (v0) -> {
        return v0.codec();
    });
    protected static final int MAX_WIDTH = 16;
    protected final OptionalInt minClippedHeight;

    protected abstract FeatureSizeType<?> type();

    public abstract int getSizeAtHeight(final int treeHeight, final int yo);

    /* JADX INFO: Access modifiers changed from: protected */
    public static <S extends FeatureSize> RecordCodecBuilder<S, OptionalInt> minClippedHeightCodec() {
        return Codec.intRange(0, 80).optionalFieldOf("min_clipped_height").xmap(o -> {
            return (OptionalInt) o.map((v0) -> {
                return OptionalInt.of(v0);
            }).orElse(OptionalInt.empty());
        }, o2 -> {
            return o2.isPresent() ? Optional.of(Integer.valueOf(o2.getAsInt())) : Optional.empty();
        }).forGetter(f -> {
            return f.minClippedHeight;
        });
    }

    public FeatureSize(final OptionalInt minClippedHeight) {
        this.minClippedHeight = minClippedHeight;
    }

    public OptionalInt minClippedHeight() {
        return this.minClippedHeight;
    }
}
