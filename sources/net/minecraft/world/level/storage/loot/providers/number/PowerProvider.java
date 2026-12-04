package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/PowerProvider.class */
public interface PowerProvider<Value extends Validatable> extends Validatable {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/providers/number/PowerProvider$Factory.class */
    public interface Factory<Value extends Validatable, Self extends PowerProvider<Value>> {
        Self create(Holder<Value> left, Holder<Value> right);
    }

    Holder<Value> base();

    Holder<Value> exponent();

    static <Value extends Validatable, Self extends PowerProvider<Value>> MapCodec<Self> mapCodec(final Codec<Holder<Value>> valueCodec, final Factory<Value, Self> factory) {
        return RecordCodecBuilder.mapCodec(i -> {
            Products.P2 group = i.group(valueCodec.fieldOf("base").forGetter((v0) -> {
                return v0.base();
            }), valueCodec.fieldOf("exponent").forGetter((v0) -> {
                return v0.exponent();
            }));
            Objects.requireNonNull(factory);
            return group.apply(i, this::create);
        });
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    default void validate(final ValidationContext context) {
        Validatable.validateHolder(context, "base", base());
        Validatable.validateHolder(context, "exponent", exponent());
    }
}
