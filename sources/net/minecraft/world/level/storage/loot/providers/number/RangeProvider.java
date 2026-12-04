package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/RangeProvider.class */
public interface RangeProvider<Value extends Validatable> extends Validatable {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/RangeProvider$Factory.class */
    public interface Factory<Value extends Validatable, Self extends RangeProvider<Value>> {
        Self create(Holder<Value> min, Holder<Value> max);
    }

    Holder<Value> min();

    Holder<Value> max();

    static <Value extends Validatable, Self extends RangeProvider<Value>> MapCodec<Self> mapCodec(final Codec<Holder<Value>> valueCodec, final Factory<Value, Self> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            Products.P2 group = i.group(valueCodec.fieldOf("min").forGetter((v0) -> {
                return v0.min();
            }), valueCodec.fieldOf("max").forGetter((v0) -> {
                return v0.max();
            }));
            Objects.requireNonNull(factory);
            return group.apply(i, this::create);
        });
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    default void validate(final ValidationContext context) {
        Validatable.validateHolder(context, "min", min());
        Validatable.validateHolder(context, "max", max());
    }
}
