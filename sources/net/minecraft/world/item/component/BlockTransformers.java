package net.minecraft.world.item.component;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/* loaded from: client (1).jar:net/minecraft/world/item/component/BlockTransformers.class */
public class BlockTransformers {
    public static final ResourceKey<BlockTransformer> SHOVEL = createKey("shovel");
    public static final ResourceKey<BlockTransformer> AXE = createKey("axe");
    public static final ResourceKey<BlockTransformer> HOE = createKey("hoe");
    public static final ResourceKey<BlockTransformer> HONEYCOMB = createKey("honeycomb");

    /*  JADX ERROR: Dependency scan failed at insn: 0x006E: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x006E: INVOKE_CUSTOM, method: net.minecraft.world.item.component.BlockTransformers.copper(java.util.Set<java.util.Map$Entry<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block>>, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent>, net.minecraft.core.component.BlockTransformer$TransformParticle, boolean):java.util.List<net.minecraft.core.component.BlockTransformer$BlockTransformData>
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    private static java.util.List<net.minecraft.core.component.BlockTransformer.BlockTransformData> copper(java.util.Set<java.util.Map.Entry<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block>> r5, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> r6, net.minecraft.core.component.BlockTransformer.TransformParticle r7, boolean r8) {
        /*
            Method dump skipped, instructions count: 266
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.component.BlockTransformers.copper(java.util.Set, net.minecraft.core.Holder, net.minecraft.core.component.BlockTransformer$TransformParticle, boolean):java.util.List");
    }

    private static ResourceKey<BlockTransformer> createKey(final String name) {
        return ResourceKey.create(Registries.BLOCK_TRANSFORMER, Identifier.withDefaultNamespace(name));
    }

    public static void bootstrap(final BootstrapContext<BlockTransformer> context) {
        context.register(SHOVEL, new BlockTransformer(List.of(BlockTransformer.BlockTransformData.builder(BlockPredicate.allOf(BlockPredicate.matchesTag(BlockTags.TURNS_INTO_DIRT_PATH), BlockPredicate.matchesTag(Direction.UP, BlockTags.AIR)), Blocks.DIRT_PATH).sound(SoundEvents.SHOVEL_FLATTEN).disallowedFaces(List.of(Direction.DOWN)).build())));
        context.register(AXE, new BlockTransformer(ImmutableList.builder().addAll(List.of(axeStrippables())).addAll(copper(WeatheringCopper.PREVIOUS_BY_BLOCK.get().entrySet(), SoundEvents.AXE_SCRAPE, BlockTransformer.TransformParticle.SCRAPE, false)).addAll(copper(HoneycombItem.WAX_OFF_BY_BLOCK.get().entrySet(), SoundEvents.AXE_WAX_OFF, BlockTransformer.TransformParticle.WAX_OFF, false)).build()));
        BlockTransformer.BlockTransformData hoeDefault = BlockTransformer.BlockTransformData.builder(RuleBasedStateProvider.builder().ifTrueThenProvide(BlockPredicate.allOf(BlockPredicate.matchesTag(BlockTags.TURNS_INTO_FARMLAND), BlockPredicate.matchesTag(Direction.UP, BlockTags.AIR)), Blocks.FARMLAND).ifTrueThenProvide(BlockPredicate.allOf(BlockPredicate.matchesBlocks(Blocks.COARSE_DIRT), BlockPredicate.matchesTag(Direction.UP, BlockTags.AIR)), Blocks.DIRT).build()).sound(SoundEvents.HOE_TILL).disallowedFaces(List.of(Direction.DOWN)).build();
        BlockTransformer.BlockTransformData hoeRootedDirt = BlockTransformer.BlockTransformData.builder(BlockPredicate.matchesBlocks(Blocks.ROOTED_DIRT), Blocks.DIRT).sound(SoundEvents.HOE_TILL).loot(BuiltInLootTables.TILL_ROOTED_DIRT).dropStrategy(BlockTransformer.DropStrategy.CLICKED_FACE).build();
        context.register(HOE, new BlockTransformer(ImmutableList.builder().add(hoeDefault).add(hoeRootedDirt).build()));
        context.register(HONEYCOMB, new BlockTransformer(ImmutableList.builder().addAll(copper(HoneycombItem.WAXABLES.get().entrySet(), SoundEvents.HONEYCOMB_WAX_ON, BlockTransformer.TransformParticle.WAX_ON, true)).build()));
    }

    private static BlockTransformer.BlockTransformData axeStrippables() {
        return BlockTransformer.BlockTransformData.builder(RuleBasedStateProvider.builder().ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.OAK_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_OAK_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.OAK_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_OAK_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.DARK_OAK_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_DARK_OAK_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.DARK_OAK_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_DARK_OAK_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.PALE_OAK_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_PALE_OAK_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.PALE_OAK_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_PALE_OAK_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.POPLAR_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_POPLAR_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.POPLAR_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_POPLAR_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.ACACIA_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_ACACIA_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.ACACIA_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_ACACIA_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.CHERRY_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_CHERRY_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.CHERRY_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_CHERRY_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.BIRCH_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_BIRCH_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.BIRCH_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_BIRCH_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.JUNGLE_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_JUNGLE_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.JUNGLE_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_JUNGLE_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.SPRUCE_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_SPRUCE_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.SPRUCE_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_SPRUCE_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.WARPED_STEM), new CopyPropertiesProvider(Blocks.STRIPPED_WARPED_STEM)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.WARPED_HYPHAE), new CopyPropertiesProvider(Blocks.STRIPPED_WARPED_HYPHAE)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.CRIMSON_STEM), new CopyPropertiesProvider(Blocks.STRIPPED_CRIMSON_STEM)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.CRIMSON_HYPHAE), new CopyPropertiesProvider(Blocks.STRIPPED_CRIMSON_HYPHAE)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.MANGROVE_WOOD), new CopyPropertiesProvider(Blocks.STRIPPED_MANGROVE_WOOD)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.MANGROVE_LOG), new CopyPropertiesProvider(Blocks.STRIPPED_MANGROVE_LOG)).ifTrueThenProvide(BlockPredicate.matchesBlocks(Blocks.BAMBOO_BLOCK), new CopyPropertiesProvider(Blocks.STRIPPED_BAMBOO_BLOCK)).build()).sound(SoundEvents.AXE_STRIP).build();
    }
}
