package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/DistributionProvider.class */
public interface DistributionProvider<Value extends Validatable> extends Validatable {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/DistributionProvider$Factory.class */
    public interface Factory<Value extends Validatable, Self extends DistributionProvider<Value>> {
        Self create(WeightedList<Holder<Value>> distribution);
    }

    WeightedList<Holder<Value>> distribution();

    static <Value extends Validatable, Self extends DistributionProvider<Value>> MapCodec<Self> mapCodec(final Codec<Holder<Value>> valueCodec, final Factory<Value, Self> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            Products.P1 group = i.group(WeightedList.nonEmptyCodec(valueCodec).fieldOf("distribution").forGetter((v0) -> {
                return v0.distribution();
            }));
            Objects.requireNonNull(factory);
            return group.apply(i, this::create);
        });
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    default void validate(final ValidationContext context) {
        Validatable.validateHolder(context, "distribution", distribution().unwrap().stream().map((v0) -> {
            return v0.value();
        }).toList());
    }
}
