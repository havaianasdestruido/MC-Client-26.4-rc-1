package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.util.profiling.jfr.event.ChunkRegionIoEvent;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootTable.class */
public class LootTable implements Validatable {
    public static final long RANDOMIZE_SEED = 0;
    private final ContextKeySet paramSet;
    private final Optional<Identifier> randomSequence;
    private final List<LootPool> pools;
    private final Optional<Holder<LootItemFunction>> modifier;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<ResourceKey<LootTable>> KEY_CODEC = ResourceKey.codec(Registries.LOOT_TABLE);
    public static final ContextKeySet DEFAULT_PARAM_SET = LootContextParamSets.ALL_PARAMS;
    public static final Codec<LootTable> DIRECT_CODEC = Codec.lazyInitialized(() -> {
        return RecordCodecBuilder.create(i -> {
            return i.group(LootContextParamSets.CODEC.lenientOptionalFieldOf(ChunkRegionIoEvent.Fields.TYPE, DEFAULT_PARAM_SET).forGetter(t -> {
                return t.paramSet;
            }), Identifier.CODEC.optionalFieldOf("random_sequence").forGetter(t2 -> {
                return t2.randomSequence;
            }), LootPool.CODEC.listOf().optionalFieldOf("pools", List.of()).forGetter(t3 -> {
                return t3.pools;
            }), LootItemFunctions.CODEC.optionalFieldOf("modifier").forGetter(t4 -> {
                return t4.modifier;
            })).apply(i, LootTable::new);
        });
    });
    public static final Codec<Holder<LootTable>> CODEC = RegistryCodecs.holder(Registries.LOOT_TABLE, DIRECT_CODEC);
    public static final Codec<HolderSet<LootTable>> LIST_CODEC = RegistryCodecs.holderSet(Registries.LOOT_TABLE, DIRECT_CODEC);
    public static final LootTable EMPTY = new LootTable(LootContextParamSets.EMPTY, Optional.empty(), List.of(), Optional.empty());

    private LootTable(final ContextKeySet paramSet, final Optional<Identifier> randomSequence, final List<LootPool> pools, final Optional<Holder<LootItemFunction>> modifier) {
        this.paramSet = paramSet;
        this.randomSequence = randomSequence;
        this.pools = pools;
        this.modifier = modifier;
    }

    public static Consumer<ItemStack> createStackSplitter(final ServerLevel level, final Consumer<ItemStack> output) {
        return result -> {
            if (!result.isItemEnabled(level.enabledFeatures())) {
                return;
            }
            if (result.getCount() < result.getMaxStackSize()) {
                output.accept(result);
                return;
            }
            int count = result.getCount();
            while (count > 0) {
                ItemStack copy = result.copyWithCount(Math.min(result.getMaxStackSize(), count));
                count -= copy.getCount();
                output.accept(copy);
            }
        };
    }

    public void getRandomItemsRaw(final LootParams params, final Consumer<ItemStack> output) {
        getRandomItemsRaw(new LootContext.Builder(params).create(this.randomSequence), output);
    }

    public void getRandomItemsRaw(final LootContext context, final Consumer<ItemStack> output) {
        LootContext.VisitedEntry<?> breadcrumb = LootContext.createVisitedEntry(this);
        if (context.pushVisitedElement(breadcrumb)) {
            Consumer<ItemStack> decoratedOutput = LootItemFunction.decorate(this.modifier, output, context);
            for (LootPool pool : this.pools) {
                pool.addRandomItems(decoratedOutput, context);
            }
            context.popVisitedElement(breadcrumb);
            return;
        }
        LOGGER.warn("Detected infinite loop in loot tables");
    }

    public void getRandomItems(final LootParams params, final long optionalLootTableSeed, final Consumer<ItemStack> output) {
        getRandomItemsRaw(new LootContext.Builder(params).withOptionalRandomSeed(optionalLootTableSeed).create(this.randomSequence), createStackSplitter(params.getLevel(), output));
    }

    public void getRandomItems(final LootParams params, final Consumer<ItemStack> output) {
        getRandomItemsRaw(params, createStackSplitter(params.getLevel(), output));
    }

    public void getRandomItems(final LootContext context, final Consumer<ItemStack> output) {
        getRandomItemsRaw(context, createStackSplitter(context.getLevel(), output));
    }

    public ObjectArrayList<ItemStack> getRandomItems(final LootParams params, final RandomSource randomSource) {
        return getRandomItems(new LootContext.Builder(params).withOptionalRandomSource(randomSource).create(this.randomSequence));
    }

    public ObjectArrayList<ItemStack> getRandomItems(final LootParams params, final long optionalLootTableSeed) {
        return getRandomItems(new LootContext.Builder(params).withOptionalRandomSeed(optionalLootTableSeed).create(this.randomSequence));
    }

