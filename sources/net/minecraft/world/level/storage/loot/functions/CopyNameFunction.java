package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextArg;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/functions/CopyNameFunction.class */
public class CopyNameFunction extends LootItemConditionalFunction.ContextUser {
    public static final MapCodec<CopyNameFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return commonFields(i).and(LootContextArg.ENTITY_OR_BLOCK.fieldOf("source").forGetter(f -> {
            return f.source;
        })).apply(i, CopyNameFunction::new);
    });
    private final LootContextArg<Object> source;

    private CopyNameFunction(final Optional<Holder<LootItemCondition>> condition, final LootContextArg<?> source) {
        super(condition);
        this.source = LootContextArg.cast(source);
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction.ContextUser, net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction, net.minecraft.world.level.storage.loot.functions.LootItemFunction
    public MapCodec<CopyNameFunction> codec() {
        return MAP_CODEC;
    }

    @Override // net.minecraft.world.level.storage.loot.LootContextUser
    public Set<ContextKey<?>> getRequiredParams() {
        return Set.of(this.source.contextParam());
    }

    @Override // net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
    public ItemStack run(final ItemStack itemStack, final LootContext context) {
        Object maybeNameable = this.source.get(context);
        if (maybeNameable instanceof Nameable) {
            Nameable nameable = (Nameable) maybeNameable;
            itemStack.set(DataComponents.CUSTOM_NAME, nameable.getCustomName());
        }
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> copyName(final LootContextArg<?> target) {
        return simpleBuilder(conditions -> {
            return new CopyNameFunction(conditions, target);
        });
    }
}
