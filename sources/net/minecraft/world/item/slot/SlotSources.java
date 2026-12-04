package net.minecraft.world.item.slot;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;

/* loaded from: client (1).jar:net/minecraft/world/item/slot/SlotSources.class */
public interface SlotSources {
    public static final Codec<SlotSource> TYPED_CODEC = BuiltInRegistries.SLOT_SOURCE_TYPE.byNameCodec().dispatch((v0) -> {
        return v0.codec();
    }, c -> {
        return c;
    });
    public static final Codec<SlotSource> DIRECT_CODEC = Codec.lazyInitialized(() -> {
        return Codec.either(TYPED_CODEC, GroupSlotSource.INLINE_CODEC).xmap(typedOrInline -> {
            return (SlotSource) typedOrInline.map(e -> {
                return e;
            }, e2 -> {
                return e2;
            });
        }, slotSource -> {
            if (slotSource instanceof GroupSlotSource) {
                GroupSlotSource composite = (GroupSlotSource) slotSource;
                return Either.right(composite);
            }
            return Either.left(slotSource);
        });
    });
    public static final Codec<Holder<SlotSource>> CODEC = RegistryCodecs.holder(Registries.SLOT_SOURCE, DIRECT_CODEC);
    public static final Codec<HolderSet<SlotSource>> LIST_CODEC = RegistryCodecs.holderSet(Registries.SLOT_SOURCE, TYPED_CODEC);

    static void bootstrap(final WritableRegistry<MapCodec<? extends SlotSource>> registry) {
        Registry.register((WritableRegistry<? super MapCodec<GroupSlotSource>>) registry, "group", GroupSlotSource.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<FilteredSlotSource>>) registry, "filtered", FilteredSlotSource.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<LimitSlotSource>>) registry, "limit_slots", LimitSlotSource.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<RangeSlotSource>>) registry, "slot_range", RangeSlotSource.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<ContentsSlotSource>>) registry, "contents", ContentsSlotSource.MAP_CODEC);
        Registry.register((WritableRegistry<? super MapCodec<EmptySlotSource>>) registry, "empty", EmptySlotSource.MAP_CODEC);
    }
}
