package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/AggregateProvider.class */
public interface AggregateProvider<Value extends Validatable> extends Validatable {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/AggregateProvider$Factory.class */
    public interface Factory<Value extends Validatable, Self extends AggregateProvider<Value>> {
        Self create(HolderSet<Value> value);
    }

    HolderSet<Value> inputs();

    static <Value extends Validatable, Self extends AggregateProvider<Value>> MapCodec<Self> mapCodec(final Codec<HolderSet<Value>> valueCodec, final Factory<Value, Self> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            Products.P1 group = i.group(valueCodec.fieldOf("inputs").forGetter((v0) -> {
                return v0.inputs();
            }));
            Objects.requireNonNull(factory);
            return group.apply(i, this::create);
        });
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    default void validate(final ValidationContext context) {
        Validatable.validateHolderSet(context, "inputs", inputs(), 1);
    }
}
