package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/feature/stateproviders/RandomizedIntStateProvider.class */
public class RandomizedIntStateProvider implements BlockStateProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<RandomizedIntStateProvider> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(BlockStateProvider.CODEC.fieldOf("source").forGetter(c -> {
            return c.source;
        }), Codec.STRING.fieldOf("property").forGetter(c2 -> {
            return c2.propertyName;
        }), IntProviders.CODEC.fieldOf("values").forGetter(c3 -> {
            return c3.values;
        })).apply(i, RandomizedIntStateProvider::new);
    });
    private final Holder<BlockStateProvider> source;
    private final String propertyName;
    private IntegerProperty property;
    private final IntProvider values;

    public RandomizedIntStateProvider(final BlockStateProvider source, final IntegerProperty property, final IntProvider values) {
        this.source = Holder.direct(source);
        this.property = property;
        this.propertyName = property.getName();
        this.values = values;
        Collection<Integer> possibleValues = property.getPossibleValues();
        for (int i = values.minInclusive(); i <= values.maxInclusive(); i++) {
            if (!possibleValues.contains(Integer.valueOf(i))) {
                throw new IllegalArgumentException("Property value out of range: " + property.getName() + ": " + i);
            }
        }
    }

    public RandomizedIntStateProvider(final Holder<BlockStateProvider> source, final String propertyName, final IntProvider values) {
        this.source = source;
        this.propertyName = propertyName;
        this.values = values;
    }

    @Override // net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
    public MapCodec<RandomizedIntStateProvider> codec() {
        return CODEC;
    }

    @Override // net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
    public BlockState getState(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
        BlockState unmodifiedState = this.source.value().getState(level, random, pos);
        if (this.property == null || !unmodifiedState.hasProperty(this.property)) {
            IntegerProperty property = findProperty(unmodifiedState, this.propertyName);
            if (property == null) {
                return unmodifiedState;
            }
            for (int i = this.values.minInclusive(); i <= this.values.maxInclusive(); i++) {
                if (property.getInternalIndex(Integer.valueOf(i)) == -1) {
                    LOGGER.error("Tried to randomize int for property {} that does not support value {} in randomized range {}", new Object[]{this.propertyName, Integer.valueOf(i), this.values});
                    return unmodifiedState;
                }
            }
            this.property = property;
        }
        return unmodifiedState.setValue(this.property, Integer.valueOf(this.values.sample(random)));
    }

    private static IntegerProperty findProperty(final BlockState source, final String propertyName) {
        Collection<Property<?>> properties = source.getProperties();
        return (IntegerProperty) properties.stream().filter(p -> {
            return p.getName().equals(propertyName);
        }).filter(p2 -> {
            return p2 instanceof IntegerProperty;
        }).map(p3 -> {
            return (IntegerProperty) p3;
        }).findAny().orElse(null);
    }
}
