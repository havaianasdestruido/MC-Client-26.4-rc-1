package net.minecraft.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JavaOps;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/* loaded from: client (1).jar:net/minecraft/util/PlaceholderLookupProvider.class */
public class PlaceholderLookupProvider implements HolderGetter.Provider {
    private final HolderLookup.Provider context;
    private final UniversalLookup lookup = new UniversalLookup(this);
    private final Map<ResourceKey<Object>, Holder.Reference<Object>> holders = new HashMap();
    private final Map<TagKey<Object>, HolderSet.Named<Object>> holderSets = new HashMap();

    public PlaceholderLookupProvider(final HolderLookup.Provider context) {
        this.context = context;
    }

    @Override // net.minecraft.core.HolderGetter.Provider
    public <T> Optional<? extends HolderGetter<T>> lookup(final ResourceKey<? extends Registry<? extends T>> key) {
        return this.context.lookup(key).map(e -> {
            return e;
        }).or(() -> {
            return Optional.of(this.lookup.castAsLookup());
        });
    }

    public RegistryContextSwapper createSwapper() {
        return new RegistryContextSwapper(this) { // from class: net.minecraft.util.PlaceholderLookupProvider.1
            final /* synthetic */ PlaceholderLookupProvider this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // net.minecraft.util.RegistryContextSwapper
            public <T> DataResult<T> swapTo(final Codec<T> codec, final T value, final HolderGetter.Provider newContext) {
                return codec.encodeStart(this.this$0.createSerializationContext(JavaOps.INSTANCE), value).flatMap(v -> {
                    return codec.parse(newContext.createSerializationContext(JavaOps.INSTANCE), v);
                });
            }
        };
    }

    public boolean hasRegisteredPlaceholders() {
        return (this.holders.isEmpty() && this.holderSets.isEmpty()) ? false : true;
    }

    /* loaded from: client (1).jar:net/minecraft/util/PlaceholderLookupProvider$UniversalLookup.class */
    private class UniversalLookup implements HolderGetter<Object> {
        final /* synthetic */ PlaceholderLookupProvider this$0;

        private UniversalLookup(final PlaceholderLookupProvider this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.core.HolderGetter
        public Optional<Holder.Reference<Object>> get(final ResourceKey<Object> id) {
            return Optional.of(getOrCreate(id));
        }

        @Override // net.minecraft.core.HolderGetter
        public Holder.Reference<Object> getOrThrow(final ResourceKey<Object> id) {
            return getOrCreate(id);
        }

        private Holder.Reference<Object> getOrCreate(final ResourceKey<Object> id) {
            return this.this$0.holders.computeIfAbsent(id, k -> {
                return Holder.Reference.createStandAlone(this, k);
            });
        }

        @Override // net.minecraft.core.HolderGetter
        public Optional<HolderSet.Named<Object>> get(final TagKey<Object> id) {
            return Optional.of(getOrCreate(id));
        }

        @Override // net.minecraft.core.HolderGetter
        public HolderSet.Named<Object> getOrThrow(final TagKey<Object> id) {
            return getOrCreate(id);
        }

        private HolderSet.Named<Object> getOrCreate(final TagKey<Object> id) {
            return this.this$0.holderSets.computeIfAbsent(id, k -> {
                return HolderSet.emptyNamed(this, k);
            });
        }

        public <T> HolderGetter<T> castAsLookup() {
            return this;
        }
    }
}
