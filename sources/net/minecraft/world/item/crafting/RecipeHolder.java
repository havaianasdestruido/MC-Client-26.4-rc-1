package net.minecraft.world.item.crafting;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/RecipeHolder.class */
public final class RecipeHolder<T extends Recipe<?>> extends Record {
    private final ResourceKey<Recipe<?>> id;
    private final T value;
    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeHolder<?>> STREAM_CODEC = StreamCodec.composite(ResourceKey.streamCodec(Registries.RECIPE), (v0) -> {
        return v0.id();
    }, Recipe.STREAM_CODEC, (v0) -> {
        return v0.value();
    }, RecipeHolder::new);

    public RecipeHolder(ResourceKey<Recipe<?>> id, T value) {
        this.id = id;
        this.value = value;
    }

    public ResourceKey<Recipe<?>> id() {
        return this.id;
    }

    public T value() {
        return this.value;
    }

    public static <T extends Recipe<?>> RecipeHolder<T> wrap(final Holder.Reference<T> holder) {
        ResourceKey<Recipe<?>> key = holder.key();
        return new RecipeHolder<>(key, holder.value());
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof RecipeHolder) {
            RecipeHolder<?> holder = (RecipeHolder) obj;
            if (this.id == holder.id) {
                return true;
            }
        }
        return false;
    }

    public int hashCode() {
        return this.id.hashCode();
    }

    public String toString() {
        return this.id.toString();
    }
}
