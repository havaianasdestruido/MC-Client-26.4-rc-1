package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/EnchantRandomlyFunction.class */
public class EnchantRandomlyFunction extends LootItemConditionalFunction.ContextUser {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<EnchantRandomlyFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(RegistryCodecs.holderSet(Registries.ENCHANTMENT).optionalFieldOf("options").forGetter(f -> {
            return f.options;
        }), Codec.BOOL.optionalFieldOf("only_compatible", true).forGetter(f2 -> {
            return Boolean.valueOf(f2.onlyCompatible);
        }), Codec.BOOL.optionalFieldOf("include_additional_cost_component", false).forGetter(f3 -> {
            return Boolean.valueOf(f3.includeAdditionalCostComponent);
        }))).apply(i, (v1, v2, v3, v4) -> {
            return new EnchantRandomlyFunction(v1, v2, v3, v4);
        });
    });
    private final Optional<HolderSet<Enchantment>> options;
    private final boolean onlyCompatible;
    private final boolean includeAdditionalCostComponent;

    private EnchantRandomlyFunction(final Optional<Holder<LootItemCondition>> condition, final Optional<HolderSet<Enchantment>> options, final boolean onlyCompatible, final boolean includeAdditionalCostComponent) {
        super(condition);
        this.options = options;
        this.onlyCompatible = onlyCompatible;
        this.includeAdditionalCostComponent = includeAdditionalCostComponent;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.ContextUser, net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<EnchantRandomlyFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.LootContextUser
    public Set<ContextKey<?>> getRequiredParams() {
        return this.includeAdditionalCostComponent ? Set.of(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED) : Set.of();
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        RandomSource random = context.getRandom();
        boolean targetIsBook = itemStack.is((ItemStack) Items.BOOK);
        boolean shouldCheckCompatibility = !targetIsBook && this.onlyCompatible;
        Stream<Holder<Enchantment>> compatibleEnchantmentsStream = ((Stream) this.options.map((v0) -> {
            return v0.stream();
        }).orElseGet(() -> {
            return context.getLevel().registryAccess().lookupOrThrow((ResourceKey) Registries.ENCHANTMENT).listElements().map(Function.identity());
        })).filter(candidate -> {
            return !shouldCheckCompatibility || ((Enchantment) candidate.value()).canEnchant(itemStack);
        });
        List<Holder<Enchantment>> compatibleEnchantments = compatibleEnchantmentsStream.toList();
        Optional<Holder<Enchantment>> enchantment = Util.getRandomSafe(compatibleEnchantments, random);
        if (enchantment.isEmpty()) {
            LOGGER.warn("Couldn't find a compatible enchantment for {}", itemStack);
            return itemStack;
        }
        return enchantItem(itemStack, enchantment.get(), context);
    }

    private ItemStack enchantItem(ItemStack itemStack, final Holder<Enchantment> enchantment, final LootContext context) {
        RandomSource random = context.getRandom();
        int level = Mth.nextInt(random, enchantment.value().getMinLevel(), enchantment.value().getMaxLevel());
        if (itemStack.is((ItemStack) Items.BOOK)) {
            itemStack = new ItemStack(Items.ENCHANTED_BOOK);
        }
        itemStack.enchant(enchantment, level);
        if (this.includeAdditionalCostComponent && context.hasParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED)) {
            itemStack.set(DataComponents.ADDITIONAL_TRADE_COST, Integer.valueOf(2 + random.nextInt(5 + (level * 10)) + (3 * level)));
        }
        return itemStack;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/EnchantRandomlyFunction$Builder.class */
    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private Optional<HolderSet<Enchantment>> options = Optional.empty();
        private boolean onlyCompatible = true;
        private boolean includeAdditionalCostComponent = false;

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder
        public Builder getThis() {
            return this;
        }

        public Builder withEnchantment(final Holder<Enchantment> enchantment) {
            this.options = Optional.of(HolderSet.direct(enchantment));
            return this;
        }

        public Builder withOneOf(final HolderSet<Enchantment> enchantments) {
            this.options = Optional.of(enchantments);
            return this;
        }

        public Builder withOptions(final HolderSet<Enchantment> enchantments) {
            this.options = Optional.of(enchantments);
            return this;
        }

        public Builder allowingIncompatibleEnchantments() {
            this.onlyCompatible = false;
            return this;
        }

        public Builder includeAdditionalCostComponent() {
            this.includeAdditionalCostComponent = true;
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
        public LootItemFunction build() {
            return new EnchantRandomlyFunction(getCondition(), this.options, this.onlyCompatible, this.includeAdditionalCostComponent);
        }
    }

    public static Builder randomEnchantment() {
        return new Builder();
    }

    public static Builder randomApplicableEnchantment(final HolderGetter<Enchantment> enchantments) {
        return randomEnchantment().withOneOf(enchantments.getOrThrow(EnchantmentTags.ON_RANDOM_LOOT));
    }
}
