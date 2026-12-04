package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/UniformContainerBase.class */
public abstract class UniformContainerBase extends LootPoolEntryContainer {
    public static final int DEFAULT_WEIGHT = 1;
    public static final int DEFAULT_QUALITY = 0;
    protected final int weight;
    protected final int quality;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/UniformContainerBase$EntryConstructor.class */
    public interface EntryConstructor {
        UniformContainerBase build(int weight, int quality, Optional<Holder<LootItemCondition>> condition, Optional<Holder<LootItemFunction>> modifier);
    }

    @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
    public abstract MapCodec<? extends UniformContainerBase> codec();

    /* JADX INFO: Access modifiers changed from: protected */
    public UniformContainerBase(final int weight, final int quality, final Optional<Holder<LootItemCondition>> condition, final Optional<Holder<LootItemFunction>> modifier) {
        super(condition, modifier);
        this.weight = weight;
        this.quality = quality;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <T extends UniformContainerBase> Products.P4<RecordCodecBuilder.Mu<T>, Integer, Integer, Optional<Holder<LootItemCondition>>, Optional<Holder<LootItemFunction>>> uniformFields(final RecordCodecBuilder.Instance<T> i) {
        return i.group(Codec.INT.optionalFieldOf("weight", 1).forGetter(e -> {
            return Integer.valueOf(e.weight);
        }), Codec.INT.optionalFieldOf("quality", 0).forGetter(e2 -> {
            return Integer.valueOf(e2.quality);
        })).and(commonFields(i).t1()).and(LootItemFunctions.CODEC.optionalFieldOf("modifier").forGetter(e3 -> {
            return e3.modifier;
        }));
    }

    @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer, net.minecraft.world.level.storage.loot.Validatable
    public void validate(final ValidationContext context) {
        super.validate(context);
        Validatable.validateHolder(context, "modifier", this.modifier);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/UniformContainerBase$Builder.class */
    public static abstract class Builder<T extends Builder<T>> extends LootPoolEntryContainer.Builder<T> {
        protected int weight = 1;
        protected int quality = 0;

        public T setWeight(final int weight) {
            this.weight = weight;
            return (T) getThis();
        }

        public T setQuality(final int quality) {
            this.quality = quality;
            return (T) getThis();
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/UniformContainerBase$EntryBase.class */
    protected abstract class EntryBase implements LootPoolEntry {
        final /* synthetic */ UniformContainerBase this$0;

        /* JADX INFO: Access modifiers changed from: protected */
        public EntryBase(final UniformContainerBase this$0) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
        }

        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntry
        public int getWeight(final float luck) {
            return Math.max(Mth.floor(this.this$0.weight + (this.this$0.quality * luck)), 0);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/entries/UniformContainerBase$DummyBuilder.class */
    private static class DummyBuilder extends Builder<DummyBuilder> {
        private final EntryConstructor constructor;

        public DummyBuilder(final EntryConstructor constructor) {
            this.constructor = constructor;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public DummyBuilder getThis() {
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder
        public LootPoolEntryContainer build() {
            return this.constructor.build(this.weight, this.quality, getCondition(), getModifier());
        }
    }

    public static Builder<?> simpleBuilder(final EntryConstructor constructor) {
        return new DummyBuilder(constructor);
    }
}
