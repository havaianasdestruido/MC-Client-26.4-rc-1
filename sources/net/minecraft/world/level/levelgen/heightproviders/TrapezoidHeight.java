package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/heightproviders/TrapezoidHeight.class */
public class TrapezoidHeight extends HeightProvider {
    public static final MapCodec<TrapezoidHeight> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(u -> {
            return u.minInclusive;
        }), VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(u2 -> {
            return u2.maxInclusive;
        }), Codec.INT.optionalFieldOf("plateau", 0).forGetter(u3 -> {
            return Integer.valueOf(u3.plateau);
        })).apply(i, (v1, v2, v3) -> {
            return new TrapezoidHeight(v1, v2, v3);
        });
    });
    private static final Logger LOGGER = LogUtils.getLogger();
    private final VerticalAnchor minInclusive;
    private final VerticalAnchor maxInclusive;
    private final int plateau;

    private TrapezoidHeight(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int plateau) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
        this.plateau = plateau;
    }

    public static TrapezoidHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive, final int plateau) {
        return new TrapezoidHeight(minInclusive, maxInclusive, plateau);
    }

    public static TrapezoidHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
        return of(minInclusive, maxInclusive, 0);
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public int sample(final RandomSource random, final VerticalAnchor.Context anchorContext) {
        int min = this.minInclusive.resolveY(anchorContext);
        int max = this.maxInclusive.resolveY(anchorContext);
        if (min > max) {
            LOGGER.warn("Empty height range: {}", this);
            return min;
        }
        int range = max - min;
        if (this.plateau >= range) {
            return Mth.randomBetweenInclusive(random, min, max);
        }
        int plateauStart = (range - this.plateau) / 2;
        int plateauEnd = range - plateauStart;
        return min + Mth.randomBetweenInclusive(random, 0, plateauEnd) + Mth.randomBetweenInclusive(random, 0, plateauStart);
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public HeightProviderType<?> getType() {
        return HeightProviderType.TRAPEZOID;
    }

    public String toString() {
        if (this.plateau == 0) {
            return "triangle (" + String.valueOf(this.minInclusive) + "-" + String.valueOf(this.maxInclusive) + ")";
        }
        return "trapezoid(" + this.plateau + ") in [" + String.valueOf(this.minInclusive) + "-" + String.valueOf(this.maxInclusive) + "]";
    }
}
