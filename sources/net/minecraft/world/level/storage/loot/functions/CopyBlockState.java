package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/CopyBlockState.class */
public class CopyBlockState extends LootItemConditionalFunction.ContextUser {
    public static final MapCodec<CopyBlockState> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(i.group(BuiltInRegistries.BLOCK.holderByNameCodec().fieldOf("block").forGetter(f -> {
            return f.block;
        }), Codec.STRING.listOf().fieldOf(StateHolder.PROPERTIES_TAG).forGetter(f2 -> {
            return f2.properties.stream().map((v0) -> {
                return v0.getName();
            }).toList();
        }))).apply(i, CopyBlockState::new);
    });
    private final Holder<Block> block;
    private final Set<Property<?>> properties;

    private CopyBlockState(final Optional<Holder<LootItemCondition>> condition, final Holder<Block> block, final Set<Property<?>> properties) {
        super(condition);
        this.block = block;
        this.properties = properties;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private CopyBlockState(final java.util.Optional<net.minecraft.core.Holder<net.minecraft.world.level.storage.loot.predicates.LootItemCondition>> r8, final net.minecraft.core.Holder<net.minecraft.world.level.block.Block> r9, final java.util.List<java.lang.String> r10) {
        /*
            r7 = this;
            r0 = r7
            r1 = r8
            r2 = r9
            r3 = r10
            java.util.stream.Stream r3 = r3.stream()
            r4 = r9
            java.lang.Object r4 = r4.value()
            net.minecraft.world.level.block.Block r4 = (net.minecraft.world.level.block.Block) r4
            net.minecraft.world.level.block.state.StateDefinition r4 = r4.getStateDefinition()
            r5 = r4
            java.lang.Object r5 = java.util.Objects.requireNonNull(r5)
            void r4 = this::getProperty
            java.util.stream.Stream r3 = r3.map(r4)
            void r4 = (v0) -> { // java.util.function.Predicate.test(java.lang.Object):boolean
                return java.util.Objects.nonNull(v0);
            }
            java.util.stream.Stream r3 = r3.filter(r4)
            java.util.stream.Collector r4 = java.util.stream.Collectors.toSet()
            java.lang.Object r3 = r3.collect(r4)
            java.util.Set r3 = (java.util.Set) r3
            r0.<init>(r1, r2, r3)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.storage.loot.functions.CopyBlockState.<init>(java.util.Optional, net.minecraft.core.Holder, java.util.List):void");
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.ContextUser, net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<CopyBlockState> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.LootContextUser
    public Set<ContextKey<?>> getRequiredParams() {
        return Set.of(LootContextParams.BLOCK_STATE);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    protected ItemStack run(final ItemStack itemStack, final LootContext context) {
        BlockState state = (BlockState) context.getOptional(LootContextParams.BLOCK_STATE);
        if (state != null) {
            itemStack.update(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY, itemState -> {
                for (Property<?> property : this.properties) {
                    if (state.hasProperty(property)) {
                        itemState = itemState.with(property, state);
                    }
                }
                return itemState;
            });
        }
        return itemStack;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/CopyBlockState$Builder.class */
    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final Holder<Block> block;
        private final ImmutableSet.Builder<Property<?>> properties = ImmutableSet.builder();

        private Builder(final Block block) {
            this.block = block.builtInRegistryHolder();
        }

        public Builder copy(final Property<?> property) {
            if (!this.block.value().getStateDefinition().getProperties().contains(property)) {
                throw new IllegalStateException("Property " + String.valueOf(property) + " is not present on block " + String.valueOf(this.block));
            }
            this.properties.add(property);
            return this;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.Builder
        public Builder getThis() {
            return this;
        }

        @Override // net.minecraft.world.level.storage.loot.functions.LootItemFunction.Builder
        public LootItemFunction build() {
            return new CopyBlockState(getCondition(), this.block, (Set<Property<?>>) this.properties.build());
        }
    }

    public static Builder copyState(final Block block) {
        return new Builder(block);
    }
}
