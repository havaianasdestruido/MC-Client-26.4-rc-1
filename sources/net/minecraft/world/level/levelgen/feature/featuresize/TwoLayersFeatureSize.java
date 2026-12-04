package net.minecraft.world.level.levelgen.feature.featuresize;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/featuresize/TwoLayersFeatureSize.class */
public class TwoLayersFeatureSize extends FeatureSize {
    public static final MapCodec<TwoLayersFeatureSize> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.intRange(0, 81).optionalFieldOf("limit", 1).forGetter(s -> {
            return Integer.valueOf(s.limit);
        }), Codec.intRange(0, 16).optionalFieldOf("lower_size", 0).forGetter(s2 -> {
            return Integer.valueOf(s2.lowerSize);
        }), Codec.intRange(0, 16).optionalFieldOf("upper_size", 1).forGetter(s3 -> {
            return Integer.valueOf(s3.upperSize);
        }), minClippedHeightCodec()).apply(i, (v1, v2, v3, v4) -> {
            return new TwoLayersFeatureSize(v1, v2, v3, v4);
        });
    });
    private final int limit;
    private final int lowerSize;
    private final int upperSize;

    public TwoLayersFeatureSize(final int limit, final int lowerSize, final int upperSize) {
        this(limit, lowerSize, upperSize, OptionalInt.empty());
    }

    public TwoLayersFeatureSize(final int limit, final int lowerSize, final int upperSize, final OptionalInt minClippedHeight) {
        super(minClippedHeight);
        this.limit = limit;
        this.lowerSize = lowerSize;
        this.upperSize = upperSize;
    }

    @Override // net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize
    protected FeatureSizeType<?> type() {
        return FeatureSizeType.TWO_LAYERS_FEATURE_SIZE;
    }

    @Override // net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize
    public int getSizeAtHeight(final int treeHeight, final int yo) {
        return yo < this.limit ? this.lowerSize : this.upperSize;
    }
}
