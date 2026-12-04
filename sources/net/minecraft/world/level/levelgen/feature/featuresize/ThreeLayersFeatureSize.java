package net.minecraft.world.level.levelgen.feature.featuresize;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.OptionalInt;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/featuresize/ThreeLayersFeatureSize.class */
public class ThreeLayersFeatureSize extends FeatureSize {
    public static final MapCodec<ThreeLayersFeatureSize> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.intRange(0, 80).optionalFieldOf("limit", 1).forGetter(s -> {
            return Integer.valueOf(s.limit);
        }), Codec.intRange(0, 80).optionalFieldOf("upper_limit", 1).forGetter(s2 -> {
            return Integer.valueOf(s2.upperLimit);
        }), Codec.intRange(0, 16).optionalFieldOf("lower_size", 0).forGetter(s3 -> {
            return Integer.valueOf(s3.lowerSize);
        }), Codec.intRange(0, 16).optionalFieldOf("middle_size", 1).forGetter(s4 -> {
            return Integer.valueOf(s4.middleSize);
        }), Codec.intRange(0, 16).optionalFieldOf("upper_size", 1).forGetter(s5 -> {
            return Integer.valueOf(s5.upperSize);
        }), minClippedHeightCodec()).apply(i, (v1, v2, v3, v4, v5, v6) -> {
            return new ThreeLayersFeatureSize(v1, v2, v3, v4, v5, v6);
        });
    });
    private final int limit;
    private final int upperLimit;
    private final int lowerSize;
    private final int middleSize;
    private final int upperSize;

    public ThreeLayersFeatureSize(final int limit, final int upperLimit, final int lowerSize, final int middleSize, final int upperSize, final OptionalInt minClippedHeight) {
        super(minClippedHeight);
        this.limit = limit;
        this.upperLimit = upperLimit;
        this.lowerSize = lowerSize;
        this.middleSize = middleSize;
        this.upperSize = upperSize;
    }

    @Override // net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize
    protected FeatureSizeType<?> type() {
        return FeatureSizeType.THREE_LAYERS_FEATURE_SIZE;
    }

    @Override // net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize
    public int getSizeAtHeight(final int treeHeight, final int yo) {
        if (yo < this.limit) {
            return this.lowerSize;
        }
        if (yo >= treeHeight - this.upperLimit) {
            return this.upperSize;
        }
        return this.middleSize;
    }
}
