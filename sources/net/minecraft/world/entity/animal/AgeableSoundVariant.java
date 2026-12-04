package net.minecraft.world.entity.animal;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/AgeableSoundVariant.class */
public interface AgeableSoundVariant<T> {

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/AgeableSoundVariant$Factory.class */
    public interface Factory<T, S extends AgeableSoundVariant<T>> {
        S create(T adultSounds, T babySounds);
    }

    T adultSounds();

    T babySounds();

    static <T, S extends AgeableSoundVariant<T>> Codec<S> codec(final Codec<T> elementCodec, final Factory<T, S> factory) {
        return RecordCodecBuilder.create(i -> {
            Products.P2 group = i.group(elementCodec.fieldOf("adult_sounds").forGetter((v0) -> {
                return v0.adultSounds();
            }), elementCodec.fieldOf("baby_sounds").forGetter((v0) -> {
                return v0.babySounds();
            }));
            Objects.requireNonNull(factory);
            return group.apply(i, this::create);
        });
    }
}
