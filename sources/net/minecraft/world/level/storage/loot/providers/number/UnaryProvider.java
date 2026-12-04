package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/UnaryProvider.class */
public interface UnaryProvider<Value extends Validatable> extends Validatable {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/UnaryProvider$Factory.class */
    public interface Factory<Value extends Validatable, Self extends UnaryProvider<Value>> {
        Self create(Holder<Value> input);
    }

    Holder<Value> input();

    static <Value extends Validatable, Self extends UnaryProvider<Value>> MapCodec<Self> codec(final Codec<Holder<Value>> valueCodec, final Factory<Value, Self> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            Products.P1 group = i.group(valueCodec.fieldOf("input").forGetter((v0) -> {
                return v0.input();
            }));
            Objects.requireNonNull(factory);
            return group.apply(i, this::create);
        });
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    default void validate(final ValidationContext context) {
        Validatable.validateHolder(context, "input", input());
    }
}
