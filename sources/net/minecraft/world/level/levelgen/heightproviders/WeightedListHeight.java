package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.VerticalAnchor;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/heightproviders/WeightedListHeight.class */
public class WeightedListHeight extends HeightProvider {
    public static final MapCodec<WeightedListHeight> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(WeightedList.nonEmptyCodec(HeightProvider.CODEC).fieldOf("distribution").forGetter(c -> {
            return c.distribution;
        })).apply(i, WeightedListHeight::new);
    });
    private final WeightedList<HeightProvider> distribution;

    public WeightedListHeight(final WeightedList<HeightProvider> distribution) {
        this.distribution = distribution;
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public int sample(final RandomSource random, final VerticalAnchor.Context anchorContext) {
        return this.distribution.getRandomOrThrow(random).sample(random, anchorContext);
    }

    @Override // net.minecraft.world.level.levelgen.heightproviders.HeightProvider
    public HeightProviderType<?> getType() {
        return HeightProviderType.WEIGHTED_LIST;
    }
}
