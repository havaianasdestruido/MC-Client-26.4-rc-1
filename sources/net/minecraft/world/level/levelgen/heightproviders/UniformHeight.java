package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/heightproviders/UniformHeight.class */
public class UniformHeight extends HeightProvider {
    public static final MapCodec<UniformHeight> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(u -> {
            return u.minInclusive;
        }), VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(u2 -> {
            return u2.maxInclusive;
        })).apply(i, UniformHeight::new);
    });
    private static final Logger LOGGER = LogUtils.getLogger();
    private final VerticalAnchor minInclusive;
    private final VerticalAnchor maxInclusive;
    private final LongSet warnedFor = new LongOpenHashSet();

    private UniformHeight(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
        this.minInclusive = minInclusive;
        this.maxInclusive = maxInclusive;
    }

    public static UniformHeight of(final VerticalAnchor minInclusive, final VerticalAnchor maxInclusive) {
        return new UniformHeight(minInclusive, maxInclusive);
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public int sample(final RandomSource random, final VerticalAnchor.Context anchorContext) {
        int min = this.minInclusive.resolveY(anchorContext);
        int max = this.maxInclusive.resolveY(anchorContext);
        if (min > max) {
            if (this.warnedFor.add((min << 32) | max)) {
                LOGGER.warn("Empty height range: {}", this);
            }
            return min;
        }
        return Mth.randomBetweenInclusive(random, min, max);
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public HeightProviderType<?> getType() {
        return HeightProviderType.UNIFORM;
    }

    public String toString() {
        return "[" + String.valueOf(this.minInclusive) + "-" + String.valueOf(this.maxInclusive) + "]";
    }
}
