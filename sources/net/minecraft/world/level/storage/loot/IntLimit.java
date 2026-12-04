package net.minecraft.world.level.storage.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/IntLimit.class */
public class IntLimit implements Validatable {
    public static final Codec<IntLimit> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(ContextIntProviders.CODEC.optionalFieldOf("min").forGetter(r -> {
            return r.min;
        }), ContextIntProviders.CODEC.optionalFieldOf("max").forGetter(r2 -> {
            return r2.max;
        })).apply(i, IntLimit::new);
    });
    private final Optional<Holder<ContextIntProvider>> min;
    private final Optional<Holder<ContextIntProvider>> max;
    private final IntLimiter limiter;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/IntLimit$IntLimiter.class */
    private interface IntLimiter {
        int apply(LootContext context, int value);
    }

    private IntLimit(final Optional<Holder<ContextIntProvider>> min, final Optional<Holder<ContextIntProvider>> max) {
        this.min = min;
        this.max = max;
        this.limiter = createLimiter(min.orElse(null), max.orElse(null));
    }

    private static IntLimiter createLimiter(final Holder<ContextIntProvider> min, final Holder<ContextIntProvider> max) {
        if (min == null) {
            if (max == null) {
                return lootContext, input -> {
                    return input;
                };
            }
            return context, input2 -> {
                return Math.min(((ContextIntProvider) max.value()).getInt(context), input2);
            };
        } else if (max == null) {
            return context2, input3 -> {
                return Math.max(((ContextIntProvider) min.value()).getInt(context2), input3);
            };
        } else {
            return context3, input4 -> {
                int actualMin = ((ContextIntProvider) min.value()).getInt(context3);
                int actualMax = ((ContextIntProvider) max.value()).getInt(context3);
                return Math.clamp(input4, actualMin, Math.max(actualMax, actualMin));
            };
        }
    }

    public static IntLimit range(final int min, final int max) {
        return new IntLimit(Optional.of(ContextIntProviders.exactly(min)), Optional.of(ContextIntProviders.exactly(max)));
    }

    public static IntLimit lowerBound(final int value) {
        return new IntLimit(Optional.of(ContextIntProviders.exactly(value)), Optional.empty());
    }

    public static IntLimit upperBound(final int value) {
        return new IntLimit(Optional.empty(), Optional.of(ContextIntProviders.exactly(value)));
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
        Validatable.validateHolder(context, "min", this.min);
        Validatable.validateHolder(context, "max", this.max);
    }

    public int clamp(final LootContext context, final int input) {
        return this.limiter.apply(context, input);
    }
}
