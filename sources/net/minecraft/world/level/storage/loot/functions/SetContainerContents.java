package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulators;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetContainerContents.class */
public class SetContainerContents extends LootItemConditionalFunction {
    public static final MapCodec<SetContainerContents> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(ContainerComponentManipulators.CODEC.fieldOf("component").forGetter(f -> {
            return f.component;
        }), LootPoolEntries.CODEC.listOf().fieldOf("entries").forGetter(f2 -> {
            return f2.entries;
        }))).apply(i, SetContainerContents::new);
    });
    private final ContainerComponentManipulator<?> component;
    private final List<LootPoolEntryContainer> entries;

    private SetContainerContents(final Optional<Holder<LootItemCondition>> condition, final ContainerComponentManipulator<?> component, final List<LootPoolEntryContainer> entries) {
        super(condition);
        this.component = component;
        this.entries = List.copyOf(entries);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<SetContainerContents> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }
        Stream.Builder<ItemStack> contents = Stream.builder();
        this.entries.forEach(e -> {
            e.expand(context, entry -> {
                ServerLevel level = context.getLevel();
                Objects.requireNonNull(contents);
                entry.createItemStack(LootTable.createStackSplitter(level, (v1) -> {
                    r2.add(v1);
                }), context);
            });
        });
        this.component.setContents(itemStack, contents.build());
        return itemStack;
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public void validateCustom(final ValidationContext context) {
        Validatable.validate(context, "entries", this.entries);
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/SetContainerContents$Builder.class */
    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final ImmutableList.Builder<LootPoolEntryContainer> entries = ImmutableList.builder();
        private final ContainerComponentManipulator<?> component;

        public Builder(final ContainerComponentManipulator<?> component) {
            this.component = component;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder
        public Builder getThis() {
            return this;
        }

        public Builder withEntry(final LootPoolEntryContainer.Builder<?> entry) {
            this.entries.add(entry.build());
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
        public LootItemFunction build() {
            return new SetContainerContents(getCondition(), this.component, this.entries.build());
        }
    }

    public static Builder setContents(final ContainerComponentManipulator<?> component) {
        return new Builder(component);
    }
}
