package net.minecraft.world.item.enchantment;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Collections;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/* loaded from: client (1).jar:net/minecraft/world/item/enchantment/ItemEnchantments.class */
public class ItemEnchantments implements TooltipProvider {
    public static final ItemEnchantments EMPTY = new ItemEnchantments(new Object2IntOpenHashMap());
    private static final Codec<Integer> LEVEL_CODEC = Codec.intRange(1, 255);
    public static final Codec<ItemEnchantments> CODEC = Codec.unboundedMap(Enchantment.CODEC, LEVEL_CODEC).xmap(map -> {
        return new ItemEnchantments(new Object2IntOpenHashMap(map));
    }, enchantments -> {
        return enchantments.enchantments;
    });
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemEnchantments> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.map(Object2IntOpenHashMap::new, Enchantment.STREAM_CODEC, ByteBufCodecs.VAR_INT), c -> {
        return c.enchantments;
    }, ItemEnchantments::new);
    private final Object2IntOpenHashMap<Holder<Enchantment>> enchantments;

    /* JADX WARN: Removed duplicated region for block: B:5:0x001c  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private ItemEnchantments(final it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap<net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment>> r6) {
        /*
            r5 = this;
            r0 = r5
            r0.<init>()
            r0 = r5
            r1 = r6
            r0.enchantments = r1
            r0 = r6
            it.unimi.dsi.fastutil.objects.Object2IntMap$FastEntrySet r0 = r0.object2IntEntrySet()
            it.unimi.dsi.fastutil.objects.ObjectIterator r0 = r0.iterator()
            r7 = r0
        L13:
            r0 = r7
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L56
            r0 = r7
            java.lang.Object r0 = r0.next()
            it.unimi.dsi.fastutil.objects.Object2IntMap$Entry r0 = (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry) r0
            r8 = r0
            r0 = r8
            int r0 = r0.getIntValue()
            r9 = r0
            r0 = r9
            if (r0 < 0) goto L3b
            r0 = r9
            r1 = 255(0xff, float:3.57E-43)
            if (r0 <= r1) goto L53
        L3b:
            java.lang.IllegalArgumentException r0 = new java.lang.IllegalArgumentException
            r1 = r0
            r2 = r8
            java.lang.Object r2 = r2.getKey()
            java.lang.String r2 = java.lang.String.valueOf(r2)
            r3 = r9
            java.lang.String r2 = "Enchantment " + r2 + " has invalid level " + r3
            r1.<init>(r2)
            throw r0
        L53:
            goto L13
        L56:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.enchantment.ItemEnchantments.<init>(it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap):void");
    }

    public int getLevel(final Holder<Enchantment> enchantment) {
        return this.enchantments.getInt(enchantment);
    }

    @Override // net.minecraft.world.item.component.TooltipProvider
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> consumer, final TooltipFlag flag, final DataComponentGetter components) {
        HolderLookup.Provider registries = context.registries();
        HolderSet<Enchantment> order = getTagOrEmpty(registries, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);
        Iterator<Enchantment> it = order.iterator();
        while (it.hasNext()) {
            Holder<Enchantment> enchantment = (Holder) it.next();
            int level = this.enchantments.getInt(enchantment);
            if (level > 0) {
                consumer.accept(Enchantment.getFullname(enchantment, level));
            }
        }
        ObjectIterator it2 = this.enchantments.object2IntEntrySet().iterator();
        while (it2.hasNext()) {
            Object2IntMap.Entry<Holder<Enchantment>> entry = (Object2IntMap.Entry) it2.next();
            if (!order.contains((Holder) entry.getKey())) {
                consumer.accept(Enchantment.getFullname((Holder) entry.getKey(), entry.getIntValue()));
            }
        }
    }

    private static <T> HolderSet<T> getTagOrEmpty(final HolderLookup.Provider registries, final ResourceKey<Registry<T>> registry, final TagKey<T> tag) {
        if (registries != null) {
            Optional<HolderSet.Named<T>> maybeOrder = registries.lookupOrThrow((ResourceKey) registry).get(tag);
            if (maybeOrder.isPresent()) {
                return maybeOrder.get();
            }
        }
        return HolderSet.empty();
    }

    public Set<Holder<Enchantment>> keySet() {
        return Collections.unmodifiableSet(this.enchantments.keySet());
    }

    public Set<Object2IntMap.Entry<Holder<Enchantment>>> entrySet() {
        return Collections.unmodifiableSet(this.enchantments.object2IntEntrySet());
    }

    public int size() {
        return this.enchantments.size();
    }

    public boolean isEmpty() {
        return this.enchantments.isEmpty();
    }

    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof ItemEnchantments) {
            ItemEnchantments that = (ItemEnchantments) obj;
            return this.enchantments.equals(that.enchantments);
        }
        return false;
    }

    public int hashCode() {
        return this.enchantments.hashCode();
    }

    public String toString() {
        return "ItemEnchantments{enchantments=" + String.valueOf(this.enchantments) + "}";
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/enchantment/ItemEnchantments$Mutable.class */
    public static class Mutable {
        private final Object2IntOpenHashMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();

        public Mutable(final ItemEnchantments enchantments) {
            this.enchantments.putAll(enchantments.enchantments);
        }

        public void set(final Holder<Enchantment> enchantment, final int level) {
            if (level <= 0) {
                this.enchantments.removeInt(enchantment);
            } else {
                this.enchantments.put(enchantment, Math.min(level, 255));
            }
        }

        public void upgrade(final Holder<Enchantment> enchantment, final int level) {
            if (level > 0) {
                this.enchantments.merge(enchantment, Math.min(level, 255), (v0, v1) -> {
                    return Integer.max(v0, v1);
                });
            }
        }

        public void removeIf(final Predicate<Holder<Enchantment>> predicate) {
            this.enchantments.keySet().removeIf(predicate);
        }

        public int getLevel(final Holder<Enchantment> enchantment) {
            return this.enchantments.getOrDefault(enchantment, 0);
        }

        public Set<Holder<Enchantment>> keySet() {
            return this.enchantments.keySet();
        }

        public ItemEnchantments toImmutable() {
            return new ItemEnchantments(this.enchantments);
        }
    }
}
