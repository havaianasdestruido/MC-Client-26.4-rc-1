package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/heightproviders/BiasedToBottomHeight.class */
public class BiasedToBottomHeight extends HeightProvider {
    public static final MapCodec<BiasedToBottomHeight> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(u -> {
            return u.minInclusive;
        }), VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(u2 -> {
            return u2.maxInclusive;
        }), Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("inner", 1).forGetter(u3 -> {
            return Integer.valueOf(u3.inner);
        })).apply(i, (v1, v2, v3) -> {
            return new BiasedToBottomHeight(v1, v2, v3);
        });
    });
    private static final Logger LOGGER = LogUtils.getLogger();
    private final VerticalAnchor minInclusive;
    private final VerticalAnchor maxInclusive;
    private final int inner;

    private BiasedToBottomHeight(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int inner) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
        this.inner = inner;
    }

    public static BiasedToBottomHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int offset) {
        return new BiasedToBottomHeight(minInclusive, maxInclusive, offset);
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public int sample(final RandomSource random, final VerticalAnchor.Context anchorContext) {
        int min = this.minInclusive.resolveY(anchorContext);
        int max = this.maxInclusive.resolveY(anchorContext);
        if (((max - min) - this.inner) + 1 <= 0) {
            LOGGER.warn("Empty height range: {}", this);
            return min;
        }
        int limit = random.nextInt(((max - min) - this.inner) + 1);
        return random.nextInt(limit + this.inner) + min;
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public HeightProviderType<?> getType() {
        return HeightProviderType.BIASED_TO_BOTTOM;
    }

    public String toString() {
        return "biased[" + String.valueOf(this.minInclusive) + "-" + String.valueOf(this.maxInclusive) + " inner: " + this.inner + "]";
    }
}
