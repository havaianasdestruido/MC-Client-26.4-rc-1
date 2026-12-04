package net.minecraft.world.level.storage.loot.predicates;

import java.util.List;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.EnchantmentPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/* loaded from: client (1).jar:net/minecraft/world/level/storage/loot/predicates/LootPredicates.class */
public class LootPredicates {
    public static final ResourceKey<LootItemCondition> TOOL_CAN_SILK_TOUCH = createKey("tool/can_silk_touch");
    public static final ResourceKey<LootItemCondition> TOOL_CAN_SHEAR = createKey("tool/can_shear");
    public static final ResourceKey<LootItemCondition> FAST_FURNACE = createKey("block/fast_cooking");

    private static ResourceKey<LootItemCondition> createKey(final String name) {
        return ResourceKey.create(Registries.PREDICATE, Identifier.withDefaultNamespace(name));
    }

    public static void bootstrap(final BootstrapContext<LootItemCondition> context) {
        HolderGetter<S> lookup = context.lookup(Registries.ENCHANTMENT);
        HolderGetter<S> lookup2 = context.lookup(Registries.ITEM);
        HolderGetter<S> lookup3 = context.lookup(Registries.BLOCK);
        context.register(TOOL_CAN_SILK_TOUCH, MatchTool.toolMatches(ItemPredicate.Builder.item().withComponents(DataComponentMatchers.Builder.components().partial(DataComponentPredicates.ENCHANTMENTS, EnchantmentsPredicate.enchantments(List.of(new EnchantmentPredicate(lookup.getOrThrow((ResourceKey<S>) Enchantments.SILK_TOUCH), MinMaxBounds.Ints.atLeast(1))))).build())).build());
        context.register(TOOL_CAN_SHEAR, MatchTool.toolMatches(ItemPredicate.Builder.item().of((HolderGetter<Item>) lookup2, Items.SHEARS)).build());
        context.register(FAST_FURNACE, MatchBlock.blockMatches(BlockPredicate.Builder.block().of((HolderGetter<Block>) lookup3, Blocks.SMOKER, Blocks.BLAST_FURNACE)).build());
    }
}
