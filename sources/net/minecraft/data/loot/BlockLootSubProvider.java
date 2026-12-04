package net.minecraft.data.loot;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.IntStream;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.MossyCarpetBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.SegmentableBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.IntLimit;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LimitCount;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootPredicates;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/* loaded from: client (1).jar:net/minecraft/data/loot/BlockLootSubProvider.class */
public abstract class BlockLootSubProvider implements LootTableSubProvider {
    protected final LootTableSubProvider.Context output;
    protected final HolderGetter<Enchantment> enchantments;
    protected final HolderGetter<Item> items;
    protected final HolderGetter<Block> blocks;
    protected final HolderGetter<LootItemCondition> predicates;
    private final Set<Item> explosionResistant;
    private final FeatureFlagSet enabledFeatures;
    private final Map<ResourceKey<LootTable>, LootTable.Builder> map = new HashMap();
    protected static final float[] NORMAL_LEAVES_SAPLING_CHANCES = {0.05f, 0.0625f, 0.083333336f, 0.1f};
    private static final float[] NORMAL_LEAVES_STICK_CHANCES = {0.02f, 0.022222223f, 0.025f, 0.033333335f, 0.1f};

    protected abstract void generate();

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockLootSubProvider(final Set<Item> explosionResistant, final FeatureFlagSet enabledFeatures, final LootTableSubProvider.Context output) {
        this.explosionResistant = explosionResistant;
        this.enabledFeatures = enabledFeatures;
        this.output = output;
        this.enchantments = output.lookup(Registries.ENCHANTMENT);
        this.items = output.lookup(Registries.ITEM);
        this.blocks = output.lookup(Registries.BLOCK);
        this.predicates = output.lookup(Registries.PREDICATE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Holder<LootItemCondition> hasSilkTouch() {
        return this.predicates.getOrThrow(LootPredicates.TOOL_CAN_SILK_TOUCH);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootItemCondition.Builder doesNotHaveSilkTouch() {
        return InvertedLootItemCondition.invert(hasSilkTouch());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Holder<LootItemCondition> hasShears() {
        return this.predicates.getOrThrow(LootPredicates.TOOL_CAN_SHEAR);
    }

    private LootItemCondition.Builder hasShearsOrSilkTouch() {
        return new AnyOfCondition.Builder(new LootItemCondition.Builder[0]).or(hasShears()).or(hasSilkTouch());
    }

    private LootItemCondition.Builder doesNotHaveShearsOrSilkTouch() {
        return hasShearsOrSilkTouch().invert();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <T extends FunctionUserBuilder<T>> T applyExplosionDecay(final ItemLike type, final FunctionUserBuilder<T> builder) {
        if (!this.explosionResistant.contains(type.asItem())) {
            return builder.apply(ApplyExplosionDecay.explosionDecay());
        }
        return builder.unwrap();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <T extends ConditionUserBuilder<T>> T applyExplosionCondition(final ItemLike type, final ConditionUserBuilder<T> builder) {
        if (!this.explosionResistant.contains(type.asItem())) {
            return builder.when(ExplosionCondition.survivesExplosion());
        }
        return builder.unwrap();
    }

    public LootTable.Builder createSingleItemTable(final ItemLike drop) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(drop, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(drop))));
    }

    private static LootTable.Builder createSelfDropDispatchTable(final Block original, final Holder<LootItemCondition> condition, final LootPoolEntryContainer.Builder<?> entry) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(((UniformContainerBase.Builder) LootItem.lootTableItem(original).when(condition)).otherwise(entry)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createSilkTouchDispatchTable(final Block original, final LootPoolEntryContainer.Builder<?> entry) {
        return createSelfDropDispatchTable(original, hasSilkTouch(), entry);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createShearsDispatchTable(final Block original, final LootPoolEntryContainer.Builder<?> entry) {
        return createSelfDropDispatchTable(original, hasShears(), entry);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createSilkTouchOrShearsDispatchTable(final Block original, final LootPoolEntryContainer.Builder<?> entry) {
        return createSelfDropDispatchTable(original, Holder.direct(hasShearsOrSilkTouch().build()), entry);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createSingleItemTableWithSilkTouch(final Block original, final ItemLike drop) {
        return createSilkTouchDispatchTable(original, (LootPoolEntryContainer.Builder) applyExplosionCondition(original, LootItem.lootTableItem(drop)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createSingleItemTable(final ItemLike drop, final Holder<ContextIntProvider> count) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) applyExplosionDecay(drop, LootItem.lootTableItem(drop).apply(SetItemCountFunction.setCount(count)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createSingleItemTableWithSilkTouch(final Block original, final ItemLike drop, final Holder<ContextIntProvider> count) {
        return createSilkTouchDispatchTable(original, (LootPoolEntryContainer.Builder) applyExplosionDecay(original, LootItem.lootTableItem(drop).apply(SetItemCountFunction.setCount(count))));
    }

    private LootTable.Builder createSilkTouchOnlyTable(final ItemLike drop) {
        return LootTable.lootTable().withPool(LootPool.lootPool().when(hasSilkTouch()).setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(drop)));
    }

    private LootTable.Builder createPotFlowerItemTable(final ItemLike flower) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(Blocks.FLOWER_POT, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(Blocks.FLOWER_POT)))).withPool((LootPool.Builder) applyExplosionCondition(flower, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(flower))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createSlabItemTable(final Block slab) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) applyExplosionDecay(slab, LootItem.lootTableItem(slab).apply((LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.exactly(2)).when(MatchBlock.blockMatches(this.blocks, slab, StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Incorrect types in method signature: <T::Ljava/lang/Comparable<TT;>;:Lnet/minecraft/util/StringRepresentable;>(Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/block/state/properties/Property<TT;>;TT;)Lnet/minecraft/world/level/storage/loot/LootTable$Builder; */
    public LootTable.Builder createSinglePropConditionTable(final Block drop, final Property property, final Comparable value) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(drop, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(drop).when(MatchBlock.blockMatches(this.blocks, drop, StatePropertiesPredicate.Builder.properties().hasProperty(property, value))))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createNameableBlockEntityTable(final Block drop) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(drop, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(drop).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createShulkerBoxDrop(final Block shulkerBox) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(shulkerBox, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(shulkerBox).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME).include(DataComponents.CONTAINER).include(DataComponents.LOCK).include(DataComponents.CONTAINER_LOOT)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createCopperOreDrops(final Block block) {
        return createSilkTouchDispatchTable(block, (LootPoolEntryContainer.Builder) applyExplosionDecay(block, ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.RAW_COPPER).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 5)))).apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createLapisOreDrops(final Block block) {
        return createSilkTouchDispatchTable(block, (LootPoolEntryContainer.Builder) applyExplosionDecay(block, ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.LAPIS_LAZULI).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 9)))).apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createRedstoneOreDrops(final Block block) {
        return createSilkTouchDispatchTable(block, (LootPoolEntryContainer.Builder) applyExplosionDecay(block, ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.REDSTONE).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 5)))).apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createBannerDrop(final Block original) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(original, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(original).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME).include(DataComponents.ITEM_NAME).include(DataComponents.TOOLTIP_DISPLAY).include(DataComponents.BANNER_PATTERNS).include(DataComponents.RARITY)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createBeeNestDrop(final Block original) {
        return LootTable.lootTable().withPool(LootPool.lootPool().when(hasSilkTouch()).setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(original).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.BEES))).apply(CopyBlockState.copyState(original).copy(BeehiveBlock.HONEY_LEVEL))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createBeeHiveDrop(final Block original) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(((UniformContainerBase.Builder) ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(original).when(hasSilkTouch())).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.BEES))).apply(CopyBlockState.copyState(original).copy(BeehiveBlock.HONEY_LEVEL))).otherwise(LootItem.lootTableItem(original))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createCaveVinesDrop(final Block original) {
        return LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.GLOW_BERRIES)).when(MatchBlock.blockMatches(this.blocks, original, StatePropertiesPredicate.Builder.properties().hasProperty((Property<Boolean>) CaveVines.BERRIES, true))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createCopperGolemStatueBlock(final Block block) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionCondition(block, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(block).apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME))).apply(CopyBlockState.copyState(block).copy(CopperGolemStatueBlock.POSE)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createOreDrop(final Block original, final Item drop) {
        return createSilkTouchDispatchTable(original, (LootPoolEntryContainer.Builder) applyExplosionDecay(original, LootItem.lootTableItem(drop).apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createMushroomBlockDrop(final Block original, final ItemLike drop) {
        return createSilkTouchDispatchTable(original, (LootPoolEntryContainer.Builder) applyExplosionDecay(original, ((UniformContainerBase.Builder) LootItem.lootTableItem(drop).apply(SetItemCountFunction.setCount(ContextIntProviders.between(-6, 2)))).apply(LimitCount.limitCount(IntLimit.lowerBound(0)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createGrassDrops(final Block original) {
        return createShearsDispatchTable(original, (LootPoolEntryContainer.Builder) applyExplosionDecay(original, ((UniformContainerBase.Builder) LootItem.lootTableItem(Items.WHEAT_SEEDS).when(LootItemRandomChanceCondition.randomChance(0.125f))).apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE), 2))));
    }

    public LootTable.Builder createStemDrops(final Block block, final Item drop) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionDecay(block, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(drop).apply(StemBlock.AGE.getPossibleValues(), age -> {
            return (LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.binomial(3, (age.intValue() + 1) / 15.0f)).when(MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty(StemBlock.AGE, age.intValue())));
        }))));
    }

    public LootTable.Builder createAttachedStemDrops(final Block block, final Item drop) {
        return LootTable.lootTable().withPool((LootPool.Builder) applyExplosionDecay(block, LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(drop).apply(SetItemCountFunction.setCount(ContextIntProviders.binomial(3, 0.53333336f))))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createShearsOnlyDrop(final ItemLike drop) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).when(hasShears()).add(LootItem.lootTableItem(drop)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createShearsOrSilkTouchOnlyDrop(final ItemLike drop) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).when(hasShearsOrSilkTouch()).add(LootItem.lootTableItem(drop)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createMultifaceBlockDrops(final Block block, final Holder<LootItemCondition> condition) {
        return LootTable.lootTable().withPool(LootPool.lootPool().add((LootPoolEntryContainer.Builder) applyExplosionDecay(block, ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(block).when(condition)).apply(Direction.values(), dir -> {
            return (LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.exactly(1), true).when(MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty((Property<Boolean>) MultifaceBlock.getFaceProperty(dir), true)));
        })).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(-1), true)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createMultifaceBlockDrops(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().add((LootPoolEntryContainer.Builder) applyExplosionDecay(block, ((UniformContainerBase.Builder) LootItem.lootTableItem(block).apply(Direction.values(), dir -> {
            return (LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.exactly(1), true).when(MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty((Property<Boolean>) MultifaceBlock.getFaceProperty(dir), true)));
        })).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(-1), true)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createMossyCarpetBlockDrops(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().add((LootPoolEntryContainer.Builder) applyExplosionDecay(block, (FunctionUserBuilder) LootItem.lootTableItem(block).when(MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty((Property<Boolean>) MossyCarpetBlock.BASE, true))))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createLeavesDrops(final Block original, final Block sapling, final float... saplingChances) {
        return createSilkTouchOrShearsDispatchTable(original, (LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) applyExplosionCondition(original, LootItem.lootTableItem(sapling))).when(BonusLevelTableCondition.bonusLevelFlatChance(this.enchantments.getOrThrow(Enchantments.FORTUNE), saplingChances))).withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).when(doesNotHaveShearsOrSilkTouch()).add((LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) applyExplosionDecay(original, LootItem.lootTableItem(Items.STICK).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))).when(BonusLevelTableCondition.bonusLevelFlatChance(this.enchantments.getOrThrow(Enchantments.FORTUNE), NORMAL_LEAVES_STICK_CHANCES))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createOakLeavesDrops(final Block original, final Block sapling, final float... saplingChances) {
        return createLeavesDrops(original, sapling, saplingChances).withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).when(doesNotHaveShearsOrSilkTouch()).add((LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) applyExplosionCondition(original, LootItem.lootTableItem(Items.APPLE))).when(BonusLevelTableCondition.bonusLevelFlatChance(this.enchantments.getOrThrow(Enchantments.FORTUNE), 0.005f, 0.0055555557f, 0.00625f, 0.008333334f, 0.025f))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createMangroveLeavesDrops(final Block block) {
        return createSilkTouchOrShearsDispatchTable(block, (LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) applyExplosionDecay(Blocks.MANGROVE_LEAVES, LootItem.lootTableItem(Items.STICK).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))).when(BonusLevelTableCondition.bonusLevelFlatChance(this.enchantments.getOrThrow(Enchantments.FORTUNE), NORMAL_LEAVES_STICK_CHANCES)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createCropDrops(final Block original, final Item cropDrop, final Item seedDrop, final LootItemCondition.Builder isMaxAge) {
        return (LootTable.Builder) applyExplosionDecay(original, LootTable.lootTable().withPool(LootPool.lootPool().add(((UniformContainerBase.Builder) LootItem.lootTableItem(cropDrop).when(isMaxAge)).otherwise(LootItem.lootTableItem(seedDrop)))).withPool(LootPool.lootPool().when(isMaxAge).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(seedDrop).apply(ApplyBonusCount.addBonusBinomialDistributionCount(this.enchantments.getOrThrow(Enchantments.FORTUNE), 0.5714286f, 3)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createDoublePlantShearsDrop(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().when(hasShears()).add((LootPoolEntryContainer.Builder) LootItem.lootTableItem(block).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(2)))));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createDoublePlantWithSeedDrops(final Block block, final Block drop) {
        LootPoolEntryContainer.Builder<?> dropEntry = ((UniformContainerBase.Builder) ((UniformContainerBase.Builder) LootItem.lootTableItem(drop).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(2)))).when(hasShears())).otherwise((LootPoolEntryContainer.Builder) ((UniformContainerBase.Builder) applyExplosionCondition(block, LootItem.lootTableItem(Items.WHEAT_SEEDS))).when(LootItemRandomChanceCondition.randomChance(0.125f)));
        return LootTable.lootTable().withPool(LootPool.lootPool().add(dropEntry).when(MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER))).when(LocationCheck.checkLocation(LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(this.blocks, block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER))), Direction.UP))).withPool(LootPool.lootPool().add(dropEntry).when(MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER))).when(LocationCheck.checkLocation(LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(this.blocks, block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER))), Direction.DOWN)));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createCandleDrops(final Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) applyExplosionDecay(block, LootItem.lootTableItem(block).apply(List.of(2, 3, 4), count -> {
            return (LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.exactly(count.intValue())).when(MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty(CandleBlock.CANDLES, count.intValue())));
        }))));
    }

    public LootTable.Builder createSegmentedBlockDrops(final Block block) {
        if (block instanceof SegmentableBlock) {
            SegmentableBlock segmentableBlock = (SegmentableBlock) block;
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add((LootPoolEntryContainer.Builder) applyExplosionDecay(block, LootItem.lootTableItem(block).apply(IntStream.rangeClosed(1, 4).boxed().toList(), count -> {
                return (LootItemFunction.Builder) SetItemCountFunction.setCount(ContextIntProviders.exactly(count.intValue())).when(MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty(segmentableBlock.getSegmentAmountProperty(), count.intValue())));
            }))));
        }
        return noDrop();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static LootTable.Builder createCandleCakeDrops(final Block candle) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(candle)));
    }

    public static LootTable.Builder noDrop() {
        return LootTable.lootTable();
    }

    @Override // net.minecraft.data.loot.LootTableSubProvider
    public void run() {
        generate();
        Set<ResourceKey<LootTable>> seen = new HashSet<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block.isEnabled(this.enabledFeatures)) {
                block.getLootTable().ifPresent(lootTable -> {
                    if (seen.add(lootTable)) {
                        LootTable.Builder builder = this.map.remove(lootTable);
                        if (builder == null) {
                            throw new IllegalStateException(String.format(Locale.ROOT, "Missing loottable '%s' for '%s'", lootTable.identifier(), BuiltInRegistries.BLOCK.getKey(block)));
                        }
                        this.output.accept(lootTable, builder);
                    }
                });
            }
        }
        if (!this.map.isEmpty()) {
            throw new IllegalStateException("Created block loot tables for non-blocks: " + String.valueOf(this.map.keySet()));
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void addNetherVinesDropTable(final Block vineBlock, final Block plantBlock) {
        LootTable.Builder builder = createSilkTouchOrShearsDispatchTable(vineBlock, (LootPoolEntryContainer.Builder) LootItem.lootTableItem(vineBlock).when(BonusLevelTableCondition.bonusLevelFlatChance(this.enchantments.getOrThrow(Enchantments.FORTUNE), 0.33f, 0.55f, 0.77f, 1.0f)));
        add(vineBlock, builder);
        add(plantBlock, builder);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public LootTable.Builder createDoorTable(final Block block) {
        return createSinglePropConditionTable(block, DoorBlock.HALF, DoubleBlockHalf.LOWER);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropPottedContents(final Block potted) {
        add(potted, block -> {
            return createPotFlowerItemTable(((FlowerPotBlock) block).getPotted());
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void otherWhenSilkTouch(final Block block, final Block other) {
        add(block, createSilkTouchOnlyTable(other));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropOther(final Block block, final ItemLike drop) {
        add(block, createSingleItemTable(drop));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropWhenSilkTouch(final Block block) {
        otherWhenSilkTouch(block, block);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void dropSelf(final Block block) {
        dropOther(block, block);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void add(final Block block, final Function<Block, LootTable.Builder> builder) {
        add(block, builder.apply(block));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void add(final Block block, final LootTable.Builder builder) {
        this.map.put(block.getLootTable().orElseThrow(() -> {
            return new IllegalStateException("Block " + String.valueOf(block) + " does not have loot table");
        }), builder);
    }
}
