package net.minecraft.advancements;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/* loaded from: client (1).jar:net/minecraft/advancements/AdvancementHolder.class */
public final class AdvancementHolder extends Record {
    private final Identifier id;
    private final Advancement value;
    public static final StreamCodec<RegistryFriendlyByteBuf, AdvancementHolder> STREAM_CODEC = StreamCodec.composite(Identifier.STREAM_CODEC, (v0) -> {
        return v0.id();
    }, Advancement.STREAM_CODEC, (v0) -> {
        return v0.value();
    }, AdvancementHolder::new);

    public AdvancementHolder(Identifier id, Advancement value) {
        this.id = id;
        this.value = value;
    }

    public Identifier id() {
        return this.id;
    }

    public Advancement value() {
        return this.value;
    }

    public static AdvancementHolder wrap(final Holder.Reference<Advancement> holder) {
        return new AdvancementHolder(holder.key().identifier(), holder.value());
    }

    public void register(final BootstrapContext<Advancement> output) {
        output.register(ResourceKey.create(Registries.ADVANCEMENT, this.id), this.value);
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof AdvancementHolder) {
            AdvancementHolder holder = (AdvancementHolder) obj;
            if (this.id.equals(holder.id)) {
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
