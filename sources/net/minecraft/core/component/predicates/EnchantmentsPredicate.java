package net.minecraft.core.component.predicates;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Function;
import net.minecraft.advancements.predicates.EnchantmentPredicate;
import net.minecraft.advancements.predicates.SingleComponentItemPredicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/* loaded from: client (1).jar:net/minecraft/core/component/predicates/EnchantmentsPredicate.class */
public abstract class EnchantmentsPredicate implements SingleComponentItemPredicate<ItemEnchantments> {
    private final List<EnchantmentPredicate> enchantments;

    protected EnchantmentsPredicate(final List<EnchantmentPredicate> enchantments) {
        this.enchantments = enchantments;
    }

    public static <T extends EnchantmentsPredicate> Codec<T> codec(final Function<List<EnchantmentPredicate>, T> constructor) {
        return EnchantmentPredicate.CODEC.listOf().xmap(constructor, (v0) -> {
            return v0.enchantments();
        });
    }

    protected List<EnchantmentPredicate> enchantments() {
        return this.enchantments;
    }

    @Override // net.minecraft.advancements.predicates.SingleComponentItemPredicate
    public boolean matches(final ItemEnchantments appliedEnchantments) {
        for (EnchantmentPredicate enchantment : this.enchantments) {
            if (!enchantment.containedIn(appliedEnchantments)) {
                return false;
            }
        }
        return true;
    }

    public static Enchantments enchantments(final List<EnchantmentPredicate> predicates) {
        return new Enchantments(predicates);
    }

    public static StoredEnchantments storedEnchantments(final List<EnchantmentPredicate> predicates) {
        return new StoredEnchantments(predicates);
    }

    /* loaded from: client (1).jar:net/minecraft/core/component/predicates/EnchantmentsPredicate$Enchantments.class */
    public static class Enchantments extends EnchantmentsPredicate {
        public static final Codec<Enchantments> CODEC = codec(Enchantments::new);

        @Override // net.minecraft.core.component.predicates.EnchantmentsPredicate, net.minecraft.advancements.predicates.SingleComponentItemPredicate
        public /* bridge */ /* synthetic */ boolean matches(final ItemEnchantments appliedEnchantments) {
            return super.matches(appliedEnchantments);
        }

        protected Enchantments(final List<EnchantmentPredicate> enchantments) {
            super(enchantments);
        }

        @Override // net.minecraft.advancements.predicates.SingleComponentItemPredicate
        public DataComponentType<ItemEnchantments> componentType() {
            return DataComponents.ENCHANTMENTS;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/core/component/predicates/EnchantmentsPredicate$StoredEnchantments.class */
    public static class StoredEnchantments extends EnchantmentsPredicate {
        public static final Codec<StoredEnchantments> CODEC = codec(StoredEnchantments::new);

        @Override // net.minecraft.core.component.predicates.EnchantmentsPredicate, net.minecraft.advancements.predicates.SingleComponentItemPredicate
        public /* bridge */ /* synthetic */ boolean matches(final ItemEnchantments appliedEnchantments) {
            return super.matches(appliedEnchantments);
        }

        protected StoredEnchantments(final List<EnchantmentPredicate> enchantments) {
            super(enchantments);
        }

        @Override // net.minecraft.advancements.predicates.SingleComponentItemPredicate
        public DataComponentType<ItemEnchantments> componentType() {
            return DataComponents.STORED_ENCHANTMENTS;
        }
    }
}