    public ObjectArrayList<ItemStack> getRandomItems(final LootParams params) {
        return getRandomItems(new LootContext.Builder(params).create(this.randomSequence));
    }

    private ObjectArrayList<ItemStack> getRandomItems(final LootContext context) {
        ObjectArrayList<ItemStack> result = new ObjectArrayList<>();
        Objects.requireNonNull(result);
        getRandomItems(context, (v1) -> {
            r2.add(v1);
        });
        return result;
    }

    public ContextKeySet getParamSet() {
        return this.paramSet;
    }

    @Override // net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
        Validatable.validate(context, "pools", this.pools);
        Validatable.validateHolder(context, "modifier", this.modifier);
    }

    public void fill(final Container container, final LootParams params, final long optionalRandomSeed) {
        LootContext context = new LootContext.Builder(params).withOptionalRandomSeed(optionalRandomSeed).create(this.randomSequence);
        ObjectArrayList<ItemStack> itemStacks = getRandomItems(context);
        RandomSource random = context.getRandom();
        List<Integer> availableSlots = getAvailableSlots(container, random);
        shuffleAndSplitItems(itemStacks, availableSlots.size(), random);
        ObjectListIterator it = itemStacks.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = (ItemStack) it.next();
            if (availableSlots.isEmpty()) {
                LOGGER.warn("Tried to over-fill a container");
                return;
            } else if (itemStack.isEmpty()) {
                container.setItem(availableSlots.remove(availableSlots.size() - 1).intValue(), ItemStack.EMPTY);
            } else {
                container.setItem(availableSlots.remove(availableSlots.size() - 1).intValue(), itemStack);
            }
        }
    }

    private void shuffleAndSplitItems(final ObjectArrayList<ItemStack> result, final int availableSlots, final RandomSource random) {
        List<ItemStack> splittableItems = new ArrayList<>();
        ObjectListIterator it = result.iterator();
        while (it.hasNext()) {
            ItemStack itemStack = (ItemStack) it.next();
            if (itemStack.isEmpty()) {
                it.remove();
            } else if (itemStack.getCount() > 1) {
                splittableItems.add(itemStack);
                it.remove();
            }
        }
        while ((availableSlots - result.size()) - splittableItems.size() > 0 && !splittableItems.isEmpty()) {
            ItemStack itemStack2 = splittableItems.remove(Mth.nextInt(random, 0, splittableItems.size() - 1));
            int remove = Mth.nextInt(random, 1, itemStack2.getCount() / 2);
            ItemStack copy = itemStack2.split(remove);
            if (itemStack2.getCount() > 1 && random.nextBoolean()) {
                splittableItems.add(itemStack2);
            } else {
                result.add(itemStack2);
            }
            if (copy.getCount() > 1 && random.nextBoolean()) {
                splittableItems.add(copy);
            } else {
                result.add(copy);
            }
        }
        result.addAll(splittableItems);
        Util.shuffle(result, random);
    }

    private List<Integer> getAvailableSlots(final Container container, final RandomSource random) {
        ObjectArrayList<Integer> slots = new ObjectArrayList<>();
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (container.getItem(i).isEmpty()) {
                slots.add(Integer.valueOf(i));
            }
        }
        Util.shuffle(slots, random);
        return slots;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/LootTable$Builder.class */
    public static class Builder implements FunctionUserBuilder<Builder> {
        private final ImmutableList.Builder<LootPool> pools = ImmutableList.builder();
        private final ImmutableList.Builder<Holder<LootItemFunction>> functions = ImmutableList.builder();
        private ContextKeySet paramSet = LootTable.DEFAULT_PARAM_SET;
        private Optional<Identifier> randomSequence = Optional.empty();

        @Override // net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder
        public /* bridge */ /* synthetic */ Builder apply(final Holder function) {
            return apply((Holder<LootItemFunction>) function);
        }

        public Builder withPool(final LootPool.Builder pool) {
            this.pools.add(pool.build());
            return this;
        }

        public Builder setParamSet(final ContextKeySet paramSet) {
            this.paramSet = paramSet;
            return this;
        }

        public Builder setRandomSequence(final Identifier key) {
            this.randomSequence = Optional.of(key);
            return this;
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder
        public Builder apply(final Holder<LootItemFunction> function) {
            this.functions.add(function);
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder, net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
        public Builder unwrap() {
            return this;
        }

        public LootTable build() {
            return new LootTable(this.paramSet, this.randomSequence, this.pools.build(), FunctionUserBuilder.buildFunction(this.functions.build()));
        }
    }

    public static Builder lootTable() {
        return new Builder();
    }
}
