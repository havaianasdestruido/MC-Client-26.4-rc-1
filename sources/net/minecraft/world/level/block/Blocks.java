package net.minecraft.world.level.block;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.features.CaveFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.references.BlockIds;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.EyeblossomBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.SolidDebugger;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;

/* loaded from: client (1).jar:net/minecraft/world/level/block/Blocks.class */
public class Blocks {
    private static final BlockBehaviour.StatePredicate NOT_CLOSED_SHULKER = state, level, pos -> {
        BlockEntity patt0$temp = level.getBlockEntity(pos);
        if (patt0$temp instanceof ShulkerBoxBlockEntity) {
            ShulkerBoxBlockEntity shulkerBoxBlockEntity = (ShulkerBoxBlockEntity) patt0$temp;
            return shulkerBoxBlockEntity.isClosed();
        }
        return true;
    };
    private static final BlockBehaviour.StatePredicate NOT_EXTENDED_PISTON = state, level, pos -> {
        return !((Boolean) state.getValue(PistonBaseBlock.EXTENDED)).booleanValue();
    };
    private static final BlockBehaviour.StateArgumentPredicate<AABB> NEAR_PLANE_INTERSECTS_OUTLINE = state, level, blockPos, nearPlaneBox -> {
        for (AABB outlineBox : state.getOcclusionShape().toAabbs()) {
            if (outlineBox.move(blockPos).intersects(nearPlaneBox)) {
                return true;
            }
        }
        return false;
    };
    private static final BlockBehaviour.StateArgumentPredicate<AABB> NEAR_PLANE_INTERSECTS_BOUNDS = state, level, blockPos, nearPlaneBox -> {
        AABB bounds = state.getShape(level, blockPos).bounds();
        return bounds.move(blockPos).intersects(nearPlaneBox);
    };
    public static final Block AIR = register(BlockItemIds.AIR, AirBlock::new, BlockBehaviour.Properties.of().replaceable().noCollision().noLootTable().air());
    public static final Block STONE = register(BlockItemIds.STONE, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block GRANITE = register(BlockItemIds.GRANITE, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block POLISHED_GRANITE = register(BlockItemIds.POLISHED_GRANITE, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block DIORITE = register(BlockItemIds.DIORITE, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block POLISHED_DIORITE = register(BlockItemIds.POLISHED_DIORITE, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block ANDESITE = register(BlockItemIds.ANDESITE, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block POLISHED_ANDESITE = register(BlockItemIds.POLISHED_ANDESITE, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block GRASS_BLOCK = register(BlockItemIds.GRASS_BLOCK, GrassBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).randomTicks().strength(0.6f).sound(BlockSoundSets.GRASS));
    public static final Block DIRT = register(BlockItemIds.DIRT, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5f).sound(BlockSoundSets.GRAVEL));
    public static final Block COARSE_DIRT = register(BlockItemIds.COARSE_DIRT, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5f).sound(BlockSoundSets.GRAVEL));
    public static final Block PODZOL = register(BlockItemIds.PODZOL, SnowyBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.5f).sound(BlockSoundSets.GRAVEL));
    public static final Block COBBLESTONE = register(BlockItemIds.COBBLESTONE, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f));
    public static final Block OAK_PLANKS = register(BlockItemIds.OAK_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block SPRUCE_PLANKS = register(BlockItemIds.SPRUCE_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block BIRCH_PLANKS = register(BlockItemIds.BIRCH_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block JUNGLE_PLANKS = register(BlockItemIds.JUNGLE_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block ACACIA_PLANKS = register(BlockItemIds.ACACIA_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block CHERRY_PLANKS = register(BlockItemIds.CHERRY_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.CHERRY_WOOD).ignitedByLava());
    public static final Block DARK_OAK_PLANKS = register(BlockItemIds.DARK_OAK_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block PALE_OAK_WOOD = register(BlockItemIds.PALE_OAK_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block PALE_OAK_PLANKS = register(BlockItemIds.PALE_OAK_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block MANGROVE_PLANKS = register(BlockItemIds.MANGROVE_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block POPLAR_PLANKS = register(BlockItemIds.POPLAR_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block BAMBOO_PLANKS = register(BlockItemIds.BAMBOO_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.BAMBOO_WOOD).ignitedByLava());
    public static final Block BAMBOO_MOSAIC = register(BlockItemIds.BAMBOO_MOSAIC, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.BAMBOO_WOOD).ignitedByLava());
    public static final Block OAK_SAPLING = register(BlockItemIds.OAK_SAPLING, p -> {
        return new SaplingBlock(TreeGrower.OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
    public static final Block SPRUCE_SAPLING = register(BlockItemIds.SPRUCE_SAPLING, p -> {
        return new SaplingBlock(TreeGrower.SPRUCE, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
    public static final Block BIRCH_SAPLING = register(BlockItemIds.BIRCH_SAPLING, p -> {
        return new SaplingBlock(TreeGrower.BIRCH, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
    public static final Block JUNGLE_SAPLING = register(BlockItemIds.JUNGLE_SAPLING, p -> {
        return new SaplingBlock(TreeGrower.JUNGLE, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
    public static final Block ACACIA_SAPLING = register(BlockItemIds.ACACIA_SAPLING, p -> {
        return new SaplingBlock(TreeGrower.ACACIA, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
    public static final Block CHERRY_SAPLING = register(BlockItemIds.CHERRY_SAPLING, p -> {
        return new SaplingBlock(TreeGrower.CHERRY, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CHERRY_SAPLING).pushReaction(PushReaction.POPPED));
    public static final Block DARK_OAK_SAPLING = register(BlockItemIds.DARK_OAK_SAPLING, p -> {
        return new SaplingBlock(TreeGrower.DARK_OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
    public static final Block PALE_OAK_SAPLING = register(BlockItemIds.PALE_OAK_SAPLING, p -> {
        return new SaplingBlock(TreeGrower.PALE_OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
    public static final Block MANGROVE_PROPAGULE = register(BlockItemIds.MANGROVE_PROPAGULE, p -> {
        return new MangrovePropaguleBlock(TreeGrower.MANGROVE, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block POPLAR_SAPLING = register(BlockItemIds.POPLAR_SAPLING, p -> {
        return new SaplingBlock(TreeGrower.POPLAR, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
    public static final Block BEDROCK = register(BlockItemIds.BEDROCK, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(-1.0f, 3600000.0f).noLootTable().isValidSpawn(Blocks::never));
    public static final Block WATER = register(BlockIds.WATER, p -> {
        return new LiquidBlock(Fluids.WATER, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollision().strength(100.0f).pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
    public static final Block LAVA = register(BlockIds.LAVA, p -> {
        return new LiquidBlock(Fluids.LAVA, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).replaceable().noCollision().randomTicks().strength(100.0f).lightLevel(state -> {
        return 15;
    }).pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());
    public static final Block SAND = register(BlockItemIds.SAND, p -> {
        return new SandBlock(new ColorRGBA(14406560), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.SNARE).strength(0.5f).sound(BlockSoundSets.SAND));
    public static final Block SUSPICIOUS_SAND = register(BlockItemIds.SUSPICIOUS_SAND, p -> {
        return new BrushableBlock(SAND, SoundEvents.BRUSH_SAND, SoundEvents.BRUSH_SAND, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.SNARE).strength(0.25f).sound(BlockSoundSets.SUSPICIOUS_SAND).pushReaction(PushReaction.POPPED));
    public static final Block RED_SAND = register(BlockItemIds.RED_SAND, p -> {
        return new SandBlock(new ColorRGBA(11098145), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.SNARE).strength(0.5f).sound(BlockSoundSets.SAND));
    public static final Block GRAVEL = register(BlockItemIds.GRAVEL, p -> {
        return new ColoredFallingBlock(new ColorRGBA(-8356741), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.SNARE).strength(0.6f).sound(BlockSoundSets.GRAVEL));
    public static final Block SUSPICIOUS_GRAVEL = register(BlockItemIds.SUSPICIOUS_GRAVEL, p -> {
        return new BrushableBlock(GRAVEL, SoundEvents.BRUSH_GRAVEL, SoundEvents.BRUSH_GRAVEL, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.SNARE).strength(0.25f).sound(BlockSoundSets.SUSPICIOUS_GRAVEL).pushReaction(PushReaction.POPPED));
    public static final Block GOLD_ORE = register(BlockItemIds.GOLD_ORE, p -> {
        return new DropExperienceBlock(ConstantInt.of(0), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final Block DEEPSLATE_GOLD_ORE = register(BlockItemIds.DEEPSLATE_GOLD_ORE, p -> {
        return new DropExperienceBlock(ConstantInt.of(0), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(GOLD_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5f, 3.0f).sound(BlockSoundSets.DEEPSLATE));
    public static final Block IRON_ORE = register(BlockItemIds.IRON_ORE, p -> {
        return new DropExperienceBlock(ConstantInt.of(0), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final Block DEEPSLATE_IRON_ORE = register(BlockItemIds.DEEPSLATE_IRON_ORE, p -> {
        return new DropExperienceBlock(ConstantInt.of(0), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(IRON_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5f, 3.0f).sound(BlockSoundSets.DEEPSLATE));
    public static final Block COAL_ORE = register(BlockItemIds.COAL_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(0, 2), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final Block DEEPSLATE_COAL_ORE = register(BlockItemIds.DEEPSLATE_COAL_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(0, 2), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(COAL_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5f, 3.0f).sound(BlockSoundSets.DEEPSLATE));
    public static final Block NETHER_GOLD_ORE = register(BlockItemIds.NETHER_GOLD_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(0, 1), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f).sound(BlockSoundSets.NETHER_GOLD_ORE));
    public static final Block OAK_LOG = register(BlockItemIds.OAK_LOG, RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.PODZOL, BlockSoundSets.WOOD));
    public static final Block SPRUCE_LOG = register(BlockItemIds.SPRUCE_LOG, RotatedPillarBlock::new, logProperties(MapColor.PODZOL, MapColor.COLOR_BROWN, BlockSoundSets.WOOD));
    public static final Block BIRCH_LOG = register(BlockItemIds.BIRCH_LOG, RotatedPillarBlock::new, logProperties(MapColor.SAND, MapColor.QUARTZ, BlockSoundSets.WOOD));
    public static final Block JUNGLE_LOG = register(BlockItemIds.JUNGLE_LOG, RotatedPillarBlock::new, logProperties(MapColor.DIRT, MapColor.PODZOL, BlockSoundSets.WOOD));
    public static final Block ACACIA_LOG = register(BlockItemIds.ACACIA_LOG, RotatedPillarBlock::new, logProperties(MapColor.COLOR_ORANGE, MapColor.STONE, BlockSoundSets.WOOD));
    public static final Block CHERRY_LOG = register(BlockItemIds.CHERRY_LOG, RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_WHITE, MapColor.TERRACOTTA_GRAY, BlockSoundSets.CHERRY_WOOD));
    public static final Block DARK_OAK_LOG = register(BlockItemIds.DARK_OAK_LOG, RotatedPillarBlock::new, logProperties(MapColor.COLOR_BROWN, MapColor.COLOR_BROWN, BlockSoundSets.WOOD));
    public static final Block PALE_OAK_LOG = register(BlockItemIds.PALE_OAK_LOG, RotatedPillarBlock::new, logProperties(PALE_OAK_PLANKS.defaultMapColor(), PALE_OAK_WOOD.defaultMapColor(), BlockSoundSets.WOOD));
    public static final Block MANGROVE_LOG = register(BlockItemIds.MANGROVE_LOG, RotatedPillarBlock::new, logProperties(MapColor.COLOR_RED, MapColor.PODZOL, BlockSoundSets.WOOD));
    public static final Block POPLAR_LOG = register(BlockItemIds.POPLAR_LOG, RotatedPillarBlock::new, logProperties(MapColor.COLOR_LIGHT_GRAY, MapColor.PODZOL, BlockSoundSets.WOOD));
    public static final Block MANGROVE_ROOTS = register(BlockItemIds.MANGROVE_ROOTS, MangroveRootsBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(0.7f).sound(BlockSoundSets.MANGROVE_ROOTS).noOcclusion().isSuffocating(Blocks::never).noOcclusion().ignitedByLava());
    public static final Block MUDDY_MANGROVE_ROOTS = register(BlockItemIds.MUDDY_MANGROVE_ROOTS, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(0.7f).sound(BlockSoundSets.MUDDY_MANGROVE_ROOTS));
    public static final Block BAMBOO_BLOCK = register(BlockItemIds.BAMBOO_BLOCK, RotatedPillarBlock::new, logProperties(MapColor.COLOR_YELLOW, MapColor.PLANT, BlockSoundSets.BAMBOO_WOOD));
    public static final Block STRIPPED_SPRUCE_LOG = register(BlockItemIds.STRIPPED_SPRUCE_LOG, RotatedPillarBlock::new, logProperties(MapColor.PODZOL, MapColor.PODZOL, BlockSoundSets.WOOD));
    public static final Block STRIPPED_BIRCH_LOG = register(BlockItemIds.STRIPPED_BIRCH_LOG, RotatedPillarBlock::new, logProperties(MapColor.SAND, MapColor.SAND, BlockSoundSets.WOOD));
    public static final Block STRIPPED_JUNGLE_LOG = register(BlockItemIds.STRIPPED_JUNGLE_LOG, RotatedPillarBlock::new, logProperties(MapColor.DIRT, MapColor.DIRT, BlockSoundSets.WOOD));
    public static final Block STRIPPED_ACACIA_LOG = register(BlockItemIds.STRIPPED_ACACIA_LOG, RotatedPillarBlock::new, logProperties(MapColor.COLOR_ORANGE, MapColor.COLOR_ORANGE, BlockSoundSets.WOOD));
    public static final Block STRIPPED_CHERRY_LOG = register(BlockItemIds.STRIPPED_CHERRY_LOG, RotatedPillarBlock::new, logProperties(MapColor.TERRACOTTA_WHITE, MapColor.TERRACOTTA_PINK, BlockSoundSets.CHERRY_WOOD));
    public static final Block STRIPPED_DARK_OAK_LOG = register(BlockItemIds.STRIPPED_DARK_OAK_LOG, RotatedPillarBlock::new, logProperties(MapColor.COLOR_BROWN, MapColor.COLOR_BROWN, BlockSoundSets.WOOD));
    public static final Block STRIPPED_PALE_OAK_LOG = register(BlockItemIds.STRIPPED_PALE_OAK_LOG, RotatedPillarBlock::new, logProperties(PALE_OAK_PLANKS.defaultMapColor(), PALE_OAK_PLANKS.defaultMapColor(), BlockSoundSets.WOOD));
    public static final Block STRIPPED_OAK_LOG = register(BlockItemIds.STRIPPED_OAK_LOG, RotatedPillarBlock::new, logProperties(MapColor.WOOD, MapColor.WOOD, BlockSoundSets.WOOD));
    public static final Block STRIPPED_MANGROVE_LOG = register(BlockItemIds.STRIPPED_MANGROVE_LOG, RotatedPillarBlock::new, logProperties(MapColor.COLOR_RED, MapColor.COLOR_RED, BlockSoundSets.WOOD));
    public static final Block STRIPPED_POPLAR_LOG = register(BlockItemIds.STRIPPED_POPLAR_LOG, RotatedPillarBlock::new, logProperties(POPLAR_PLANKS.defaultMapColor(), POPLAR_PLANKS.defaultMapColor(), BlockSoundSets.WOOD));
    public static final Block STRIPPED_BAMBOO_BLOCK = register(BlockItemIds.STRIPPED_BAMBOO_BLOCK, RotatedPillarBlock::new, logProperties(MapColor.COLOR_YELLOW, MapColor.COLOR_YELLOW, BlockSoundSets.BAMBOO_WOOD));
    public static final Block OAK_WOOD = register(BlockItemIds.OAK_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block SPRUCE_WOOD = register(BlockItemIds.SPRUCE_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block BIRCH_WOOD = register(BlockItemIds.BIRCH_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block JUNGLE_WOOD = register(BlockItemIds.JUNGLE_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block ACACIA_WOOD = register(BlockItemIds.ACACIA_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block CHERRY_WOOD = register(BlockItemIds.CHERRY_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.CHERRY_WOOD).ignitedByLava());
    public static final Block DARK_OAK_WOOD = register(BlockItemIds.DARK_OAK_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block MANGROVE_WOOD = register(BlockItemIds.MANGROVE_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block POPLAR_WOOD = register(BlockItemIds.POPLAR_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block STRIPPED_OAK_WOOD = register(BlockItemIds.STRIPPED_OAK_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block STRIPPED_SPRUCE_WOOD = register(BlockItemIds.STRIPPED_SPRUCE_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block STRIPPED_BIRCH_WOOD = register(BlockItemIds.STRIPPED_BIRCH_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block STRIPPED_JUNGLE_WOOD = register(BlockItemIds.STRIPPED_JUNGLE_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block STRIPPED_ACACIA_WOOD = register(BlockItemIds.STRIPPED_ACACIA_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block STRIPPED_CHERRY_WOOD = register(BlockItemIds.STRIPPED_CHERRY_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_PINK).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.CHERRY_WOOD).ignitedByLava());
    public static final Block STRIPPED_DARK_OAK_WOOD = register(BlockItemIds.STRIPPED_DARK_OAK_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block STRIPPED_PALE_OAK_WOOD = register(BlockItemIds.STRIPPED_PALE_OAK_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(PALE_OAK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block STRIPPED_MANGROVE_WOOD = register(BlockItemIds.STRIPPED_MANGROVE_WOOD, RotatedPillarBlock::new, logProperties(MapColor.COLOR_RED, MapColor.COLOR_RED, BlockSoundSets.WOOD));
    public static final Block STRIPPED_POPLAR_WOOD = register(BlockItemIds.STRIPPED_POPLAR_WOOD, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(POPLAR_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block OAK_LEAVES = register(BlockItemIds.OAK_LEAVES, p -> {
        return new TintedParticleLeavesBlock(0.01f, p);
    }, leavesProperties(BlockSoundSets.GRASS));
    public static final Block SPRUCE_LEAVES = register(BlockItemIds.SPRUCE_LEAVES, p -> {
        return new LeavesBlock(Optional.empty(), p);
    }, leavesProperties(BlockSoundSets.GRASS));
    public static final Block BIRCH_LEAVES = register(BlockItemIds.BIRCH_LEAVES, p -> {
        return new TintedParticleLeavesBlock(0.01f, p);
    }, leavesProperties(BlockSoundSets.GRASS));
    public static final Block JUNGLE_LEAVES = register(BlockItemIds.JUNGLE_LEAVES, p -> {
        return new TintedParticleLeavesBlock(0.01f, p);
    }, leavesProperties(BlockSoundSets.GRASS));
    public static final Block ACACIA_LEAVES = register(BlockItemIds.ACACIA_LEAVES, p -> {
        return new TintedParticleLeavesBlock(0.01f, p);
    }, leavesProperties(BlockSoundSets.GRASS));
    public static final Block CHERRY_LEAVES = register(BlockItemIds.CHERRY_LEAVES, p -> {
        return new UntintedParticleLeavesBlock(0.1f, ParticleTypes.CHERRY_LEAVES, Optional.empty(), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.2f).randomTicks().sound(BlockSoundSets.CHERRY_LEAVES).noOcclusion().isValidSpawn(Blocks::ocelotOrParrot).isSuffocating(Blocks::never).ignitedByLava().pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never));
    public static final Block DARK_OAK_LEAVES = register(BlockItemIds.DARK_OAK_LEAVES, p -> {
        return new TintedParticleLeavesBlock(0.01f, p);
    }, leavesProperties(BlockSoundSets.GRASS));
    public static final Block PALE_OAK_LEAVES = register(BlockItemIds.PALE_OAK_LEAVES, p -> {
        return new UntintedParticleLeavesBlock(0.02f, ParticleTypes.PALE_OAK_LEAVES, Optional.empty(), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion().isValidSpawn(Blocks::ocelotOrParrot).isSuffocating(Blocks::never).ignitedByLava().pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never));
    public static final Block MANGROVE_LEAVES = register(BlockItemIds.MANGROVE_LEAVES, p -> {
        return new MangroveLeavesBlock(0.01f, p);
    }, leavesProperties(BlockSoundSets.GRASS));
    public static final Block RED_POPLAR_LEAVES = register(BlockItemIds.RED_POPLAR_LEAVES, p -> {
        return new UntintedParticleLeavesBlock(0.01f, ParticleTypes.RED_POPLAR_LEAVES, Optional.of(AmbientLeavesBlockSoundPlayer.of(SoundEvents.POPLAR_LEAVES_AMBIENT, BlockTags.REQUIRED_FOR_POPLAR_LEAF_AMBIENCE)), p);
    }, leavesProperties(BlockSoundSets.POPLAR_LEAVES).mapColor(MapColor.COLOR_RED));
    public static final Block ORANGE_POPLAR_LEAVES = register(BlockItemIds.ORANGE_POPLAR_LEAVES, p -> {
        return new UntintedParticleLeavesBlock(0.01f, ParticleTypes.ORANGE_POPLAR_LEAVES, Optional.of(AmbientLeavesBlockSoundPlayer.of(SoundEvents.POPLAR_LEAVES_AMBIENT, BlockTags.REQUIRED_FOR_POPLAR_LEAF_AMBIENCE)), p);
    }, leavesProperties(BlockSoundSets.POPLAR_LEAVES).mapColor(MapColor.COLOR_ORANGE));
    public static final Block YELLOW_POPLAR_LEAVES = register(BlockItemIds.YELLOW_POPLAR_LEAVES, p -> {
        return new UntintedParticleLeavesBlock(0.01f, ParticleTypes.YELLOW_POPLAR_LEAVES, Optional.of(AmbientLeavesBlockSoundPlayer.of(SoundEvents.POPLAR_LEAVES_AMBIENT, BlockTags.REQUIRED_FOR_POPLAR_LEAF_AMBIENCE)), p);
    }, leavesProperties(BlockSoundSets.POPLAR_LEAVES).mapColor(MapColor.COLOR_YELLOW));
    public static final Block AZALEA_LEAVES = register(BlockItemIds.AZALEA_LEAVES, p -> {
        return new UntintedParticleLeavesBlock(0.01f, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, -9399763), Optional.empty(), p);
    }, leavesProperties(BlockSoundSets.AZALEA_LEAVES));
    public static final Block FLOWERING_AZALEA_LEAVES = register(BlockItemIds.FLOWERING_AZALEA_LEAVES, p -> {
        return new UntintedParticleLeavesBlock(0.01f, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, -9399763), Optional.empty(), p);
    }, leavesProperties(BlockSoundSets.AZALEA_LEAVES));
    public static final Block SPONGE = register(BlockItemIds.SPONGE, SpongeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.6f).sound(BlockSoundSets.SPONGE));
    public static final Block WET_SPONGE = register(BlockItemIds.WET_SPONGE, WetSpongeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.6f).sound(BlockSoundSets.WET_SPONGE));
    public static final Block GLASS = register(BlockItemIds.GLASS, TransparentBlock::new, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3f).sound(BlockSoundSets.GLASS).noOcclusion().isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never));
    public static final Block LAPIS_ORE = register(BlockItemIds.LAPIS_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(2, 5), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final Block DEEPSLATE_LAPIS_ORE = register(BlockItemIds.DEEPSLATE_LAPIS_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(2, 5), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(LAPIS_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5f, 3.0f).sound(BlockSoundSets.DEEPSLATE));
    public static final Block LAPIS_BLOCK = register(BlockItemIds.LAPIS_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.LAPIS).requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final Block DISPENSER = register(BlockItemIds.DISPENSER, DispenserBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5f));
    public static final Block SANDSTONE = register(BlockItemIds.SANDSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));
    public static final Block CHISELED_SANDSTONE = register(BlockItemIds.CHISELED_SANDSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));
    public static final Block CUT_SANDSTONE = register(BlockItemIds.CUT_SANDSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));
    public static final Block NOTE_BLOCK = register(BlockItemIds.NOTE_BLOCK, NoteBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.WOOD).strength(0.8f).ignitedByLava());
    public static final ColorCollection<Block> BED = ColorCollection.registerBlocks(BlockItemIds.BED, Blocks::register, BedBlock::new, color -> {
        return BlockBehaviour.Properties.of().mapColor(state -> {
            return state.getValue(BedBlock.PART) == BedPart.FOOT ? MapColor.DYE_TO_DEFAULT_COLOR.pick(color) : MapColor.WOOL;
        }).sound(BlockSoundSets.WOOD).strength(0.2f).bounceRestitution(0.75f).fallDistanceReduction(0.5f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED);
    });
    public static final Block STRAW_BED = register(BlockItemIds.STRAW_BED, StrawBedBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).sound(BlockSoundSets.STRAW_BED).strength(0.2f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block POWERED_RAIL = register(BlockItemIds.POWERED_RAIL, PoweredRailBlock::new, BlockBehaviour.Properties.of().noCollision().strength(0.7f).sound(BlockSoundSets.METAL));
    public static final Block DETECTOR_RAIL = register(BlockItemIds.DETECTOR_RAIL, DetectorRailBlock::new, BlockBehaviour.Properties.of().noCollision().strength(0.7f).sound(BlockSoundSets.METAL));
    public static final Block STICKY_PISTON = register(BlockItemIds.STICKY_PISTON, p -> {
        return new PistonBaseBlock(true, p);
    }, pistonProperties());
    public static final Block COBWEB = register(BlockItemIds.COBWEB, WebBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).sound(BlockSoundSets.COBWEB).forceSolidOn().noCollision().requiresCorrectToolForDrops().strength(4.0f).pushReaction(PushReaction.POPPED));
    public static final Block SHORT_GRASS = register(BlockItemIds.SHORT_GRASS, TallGrassBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable().noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XYZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block FERN = register(BlockItemIds.FERN, TallGrassBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable().noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XYZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block DEAD_BUSH = register(BlockItemIds.DEAD_BUSH, DryVegetationBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).replaceable().noCollision().instabreak().sound(BlockSoundSets.GRASS).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block BUSH = register(BlockItemIds.BUSH, BushBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable().noCollision().instabreak().sound(BlockSoundSets.GRASS).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block RED_SHRUB = register(BlockItemIds.RED_SHRUB, BushBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_NYLIUM).replaceable().noCollision().instabreak().sound(BlockSoundSets.RED_SHRUB).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block SHORT_DRY_GRASS = register(BlockItemIds.SHORT_DRY_GRASS, ShortDryGrassBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).replaceable().noCollision().instabreak().sound(BlockSoundSets.GRASS).ignitedByLava().offsetType(BlockBehaviour.OffsetType.XYZ).pushReaction(PushReaction.POPPED));
    public static final Block TALL_DRY_GRASS = register(BlockItemIds.TALL_DRY_GRASS, TallDryGrassBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).replaceable().noCollision().instabreak().sound(BlockSoundSets.GRASS).ignitedByLava().offsetType(BlockBehaviour.OffsetType.XYZ).pushReaction(PushReaction.POPPED));
    public static final Block SEAGRASS = register(BlockItemIds.SEAGRASS, SeagrassBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block TALL_SEAGRASS = register(BlockIds.TALL_SEAGRASS, TallSeagrassBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block PISTON = register(BlockItemIds.PISTON, p -> {
        return new PistonBaseBlock(false, p);
    }, pistonProperties());
    public static final Block PISTON_HEAD = register(BlockIds.PISTON_HEAD, PistonHeadBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5f).noLootTable().pushReaction(PushReaction.IMMOVEABLE));
    public static final ColorCollection<Block> WOOL = ColorCollection.registerBlocks(BlockItemIds.WOOL, Blocks::register, dyeColor, p -> {
        return new Block(p);
    }, color -> {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).instrument(NoteBlockInstrument.GUITAR).strength(0.8f).sound(BlockSoundSets.WOOL).ignitedByLava();
    });
    public static final ColorCollection<Block> WOOL_STAIRS = ColorCollection.zipMap(ColorCollection.VALUES, BlockItemIds.WOOL_STAIRS, color, id -> {
        return registerStair(id, WOOL.pick(color));
    });
    public static final ColorCollection<Block> WOOL_SLAB = ColorCollection.zipMap(ColorCollection.VALUES, BlockItemIds.WOOL_SLAB, color, id -> {
        return registerSlab(id, WOOL.pick(color));
    });
    public static final Block MOVING_PISTON = register(BlockIds.MOVING_PISTON, MovingPistonBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).forceSolidOn().strength(-1.0f).dynamicShape().noLootTable().noOcclusion().isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block DANDELION = register(BlockItemIds.DANDELION, p -> {
        return new FlowerBlock(MobEffects.SATURATION, 0.35f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block GOLDEN_DANDELION = register(BlockItemIds.GOLDEN_DANDELION, p -> {
        return new FlowerBlock(MobEffects.SATURATION, 0.35f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block TORCHFLOWER = register(BlockItemIds.TORCHFLOWER, p -> {
        return new FlowerBlock(MobEffects.NIGHT_VISION, 5.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block POPPY = register(BlockItemIds.POPPY, p -> {
        return new FlowerBlock(MobEffects.NIGHT_VISION, 5.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block BLUE_ORCHID = register(BlockItemIds.BLUE_ORCHID, p -> {
        return new FlowerBlock(MobEffects.SATURATION, 0.35f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block ALLIUM = register(BlockItemIds.ALLIUM, p -> {
        return new FlowerBlock(MobEffects.FIRE_RESISTANCE, 3.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block AZURE_BLUET = register(BlockItemIds.AZURE_BLUET, p -> {
        return new FlowerBlock(MobEffects.BLINDNESS, 11.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block RED_TULIP = register(BlockItemIds.RED_TULIP, p -> {
        return new FlowerBlock(MobEffects.WEAKNESS, 7.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block ORANGE_TULIP = register(BlockItemIds.ORANGE_TULIP, p -> {
        return new FlowerBlock(MobEffects.WEAKNESS, 7.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block WHITE_TULIP = register(BlockItemIds.WHITE_TULIP, p -> {
        return new FlowerBlock(MobEffects.WEAKNESS, 7.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block PINK_TULIP = register(BlockItemIds.PINK_TULIP, p -> {
        return new FlowerBlock(MobEffects.WEAKNESS, 7.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block OXEYE_DAISY = register(BlockItemIds.OXEYE_DAISY, p -> {
        return new FlowerBlock(MobEffects.REGENERATION, 7.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block CORNFLOWER = register(BlockItemIds.CORNFLOWER, p -> {
        return new FlowerBlock(MobEffects.JUMP_BOOST, 5.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block WITHER_ROSE = register(BlockItemIds.WITHER_ROSE, p -> {
        return new WitherRoseBlock(MobEffects.WITHER, 7.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block LILY_OF_THE_VALLEY = register(BlockItemIds.LILY_OF_THE_VALLEY, p -> {
        return new FlowerBlock(MobEffects.POISON, 11.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block BROWN_MUSHROOM = register(BlockItemIds.BROWN_MUSHROOM, p -> {
        return new MushroomBlock(TreeFeatures.HUGE_BROWN_MUSHROOM, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).lightLevel(state -> {
        return 1;
    }).postProcess(Blocks::postProcessSelf).pushReaction(PushReaction.POPPED));
    public static final Block RED_MUSHROOM = register(BlockItemIds.RED_MUSHROOM, p -> {
        return new MushroomBlock(TreeFeatures.HUGE_RED_MUSHROOM, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).postProcess(Blocks::postProcessSelf).pushReaction(PushReaction.POPPED));
    public static final Block GOLD_BLOCK = register(BlockItemIds.GOLD_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).instrument(NoteBlockInstrument.BELL).requiresCorrectToolForDrops().strength(3.0f, 6.0f).sound(BlockSoundSets.METAL));
    public static final Block IRON_BLOCK = register(BlockItemIds.IRON_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(BlockSoundSets.IRON));
    public static final Block BRICKS = register(BlockItemIds.BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f));
    public static final Block TNT = register(BlockItemIds.TNT, TntBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).instabreak().sound(BlockSoundSets.GRASS).ignitedByLava().isRedstoneConductor(Blocks::never));
    public static final Block BOOKSHELF = register(BlockItemIds.BOOKSHELF, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(1.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block CHISELED_BOOKSHELF = register(BlockItemIds.CHISELED_BOOKSHELF, ChiseledBookShelfBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(1.5f).sound(BlockSoundSets.CHISELED_BOOKSHELF).ignitedByLava());
    public static final Block ACACIA_SHELF = register(BlockItemIds.ACACIA_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(ACACIA_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block BAMBOO_SHELF = register(BlockItemIds.BAMBOO_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(BAMBOO_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block BIRCH_SHELF = register(BlockItemIds.BIRCH_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(BIRCH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block CHERRY_SHELF = register(BlockItemIds.CHERRY_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(CHERRY_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block CRIMSON_SHELF = register(BlockItemIds.CRIMSON_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).strength(2.0f, 3.0f));
    public static final Block DARK_OAK_SHELF = register(BlockItemIds.DARK_OAK_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(DARK_OAK_LOG.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block JUNGLE_SHELF = register(BlockItemIds.JUNGLE_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(JUNGLE_LOG.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block MANGROVE_SHELF = register(BlockItemIds.MANGROVE_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(MANGROVE_LOG.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block OAK_SHELF = register(BlockItemIds.OAK_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(OAK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block PALE_OAK_SHELF = register(BlockItemIds.PALE_OAK_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(PALE_OAK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block POPLAR_SHELF = register(BlockItemIds.POPLAR_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(POPLAR_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block SPRUCE_SHELF = register(BlockItemIds.SPRUCE_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(SPRUCE_LOG.defaultMapColor()).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).ignitedByLava().strength(2.0f, 3.0f));
    public static final Block WARPED_SHELF = register(BlockItemIds.WARPED_SHELF, ShelfBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).strength(2.0f, 3.0f));
    public static final Block MOSSY_COBBLESTONE = register(BlockItemIds.MOSSY_COBBLESTONE, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f));
    public static final Block OBSIDIAN = register(BlockItemIds.OBSIDIAN, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(50.0f, 1200.0f).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block TORCH = register(BlockItemIds.TORCH, p -> {
        return new TorchBlock(ParticleTypes.FLAME, p);
    }, BlockBehaviour.Properties.of().noCollision().instabreak().lightLevel(state -> {
        return 14;
    }).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
    public static final Block WALL_TORCH = register(BlockIds.WALL_TORCH, p -> {
        return new WallTorchBlock(ParticleTypes.FLAME, p);
    }, wallVariant(TORCH, true));
    public static final Block FIRE = register(BlockIds.FIRE, FireBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).replaceable().noCollision().instabreak().lightLevel(blockState -> {
        return 15;
    }).sound(BlockSoundSets.FIRE).noTerrainParticles().pushReaction(PushReaction.POPPED));
    public static final Block SOUL_FIRE = register(BlockIds.SOUL_FIRE, SoulFireBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).replaceable().noCollision().instabreak().lightLevel(blockState -> {
        return 10;
    }).sound(BlockSoundSets.FIRE).noTerrainParticles().pushReaction(PushReaction.POPPED));
    public static final Block SPAWNER = register(BlockItemIds.SPAWNER, SpawnerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0f).sound(BlockSoundSets.SPAWNER).noOcclusion());
    public static final Block CREAKING_HEART = register(BlockItemIds.CREAKING_HEART, CreakingHeartBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).strength(10.0f).sound(BlockSoundSets.CREAKING_HEART));
    public static final Block OAK_STAIRS = registerLegacyStair(BlockItemIds.OAK_STAIRS, OAK_PLANKS);
    public static final Block CHEST = register(BlockItemIds.CHEST, p -> {
        return new ChestBlock(() -> {
            return BlockEntityTypes.CHEST;
        }, SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block REDSTONE_WIRE = register(BlockItemIds.REDSTONE_DUST, RedstoneWireBlock::new, BlockBehaviour.Properties.of().noCollision().instabreak().pushReaction(PushReaction.POPPED));
    public static final Block DIAMOND_ORE = register(BlockItemIds.DIAMOND_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(3, 7), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final Block DEEPSLATE_DIAMOND_ORE = register(BlockItemIds.DEEPSLATE_DIAMOND_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(3, 7), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(DIAMOND_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5f, 3.0f).sound(BlockSoundSets.DEEPSLATE));
    public static final Block DIAMOND_BLOCK = register(BlockItemIds.DIAMOND_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(BlockSoundSets.METAL));
    public static final Block CRAFTING_TABLE = register(BlockItemIds.CRAFTING_TABLE, CraftingTableBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block WHEAT = register(BlockItemIds.WHEAT_CROP, CropBlock::new, BlockBehaviour.Properties.of().mapColor(state -> {
        return ((Integer) state.getValue(CropBlock.AGE)).intValue() >= 6 ? MapColor.COLOR_YELLOW : MapColor.PLANT;
    }).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
    public static final Block FARMLAND = register(BlockItemIds.FARMLAND, p -> {
        return new FarmlandBlock(DIRT, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).randomTicks().strength(0.6f).sound(BlockSoundSets.GRAVEL).isSuffocating(Blocks::always));
    public static final Block FURNACE = register(BlockItemIds.FURNACE, FurnaceBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5f).lightLevel(litBlockEmission(13)));
    public static final Block OAK_SIGN = register(BlockItemIds.OAK_SIGN, p -> {
        return new StandingSignBlock(WoodType.OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block SPRUCE_SIGN = register(BlockItemIds.SPRUCE_SIGN, p -> {
        return new StandingSignBlock(WoodType.SPRUCE, p);
    }, BlockBehaviour.Properties.of().mapColor(SPRUCE_LOG.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block BIRCH_SIGN = register(BlockItemIds.BIRCH_SIGN, p -> {
        return new StandingSignBlock(WoodType.BIRCH, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block ACACIA_SIGN = register(BlockItemIds.ACACIA_SIGN, p -> {
        return new StandingSignBlock(WoodType.ACACIA, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block CHERRY_SIGN = register(BlockItemIds.CHERRY_SIGN, p -> {
        return new StandingSignBlock(WoodType.CHERRY, p);
    }, BlockBehaviour.Properties.of().mapColor(CHERRY_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block JUNGLE_SIGN = register(BlockItemIds.JUNGLE_SIGN, p -> {
        return new StandingSignBlock(WoodType.JUNGLE, p);
    }, BlockBehaviour.Properties.of().mapColor(JUNGLE_LOG.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block DARK_OAK_SIGN = register(BlockItemIds.DARK_OAK_SIGN, p -> {
        return new StandingSignBlock(WoodType.DARK_OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(DARK_OAK_LOG.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block PALE_OAK_SIGN = register(BlockItemIds.PALE_OAK_SIGN, p -> {
        return new StandingSignBlock(WoodType.PALE_OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(PALE_OAK_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block MANGROVE_SIGN = register(BlockItemIds.MANGROVE_SIGN, p -> {
        return new StandingSignBlock(WoodType.MANGROVE, p);
    }, BlockBehaviour.Properties.of().mapColor(MANGROVE_LOG.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block POPLAR_SIGN = register(BlockItemIds.POPLAR_SIGN, p -> {
        return new StandingSignBlock(WoodType.POPLAR, p);
    }, BlockBehaviour.Properties.of().mapColor(POPLAR_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block BAMBOO_SIGN = register(BlockItemIds.BAMBOO_SIGN, p -> {
        return new StandingSignBlock(WoodType.BAMBOO, p);
    }, BlockBehaviour.Properties.of().mapColor(BAMBOO_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block OAK_DOOR = register(BlockItemIds.OAK_DOOR, p -> {
        return new DoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(OAK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block LADDER = register(BlockItemIds.LADDER, LadderBlock::new, BlockBehaviour.Properties.of().forceSolidOff().strength(0.4f).sound(BlockSoundSets.LADDER).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block RAIL = register(BlockItemIds.RAIL, RailBlock::new, BlockBehaviour.Properties.of().noCollision().strength(0.7f).sound(BlockSoundSets.METAL));
    public static final Block COBBLESTONE_STAIRS = registerLegacyStair(BlockItemIds.COBBLESTONE_STAIRS, COBBLESTONE);
    public static final Block OAK_WALL_SIGN = register(BlockIds.OAK_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.OAK, p);
    }, wallVariant(OAK_SIGN, true));
    public static final Block SPRUCE_WALL_SIGN = register(BlockIds.SPRUCE_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.SPRUCE, p);
    }, wallVariant(SPRUCE_SIGN, true));
    public static final Block BIRCH_WALL_SIGN = register(BlockIds.BIRCH_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.BIRCH, p);
    }, wallVariant(BIRCH_SIGN, true));
    public static final Block ACACIA_WALL_SIGN = register(BlockIds.ACACIA_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.ACACIA, p);
    }, wallVariant(ACACIA_SIGN, true));
    public static final Block CHERRY_WALL_SIGN = register(BlockIds.CHERRY_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.CHERRY, p);
    }, wallVariant(CHERRY_SIGN, true));
    public static final Block JUNGLE_WALL_SIGN = register(BlockIds.JUNGLE_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.JUNGLE, p);
    }, wallVariant(JUNGLE_SIGN, true));
    public static final Block DARK_OAK_WALL_SIGN = register(BlockIds.DARK_OAK_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.DARK_OAK, p);
    }, wallVariant(DARK_OAK_SIGN, true));
    public static final Block PALE_OAK_WALL_SIGN = register(BlockIds.PALE_OAK_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.PALE_OAK, p);
    }, wallVariant(PALE_OAK_SIGN, true));
    public static final Block MANGROVE_WALL_SIGN = register(BlockIds.MANGROVE_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.MANGROVE, p);
    }, wallVariant(MANGROVE_SIGN, true));
    public static final Block POPLAR_WALL_SIGN = register(BlockIds.POPLAR_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.POPLAR, p);
    }, wallVariant(POPLAR_SIGN, true));
    public static final Block BAMBOO_WALL_SIGN = register(BlockIds.BAMBOO_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.BAMBOO, p);
    }, wallVariant(BAMBOO_SIGN, true));
    public static final Block OAK_HANGING_SIGN = register(BlockItemIds.OAK_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(OAK_LOG.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block SPRUCE_HANGING_SIGN = register(BlockItemIds.SPRUCE_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.SPRUCE, p);
    }, BlockBehaviour.Properties.of().mapColor(SPRUCE_LOG.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block BIRCH_HANGING_SIGN = register(BlockItemIds.BIRCH_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.BIRCH, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block ACACIA_HANGING_SIGN = register(BlockItemIds.ACACIA_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.ACACIA, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block CHERRY_HANGING_SIGN = register(BlockItemIds.CHERRY_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.CHERRY, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_PINK).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block JUNGLE_HANGING_SIGN = register(BlockItemIds.JUNGLE_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.JUNGLE, p);
    }, BlockBehaviour.Properties.of().mapColor(JUNGLE_LOG.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block DARK_OAK_HANGING_SIGN = register(BlockItemIds.DARK_OAK_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.DARK_OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(DARK_OAK_LOG.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block PALE_OAK_HANGING_SIGN = register(BlockItemIds.PALE_OAK_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.PALE_OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(PALE_OAK_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block CRIMSON_HANGING_SIGN = register(BlockItemIds.CRIMSON_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.CRIMSON, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_STEM).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f));
    public static final Block WARPED_HANGING_SIGN = register(BlockItemIds.WARPED_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.WARPED, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f));
    public static final Block MANGROVE_HANGING_SIGN = register(BlockItemIds.MANGROVE_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.MANGROVE, p);
    }, BlockBehaviour.Properties.of().mapColor(MANGROVE_LOG.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block POPLAR_HANGING_SIGN = register(BlockItemIds.POPLAR_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.POPLAR, p);
    }, BlockBehaviour.Properties.of().mapColor(POPLAR_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block BAMBOO_HANGING_SIGN = register(BlockItemIds.BAMBOO_HANGING_SIGN, p -> {
        return new CeilingHangingSignBlock(WoodType.BAMBOO, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).ignitedByLava());
    public static final Block OAK_WALL_HANGING_SIGN = register(BlockIds.OAK_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.OAK, p);
    }, wallVariant(OAK_HANGING_SIGN, true));
    public static final Block SPRUCE_WALL_HANGING_SIGN = register(BlockIds.SPRUCE_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.SPRUCE, p);
    }, wallVariant(SPRUCE_HANGING_SIGN, true));
    public static final Block BIRCH_WALL_HANGING_SIGN = register(BlockIds.BIRCH_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.BIRCH, p);
    }, wallVariant(BIRCH_HANGING_SIGN, true));
    public static final Block ACACIA_WALL_HANGING_SIGN = register(BlockIds.ACACIA_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.ACACIA, p);
    }, wallVariant(ACACIA_HANGING_SIGN, true));
    public static final Block CHERRY_WALL_HANGING_SIGN = register(BlockIds.CHERRY_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.CHERRY, p);
    }, wallVariant(CHERRY_HANGING_SIGN, true));
    public static final Block JUNGLE_WALL_HANGING_SIGN = register(BlockIds.JUNGLE_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.JUNGLE, p);
    }, wallVariant(JUNGLE_HANGING_SIGN, true));
    public static final Block DARK_OAK_WALL_HANGING_SIGN = register(BlockIds.DARK_OAK_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.DARK_OAK, p);
    }, wallVariant(DARK_OAK_HANGING_SIGN, true));
    public static final Block PALE_OAK_WALL_HANGING_SIGN = register(BlockIds.PALE_OAK_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.PALE_OAK, p);
    }, wallVariant(PALE_OAK_HANGING_SIGN, true));
    public static final Block MANGROVE_WALL_HANGING_SIGN = register(BlockIds.MANGROVE_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.MANGROVE, p);
    }, wallVariant(MANGROVE_HANGING_SIGN, true));
    public static final Block POPLAR_WALL_HANGING_SIGN = register(BlockIds.POPLAR_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.POPLAR, p);
    }, wallVariant(POPLAR_HANGING_SIGN, true));
    public static final Block CRIMSON_WALL_HANGING_SIGN = register(BlockIds.CRIMSON_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.CRIMSON, p);
    }, wallVariant(CRIMSON_HANGING_SIGN, true));
    public static final Block WARPED_WALL_HANGING_SIGN = register(BlockIds.WARPED_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.WARPED, p);
    }, wallVariant(WARPED_HANGING_SIGN, true));
    public static final Block BAMBOO_WALL_HANGING_SIGN = register(BlockIds.BAMBOO_WALL_HANGING_SIGN, p -> {
        return new WallHangingSignBlock(WoodType.BAMBOO, p);
    }, wallVariant(BAMBOO_HANGING_SIGN, true));
    public static final Block LEVER = register(BlockItemIds.LEVER, LeverBlock::new, BlockBehaviour.Properties.of().noCollision().strength(0.5f).sound(BlockSoundSets.STONE).pushReaction(PushReaction.POPPED));
    public static final Block STONE_PRESSURE_PLATE = register(BlockItemIds.STONE_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.STONE, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).noCollision().strength(0.5f).pushReaction(PushReaction.POPPED));
    public static final Block IRON_DOOR = register(BlockItemIds.IRON_DOOR, p -> {
        return new DoorBlock(BlockSetType.IRON, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0f).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block OAK_PRESSURE_PLATE = register(BlockItemIds.OAK_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(OAK_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block SPRUCE_PRESSURE_PLATE = register(BlockItemIds.SPRUCE_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(SPRUCE_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block BIRCH_PRESSURE_PLATE = register(BlockItemIds.BIRCH_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(BIRCH_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block JUNGLE_PRESSURE_PLATE = register(BlockItemIds.JUNGLE_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(JUNGLE_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block ACACIA_PRESSURE_PLATE = register(BlockItemIds.ACACIA_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(ACACIA_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block CHERRY_PRESSURE_PLATE = register(BlockItemIds.CHERRY_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.CHERRY, p);
    }, BlockBehaviour.Properties.of().mapColor(CHERRY_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block DARK_OAK_PRESSURE_PLATE = register(BlockItemIds.DARK_OAK_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(DARK_OAK_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block PALE_OAK_PRESSURE_PLATE = register(BlockItemIds.PALE_OAK_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(PALE_OAK_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block MANGROVE_PRESSURE_PLATE = register(BlockItemIds.MANGROVE_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(MANGROVE_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block POPLAR_PRESSURE_PLATE = register(BlockItemIds.POPLAR_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(POPLAR_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block BAMBOO_PRESSURE_PLATE = register(BlockItemIds.BAMBOO_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.BAMBOO, p);
    }, BlockBehaviour.Properties.of().mapColor(BAMBOO_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block REDSTONE_ORE = register(BlockItemIds.REDSTONE_ORE, p -> {
        return new RedStoneOreBlock(UniformInt.of(1, 5), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().randomTicks().lightLevel(litBlockEmission(9)).strength(3.0f, 3.0f));
    public static final Block DEEPSLATE_REDSTONE_ORE = register(BlockItemIds.DEEPSLATE_REDSTONE_ORE, p -> {
        return new RedStoneOreBlock(UniformInt.of(1, 5), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(REDSTONE_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5f, 3.0f).sound(BlockSoundSets.DEEPSLATE));
    public static final Block REDSTONE_TORCH = register(BlockItemIds.REDSTONE_TORCH, RedstoneTorchBlock::new, BlockBehaviour.Properties.of().noCollision().instabreak().lightLevel(litBlockEmission(7)).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
    public static final Block REDSTONE_WALL_TORCH = register(BlockIds.REDSTONE_WALL_TORCH, RedstoneWallTorchBlock::new, wallVariant(REDSTONE_TORCH, true));
    public static final Block STONE_BUTTON = register(BlockItemIds.STONE_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.STONE, 20, p);
    }, buttonProperties());
    public static final Block SNOW = register(BlockItemIds.SNOW, SnowLayerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).replaceable().forceSolidOff().randomTicks().strength(0.1f).requiresCorrectToolForDrops().sound(BlockSoundSets.SNOW).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS).pushReaction(PushReaction.POPPED));
    public static final Block ICE = register(BlockItemIds.ICE, IceBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).friction(0.98f).randomTicks().strength(0.5f).sound(BlockSoundSets.ICE).noOcclusion().isValidSpawn(state, blockGetter, blockPos, entityType -> {
        return entityType == EntityTypes.POLAR_BEAR;
    }).isRedstoneConductor(Blocks::never));
    public static final Block SNOW_BLOCK = register(BlockItemIds.SNOW_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).requiresCorrectToolForDrops().strength(0.2f).sound(BlockSoundSets.SNOW));
    public static final Block SNOW_BRICKS = register(BlockItemIds.SNOW_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).friction(0.6f).requiresCorrectToolForDrops().strength(0.6f).sound(BlockSoundSets.SNOW));
    public static final Block SNOW_BRICK_SLAB = registerSlab(BlockItemIds.SNOW_BRICK_SLAB, SNOW_BRICKS);
    public static final Block SNOW_BRICK_STAIRS = registerStair(BlockItemIds.SNOW_BRICK_STAIRS, SNOW_BRICKS);
    public static final Block SNOW_BRICK_WALL = registerWall(BlockItemIds.SNOW_BRICK_WALL, SNOW_BRICKS);
    public static final Block CACTUS = register(BlockItemIds.CACTUS, CactusBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).randomTicks().strength(0.4f).sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));
    public static final Block CACTUS_FLOWER = register(BlockItemIds.CACTUS_FLOWER, CactusFlowerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).noCollision().instabreak().ignitedByLava().sound(BlockSoundSets.CACTUS_FLOWER).pushReaction(PushReaction.POPPED));
    public static final Block CLAY = register(BlockItemIds.CLAY, BlockBehaviour.Properties.of().mapColor(MapColor.CLAY).instrument(NoteBlockInstrument.FLUTE).strength(0.6f).sound(BlockSoundSets.GRAVEL));
    public static final Block SUGAR_CANE = register(BlockItemIds.SUGAR_CANE, SugarCaneBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
    public static final Block JUKEBOX = register(BlockItemIds.JUKEBOX, JukeboxBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(2.0f, 6.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block OAK_FENCE = register(BlockItemIds.OAK_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(OAK_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block NETHERRACK = register(BlockItemIds.NETHERRACK, NetherrackBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.4f).sound(BlockSoundSets.NETHERRACK));
    public static final Block SOUL_SAND = register(BlockItemIds.SOUL_SAND, SoulSandBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.COW_BELL).strength(0.5f).speedFactor(0.4f).sound(BlockSoundSets.SOUL_SAND).isValidSpawn(Blocks::always).isRedstoneConductor(Blocks::always).isSuffocating(Blocks::always).postProcess(Blocks::postProcessAbove));
    public static final Block SOUL_SOIL = register(BlockItemIds.SOUL_SOIL, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.5f).sound(BlockSoundSets.SOUL_SOIL));
    public static final Block BASALT = register(BlockItemIds.BASALT, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.25f, 4.2f).sound(BlockSoundSets.BASALT));
    public static final Block POLISHED_BASALT = register(BlockItemIds.POLISHED_BASALT, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.25f, 4.2f).sound(BlockSoundSets.BASALT));
    public static final Block SOUL_TORCH = register(BlockItemIds.SOUL_TORCH, p -> {
        return new TorchBlock(ParticleTypes.SOUL_FIRE_FLAME, p);
    }, BlockBehaviour.Properties.of().noCollision().instabreak().lightLevel(state -> {
        return 10;
    }).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
    public static final Block SOUL_WALL_TORCH = register(BlockIds.SOUL_WALL_TORCH, p -> {
        return new WallTorchBlock(ParticleTypes.SOUL_FIRE_FLAME, p);
    }, wallVariant(SOUL_TORCH, true));
    public static final Block COPPER_TORCH = register(BlockItemIds.COPPER_TORCH, p -> {
        return new TorchBlock(ParticleTypes.COPPER_FIRE_FLAME, p);
    }, BlockBehaviour.Properties.of().noCollision().instabreak().lightLevel(state -> {
        return 14;
    }).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
    public static final Block COPPER_WALL_TORCH = register(BlockIds.COPPER_WALL_TORCH, p -> {
        return new WallTorchBlock(ParticleTypes.COPPER_FIRE_FLAME, p);
    }, wallVariant(COPPER_TORCH, true));
    public static final Block GLOWSTONE = register(BlockItemIds.GLOWSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.PLING).strength(0.3f).sound(BlockSoundSets.GLASS).lightLevel(state -> {
        return 15;
    }).isRedstoneConductor(Blocks::never));
    public static final Block NETHER_PORTAL = register(BlockIds.NETHER_PORTAL, NetherPortalBlock::new, BlockBehaviour.Properties.of().noCollision().randomTicks().strength(-1.0f).sound(BlockSoundSets.GLASS).lightLevel(state -> {
        return 11;
    }).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block CARVED_PUMPKIN = register(BlockItemIds.CARVED_PUMPKIN, CarvedPumpkinBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.0f).sound(BlockSoundSets.WOOD).isValidSpawn(Blocks::always).pushReaction(PushReaction.POPPED));
    public static final Block JACK_O_LANTERN = register(BlockItemIds.JACK_O_LANTERN, CarvedPumpkinBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.0f).sound(BlockSoundSets.WOOD).lightLevel(state -> {
        return 15;
    }).isValidSpawn(Blocks::always).pushReaction(PushReaction.POPPED));
    public static final Block CAKE = register(BlockItemIds.CAKE, CakeBlock::new, BlockBehaviour.Properties.of().forceSolidOn().strength(0.5f).sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));
    public static final Block REPEATER = register(BlockItemIds.REPEATER, RepeaterBlock::new, BlockBehaviour.Properties.of().instabreak().sound(BlockSoundSets.STONE).pushReaction(PushReaction.POPPED));
    public static final ColorCollection<Block> STAINED_GLASS = ColorCollection.registerBlocks(BlockItemIds.STAINED_GLASS, Blocks::register, StainedGlassBlock::new, color -> {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).instrument(NoteBlockInstrument.HAT).strength(0.3f).sound(BlockSoundSets.GLASS).noOcclusion().isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never);
    });
    public static final Block OAK_TRAPDOOR = register(BlockItemIds.OAK_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block SPRUCE_TRAPDOOR = register(BlockItemIds.SPRUCE_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block BIRCH_TRAPDOOR = register(BlockItemIds.BIRCH_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block JUNGLE_TRAPDOOR = register(BlockItemIds.JUNGLE_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block ACACIA_TRAPDOOR = register(BlockItemIds.ACACIA_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block CHERRY_TRAPDOOR = register(BlockItemIds.CHERRY_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.CHERRY, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block DARK_OAK_TRAPDOOR = register(BlockItemIds.DARK_OAK_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block PALE_OAK_TRAPDOOR = register(BlockItemIds.PALE_OAK_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(PALE_OAK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block MANGROVE_TRAPDOOR = register(BlockItemIds.MANGROVE_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block POPLAR_TRAPDOOR = register(BlockItemIds.POPLAR_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(POPLAR_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block BAMBOO_TRAPDOOR = register(BlockItemIds.BAMBOO_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.BAMBOO, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never).ignitedByLava());
    public static final Block STONE_BRICKS = register(BlockItemIds.STONE_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block MOSSY_STONE_BRICKS = register(BlockItemIds.MOSSY_STONE_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block CRACKED_STONE_BRICKS = register(BlockItemIds.CRACKED_STONE_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block CHISELED_STONE_BRICKS = register(BlockItemIds.CHISELED_STONE_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block PACKED_MUD = register(BlockItemIds.PACKED_MUD, BlockBehaviour.Properties.ofLegacyCopy(DIRT).strength(1.0f, 3.0f).sound(BlockSoundSets.PACKED_MUD));
    public static final Block MUD_BRICKS = register(BlockItemIds.MUD_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 3.0f).sound(BlockSoundSets.MUD_BRICKS));
    public static final Block INFESTED_STONE = register(BlockItemIds.INFESTED_STONE, p -> {
        return new InfestedBlock(STONE, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.CLAY));
    public static final Block INFESTED_COBBLESTONE = register(BlockItemIds.INFESTED_COBBLESTONE, p -> {
        return new InfestedBlock(COBBLESTONE, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.CLAY));
    public static final Block INFESTED_STONE_BRICKS = register(BlockItemIds.INFESTED_STONE_BRICKS, p -> {
        return new InfestedBlock(STONE_BRICKS, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.CLAY));
    public static final Block INFESTED_MOSSY_STONE_BRICKS = register(BlockItemIds.INFESTED_MOSSY_STONE_BRICKS, p -> {
        return new InfestedBlock(MOSSY_STONE_BRICKS, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.CLAY));
    public static final Block INFESTED_CRACKED_STONE_BRICKS = register(BlockItemIds.INFESTED_CRACKED_STONE_BRICKS, p -> {
        return new InfestedBlock(CRACKED_STONE_BRICKS, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.CLAY));
    public static final Block INFESTED_CHISELED_STONE_BRICKS = register(BlockItemIds.INFESTED_CHISELED_STONE_BRICKS, p -> {
        return new InfestedBlock(CHISELED_STONE_BRICKS, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.CLAY));
    public static final Block BROWN_MUSHROOM_BLOCK = register(BlockItemIds.BROWN_MUSHROOM_BLOCK, HugeMushroomBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).instrument(NoteBlockInstrument.BASS).strength(0.2f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block RED_MUSHROOM_BLOCK = register(BlockItemIds.RED_MUSHROOM_BLOCK, HugeMushroomBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASS).strength(0.2f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block MUSHROOM_STEM = register(BlockItemIds.MUSHROOM_STEM, HugeMushroomBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).instrument(NoteBlockInstrument.BASS).strength(0.2f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block IRON_BARS = register(BlockItemIds.IRON_BARS, IronBarsBlock::new, BlockBehaviour.Properties.of().requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(BlockSoundSets.IRON).noOcclusion());
    public static final WeatheringCopperCollection<Block> COPPER_BARS = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_BARS, Blocks::register, s, p -> {
        return new IronBarsBlock(p);
    }, WeatheringCopperBarsBlock::new, p2 -> {
        return BlockBehaviour.Properties.of().requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(BlockSoundSets.COPPER).noOcclusion();
    });
    public static final Block IRON_CHAIN = register(BlockItemIds.IRON_CHAIN, ChainBlock::new, BlockBehaviour.Properties.of().forceSolidOn().requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(BlockSoundSets.CHAIN).noOcclusion());
    public static final WeatheringCopperCollection<Block> COPPER_CHAIN = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_CHAIN, Blocks::register, s, p -> {
        return new ChainBlock(p);
    }, WeatheringCopperChainBlock::new, p2 -> {
        return BlockBehaviour.Properties.of().forceSolidOn().requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(BlockSoundSets.CHAIN).noOcclusion();
    });
    public static final Block GLASS_PANE = register(BlockItemIds.GLASS_PANE, IronBarsBlock::new, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3f).sound(BlockSoundSets.GLASS).noOcclusion());
    public static final Block PUMPKIN = register(BlockItemIds.PUMPKIN, PumpkinBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.DIDGERIDOO).strength(1.0f).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
    public static final Block MELON = register(BlockItemIds.MELON, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.0f).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
    public static final Block ATTACHED_PUMPKIN_STEM = register(BlockIds.ATTACHED_PUMPKIN_STEM, p -> {
        return new AttachedStemBlock(BlockItemIds.PUMPKIN_CROP.block(), BlockItemIds.PUMPKIN.block(), BlockItemIds.PUMPKIN_CROP.item(), BlockTags.SUPPORTS_PUMPKIN_STEM, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
    public static final Block ATTACHED_MELON_STEM = register(BlockIds.ATTACHED_MELON_STEM, p -> {
        return new AttachedStemBlock(BlockItemIds.MELON_CROP.block(), BlockItemIds.MELON.block(), BlockItemIds.MELON_CROP.item(), BlockTags.SUPPORTS_MELON_STEM, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
    public static final Block PUMPKIN_STEM = register(BlockItemIds.PUMPKIN_CROP, p -> {
        return new StemBlock(BlockItemIds.PUMPKIN.block(), BlockIds.ATTACHED_PUMPKIN_STEM, BlockItemIds.PUMPKIN_CROP.item(), BlockTags.SUPPORTS_PUMPKIN_STEM, BlockTags.SUPPORTS_PUMPKIN_STEM_FRUIT, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.HARD_CROP).pushReaction(PushReaction.POPPED));
    public static final Block MELON_STEM = register(BlockItemIds.MELON_CROP, p -> {
        return new StemBlock(BlockItemIds.MELON.block(), BlockIds.ATTACHED_MELON_STEM, BlockItemIds.MELON_CROP.item(), BlockTags.SUPPORTS_MELON_STEM, BlockTags.SUPPORTS_MELON_STEM_FRUIT, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.HARD_CROP).pushReaction(PushReaction.POPPED));
    public static final Block VINE = register(BlockItemIds.VINE, VineBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable().noCollision().randomTicks().strength(0.2f).sound(BlockSoundSets.VINE).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block GLOW_LICHEN = register(BlockItemIds.GLOW_LICHEN, GlowLichenBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GLOW_LICHEN).replaceable().noCollision().strength(0.2f).sound(BlockSoundSets.GLOW_LICHEN).lightLevel(GlowLichenBlock.emission(7)).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block RESIN_CLUMP = register(BlockItemIds.RESIN_CLUMP, MultifaceBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).replaceable().noCollision().sound(BlockSoundSets.RESIN).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block OAK_FENCE_GATE = register(BlockItemIds.OAK_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(OAK_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block BRICK_STAIRS = registerLegacyStair(BlockItemIds.BRICK_STAIRS, BRICKS);
    public static final Block STONE_BRICK_STAIRS = registerLegacyStair(BlockItemIds.STONE_BRICK_STAIRS, STONE_BRICKS);
    public static final Block MUD_BRICK_STAIRS = registerLegacyStair(BlockItemIds.MUD_BRICK_STAIRS, MUD_BRICKS);
    public static final Block MYCELIUM = register(BlockItemIds.MYCELIUM, MyceliumBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).randomTicks().strength(0.6f).sound(BlockSoundSets.GRASS));
    public static final Block LILY_PAD = register(BlockItemIds.LILY_PAD, LilyPadBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).instabreak().sound(BlockSoundSets.LILY_PAD).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block RESIN_BLOCK = register(BlockItemIds.RESIN_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).sound(BlockSoundSets.RESIN));
    public static final Block RESIN_BRICKS = register(BlockItemIds.RESIN_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().sound(BlockSoundSets.RESIN_BRICKS).strength(1.5f, 6.0f));
    public static final Block RESIN_BRICK_STAIRS = registerLegacyStair(BlockItemIds.RESIN_BRICK_STAIRS, RESIN_BRICKS);
    public static final Block RESIN_BRICK_SLAB = registerSlab(BlockItemIds.RESIN_BRICK_SLAB, RESIN_BRICKS);
    public static final Block RESIN_BRICK_WALL = registerWall(BlockItemIds.RESIN_BRICK_WALL, RESIN_BRICKS);
    public static final Block CHISELED_RESIN_BRICKS = register(BlockItemIds.CHISELED_RESIN_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().sound(BlockSoundSets.RESIN_BRICKS).strength(1.5f, 6.0f));
    public static final Block NETHER_BRICKS = register(BlockItemIds.NETHER_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final Block NETHER_BRICK_FENCE = register(BlockItemIds.NETHER_BRICK_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final Block NETHER_BRICK_STAIRS = registerLegacyStair(BlockItemIds.NETHER_BRICK_STAIRS, NETHER_BRICKS);
    public static final Block NETHER_WART = register(BlockItemIds.NETHER_WART, NetherWartBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).noCollision().randomTicks().sound(BlockSoundSets.NETHER_WART).pushReaction(PushReaction.POPPED));
    public static final Block ENCHANTING_TABLE = register(BlockItemIds.ENCHANTING_TABLE, EnchantingTableBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().lightLevel(state -> {
        return 7;
    }).strength(5.0f, 1200.0f).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS));
    public static final Block BREWING_STAND = register(BlockItemIds.BREWING_STAND, BrewingStandBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.5f).lightLevel(state -> {
        return 1;
    }).noOcclusion());
    public static final Block CAULDRON = register(BlockItemIds.CAULDRON, CauldronBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(2.0f).noOcclusion());
    public static final Block WATER_CAULDRON = register(BlockIds.WATER_CAULDRON, p -> {
        return new LayeredCauldronBlock(Biome.Precipitation.RAIN, CauldronInteractions.WATER, p);
    }, BlockBehaviour.Properties.ofLegacyCopy(CAULDRON));
    public static final Block LAVA_CAULDRON = register(BlockIds.LAVA_CAULDRON, LavaCauldronBlock::new, BlockBehaviour.Properties.ofLegacyCopy(CAULDRON).lightLevel(state -> {
        return 15;
    }));
    public static final Block POWDER_SNOW_CAULDRON = register(BlockIds.POWDER_SNOW_CAULDRON, p -> {
        return new LayeredCauldronBlock(Biome.Precipitation.SNOW, CauldronInteractions.POWDER_SNOW, p);
    }, BlockBehaviour.Properties.ofLegacyCopy(CAULDRON));
    public static final Block END_PORTAL = register(BlockIds.END_PORTAL, EndPortalBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).noCollision().lightLevel(state -> {
        return 15;
    }).strength(-1.0f, 3600000.0f).noLootTable().pushReaction(PushReaction.IMMOVEABLE));
    public static final Block END_PORTAL_FRAME = register(BlockItemIds.END_PORTAL_FRAME, EndPortalFrameBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).instrument(NoteBlockInstrument.BASEDRUM).sound(BlockSoundSets.GLASS).lightLevel(state -> {
        return 1;
    }).strength(-1.0f, 3600000.0f).noLootTable().isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS));
    public static final Block END_STONE = register(BlockItemIds.END_STONE, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 9.0f));
    public static final Block DRAGON_EGG = register(BlockItemIds.DRAGON_EGG, DragonEggBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0f, 9.0f).lightLevel(state -> {
        return 1;
    }).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block REDSTONE_LAMP = register(BlockItemIds.REDSTONE_LAMP, RedstoneLampBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).lightLevel(litBlockEmission(15)).strength(0.3f).sound(BlockSoundSets.GLASS).isValidSpawn(Blocks::always));
    public static final Block COCOA = register(BlockItemIds.COCOA_CROP, CocoaBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).randomTicks().strength(0.2f, 3.0f).sound(BlockSoundSets.WOOD).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block SHELF_MUSHROOM = register(BlockItemIds.SHELF_MUSHROOM, ShelfMushroomBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).bounceRestitution(0.75f).fallDistanceReduction(0.5f).sound(BlockSoundSets.SHELF_MUSHROOM).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block SANDSTONE_STAIRS = registerLegacyStair(BlockItemIds.SANDSTONE_STAIRS, SANDSTONE);
    public static final Block EMERALD_ORE = register(BlockItemIds.EMERALD_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(3, 7), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f));
    public static final Block DEEPSLATE_EMERALD_ORE = register(BlockItemIds.DEEPSLATE_EMERALD_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(3, 7), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(EMERALD_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5f, 3.0f).sound(BlockSoundSets.DEEPSLATE));
    public static final Block ENDER_CHEST = register(BlockItemIds.ENDER_CHEST, EnderChestBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(22.5f, 600.0f).lightLevel(state -> {
        return 7;
    }));
    public static final Block TRIPWIRE_HOOK = register(BlockItemIds.TRIPWIRE_HOOK, TripWireHookBlock::new, BlockBehaviour.Properties.of().noCollision().sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
    public static final Block TRIPWIRE = register(BlockItemIds.TRIPWIRE, p -> {
        return new TripWireBlock(TRIPWIRE_HOOK, p);
    }, BlockBehaviour.Properties.of().noCollision().pushReaction(PushReaction.POPPED));
    public static final Block EMERALD_BLOCK = register(BlockItemIds.EMERALD_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.EMERALD).instrument(NoteBlockInstrument.BIT).requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(BlockSoundSets.METAL));
    public static final Block SPRUCE_STAIRS = registerLegacyStair(BlockItemIds.SPRUCE_STAIRS, SPRUCE_PLANKS);
    public static final Block BIRCH_STAIRS = registerLegacyStair(BlockItemIds.BIRCH_STAIRS, BIRCH_PLANKS);
    public static final Block JUNGLE_STAIRS = registerLegacyStair(BlockItemIds.JUNGLE_STAIRS, JUNGLE_PLANKS);
    public static final Block COMMAND_BLOCK = register(BlockItemIds.COMMAND_BLOCK, p -> {
        return new CommandBlock(false, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).requiresCorrectToolForDrops().strength(-1.0f, 3600000.0f).noLootTable());
    public static final Block BEACON = register(BlockItemIds.BEACON, BeaconBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).instrument(NoteBlockInstrument.HAT).strength(3.0f).lightLevel(state -> {
        return 15;
    }).noOcclusion().isRedstoneConductor(Blocks::never));
    public static final Block COBBLESTONE_WALL = registerWall(BlockItemIds.COBBLESTONE_WALL, COBBLESTONE);
    public static final Block MOSSY_COBBLESTONE_WALL = registerWall(BlockItemIds.MOSSY_COBBLESTONE_WALL, COBBLESTONE);
    public static final Block FLOWER_POT = register(BlockItemIds.FLOWER_POT, p -> {
        return new FlowerPotBlock(AIR, p);
    }, flowerPotProperties());
    public static final Block POTTED_TORCHFLOWER = register(BlockIds.POTTED_TORCHFLOWER, p -> {
        return new FlowerPotBlock(TORCHFLOWER, p);
    }, flowerPotProperties());
    public static final Block POTTED_OAK_SAPLING = register(BlockIds.POTTED_OAK_SAPLING, p -> {
        return new FlowerPotBlock(OAK_SAPLING, p);
    }, flowerPotProperties());
    public static final Block POTTED_SPRUCE_SAPLING = register(BlockIds.POTTED_SPRUCE_SAPLING, p -> {
        return new FlowerPotBlock(SPRUCE_SAPLING, p);
    }, flowerPotProperties());
    public static final Block POTTED_BIRCH_SAPLING = register(BlockIds.POTTED_BIRCH_SAPLING, p -> {
        return new FlowerPotBlock(BIRCH_SAPLING, p);
    }, flowerPotProperties());
    public static final Block POTTED_JUNGLE_SAPLING = register(BlockIds.POTTED_JUNGLE_SAPLING, p -> {
        return new FlowerPotBlock(JUNGLE_SAPLING, p);
    }, flowerPotProperties());
    public static final Block POTTED_ACACIA_SAPLING = register(BlockIds.POTTED_ACACIA_SAPLING, p -> {
        return new FlowerPotBlock(ACACIA_SAPLING, p);
    }, flowerPotProperties());
    public static final Block POTTED_CHERRY_SAPLING = register(BlockIds.POTTED_CHERRY_SAPLING, p -> {
        return new FlowerPotBlock(CHERRY_SAPLING, p);
    }, flowerPotProperties());
    public static final Block POTTED_DARK_OAK_SAPLING = register(BlockIds.POTTED_DARK_OAK_SAPLING, p -> {
        return new FlowerPotBlock(DARK_OAK_SAPLING, p);
    }, flowerPotProperties());
    public static final Block POTTED_PALE_OAK_SAPLING = register(BlockIds.POTTED_PALE_OAK_SAPLING, p -> {
        return new FlowerPotBlock(PALE_OAK_SAPLING, p);
    }, flowerPotProperties());
    public static final Block POTTED_POPLAR_SAPLING = register(BlockIds.POTTED_POPLAR_SAPLING, p -> {
        return new FlowerPotBlock(POPLAR_SAPLING, p);
    }, flowerPotProperties());
    public static final Block POTTED_MANGROVE_PROPAGULE = register(BlockIds.POTTED_MANGROVE_PROPAGULE, p -> {
        return new FlowerPotBlock(MANGROVE_PROPAGULE, p);
    }, flowerPotProperties());
    public static final Block POTTED_FERN = register(BlockIds.POTTED_FERN, p -> {
        return new FlowerPotBlock(FERN, p);
    }, flowerPotProperties());
    public static final Block POTTED_DANDELION = register(BlockIds.POTTED_DANDELION, p -> {
        return new FlowerPotBlock(DANDELION, p);
    }, flowerPotProperties());
    public static final Block POTTED_GOLDEN_DANDELION = register(BlockIds.POTTED_GOLDEN_DANDELION, p -> {
        return new FlowerPotBlock(GOLDEN_DANDELION, p);
    }, flowerPotProperties());
    public static final Block POTTED_POPPY = register(BlockIds.POTTED_POPPY, p -> {
        return new FlowerPotBlock(POPPY, p);
    }, flowerPotProperties());
    public static final Block POTTED_BLUE_ORCHID = register(BlockIds.POTTED_BLUE_ORCHID, p -> {
        return new FlowerPotBlock(BLUE_ORCHID, p);
    }, flowerPotProperties());
    public static final Block POTTED_ALLIUM = register(BlockIds.POTTED_ALLIUM, p -> {
        return new FlowerPotBlock(ALLIUM, p);
    }, flowerPotProperties());
    public static final Block POTTED_AZURE_BLUET = register(BlockIds.POTTED_AZURE_BLUET, p -> {
        return new FlowerPotBlock(AZURE_BLUET, p);
    }, flowerPotProperties());
    public static final Block POTTED_RED_TULIP = register(BlockIds.POTTED_RED_TULIP, p -> {
        return new FlowerPotBlock(RED_TULIP, p);
    }, flowerPotProperties());
    public static final Block POTTED_ORANGE_TULIP = register(BlockIds.POTTED_ORANGE_TULIP, p -> {
        return new FlowerPotBlock(ORANGE_TULIP, p);
    }, flowerPotProperties());
    public static final Block POTTED_WHITE_TULIP = register(BlockIds.POTTED_WHITE_TULIP, p -> {
        return new FlowerPotBlock(WHITE_TULIP, p);
    }, flowerPotProperties());
    public static final Block POTTED_PINK_TULIP = register(BlockIds.POTTED_PINK_TULIP, p -> {
        return new FlowerPotBlock(PINK_TULIP, p);
    }, flowerPotProperties());
    public static final Block POTTED_OXEYE_DAISY = register(BlockIds.POTTED_OXEYE_DAISY, p -> {
        return new FlowerPotBlock(OXEYE_DAISY, p);
    }, flowerPotProperties());
    public static final Block POTTED_CORNFLOWER = register(BlockIds.POTTED_CORNFLOWER, p -> {
        return new FlowerPotBlock(CORNFLOWER, p);
    }, flowerPotProperties());
    public static final Block POTTED_LILY_OF_THE_VALLEY = register(BlockIds.POTTED_LILY_OF_THE_VALLEY, p -> {
        return new FlowerPotBlock(LILY_OF_THE_VALLEY, p);
    }, flowerPotProperties());
    public static final Block POTTED_WITHER_ROSE = register(BlockIds.POTTED_WITHER_ROSE, p -> {
        return new FlowerPotBlock(WITHER_ROSE, p);
    }, flowerPotProperties());
    public static final Block POTTED_RED_MUSHROOM = register(BlockIds.POTTED_RED_MUSHROOM, p -> {
        return new FlowerPotBlock(RED_MUSHROOM, p);
    }, flowerPotProperties());
    public static final Block POTTED_BROWN_MUSHROOM = register(BlockIds.POTTED_BROWN_MUSHROOM, p -> {
        return new FlowerPotBlock(BROWN_MUSHROOM, p);
    }, flowerPotProperties());
    public static final Block POTTED_DEAD_BUSH = register(BlockIds.POTTED_DEAD_BUSH, p -> {
        return new FlowerPotBlock(DEAD_BUSH, p);
    }, flowerPotProperties());
    public static final Block POTTED_CACTUS = register(BlockIds.POTTED_CACTUS, p -> {
        return new FlowerPotBlock(CACTUS, p);
    }, flowerPotProperties());
    public static final Block CARROTS = register(BlockItemIds.CARROT_CROP, CarrotBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
    public static final Block POTATOES = register(BlockItemIds.POTATO_CROP, PotatoBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
    public static final Block OAK_BUTTON = register(BlockItemIds.OAK_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p);
    }, buttonProperties());
    public static final Block SPRUCE_BUTTON = register(BlockItemIds.SPRUCE_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p);
    }, buttonProperties());
    public static final Block BIRCH_BUTTON = register(BlockItemIds.BIRCH_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p);
    }, buttonProperties());
    public static final Block JUNGLE_BUTTON = register(BlockItemIds.JUNGLE_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p);
    }, buttonProperties());
    public static final Block ACACIA_BUTTON = register(BlockItemIds.ACACIA_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p);
    }, buttonProperties());
    public static final Block CHERRY_BUTTON = register(BlockItemIds.CHERRY_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.CHERRY, 30, p);
    }, buttonProperties());
    public static final Block DARK_OAK_BUTTON = register(BlockItemIds.DARK_OAK_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p);
    }, buttonProperties());
    public static final Block PALE_OAK_BUTTON = register(BlockItemIds.PALE_OAK_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p);
    }, buttonProperties());
    public static final Block MANGROVE_BUTTON = register(BlockItemIds.MANGROVE_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p);
    }, buttonProperties());
    public static final Block POPLAR_BUTTON = register(BlockItemIds.POPLAR_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.DEFAULT_WOOD, 30, p);
    }, buttonProperties());
    public static final Block BAMBOO_BUTTON = register(BlockItemIds.BAMBOO_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.BAMBOO, 30, p);
    }, buttonProperties());
    public static final Block SKELETON_SKULL = register(BlockItemIds.SKELETON_SKULL, p -> {
        return new SkullBlock(SkullBlock.Types.SKELETON, p);
    }, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.SKELETON).strength(1.0f).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final Block SKELETON_WALL_SKULL = register(BlockIds.SKELETON_WALL_SKULL, p -> {
        return new WallSkullBlock(SkullBlock.Types.SKELETON, p);
    }, wallVariant(SKELETON_SKULL, true).instrument(NoteBlock.DEFAULT_INSTRUMENT));
    public static final Block WITHER_SKELETON_SKULL = register(BlockItemIds.WITHER_SKELETON_SKULL, WitherSkullBlock::new, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.WITHER_SKELETON).strength(1.0f).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final Block WITHER_SKELETON_WALL_SKULL = register(BlockIds.WITHER_SKELETON_WALL_SKULL, WitherWallSkullBlock::new, wallVariant(WITHER_SKELETON_SKULL, true).instrument(NoteBlock.DEFAULT_INSTRUMENT));
    public static final Block ZOMBIE_HEAD = register(BlockItemIds.ZOMBIE_HEAD, p -> {
        return new SkullBlock(SkullBlock.Types.ZOMBIE, p);
    }, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.ZOMBIE).strength(1.0f).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final Block ZOMBIE_WALL_HEAD = register(BlockIds.ZOMBIE_WALL_HEAD, p -> {
        return new WallSkullBlock(SkullBlock.Types.ZOMBIE, p);
    }, wallVariant(ZOMBIE_HEAD, true).instrument(NoteBlock.DEFAULT_INSTRUMENT));
    public static final Block PLAYER_HEAD = register(BlockItemIds.PLAYER_HEAD, PlayerHeadBlock::new, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.CUSTOM_HEAD).strength(1.0f).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final Block PLAYER_WALL_HEAD = register(BlockIds.PLAYER_WALL_HEAD, PlayerWallHeadBlock::new, wallVariant(PLAYER_HEAD, true).instrument(NoteBlock.DEFAULT_INSTRUMENT));
    public static final Block CREEPER_HEAD = register(BlockItemIds.CREEPER_HEAD, p -> {
        return new SkullBlock(SkullBlock.Types.CREEPER, p);
    }, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.CREEPER).strength(1.0f).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final Block CREEPER_WALL_HEAD = register(BlockIds.CREEPER_WALL_HEAD, p -> {
        return new WallSkullBlock(SkullBlock.Types.CREEPER, p);
    }, wallVariant(CREEPER_HEAD, true).instrument(NoteBlock.DEFAULT_INSTRUMENT));
    public static final Block DRAGON_HEAD = register(BlockItemIds.DRAGON_HEAD, p -> {
        return new SkullBlock(SkullBlock.Types.DRAGON, p);
    }, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.DRAGON).strength(1.0f).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final Block DRAGON_WALL_HEAD = register(BlockIds.DRAGON_WALL_HEAD, p -> {
        return new WallSkullBlock(SkullBlock.Types.DRAGON, p);
    }, wallVariant(DRAGON_HEAD, true).instrument(NoteBlock.DEFAULT_INSTRUMENT));
    public static final Block PIGLIN_HEAD = register(BlockItemIds.PIGLIN_HEAD, p -> {
        return new SkullBlock(SkullBlock.Types.PIGLIN, p);
    }, BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.PIGLIN).strength(1.0f).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final Block PIGLIN_WALL_HEAD = register(BlockIds.PIGLIN_WALL_HEAD, PiglinWallSkullBlock::new, wallVariant(PIGLIN_HEAD, true).instrument(NoteBlock.DEFAULT_INSTRUMENT));
    public static final Block ANVIL = register(BlockItemIds.ANVIL, AnvilBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0f, 1200.0f).sound(BlockSoundSets.ANVIL).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block CHIPPED_ANVIL = register(BlockItemIds.CHIPPED_ANVIL, AnvilBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0f, 1200.0f).sound(BlockSoundSets.ANVIL).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block DAMAGED_ANVIL = register(BlockItemIds.DAMAGED_ANVIL, AnvilBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0f, 1200.0f).sound(BlockSoundSets.ANVIL).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block TRAPPED_CHEST = register(BlockItemIds.TRAPPED_CHEST, TrappedChestBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block LIGHT_WEIGHTED_PRESSURE_PLATE = register(BlockItemIds.LIGHT_WEIGHTED_PRESSURE_PLATE, p -> {
        return new WeightedPressurePlateBlock(15, BlockSetType.GOLD, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).forceSolidOn().noCollision().strength(0.5f).pushReaction(PushReaction.POPPED));
    public static final Block HEAVY_WEIGHTED_PRESSURE_PLATE = register(BlockItemIds.HEAVY_WEIGHTED_PRESSURE_PLATE, p -> {
        return new WeightedPressurePlateBlock(150, BlockSetType.IRON, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).forceSolidOn().noCollision().strength(0.5f).pushReaction(PushReaction.POPPED));
    public static final Block COMPARATOR = register(BlockItemIds.COMPARATOR, ComparatorBlock::new, BlockBehaviour.Properties.of().instabreak().sound(BlockSoundSets.STONE).pushReaction(PushReaction.POPPED));
    public static final Block DAYLIGHT_DETECTOR = register(BlockItemIds.DAYLIGHT_DETECTOR, DaylightDetectorBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(0.2f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block REDSTONE_BLOCK = register(BlockItemIds.REDSTONE_BLOCK, PoweredBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).requiresCorrectToolForDrops().strength(5.0f, 6.0f).sound(BlockSoundSets.METAL).isRedstoneConductor(Blocks::never));
    public static final Block NETHER_QUARTZ_ORE = register(BlockItemIds.NETHER_QUARTZ_ORE, p -> {
        return new DropExperienceBlock(UniformInt.of(2, 5), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f).sound(BlockSoundSets.NETHER_ORE));
    public static final Block HOPPER = register(BlockItemIds.HOPPER, HopperBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(3.0f, 4.8f).sound(BlockSoundSets.METAL).noOcclusion());
    public static final Block QUARTZ_BLOCK = register(BlockItemIds.QUARTZ_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));
    public static final Block CHISELED_QUARTZ_BLOCK = register(BlockItemIds.CHISELED_QUARTZ_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));
    public static final Block QUARTZ_PILLAR = register(BlockItemIds.QUARTZ_PILLAR, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));
    public static final Block QUARTZ_STAIRS = registerLegacyStair(BlockItemIds.QUARTZ_STAIRS, QUARTZ_BLOCK);
    public static final Block ACTIVATOR_RAIL = register(BlockItemIds.ACTIVATOR_RAIL, PoweredRailBlock::new, BlockBehaviour.Properties.of().noCollision().strength(0.7f).sound(BlockSoundSets.METAL));
    public static final Block DROPPER = register(BlockItemIds.DROPPER, DropperBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5f));
    public static final ColorCollection<Block> DYED_TERRACOTTA = ColorCollection.registerBlocks(BlockItemIds.DYED_TERRACOTTA, Blocks::register, dyeColor, p -> {
        return new Block(p);
    }, color -> {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DYE_TO_TERRACOTTA_COLOR.pick(color)).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.25f, 4.2f);
    });
    public static final ColorCollection<Block> STAINED_GLASS_PANE = ColorCollection.registerBlocks(BlockItemIds.STAINED_GLASS_PANE, Blocks::register, StainedGlassPaneBlock::new, dyeColor -> {
        return BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.HAT).strength(0.3f).sound(BlockSoundSets.GLASS).noOcclusion();
    });
    public static final Block ACACIA_STAIRS = registerLegacyStair(BlockItemIds.ACACIA_STAIRS, ACACIA_PLANKS);
    public static final Block CHERRY_STAIRS = registerLegacyStair(BlockItemIds.CHERRY_STAIRS, CHERRY_PLANKS);
    public static final Block DARK_OAK_STAIRS = registerLegacyStair(BlockItemIds.DARK_OAK_STAIRS, DARK_OAK_PLANKS);
    public static final Block PALE_OAK_STAIRS = registerLegacyStair(BlockItemIds.PALE_OAK_STAIRS, PALE_OAK_PLANKS);
    public static final Block MANGROVE_STAIRS = registerLegacyStair(BlockItemIds.MANGROVE_STAIRS, MANGROVE_PLANKS);
    public static final Block POPLAR_STAIRS = registerLegacyStair(BlockItemIds.POPLAR_STAIRS, POPLAR_PLANKS);
    public static final Block BAMBOO_STAIRS = registerLegacyStair(BlockItemIds.BAMBOO_STAIRS, BAMBOO_PLANKS);
    public static final Block BAMBOO_MOSAIC_STAIRS = registerLegacyStair(BlockItemIds.BAMBOO_MOSAIC_STAIRS, BAMBOO_MOSAIC);
    public static final Block SLIME_BLOCK = register(BlockItemIds.SLIME_BLOCK, SlimeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).friction(0.8f).bounceRestitution(1.0f).sound(BlockSoundSets.SLIME_BLOCK).noOcclusion());
    public static final Block BARRIER = register(BlockItemIds.BARRIER, BarrierBlock::new, BlockBehaviour.Properties.of().strength(-1.0f, 3600000.8f).mapColor(waterloggedMapColor(MapColor.NONE)).noLootTable().noOcclusion().isValidSpawn(Blocks::never).noTerrainParticles().pushReaction(PushReaction.IMMOVEABLE));
    public static final Block LIGHT = register(BlockItemIds.LIGHT, LightBlock::new, BlockBehaviour.Properties.of().replaceable().strength(-1.0f, 3600000.8f).mapColor(waterloggedMapColor(MapColor.NONE)).noLootTable().noOcclusion().lightLevel(LightBlock.LIGHT_EMISSION));
    public static final Block IRON_TRAPDOOR = register(BlockItemIds.IRON_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.IRON, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0f).noOcclusion().isValidSpawn(Blocks::never));
    public static final Block PRISMARINE = register(BlockItemIds.PRISMARINE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block PRISMARINE_BRICKS = register(BlockItemIds.PRISMARINE_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block DARK_PRISMARINE = register(BlockItemIds.DARK_PRISMARINE, BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block PRISMARINE_STAIRS = registerLegacyStair(BlockItemIds.PRISMARINE_STAIRS, PRISMARINE);
    public static final Block PRISMARINE_BRICK_STAIRS = registerLegacyStair(BlockItemIds.PRISMARINE_BRICK_STAIRS, PRISMARINE_BRICKS);
    public static final Block DARK_PRISMARINE_STAIRS = registerLegacyStair(BlockItemIds.DARK_PRISMARINE_STAIRS, DARK_PRISMARINE);
    public static final Block PRISMARINE_SLAB = registerSlab(BlockItemIds.PRISMARINE_SLAB, PRISMARINE);
    public static final Block PRISMARINE_BRICK_SLAB = registerSlab(BlockItemIds.PRISMARINE_BRICK_SLAB, PRISMARINE_BRICKS);
    public static final Block DARK_PRISMARINE_SLAB = registerSlab(BlockItemIds.DARK_PRISMARINE_SLAB, DARK_PRISMARINE);
    public static final Block SEA_LANTERN = register(BlockItemIds.SEA_LANTERN, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.HAT).strength(0.3f).sound(BlockSoundSets.GLASS).lightLevel(state -> {
        return 15;
    }).isRedstoneConductor(Blocks::never));
    public static final Block HAY_BLOCK = register(BlockItemIds.HAY_BLOCK, HayBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BANJO).strength(0.5f).sound(BlockSoundSets.GRASS));
    public static final ColorCollection<Block> CARPET = ColorCollection.registerBlocks(BlockItemIds.CARPET, Blocks::register, WoolCarpetBlock::new, color -> {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).strength(0.1f).sound(BlockSoundSets.WOOL).ignitedByLava();
    });
    public static final Block TERRACOTTA = register(BlockItemIds.TERRACOTTA, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.25f, 4.2f));
    public static final Block COAL_BLOCK = register(BlockItemIds.COAL_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0f, 6.0f));
    public static final Block PACKED_ICE = register(BlockItemIds.PACKED_ICE, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).instrument(NoteBlockInstrument.CHIME).friction(0.98f).strength(0.5f).sound(BlockSoundSets.PACKED_ICE));
    public static final Block PACKED_ICE_BRICKS = register(BlockItemIds.PACKED_ICE_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).instrument(NoteBlockInstrument.CHIME).requiresCorrectToolForDrops().friction(0.6f).strength(0.5f).sound(BlockSoundSets.PACKED_ICE));
    public static final Block PACKED_ICE_BRICK_SLAB = registerSlab(BlockItemIds.PACKED_ICE_BRICK_SLAB, PACKED_ICE_BRICKS);
    public static final Block PACKED_ICE_BRICK_STAIRS = registerStair(BlockItemIds.PACKED_ICE_BRICK_STAIRS, PACKED_ICE_BRICKS);
    public static final Block PACKED_ICE_BRICK_WALL = registerWall(BlockItemIds.PACKED_ICE_BRICK_WALL, PACKED_ICE_BRICKS);
    public static final Block CHISELED_PACKED_ICE = register(BlockItemIds.CHISELED_PACKED_ICE, BlockBehaviour.Properties.ofFullCopy(PACKED_ICE_BRICKS));
    public static final Block SUNFLOWER = register(BlockItemIds.SUNFLOWER, TallFlowerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block LILAC = register(BlockItemIds.LILAC, TallFlowerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block ROSE_BUSH = register(BlockItemIds.ROSE_BUSH, TallFlowerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block PEONY = register(BlockItemIds.PEONY, TallFlowerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block TALL_GRASS = register(BlockItemIds.TALL_GRASS, DoublePlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable().noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block LARGE_FERN = register(BlockItemIds.LARGE_FERN, DoublePlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable().noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final ColorCollection<Block> BANNER = ColorCollection.registerBlocks(BlockItemIds.BANNER, Blocks::register, BannerBlock::new, dyeColor -> {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(1.0f).sound(BlockSoundSets.WOOD).ignitedByLava();
    });
    public static final ColorCollection<Block> WALL_BANNER = ColorCollection.registerBlocks(BlockIds.WALL_BANNER, Blocks::register, WallBannerBlock::new, color -> {
        return wallVariant(BANNER.pick(color), true);
    });
    public static final Block RED_SANDSTONE = register(BlockItemIds.RED_SANDSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));
    public static final Block CHISELED_RED_SANDSTONE = register(BlockItemIds.CHISELED_RED_SANDSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));
    public static final Block CUT_RED_SANDSTONE = register(BlockItemIds.CUT_RED_SANDSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));
    public static final Block RED_SANDSTONE_STAIRS = registerLegacyStair(BlockItemIds.RED_SANDSTONE_STAIRS, RED_SANDSTONE);
    public static final Block OAK_SLAB = registerSlab(BlockItemIds.OAK_SLAB, OAK_PLANKS);
    public static final Block SPRUCE_SLAB = registerSlab(BlockItemIds.SPRUCE_SLAB, SPRUCE_PLANKS);
    public static final Block BIRCH_SLAB = registerSlab(BlockItemIds.BIRCH_SLAB, BIRCH_PLANKS);
    public static final Block JUNGLE_SLAB = registerSlab(BlockItemIds.JUNGLE_SLAB, JUNGLE_PLANKS);
    public static final Block ACACIA_SLAB = registerSlab(BlockItemIds.ACACIA_SLAB, ACACIA_PLANKS);
    public static final Block CHERRY_SLAB = registerSlab(BlockItemIds.CHERRY_SLAB, CHERRY_PLANKS);
    public static final Block DARK_OAK_SLAB = registerSlab(BlockItemIds.DARK_OAK_SLAB, DARK_OAK_PLANKS);
    public static final Block PALE_OAK_SLAB = registerSlab(BlockItemIds.PALE_OAK_SLAB, PALE_OAK_PLANKS);
    public static final Block MANGROVE_SLAB = registerSlab(BlockItemIds.MANGROVE_SLAB, MANGROVE_PLANKS);
    public static final Block POPLAR_SLAB = registerSlab(BlockItemIds.POPLAR_SLAB, POPLAR_PLANKS);
    public static final Block BAMBOO_SLAB = registerSlab(BlockItemIds.BAMBOO_SLAB, BAMBOO_PLANKS);
    public static final Block BAMBOO_MOSAIC_SLAB = registerSlab(BlockItemIds.BAMBOO_MOSAIC_SLAB, BAMBOO_MOSAIC);
    public static final Block STONE_SLAB = registerSlab(BlockItemIds.STONE_SLAB, STONE, 2.0f);
    public static final Block SANDSTONE_SLAB = registerSlab(BlockItemIds.SANDSTONE_SLAB, SANDSTONE, 2.0f, 6.0f);
    public static final Block CUT_SANDSTONE_SLAB = registerSlab(BlockItemIds.CUT_SANDSTONE_SLAB, CUT_SANDSTONE, 2.0f, 6.0f);
    public static final Block PETRIFIED_OAK_SLAB = register(BlockItemIds.PETRIFIED_OAK_SLAB, SlabBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f));
    public static final Block COBBLESTONE_SLAB = registerSlab(BlockItemIds.COBBLESTONE_SLAB, COBBLESTONE);
    public static final Block BRICK_SLAB = registerSlab(BlockItemIds.BRICK_SLAB, BRICKS);
    public static final Block STONE_BRICK_SLAB = registerSlab(BlockItemIds.STONE_BRICK_SLAB, STONE_BRICKS, 2.0f);
    public static final Block MUD_BRICK_SLAB = registerSlab(BlockItemIds.MUD_BRICK_SLAB, MUD_BRICKS);
    public static final Block NETHER_BRICK_SLAB = registerSlab(BlockItemIds.NETHER_BRICK_SLAB, NETHER_BRICKS);
    public static final Block QUARTZ_SLAB = registerSlab(BlockItemIds.QUARTZ_SLAB, QUARTZ_BLOCK, 2.0f);
    public static final Block RED_SANDSTONE_SLAB = registerSlab(BlockItemIds.RED_SANDSTONE_SLAB, RED_SANDSTONE, 2.0f);
    public static final Block CUT_RED_SANDSTONE_SLAB = registerSlab(BlockItemIds.CUT_RED_SANDSTONE_SLAB, CUT_RED_SANDSTONE, 2.0f);
    public static final Block SMOOTH_STONE = register(BlockItemIds.SMOOTH_STONE, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f));
    public static final Block SMOOTH_STONE_SLAB = registerSlab(BlockItemIds.SMOOTH_STONE_SLAB, SMOOTH_STONE);
    public static final Block SMOOTH_SANDSTONE = register(BlockItemIds.SMOOTH_SANDSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f));
    public static final Block SMOOTH_QUARTZ = register(BlockItemIds.SMOOTH_QUARTZ, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f));
    public static final Block SMOOTH_RED_SANDSTONE = register(BlockItemIds.SMOOTH_RED_SANDSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f));
    public static final Block SPRUCE_FENCE_GATE = register(BlockItemIds.SPRUCE_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.SPRUCE, p);
    }, BlockBehaviour.Properties.of().mapColor(SPRUCE_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block BIRCH_FENCE_GATE = register(BlockItemIds.BIRCH_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.BIRCH, p);
    }, BlockBehaviour.Properties.of().mapColor(BIRCH_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block JUNGLE_FENCE_GATE = register(BlockItemIds.JUNGLE_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.JUNGLE, p);
    }, BlockBehaviour.Properties.of().mapColor(JUNGLE_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block ACACIA_FENCE_GATE = register(BlockItemIds.ACACIA_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.ACACIA, p);
    }, BlockBehaviour.Properties.of().mapColor(ACACIA_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block CHERRY_FENCE_GATE = register(BlockItemIds.CHERRY_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.CHERRY, p);
    }, BlockBehaviour.Properties.of().mapColor(CHERRY_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block DARK_OAK_FENCE_GATE = register(BlockItemIds.DARK_OAK_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.DARK_OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(DARK_OAK_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block PALE_OAK_FENCE_GATE = register(BlockItemIds.PALE_OAK_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.PALE_OAK, p);
    }, BlockBehaviour.Properties.of().mapColor(PALE_OAK_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block MANGROVE_FENCE_GATE = register(BlockItemIds.MANGROVE_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.MANGROVE, p);
    }, BlockBehaviour.Properties.of().mapColor(MANGROVE_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block POPLAR_FENCE_GATE = register(BlockItemIds.POPLAR_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.POPLAR, p);
    }, BlockBehaviour.Properties.of().mapColor(POPLAR_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block BAMBOO_FENCE_GATE = register(BlockItemIds.BAMBOO_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.BAMBOO, p);
    }, BlockBehaviour.Properties.of().mapColor(BAMBOO_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava());
    public static final Block SPRUCE_FENCE = register(BlockItemIds.SPRUCE_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(SPRUCE_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava().sound(BlockSoundSets.WOOD));
    public static final Block BIRCH_FENCE = register(BlockItemIds.BIRCH_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(BIRCH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava().sound(BlockSoundSets.WOOD));
    public static final Block JUNGLE_FENCE = register(BlockItemIds.JUNGLE_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(JUNGLE_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava().sound(BlockSoundSets.WOOD));
    public static final Block ACACIA_FENCE = register(BlockItemIds.ACACIA_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(ACACIA_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava().sound(BlockSoundSets.WOOD));
    public static final Block CHERRY_FENCE = register(BlockItemIds.CHERRY_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(CHERRY_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava().sound(BlockSoundSets.CHERRY_WOOD));
    public static final Block DARK_OAK_FENCE = register(BlockItemIds.DARK_OAK_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(DARK_OAK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava().sound(BlockSoundSets.WOOD));
    public static final Block PALE_OAK_FENCE = register(BlockItemIds.PALE_OAK_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(PALE_OAK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava().sound(BlockSoundSets.WOOD));
    public static final Block MANGROVE_FENCE = register(BlockItemIds.MANGROVE_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(MANGROVE_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava().sound(BlockSoundSets.WOOD));
    public static final Block POPLAR_FENCE = register(BlockItemIds.POPLAR_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(POPLAR_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).ignitedByLava().sound(BlockSoundSets.WOOD));
    public static final Block BAMBOO_FENCE = register(BlockItemIds.BAMBOO_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(BAMBOO_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.BAMBOO_WOOD).ignitedByLava());
    public static final Block SPRUCE_DOOR = register(BlockItemIds.SPRUCE_DOOR, p -> {
        return new DoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(SPRUCE_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block BIRCH_DOOR = register(BlockItemIds.BIRCH_DOOR, p -> {
        return new DoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(BIRCH_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block JUNGLE_DOOR = register(BlockItemIds.JUNGLE_DOOR, p -> {
        return new DoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(JUNGLE_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block ACACIA_DOOR = register(BlockItemIds.ACACIA_DOOR, p -> {
        return new DoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(ACACIA_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block CHERRY_DOOR = register(BlockItemIds.CHERRY_DOOR, p -> {
        return new DoorBlock(BlockSetType.CHERRY, p);
    }, BlockBehaviour.Properties.of().mapColor(CHERRY_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block DARK_OAK_DOOR = register(BlockItemIds.DARK_OAK_DOOR, p -> {
        return new DoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(DARK_OAK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block PALE_OAK_DOOR = register(BlockItemIds.PALE_OAK_DOOR, p -> {
        return new DoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(PALE_OAK_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block MANGROVE_DOOR = register(BlockItemIds.MANGROVE_DOOR, p -> {
        return new DoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(MANGROVE_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block POPLAR_DOOR = register(BlockItemIds.POPLAR_DOOR, p -> {
        return new DoorBlock(BlockSetType.DEFAULT_WOOD, p);
    }, BlockBehaviour.Properties.of().mapColor(POPLAR_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block BAMBOO_DOOR = register(BlockItemIds.BAMBOO_DOOR, p -> {
        return new DoorBlock(BlockSetType.BAMBOO, p);
    }, BlockBehaviour.Properties.of().mapColor(BAMBOO_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block END_ROD = register(BlockItemIds.END_ROD, EndRodBlock::new, BlockBehaviour.Properties.of().forceSolidOff().instabreak().lightLevel(state -> {
        return 14;
    }).sound(BlockSoundSets.WOOD).noOcclusion());
    public static final Block CHORUS_PLANT = register(BlockItemIds.CHORUS_PLANT, ChorusPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).forceSolidOff().strength(0.4f).sound(BlockSoundSets.WOOD).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block CHORUS_FLOWER = register(BlockItemIds.CHORUS_FLOWER, p -> {
        return new ChorusFlowerBlock(CHORUS_PLANT, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).forceSolidOff().randomTicks().strength(0.4f).sound(BlockSoundSets.WOOD).noOcclusion().isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never));
    public static final Block PURPUR_BLOCK = register(BlockItemIds.PURPUR_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block PURPUR_SLAB = registerSlab(BlockItemIds.PURPUR_SLAB, PURPUR_BLOCK, 2.0f);
    public static final Block PURPUR_PILLAR = register(BlockItemIds.PURPUR_PILLAR, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block PURPUR_STAIRS = registerLegacyStair(BlockItemIds.PURPUR_STAIRS, PURPUR_BLOCK);
    public static final Block END_STONE_BRICKS = register(BlockItemIds.END_STONE_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 9.0f));
    public static final Block TORCHFLOWER_CROP = register(BlockItemIds.TORCHFLOWER_CROP, TorchflowerCropBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
    public static final Block PITCHER_CROP = register(BlockItemIds.PITCHER_CROP, PitcherCropBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
    public static final Block PITCHER_PLANT = register(BlockItemIds.PITCHER_PLANT, DoublePlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.CROP).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block BEETROOTS = register(BlockItemIds.BEETROOT_CROP, BeetrootBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak().sound(BlockSoundSets.CROP).pushReaction(PushReaction.POPPED));
    public static final Block DIRT_PATH = register(BlockItemIds.DIRT_PATH, p -> {
        return new PathBlock(DIRT, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.65f).sound(BlockSoundSets.GRASS).isSuffocating(Blocks::always));
    public static final Block END_GATEWAY = register(BlockIds.END_GATEWAY, EndGatewayBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).noCollision().lightLevel(state -> {
        return 15;
    }).strength(-1.0f, 3600000.0f).noLootTable().pushReaction(PushReaction.IMMOVEABLE));
    public static final Block REPEATING_COMMAND_BLOCK = register(BlockItemIds.REPEATING_COMMAND_BLOCK, p -> {
        return new CommandBlock(false, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(-1.0f, 3600000.0f).noLootTable());
    public static final Block CHAIN_COMMAND_BLOCK = register(BlockItemIds.CHAIN_COMMAND_BLOCK, p -> {
        return new CommandBlock(true, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).requiresCorrectToolForDrops().strength(-1.0f, 3600000.0f).noLootTable());
    public static final Block FROSTED_ICE = register(BlockIds.FROSTED_ICE, FrostedIceBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).friction(0.98f).strength(0.5f).sound(BlockSoundSets.FROSTED_ICE).noOcclusion().isValidSpawn(state, blockGetter, blockPos, entityType -> {
        return entityType == EntityTypes.POLAR_BEAR;
    }).isRedstoneConductor(Blocks::never));
    public static final Block BRITTLE_ICE = register(BlockIds.BRITTLE_ICE, BrittleIceBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).friction(0.98f).strength(0.5f).sound(BlockSoundSets.BRITTLE_ICE).noOcclusion().instrument(NoteBlockInstrument.CHIME).isValidSpawn(state, blockGetter, blockPos, entityType -> {
        return entityType == EntityTypes.POLAR_BEAR;
    }).isRedstoneConductor(Blocks::never).pushReaction(PushReaction.POPPED));
    public static final Block MAGMA_BLOCK = register(BlockItemIds.MAGMA_BLOCK, MagmaBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().lightLevel(state -> {
        return 3;
    }).strength(0.5f).isValidSpawn(state2, blockGetter, blockPos, entityType -> {
        return entityType.fireImmune();
    }).postProcess(Blocks::postProcessAbove).emissiveRendering(blockState -> {
        return true;
    }));
    public static final Block NETHER_WART_BLOCK = register(BlockItemIds.NETHER_WART_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.0f).sound(BlockSoundSets.WART_BLOCK));
    public static final Block RED_NETHER_BRICKS = register(BlockItemIds.RED_NETHER_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final Block BONE_BLOCK = register(BlockItemIds.BONE_BLOCK, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.XYLOPHONE).requiresCorrectToolForDrops().strength(2.0f).sound(BlockSoundSets.BONE_BLOCK));
    public static final Block STRUCTURE_VOID = register(BlockItemIds.STRUCTURE_VOID, StructureVoidBlock::new, BlockBehaviour.Properties.of().replaceable().noCollision().noLootTable().noTerrainParticles().pushReaction(PushReaction.POPPED));
    public static final Block OBSERVER = register(BlockItemIds.OBSERVER, ObserverBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(3.0f).requiresCorrectToolForDrops().isRedstoneConductor(Blocks::never));
    public static final Block SHULKER_BOX = register(BlockItemIds.SHULKER_BOX, p -> {
        return new ShulkerBoxBlock(null, p);
    }, shulkerBoxProperties(MapColor.COLOR_PURPLE));
    public static final ColorCollection<Block> DYED_SHULKER_BOX = ColorCollection.registerBlocks(BlockItemIds.DYED_SHULKER_BOX, Blocks::register, ShulkerBoxBlock::new, color -> {
        return shulkerBoxProperties(color == DyeColor.PURPLE ? MapColor.TERRACOTTA_PURPLE : MapColor.DYE_TO_DEFAULT_COLOR.pick(color));
    });
    public static final ColorCollection<Block> GLAZED_TERRACOTTA = ColorCollection.registerBlocks(BlockItemIds.GLAZED_TERRACOTTA, Blocks::register, dyeColor, p -> {
        return new GlazedTerracottaBlock(p);
    }, color -> {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.4f).pushReaction(PushReaction.PUSH);
    });
    public static final ColorCollection<Block> CONCRETE = ColorCollection.registerBlocks(BlockItemIds.CONCRETE, Blocks::register, dyeColor, p -> {
        return new Block(p);
    }, color -> {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color)).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.8f);
    });
    public static final ColorCollection<Block> CONCRETE_STAIRS = ColorCollection.zipMap(ColorCollection.VALUES, BlockItemIds.CONCRETE_STAIRS, color, id -> {
        return registerStair(id, CONCRETE.pick(color));
    });
    public static final ColorCollection<Block> CONCRETE_SLAB = ColorCollection.zipMap(ColorCollection.VALUES, BlockItemIds.CONCRETE_SLAB, color, id -> {
        return registerSlab(id, CONCRETE.pick(color));
    });
    public static final ColorCollection<Block> CONCRETE_POWDER = ColorCollection.registerBlocks(BlockItemIds.CONCRETE_POWDER, Blocks::register, color, p -> {
        return new ConcretePowderBlock(CONCRETE.pick(color), p);
    }, color2 -> {
        return BlockBehaviour.Properties.of().mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(color2)).instrument(NoteBlockInstrument.SNARE).strength(0.5f).sound(BlockSoundSets.SAND);
    });
    public static final Block KELP = register(BlockItemIds.KELP, KelpBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollision().randomTicks().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block KELP_PLANT = register(BlockIds.KELP_PLANT, KelpPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block DRIED_KELP_BLOCK = register(BlockItemIds.DRIED_KELP_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5f, 2.5f).sound(BlockSoundSets.GRASS));
    public static final Block TURTLE_EGG = register(BlockItemIds.TURTLE_EGG, TurtleEggBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).forceSolidOn().strength(0.5f).sound(BlockSoundSets.METAL).randomTicks().noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block SNIFFER_EGG = register(BlockItemIds.SNIFFER_EGG, SnifferEggBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5f).sound(BlockSoundSets.METAL).noOcclusion());
    public static final Block DRIED_GHAST = register(BlockItemIds.DRIED_GHAST, DriedGhastBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instabreak().sound(BlockSoundSets.DRIED_GHAST).noOcclusion().randomTicks());
    public static final Block DEAD_TUBE_CORAL_BLOCK = register(BlockItemIds.DEAD_TUBE_CORAL_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block DEAD_BRAIN_CORAL_BLOCK = register(BlockItemIds.DEAD_BRAIN_CORAL_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block DEAD_BUBBLE_CORAL_BLOCK = register(BlockItemIds.DEAD_BUBBLE_CORAL_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block DEAD_FIRE_CORAL_BLOCK = register(BlockItemIds.DEAD_FIRE_CORAL_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block DEAD_HORN_CORAL_BLOCK = register(BlockItemIds.DEAD_HORN_CORAL_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block TUBE_CORAL_BLOCK = register(BlockItemIds.TUBE_CORAL_BLOCK, p -> {
        return new CoralBlock(DEAD_TUBE_CORAL_BLOCK, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(BlockSoundSets.CORAL_BLOCK));
    public static final Block BRAIN_CORAL_BLOCK = register(BlockItemIds.BRAIN_CORAL_BLOCK, p -> {
        return new CoralBlock(DEAD_BRAIN_CORAL_BLOCK, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(BlockSoundSets.CORAL_BLOCK));
    public static final Block BUBBLE_CORAL_BLOCK = register(BlockItemIds.BUBBLE_CORAL_BLOCK, p -> {
        return new CoralBlock(DEAD_BUBBLE_CORAL_BLOCK, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(BlockSoundSets.CORAL_BLOCK));
    public static final Block FIRE_CORAL_BLOCK = register(BlockItemIds.FIRE_CORAL_BLOCK, p -> {
        return new CoralBlock(DEAD_FIRE_CORAL_BLOCK, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(BlockSoundSets.CORAL_BLOCK));
    public static final Block HORN_CORAL_BLOCK = register(BlockItemIds.HORN_CORAL_BLOCK, p -> {
        return new CoralBlock(DEAD_HORN_CORAL_BLOCK, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(BlockSoundSets.CORAL_BLOCK));
    public static final Block DEAD_TUBE_CORAL = register(BlockItemIds.DEAD_TUBE_CORAL, BaseCoralPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block DEAD_BRAIN_CORAL = register(BlockItemIds.DEAD_BRAIN_CORAL, BaseCoralPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block DEAD_BUBBLE_CORAL = register(BlockItemIds.DEAD_BUBBLE_CORAL, BaseCoralPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block DEAD_FIRE_CORAL = register(BlockItemIds.DEAD_FIRE_CORAL, BaseCoralPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block DEAD_HORN_CORAL = register(BlockItemIds.DEAD_HORN_CORAL, BaseCoralPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block TUBE_CORAL = register(BlockItemIds.TUBE_CORAL, p -> {
        return new CoralPlantBlock(DEAD_TUBE_CORAL, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block BRAIN_CORAL = register(BlockItemIds.BRAIN_CORAL, p -> {
        return new CoralPlantBlock(DEAD_BRAIN_CORAL, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block BUBBLE_CORAL = register(BlockItemIds.BUBBLE_CORAL, p -> {
        return new CoralPlantBlock(DEAD_BUBBLE_CORAL, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block FIRE_CORAL = register(BlockItemIds.FIRE_CORAL, p -> {
        return new CoralPlantBlock(DEAD_FIRE_CORAL, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block HORN_CORAL = register(BlockItemIds.HORN_CORAL, p -> {
        return new CoralPlantBlock(DEAD_HORN_CORAL, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block DEAD_TUBE_CORAL_FAN = register(BlockItemIds.DEAD_TUBE_CORAL_FAN, BaseCoralFanBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block DEAD_BRAIN_CORAL_FAN = register(BlockItemIds.DEAD_BRAIN_CORAL_FAN, BaseCoralFanBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block DEAD_BUBBLE_CORAL_FAN = register(BlockItemIds.DEAD_BUBBLE_CORAL_FAN, BaseCoralFanBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block DEAD_FIRE_CORAL_FAN = register(BlockItemIds.DEAD_FIRE_CORAL_FAN, BaseCoralFanBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block DEAD_HORN_CORAL_FAN = register(BlockItemIds.DEAD_HORN_CORAL_FAN, BaseCoralFanBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().noCollision().instabreak());
    public static final Block TUBE_CORAL_FAN = register(BlockItemIds.TUBE_CORAL_FAN, p -> {
        return new CoralFanBlock(DEAD_TUBE_CORAL_FAN, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block BRAIN_CORAL_FAN = register(BlockItemIds.BRAIN_CORAL_FAN, p -> {
        return new CoralFanBlock(DEAD_BRAIN_CORAL_FAN, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block BUBBLE_CORAL_FAN = register(BlockItemIds.BUBBLE_CORAL_FAN, p -> {
        return new CoralFanBlock(DEAD_BUBBLE_CORAL_FAN, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block FIRE_CORAL_FAN = register(BlockItemIds.FIRE_CORAL_FAN, p -> {
        return new CoralFanBlock(DEAD_FIRE_CORAL_FAN, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block HORN_CORAL_FAN = register(BlockItemIds.HORN_CORAL_FAN, p -> {
        return new CoralFanBlock(DEAD_HORN_CORAL_FAN, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).pushReaction(PushReaction.POPPED));
    public static final Block DEAD_TUBE_CORAL_WALL_FAN = register(BlockIds.DEAD_TUBE_CORAL_WALL_FAN, BaseCoralWallFanBlock::new, wallVariant(DEAD_TUBE_CORAL_FAN, false));
    public static final Block DEAD_BRAIN_CORAL_WALL_FAN = register(BlockIds.DEAD_BRAIN_CORAL_WALL_FAN, BaseCoralWallFanBlock::new, wallVariant(DEAD_BRAIN_CORAL_FAN, false));
    public static final Block DEAD_BUBBLE_CORAL_WALL_FAN = register(BlockIds.DEAD_BUBBLE_CORAL_WALL_FAN, BaseCoralWallFanBlock::new, wallVariant(DEAD_BUBBLE_CORAL_FAN, false));
    public static final Block DEAD_FIRE_CORAL_WALL_FAN = register(BlockIds.DEAD_FIRE_CORAL_WALL_FAN, BaseCoralWallFanBlock::new, wallVariant(DEAD_FIRE_CORAL_FAN, false));
    public static final Block DEAD_HORN_CORAL_WALL_FAN = register(BlockIds.DEAD_HORN_CORAL_WALL_FAN, BaseCoralWallFanBlock::new, wallVariant(DEAD_HORN_CORAL_FAN, false));
    public static final Block TUBE_CORAL_WALL_FAN = register(BlockIds.TUBE_CORAL_WALL_FAN, p -> {
        return new CoralWallFanBlock(DEAD_TUBE_CORAL_WALL_FAN, p);
    }, wallVariant(TUBE_CORAL_FAN, false));
    public static final Block BRAIN_CORAL_WALL_FAN = register(BlockIds.BRAIN_CORAL_WALL_FAN, p -> {
        return new CoralWallFanBlock(DEAD_BRAIN_CORAL_WALL_FAN, p);
    }, wallVariant(BRAIN_CORAL_FAN, false));
    public static final Block BUBBLE_CORAL_WALL_FAN = register(BlockIds.BUBBLE_CORAL_WALL_FAN, p -> {
        return new CoralWallFanBlock(DEAD_BUBBLE_CORAL_WALL_FAN, p);
    }, wallVariant(BUBBLE_CORAL_FAN, false));
    public static final Block FIRE_CORAL_WALL_FAN = register(BlockIds.FIRE_CORAL_WALL_FAN, p -> {
        return new CoralWallFanBlock(DEAD_FIRE_CORAL_WALL_FAN, p);
    }, wallVariant(FIRE_CORAL_FAN, false));
    public static final Block HORN_CORAL_WALL_FAN = register(BlockIds.HORN_CORAL_WALL_FAN, p -> {
        return new CoralWallFanBlock(DEAD_HORN_CORAL_WALL_FAN, p);
    }, wallVariant(HORN_CORAL_FAN, false));
    public static final Block SEA_PICKLE = register(BlockItemIds.SEA_PICKLE, SeaPickleBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).lightLevel(state -> {
        if (SeaPickleBlock.isDead(state)) {
            return 0;
        }
        return 3 + (3 * ((Integer) state.getValue(SeaPickleBlock.PICKLES)).intValue());
    }).sound(BlockSoundSets.SLIME_BLOCK).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block BLUE_ICE = register(BlockItemIds.BLUE_ICE, HalfTransparentBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(2.8f).friction(0.989f).sound(BlockSoundSets.BLUE_ICE));
    public static final Block CONDUIT = register(BlockItemIds.CONDUIT, ConduitBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).forceSolidOn().instrument(NoteBlockInstrument.HAT).strength(3.0f).lightLevel(state -> {
        return 15;
    }).noOcclusion());
    public static final Block BAMBOO_SAPLING = register(BlockIds.BAMBOO_SAPLING, BambooSaplingBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).forceSolidOn().randomTicks().instabreak().noCollision().strength(1.0f).sound(BlockSoundSets.BAMBOO_SAPLING).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block BAMBOO = register(BlockItemIds.BAMBOO, BambooStalkBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).forceSolidOn().randomTicks().instabreak().strength(1.0f).sound(BlockSoundSets.BAMBOO).noOcclusion().dynamicShape().offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never));
    public static final Block POTTED_BAMBOO = register(BlockIds.POTTED_BAMBOO, p -> {
        return new FlowerPotBlock(BAMBOO, p);
    }, flowerPotProperties());
    public static final Block VOID_AIR = register(BlockIds.VOID_AIR, AirBlock::new, BlockBehaviour.Properties.of().replaceable().noCollision().noLootTable().air());
    public static final Block CAVE_AIR = register(BlockIds.CAVE_AIR, AirBlock::new, BlockBehaviour.Properties.of().replaceable().noCollision().noLootTable().air());
    public static final Block BUBBLE_COLUMN = register(BlockIds.BUBBLE_COLUMN, BubbleColumnBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollision().noLootTable().pushReaction(PushReaction.POPPED).liquid().noSound());
    public static final Block POLISHED_GRANITE_STAIRS = registerLegacyStair(BlockItemIds.POLISHED_GRANITE_STAIRS, POLISHED_GRANITE);
    public static final Block SMOOTH_RED_SANDSTONE_STAIRS = registerLegacyStair(BlockItemIds.SMOOTH_RED_SANDSTONE_STAIRS, SMOOTH_RED_SANDSTONE);
    public static final Block MOSSY_STONE_BRICK_STAIRS = registerLegacyStair(BlockItemIds.MOSSY_STONE_BRICK_STAIRS, MOSSY_STONE_BRICKS);
    public static final Block POLISHED_DIORITE_STAIRS = registerLegacyStair(BlockItemIds.POLISHED_DIORITE_STAIRS, POLISHED_DIORITE);
    public static final Block MOSSY_COBBLESTONE_STAIRS = registerLegacyStair(BlockItemIds.MOSSY_COBBLESTONE_STAIRS, MOSSY_COBBLESTONE);
    public static final Block END_STONE_BRICK_STAIRS = registerLegacyStair(BlockItemIds.END_STONE_BRICK_STAIRS, END_STONE_BRICKS);
    public static final Block STONE_STAIRS = registerLegacyStair(BlockItemIds.STONE_STAIRS, STONE);
    public static final Block SMOOTH_SANDSTONE_STAIRS = registerLegacyStair(BlockItemIds.SMOOTH_SANDSTONE_STAIRS, SMOOTH_SANDSTONE);
    public static final Block SMOOTH_QUARTZ_STAIRS = registerLegacyStair(BlockItemIds.SMOOTH_QUARTZ_STAIRS, SMOOTH_QUARTZ);
    public static final Block GRANITE_STAIRS = registerLegacyStair(BlockItemIds.GRANITE_STAIRS, GRANITE);
    public static final Block ANDESITE_STAIRS = registerLegacyStair(BlockItemIds.ANDESITE_STAIRS, ANDESITE);
    public static final Block RED_NETHER_BRICK_STAIRS = registerLegacyStair(BlockItemIds.RED_NETHER_BRICK_STAIRS, RED_NETHER_BRICKS);
    public static final Block POLISHED_ANDESITE_STAIRS = registerLegacyStair(BlockItemIds.POLISHED_ANDESITE_STAIRS, POLISHED_ANDESITE);
    public static final Block DIORITE_STAIRS = registerLegacyStair(BlockItemIds.DIORITE_STAIRS, DIORITE);
    public static final Block POLISHED_GRANITE_SLAB = registerSlab(BlockItemIds.POLISHED_GRANITE_SLAB, POLISHED_GRANITE);
    public static final Block SMOOTH_RED_SANDSTONE_SLAB = registerSlab(BlockItemIds.SMOOTH_RED_SANDSTONE_SLAB, SMOOTH_RED_SANDSTONE);
    public static final Block MOSSY_STONE_BRICK_SLAB = registerSlab(BlockItemIds.MOSSY_STONE_BRICK_SLAB, MOSSY_STONE_BRICKS);
    public static final Block POLISHED_DIORITE_SLAB = registerSlab(BlockItemIds.POLISHED_DIORITE_SLAB, POLISHED_DIORITE);
    public static final Block MOSSY_COBBLESTONE_SLAB = registerSlab(BlockItemIds.MOSSY_COBBLESTONE_SLAB, MOSSY_COBBLESTONE);
    public static final Block END_STONE_BRICK_SLAB = registerSlab(BlockItemIds.END_STONE_BRICK_SLAB, END_STONE_BRICKS);
    public static final Block SMOOTH_SANDSTONE_SLAB = registerSlab(BlockItemIds.SMOOTH_SANDSTONE_SLAB, SMOOTH_SANDSTONE);
    public static final Block SMOOTH_QUARTZ_SLAB = registerSlab(BlockItemIds.SMOOTH_QUARTZ_SLAB, SMOOTH_QUARTZ);
    public static final Block GRANITE_SLAB = registerSlab(BlockItemIds.GRANITE_SLAB, GRANITE);
    public static final Block ANDESITE_SLAB = registerSlab(BlockItemIds.ANDESITE_SLAB, ANDESITE);
    public static final Block RED_NETHER_BRICK_SLAB = registerSlab(BlockItemIds.RED_NETHER_BRICK_SLAB, RED_NETHER_BRICKS);
    public static final Block POLISHED_ANDESITE_SLAB = registerSlab(BlockItemIds.POLISHED_ANDESITE_SLAB, POLISHED_ANDESITE);
    public static final Block DIORITE_SLAB = registerSlab(BlockItemIds.DIORITE_SLAB, DIORITE);
    public static final Block BRICK_WALL = registerWall(BlockItemIds.BRICK_WALL, BRICKS);
    public static final Block PRISMARINE_WALL = registerWall(BlockItemIds.PRISMARINE_WALL, PRISMARINE);
    public static final Block RED_SANDSTONE_WALL = registerWall(BlockItemIds.RED_SANDSTONE_WALL, RED_SANDSTONE);
    public static final Block MOSSY_STONE_BRICK_WALL = registerWall(BlockItemIds.MOSSY_STONE_BRICK_WALL, MOSSY_STONE_BRICKS);
    public static final Block GRANITE_WALL = registerWall(BlockItemIds.GRANITE_WALL, GRANITE);
    public static final Block STONE_BRICK_WALL = registerWall(BlockItemIds.STONE_BRICK_WALL, STONE_BRICKS);
    public static final Block MUD_BRICK_WALL = registerWall(BlockItemIds.MUD_BRICK_WALL, MUD_BRICKS);
    public static final Block NETHER_BRICK_WALL = registerWall(BlockItemIds.NETHER_BRICK_WALL, NETHER_BRICKS);
    public static final Block ANDESITE_WALL = registerWall(BlockItemIds.ANDESITE_WALL, ANDESITE);
    public static final Block RED_NETHER_BRICK_WALL = registerWall(BlockItemIds.RED_NETHER_BRICK_WALL, RED_NETHER_BRICKS);
    public static final Block SANDSTONE_WALL = registerWall(BlockItemIds.SANDSTONE_WALL, SANDSTONE);
    public static final Block END_STONE_BRICK_WALL = registerWall(BlockItemIds.END_STONE_BRICK_WALL, END_STONE_BRICKS);
    public static final Block DIORITE_WALL = registerWall(BlockItemIds.DIORITE_WALL, DIORITE);
    public static final Block SCAFFOLDING = register(BlockItemIds.SCAFFOLDING, ScaffoldingBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).noCollision().sound(BlockSoundSets.SCAFFOLDING).dynamicShape().isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never));
    public static final Block LOOM = register(BlockItemIds.LOOM, LoomBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block BARREL = register(BlockItemIds.BARREL, BarrelBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block SMOKER = register(BlockItemIds.SMOKER, SmokerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5f).lightLevel(litBlockEmission(13)));
    public static final Block BLAST_FURNACE = register(BlockItemIds.BLAST_FURNACE, BlastFurnaceBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5f).lightLevel(litBlockEmission(13)));
    public static final Block CARTOGRAPHY_TABLE = register(BlockItemIds.CARTOGRAPHY_TABLE, CartographyTableBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block FLETCHING_TABLE = register(BlockItemIds.FLETCHING_TABLE, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block GRINDSTONE = register(BlockItemIds.GRINDSTONE, GrindstoneBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2.0f, 6.0f).sound(BlockSoundSets.STONE).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block LECTERN = register(BlockItemIds.LECTERN, LecternBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block SMITHING_TABLE = register(BlockItemIds.SMITHING_TABLE, SmithingTableBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block STONECUTTER = register(BlockItemIds.STONECUTTER, StonecutterBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.5f).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS));
    public static final Block BELL = register(BlockItemIds.BELL, BellBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).forceSolidOn().strength(5.0f).sound(BlockSoundSets.ANVIL).pushReaction(PushReaction.POPPED));
    public static final Block LANTERN = register(BlockItemIds.LANTERN, LanternBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).forceSolidOn().strength(3.5f).sound(BlockSoundSets.LANTERN).lightLevel(state -> {
        return 15;
    }).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block SOUL_LANTERN = register(BlockItemIds.SOUL_LANTERN, LanternBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).forceSolidOn().strength(3.5f).sound(BlockSoundSets.LANTERN).lightLevel(state -> {
        return 10;
    }).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final WeatheringCopperCollection<Block> COPPER_LANTERN = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_LANTERN, Blocks::register, s, p -> {
        return new LanternBlock(p);
    }, WeatheringLanternBlock::new, p2 -> {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).forceSolidOn().strength(3.5f).sound(BlockSoundSets.LANTERN).lightLevel(state -> {
            return 15;
        }).noOcclusion().pushReaction(PushReaction.POPPED);
    });
    public static final Block CAMPFIRE = register(BlockItemIds.CAMPFIRE, p -> {
        return new CampfireBlock(true, 1, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).lightLevel(litBlockEmission(15)).noOcclusion().ignitedByLava());
    public static final Block SOUL_CAMPFIRE = register(BlockItemIds.SOUL_CAMPFIRE, p -> {
        return new CampfireBlock(false, 2, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.WOOD).lightLevel(litBlockEmission(10)).noOcclusion().ignitedByLava());
    public static final Block SWEET_BERRY_BUSH = register(BlockItemIds.SWEET_BERRY_CROP, SweetBerryBushBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).randomTicks().noCollision().sound(BlockSoundSets.SWEET_BERRY_BUSH).pushReaction(PushReaction.POPPED));
    public static final Block WARPED_STEM = register(BlockItemIds.WARPED_STEM, RotatedPillarBlock::new, netherStemProperties(MapColor.WARPED_STEM));
    public static final Block STRIPPED_WARPED_STEM = register(BlockItemIds.STRIPPED_WARPED_STEM, RotatedPillarBlock::new, netherStemProperties(MapColor.WARPED_STEM));
    public static final Block WARPED_HYPHAE = register(BlockItemIds.WARPED_HYPHAE, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_HYPHAE).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.STEM));
    public static final Block STRIPPED_WARPED_HYPHAE = register(BlockItemIds.STRIPPED_WARPED_HYPHAE, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_HYPHAE).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.STEM));
    public static final Block WARPED_NYLIUM = register(BlockItemIds.WARPED_NYLIUM, NyliumBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_NYLIUM).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.4f).sound(BlockSoundSets.NYLIUM).randomTicks());
    public static final Block WARPED_FUNGUS = register(BlockItemIds.WARPED_FUNGUS, p -> {
        return new NetherFungusBlock(TreeFeatures.WARPED_FUNGUS_PLANTED, WARPED_NYLIUM, BlockTags.SUPPORTS_WARPED_FUNGUS, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).instabreak().noCollision().sound(BlockSoundSets.FUNGUS).pushReaction(PushReaction.POPPED));
    public static final Block WARPED_WART_BLOCK = register(BlockItemIds.WARPED_WART_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_WART_BLOCK).strength(1.0f).sound(BlockSoundSets.WART_BLOCK));
    public static final Block WARPED_ROOTS = register(BlockItemIds.WARPED_ROOTS, p -> {
        return new NetherRootsBlock(BlockTags.SUPPORTS_WARPED_ROOTS, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).replaceable().noCollision().instabreak().sound(BlockSoundSets.ROOTS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block NETHER_SPROUTS = register(BlockItemIds.NETHER_SPROUTS, NetherSproutsBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).replaceable().noCollision().instabreak().sound(BlockSoundSets.NETHER_SPROUTS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block CRIMSON_STEM = register(BlockItemIds.CRIMSON_STEM, RotatedPillarBlock::new, netherStemProperties(MapColor.CRIMSON_STEM));
    public static final Block STRIPPED_CRIMSON_STEM = register(BlockItemIds.STRIPPED_CRIMSON_STEM, RotatedPillarBlock::new, netherStemProperties(MapColor.CRIMSON_STEM));
    public static final Block CRIMSON_HYPHAE = register(BlockItemIds.CRIMSON_HYPHAE, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_HYPHAE).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.STEM));
    public static final Block STRIPPED_CRIMSON_HYPHAE = register(BlockItemIds.STRIPPED_CRIMSON_HYPHAE, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_HYPHAE).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.STEM));
    public static final Block CRIMSON_NYLIUM = register(BlockItemIds.CRIMSON_NYLIUM, NyliumBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_NYLIUM).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.4f).sound(BlockSoundSets.NYLIUM).randomTicks());
    public static final Block CRIMSON_FUNGUS = register(BlockItemIds.CRIMSON_FUNGUS, p -> {
        return new NetherFungusBlock(TreeFeatures.CRIMSON_FUNGUS_PLANTED, CRIMSON_NYLIUM, BlockTags.SUPPORTS_CRIMSON_FUNGUS, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instabreak().noCollision().sound(BlockSoundSets.FUNGUS).pushReaction(PushReaction.POPPED));
    public static final Block SHROOMLIGHT = register(BlockItemIds.SHROOMLIGHT, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.0f).sound(BlockSoundSets.SHROOMLIGHT).lightLevel(state -> {
        return 15;
    }));
    public static final Block WEEPING_VINES = register(BlockItemIds.WEEPING_VINES, WeepingVinesBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).randomTicks().noCollision().instabreak().sound(BlockSoundSets.WEEPING_VINES).pushReaction(PushReaction.POPPED));
    public static final Block WEEPING_VINES_PLANT = register(BlockIds.WEEPING_VINES_PLANT, WeepingVinesPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).noCollision().instabreak().sound(BlockSoundSets.WEEPING_VINES).pushReaction(PushReaction.POPPED));
    public static final Block TWISTING_VINES = register(BlockItemIds.TWISTING_VINES, TwistingVinesBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).randomTicks().noCollision().instabreak().sound(BlockSoundSets.WEEPING_VINES).pushReaction(PushReaction.POPPED));
    public static final Block TWISTING_VINES_PLANT = register(BlockIds.TWISTING_VINES_PLANT, TwistingVinesPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).noCollision().instabreak().sound(BlockSoundSets.WEEPING_VINES).pushReaction(PushReaction.POPPED));
    public static final Block CRIMSON_ROOTS = register(BlockItemIds.CRIMSON_ROOTS, p -> {
        return new NetherRootsBlock(BlockTags.SUPPORTS_CRIMSON_ROOTS, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).replaceable().noCollision().instabreak().sound(BlockSoundSets.ROOTS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED));
    public static final Block CRIMSON_PLANKS = register(BlockItemIds.CRIMSON_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.CRIMSON_STEM).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.NETHER_WOOD));
    public static final Block WARPED_PLANKS = register(BlockItemIds.WARPED_PLANKS, BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.NETHER_WOOD));
    public static final Block CRIMSON_SLAB = registerSlab(BlockItemIds.CRIMSON_SLAB, CRIMSON_PLANKS);
    public static final Block WARPED_SLAB = registerSlab(BlockItemIds.WARPED_SLAB, WARPED_PLANKS);
    public static final Block CRIMSON_PRESSURE_PLATE = register(BlockItemIds.CRIMSON_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.CRIMSON, p);
    }, BlockBehaviour.Properties.of().mapColor(CRIMSON_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).pushReaction(PushReaction.POPPED));
    public static final Block WARPED_PRESSURE_PLATE = register(BlockItemIds.WARPED_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.WARPED, p);
    }, BlockBehaviour.Properties.of().mapColor(WARPED_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollision().strength(0.5f).pushReaction(PushReaction.POPPED));
    public static final Block CRIMSON_FENCE = register(BlockItemIds.CRIMSON_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(CRIMSON_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.NETHER_WOOD));
    public static final Block WARPED_FENCE = register(BlockItemIds.WARPED_FENCE, FenceBlock::new, BlockBehaviour.Properties.of().mapColor(WARPED_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f).sound(BlockSoundSets.NETHER_WOOD));
    public static final Block CRIMSON_TRAPDOOR = register(BlockItemIds.CRIMSON_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.CRIMSON, p);
    }, BlockBehaviour.Properties.of().mapColor(CRIMSON_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never));
    public static final Block WARPED_TRAPDOOR = register(BlockItemIds.WARPED_TRAPDOOR, p -> {
        return new TrapDoorBlock(BlockSetType.WARPED, p);
    }, BlockBehaviour.Properties.of().mapColor(WARPED_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().isValidSpawn(Blocks::never));
    public static final Block CRIMSON_FENCE_GATE = register(BlockItemIds.CRIMSON_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.CRIMSON, p);
    }, BlockBehaviour.Properties.of().mapColor(CRIMSON_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f));
    public static final Block WARPED_FENCE_GATE = register(BlockItemIds.WARPED_FENCE_GATE, p -> {
        return new FenceGateBlock(WoodType.WARPED, p);
    }, BlockBehaviour.Properties.of().mapColor(WARPED_PLANKS.defaultMapColor()).forceSolidOn().instrument(NoteBlockInstrument.BASS).strength(2.0f, 3.0f));
    public static final Block CRIMSON_STAIRS = registerLegacyStair(BlockItemIds.CRIMSON_STAIRS, CRIMSON_PLANKS);
    public static final Block WARPED_STAIRS = registerLegacyStair(BlockItemIds.WARPED_STAIRS, WARPED_PLANKS);
    public static final Block CRIMSON_BUTTON = register(BlockItemIds.CRIMSON_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.CRIMSON, 30, p);
    }, buttonProperties());
    public static final Block WARPED_BUTTON = register(BlockItemIds.WARPED_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.WARPED, 30, p);
    }, buttonProperties());
    public static final Block CRIMSON_DOOR = register(BlockItemIds.CRIMSON_DOOR, p -> {
        return new DoorBlock(BlockSetType.CRIMSON, p);
    }, BlockBehaviour.Properties.of().mapColor(CRIMSON_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block WARPED_DOOR = register(BlockItemIds.WARPED_DOOR, p -> {
        return new DoorBlock(BlockSetType.WARPED, p);
    }, BlockBehaviour.Properties.of().mapColor(WARPED_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).strength(3.0f).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block CRIMSON_SIGN = register(BlockItemIds.CRIMSON_SIGN, p -> {
        return new StandingSignBlock(WoodType.CRIMSON, p);
    }, BlockBehaviour.Properties.of().mapColor(CRIMSON_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).forceSolidOn().noCollision().strength(1.0f));
    public static final Block WARPED_SIGN = register(BlockItemIds.WARPED_SIGN, p -> {
        return new StandingSignBlock(WoodType.WARPED, p);
    }, BlockBehaviour.Properties.of().mapColor(WARPED_PLANKS.defaultMapColor()).instrument(NoteBlockInstrument.BASS).forceSolidOn().noCollision().strength(1.0f));
    public static final Block CRIMSON_WALL_SIGN = register(BlockIds.CRIMSON_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.CRIMSON, p);
    }, wallVariant(CRIMSON_SIGN, true));
    public static final Block WARPED_WALL_SIGN = register(BlockIds.WARPED_WALL_SIGN, p -> {
        return new WallSignBlock(WoodType.WARPED, p);
    }, wallVariant(WARPED_SIGN, true));
    public static final Block STRUCTURE_BLOCK = register(BlockItemIds.STRUCTURE_BLOCK, StructureBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).requiresCorrectToolForDrops().strength(-1.0f, 3600000.0f).noLootTable());
    public static final Block JIGSAW = register(BlockItemIds.JIGSAW, JigsawBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).requiresCorrectToolForDrops().strength(-1.0f, 3600000.0f).noLootTable());
    public static final Block TEST_BLOCK = register(BlockItemIds.TEST_BLOCK, TestBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(-1.0f, 3600000.0f).noLootTable());
    public static final Block TEST_INSTANCE_BLOCK = register(BlockItemIds.TEST_INSTANCE_BLOCK, TestInstanceBlock::new, BlockBehaviour.Properties.of().noOcclusion().strength(-1.0f, 3600000.0f).noLootTable());
    public static final Block COMPOSTER = register(BlockItemIds.COMPOSTER, ComposterBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(0.6f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block TARGET = register(BlockItemIds.TARGET, TargetBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.5f).sound(BlockSoundSets.GRASS));
    public static final Block BEE_NEST = register(BlockItemIds.BEE_NEST, BeehiveBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASS).strength(0.3f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block BEEHIVE = register(BlockItemIds.BEEHIVE, BeehiveBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(0.6f).sound(BlockSoundSets.WOOD).ignitedByLava());
    public static final Block HONEY_BLOCK = register(BlockItemIds.HONEY_BLOCK, HoneyBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).speedFactor(0.4f).jumpFactor(0.5f).noOcclusion().sound(BlockSoundSets.HONEY_BLOCK).isValidSpawn(Blocks::never));
    public static final Block HONEYCOMB_BLOCK = register(BlockItemIds.HONEYCOMB_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.6f).sound(BlockSoundSets.CORAL_BLOCK));
    public static final Block NETHERITE_BLOCK = register(BlockItemIds.NETHERITE_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(50.0f, 1200.0f).sound(BlockSoundSets.NETHERITE_BLOCK));
    public static final Block ANCIENT_DEBRIS = register(BlockItemIds.ANCIENT_DEBRIS, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(30.0f, 1200.0f).sound(BlockSoundSets.ANCIENT_DEBRIS));
    public static final Block CRYING_OBSIDIAN = register(BlockItemIds.CRYING_OBSIDIAN, CryingObsidianBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(50.0f, 1200.0f).lightLevel(state -> {
        return 10;
    }).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block RESPAWN_ANCHOR = register(BlockItemIds.RESPAWN_ANCHOR, RespawnAnchorBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(50.0f, 1200.0f).lightLevel(state -> {
        return RespawnAnchorBlock.getScaledChargeLevel(state, 15);
    }).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block POTTED_CRIMSON_FUNGUS = register(BlockIds.POTTED_CRIMSON_FUNGUS, p -> {
        return new FlowerPotBlock(CRIMSON_FUNGUS, p);
    }, flowerPotProperties());
    public static final Block POTTED_WARPED_FUNGUS = register(BlockIds.POTTED_WARPED_FUNGUS, p -> {
        return new FlowerPotBlock(WARPED_FUNGUS, p);
    }, flowerPotProperties());
    public static final Block POTTED_CRIMSON_ROOTS = register(BlockIds.POTTED_CRIMSON_ROOTS, p -> {
        return new FlowerPotBlock(CRIMSON_ROOTS, p);
    }, flowerPotProperties());
    public static final Block POTTED_WARPED_ROOTS = register(BlockIds.POTTED_WARPED_ROOTS, p -> {
        return new FlowerPotBlock(WARPED_ROOTS, p);
    }, flowerPotProperties());
    public static final Block LODESTONE = register(BlockItemIds.LODESTONE, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3.5f).sound(BlockSoundSets.LODESTONE).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block BLACKSTONE = register(BlockItemIds.BLACKSTONE, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block BLACKSTONE_STAIRS = registerLegacyStair(BlockItemIds.BLACKSTONE_STAIRS, BLACKSTONE);
    public static final Block BLACKSTONE_WALL = registerWall(BlockItemIds.BLACKSTONE_WALL, BLACKSTONE);
    public static final Block BLACKSTONE_SLAB = registerSlab(BlockItemIds.BLACKSTONE_SLAB, BLACKSTONE, 2.0f);
    public static final Block POLISHED_BLACKSTONE = register(BlockItemIds.POLISHED_BLACKSTONE, BlockBehaviour.Properties.ofLegacyCopy(BLACKSTONE).strength(2.0f, 6.0f));
    public static final Block POLISHED_BLACKSTONE_BRICKS = register(BlockItemIds.POLISHED_BLACKSTONE_BRICKS, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE).strength(1.5f, 6.0f));
    public static final Block CRACKED_POLISHED_BLACKSTONE_BRICKS = register(BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE_BRICKS));
    public static final Block CHISELED_POLISHED_BLACKSTONE = register(BlockItemIds.CHISELED_POLISHED_BLACKSTONE, BlockBehaviour.Properties.ofLegacyCopy(POLISHED_BLACKSTONE).strength(1.5f, 6.0f));
    public static final Block POLISHED_BLACKSTONE_BRICK_SLAB = registerSlab(BlockItemIds.POLISHED_BLACKSTONE_BRICK_SLAB, POLISHED_BLACKSTONE_BRICKS, 2.0f);
    public static final Block POLISHED_BLACKSTONE_BRICK_STAIRS = registerLegacyStair(BlockItemIds.POLISHED_BLACKSTONE_BRICK_STAIRS, POLISHED_BLACKSTONE_BRICKS);
    public static final Block POLISHED_BLACKSTONE_BRICK_WALL = registerWall(BlockItemIds.POLISHED_BLACKSTONE_BRICK_WALL, POLISHED_BLACKSTONE_BRICKS);
    public static final Block GILDED_BLACKSTONE = register(BlockItemIds.GILDED_BLACKSTONE, BlockBehaviour.Properties.ofLegacyCopy(BLACKSTONE).sound(BlockSoundSets.GILDED_BLACKSTONE));
    public static final Block POLISHED_BLACKSTONE_STAIRS = registerLegacyStair(BlockItemIds.POLISHED_BLACKSTONE_STAIRS, POLISHED_BLACKSTONE);
    public static final Block POLISHED_BLACKSTONE_SLAB = registerSlab(BlockItemIds.POLISHED_BLACKSTONE_SLAB, POLISHED_BLACKSTONE);
    public static final Block POLISHED_BLACKSTONE_PRESSURE_PLATE = register(BlockItemIds.POLISHED_BLACKSTONE_PRESSURE_PLATE, p -> {
        return new PressurePlateBlock(BlockSetType.POLISHED_BLACKSTONE, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).noCollision().strength(0.5f).pushReaction(PushReaction.POPPED));
    public static final Block POLISHED_BLACKSTONE_BUTTON = register(BlockItemIds.POLISHED_BLACKSTONE_BUTTON, p -> {
        return new ButtonBlock(BlockSetType.STONE, 20, p);
    }, buttonProperties());
    public static final Block POLISHED_BLACKSTONE_WALL = registerWall(BlockItemIds.POLISHED_BLACKSTONE_WALL, POLISHED_BLACKSTONE);
    public static final Block CHISELED_NETHER_BRICKS = register(BlockItemIds.CHISELED_NETHER_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final Block CRACKED_NETHER_BRICKS = register(BlockItemIds.CRACKED_NETHER_BRICKS, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f).sound(BlockSoundSets.NETHER_BRICKS));
    public static final Block QUARTZ_BRICKS = register(BlockItemIds.QUARTZ_BRICKS, BlockBehaviour.Properties.ofLegacyCopy(QUARTZ_BLOCK));
    public static final Block CANDLE = register(BlockItemIds.CANDLE, CandleBlock::new, candleProperties(MapColor.SAND));
    public static final ColorCollection<Block> DYED_CANDLE = ColorCollection.registerBlocks(BlockItemIds.DYED_CANDLE, Blocks::register, dyeColor, p -> {
        return new CandleBlock(p);
    }, color -> {
        return candleProperties(color == DyeColor.WHITE ? MapColor.WOOL : MapColor.DYE_TO_DEFAULT_COLOR.pick(color));
    });
    public static final Block CANDLE_CAKE = register(BlockIds.CANDLE_CAKE, p -> {
        return new CandleCakeBlock(CANDLE, p);
    }, BlockBehaviour.Properties.ofLegacyCopy(CAKE).lightLevel(litBlockEmission(3)));
    public static final ColorCollection<Block> DYED_CANDLE_CAKE = ColorCollection.registerBlocks(BlockIds.DYED_CANDLE_CAKE, Blocks::register, s, p -> {
        return new CandleCakeBlock(DYED_CANDLE.pick(s), p);
    }, dyeColor -> {
        return BlockBehaviour.Properties.ofLegacyCopy(CANDLE_CAKE);
    });
    public static final Block AMETHYST_BLOCK = register(BlockItemIds.AMETHYST_BLOCK, AmethystBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(1.5f).sound(BlockSoundSets.AMETHYST_BLOCK).requiresCorrectToolForDrops());
    public static final Block ICE_CRYSTAL = register(BlockItemIds.ICE_CRYSTAL, IceCrystalBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).sound(BlockSoundSets.ICE_CRYSTAL).instrument(NoteBlockInstrument.CHIME).strength(1.5f, 1.5f).lightLevel(state -> {
        return 4;
    }).pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never).noOcclusion());
    public static final Block BUDDING_AMETHYST = register(BlockItemIds.BUDDING_AMETHYST, BuddingAmethystBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).randomTicks().strength(1.5f).sound(BlockSoundSets.AMETHYST_BLOCK).requiresCorrectToolForDrops().pushReaction(PushReaction.POPPED));
    public static final Block AMETHYST_CLUSTER = register(BlockItemIds.AMETHYST_CLUSTER, p -> {
        return new AmethystClusterBlock(7.0f, 10.0f, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).forceSolidOn().noOcclusion().sound(BlockSoundSets.AMETHYST_CLUSTER).strength(1.5f).lightLevel(state -> {
        return 5;
    }).pushReaction(PushReaction.POPPED));
    public static final Block LARGE_AMETHYST_BUD = register(BlockItemIds.LARGE_AMETHYST_BUD, p -> {
        return new AmethystClusterBlock(5.0f, 10.0f, p);
    }, BlockBehaviour.Properties.ofLegacyCopy(AMETHYST_CLUSTER).sound(BlockSoundSets.LARGE_AMETHYST_BUD).lightLevel(state -> {
        return 4;
    }));
    public static final Block MEDIUM_AMETHYST_BUD = register(BlockItemIds.MEDIUM_AMETHYST_BUD, p -> {
        return new AmethystClusterBlock(4.0f, 10.0f, p);
    }, BlockBehaviour.Properties.ofLegacyCopy(AMETHYST_CLUSTER).sound(BlockSoundSets.MEDIUM_AMETHYST_BUD).lightLevel(state -> {
        return 2;
    }));
    public static final Block SMALL_AMETHYST_BUD = register(BlockItemIds.SMALL_AMETHYST_BUD, p -> {
        return new AmethystClusterBlock(3.0f, 8.0f, p);
    }, BlockBehaviour.Properties.ofLegacyCopy(AMETHYST_CLUSTER).sound(BlockSoundSets.SMALL_AMETHYST_BUD).lightLevel(state -> {
        return 1;
    }));
    public static final Block TUFF = register(BlockItemIds.TUFF, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).instrument(NoteBlockInstrument.BASEDRUM).sound(BlockSoundSets.TUFF).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block TUFF_SLAB = registerSlab(BlockItemIds.TUFF_SLAB, TUFF);
    public static final Block TUFF_STAIRS = registerLegacyStair(BlockItemIds.TUFF_STAIRS, TUFF);
    public static final Block TUFF_WALL = registerWall(BlockItemIds.TUFF_WALL, TUFF);
    public static final Block POLISHED_TUFF = register(BlockItemIds.POLISHED_TUFF, BlockBehaviour.Properties.ofLegacyCopy(TUFF).sound(BlockSoundSets.POLISHED_TUFF));
    public static final Block POLISHED_TUFF_SLAB = registerSlab(BlockItemIds.POLISHED_TUFF_SLAB, POLISHED_TUFF);
    public static final Block POLISHED_TUFF_STAIRS = registerLegacyStair(BlockItemIds.POLISHED_TUFF_STAIRS, POLISHED_TUFF);
    public static final Block POLISHED_TUFF_WALL = registerWall(BlockItemIds.POLISHED_TUFF_WALL, POLISHED_TUFF);
    public static final Block CHISELED_TUFF = register(BlockItemIds.CHISELED_TUFF, BlockBehaviour.Properties.ofLegacyCopy(TUFF));
    public static final Block TUFF_BRICKS = register(BlockItemIds.TUFF_BRICKS, BlockBehaviour.Properties.ofLegacyCopy(TUFF).sound(BlockSoundSets.TUFF_BRICKS));
    public static final Block TUFF_BRICK_SLAB = registerSlab(BlockItemIds.TUFF_BRICK_SLAB, TUFF_BRICKS);
    public static final Block TUFF_BRICK_STAIRS = registerLegacyStair(BlockItemIds.TUFF_BRICK_STAIRS, TUFF_BRICKS);
    public static final Block TUFF_BRICK_WALL = registerWall(BlockItemIds.TUFF_BRICK_WALL, TUFF_BRICKS);
    public static final Block CHISELED_TUFF_BRICKS = register(BlockItemIds.CHISELED_TUFF_BRICKS, BlockBehaviour.Properties.ofLegacyCopy(TUFF_BRICKS));
    public static final Block SULFUR = register(BlockItemIds.SULFUR, BlockBehaviour.Properties.of().sound(BlockSoundSets.SULFUR).mapColor(MapColor.COLOR_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block POTENT_SULFUR = register(BlockItemIds.POTENT_SULFUR, PotentSulfurBlock::new, BlockBehaviour.Properties.ofFullCopy(SULFUR).sound(BlockSoundSets.POTENT_SULFUR).mapColor(MapColor.GOLD));
    public static final Block SULFUR_SLAB = registerSlab(BlockItemIds.SULFUR_SLAB, SULFUR);
    public static final Block SULFUR_STAIRS = registerStair(BlockItemIds.SULFUR_STAIRS, SULFUR);
    public static final Block SULFUR_WALL = registerWall(BlockItemIds.SULFUR_WALL, SULFUR);
    public static final Block POLISHED_SULFUR = register(BlockItemIds.POLISHED_SULFUR, BlockBehaviour.Properties.ofLegacyCopy(SULFUR));
    public static final Block POLISHED_SULFUR_SLAB = registerSlab(BlockItemIds.POLISHED_SULFUR_SLAB, POLISHED_SULFUR);
    public static final Block POLISHED_SULFUR_STAIRS = registerStair(BlockItemIds.POLISHED_SULFUR_STAIRS, POLISHED_SULFUR);
    public static final Block POLISHED_SULFUR_WALL = registerWall(BlockItemIds.POLISHED_SULFUR_WALL, POLISHED_SULFUR);
    public static final Block SULFUR_BRICKS = register(BlockItemIds.SULFUR_BRICKS, BlockBehaviour.Properties.ofLegacyCopy(SULFUR));
    public static final Block SULFUR_BRICK_SLAB = registerSlab(BlockItemIds.SULFUR_BRICK_SLAB, SULFUR_BRICKS);
    public static final Block SULFUR_BRICK_STAIRS = registerStair(BlockItemIds.SULFUR_BRICK_STAIRS, SULFUR_BRICKS);
    public static final Block SULFUR_BRICK_WALL = registerWall(BlockItemIds.SULFUR_BRICK_WALL, SULFUR_BRICKS);
    public static final Block CHISELED_SULFUR = register(BlockItemIds.CHISELED_SULFUR, BlockBehaviour.Properties.ofLegacyCopy(SULFUR));
    public static final Block CINNABAR = register(BlockItemIds.CINNABAR, BlockBehaviour.Properties.of().sound(BlockSoundSets.CINNABAR).mapColor(MapColor.COLOR_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f));
    public static final Block CINNABAR_SLAB = registerSlab(BlockItemIds.CINNABAR_SLAB, CINNABAR);
    public static final Block CINNABAR_STAIRS = registerStair(BlockItemIds.CINNABAR_STAIRS, CINNABAR);
    public static final Block CINNABAR_WALL = registerWall(BlockItemIds.CINNABAR_WALL, CINNABAR);
    public static final Block POLISHED_CINNABAR = register(BlockItemIds.POLISHED_CINNABAR, BlockBehaviour.Properties.ofLegacyCopy(CINNABAR));
    public static final Block POLISHED_CINNABAR_SLAB = registerSlab(BlockItemIds.POLISHED_CINNABAR_SLAB, POLISHED_CINNABAR);
    public static final Block POLISHED_CINNABAR_STAIRS = registerStair(BlockItemIds.POLISHED_CINNABAR_STAIRS, POLISHED_CINNABAR);
    public static final Block POLISHED_CINNABAR_WALL = registerWall(BlockItemIds.POLISHED_CINNABAR_WALL, POLISHED_CINNABAR);
    public static final Block CINNABAR_BRICKS = register(BlockItemIds.CINNABAR_BRICKS, BlockBehaviour.Properties.ofLegacyCopy(CINNABAR));
    public static final Block CINNABAR_BRICK_SLAB = registerSlab(BlockItemIds.CINNABAR_BRICK_SLAB, CINNABAR_BRICKS);
    public static final Block CINNABAR_BRICK_STAIRS = registerStair(BlockItemIds.CINNABAR_BRICK_STAIRS, CINNABAR_BRICKS);
    public static final Block CINNABAR_BRICK_WALL = registerWall(BlockItemIds.CINNABAR_BRICK_WALL, CINNABAR_BRICKS);
    public static final Block CHISELED_CINNABAR = register(BlockItemIds.CHISELED_CINNABAR, BlockBehaviour.Properties.ofLegacyCopy(CINNABAR));
    public static final Block CALCITE = register(BlockItemIds.CALCITE, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM).sound(BlockSoundSets.CALCITE).requiresCorrectToolForDrops().strength(0.75f));
    public static final Block CALCITE_PILLAR = register(BlockItemIds.CALCITE_PILLAR, RotatedPillarBlock::new, BlockBehaviour.Properties.ofFullCopy(CALCITE));
    public static final Block CALCITE_SLAB = registerSlab(BlockItemIds.CALCITE_SLAB, CALCITE);
    public static final Block CALCITE_STAIRS = registerStair(BlockItemIds.CALCITE_STAIRS, CALCITE);
    public static final Block CALCITE_WALL = registerWall(BlockItemIds.CALCITE_WALL, CALCITE);
    public static final Block POLISHED_CALCITE = register(BlockItemIds.POLISHED_CALCITE, BlockBehaviour.Properties.ofFullCopy(CALCITE));
    public static final Block POLISHED_CALCITE_SLAB = registerSlab(BlockItemIds.POLISHED_CALCITE_SLAB, POLISHED_CALCITE);
    public static final Block POLISHED_CALCITE_STAIRS = registerStair(BlockItemIds.POLISHED_CALCITE_STAIRS, POLISHED_CALCITE);
    public static final Block POLISHED_CALCITE_WALL = registerWall(BlockItemIds.POLISHED_CALCITE_WALL, POLISHED_CALCITE);
    public static final Block POLISHED_CALCITE_BRICKS = register(BlockItemIds.POLISHED_CALCITE_BRICKS, BlockBehaviour.Properties.ofFullCopy(POLISHED_CALCITE));
    public static final Block POLISHED_CALCITE_BRICK_SLAB = registerSlab(BlockItemIds.POLISHED_CALCITE_BRICK_SLAB, POLISHED_CALCITE_BRICKS);
    public static final Block POLISHED_CALCITE_BRICK_STAIRS = registerStair(BlockItemIds.POLISHED_CALCITE_BRICK_STAIRS, POLISHED_CALCITE_BRICKS);
    public static final Block POLISHED_CALCITE_BRICK_WALL = registerWall(BlockItemIds.POLISHED_CALCITE_BRICK_WALL, POLISHED_CALCITE_BRICKS);
    public static final Block TINTED_GLASS = register(BlockItemIds.TINTED_GLASS, TintedGlassBlock::new, BlockBehaviour.Properties.ofLegacyCopy(GLASS).mapColor(MapColor.COLOR_GRAY).noOcclusion().isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never));
    public static final Block POWDER_SNOW = register(BlockItemIds.POWDER_SNOW, PowderSnowBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.25f).sound(BlockSoundSets.POWDER_SNOW).dynamicShape().noOcclusion().isRedstoneConductor(Blocks::never));
    public static final Block SCULK_SENSOR = register(BlockItemIds.SCULK_SENSOR, p -> {
        return new SculkSensorBlock(ConstantInt.of(5), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1.5f).sound(BlockSoundSets.SCULK_SENSOR).lightLevel(state -> {
        return 1;
    }).emissiveRendering(state2 -> {
        return SculkSensorBlock.getPhase(state2) == SculkSensorPhase.ACTIVE;
    }));
    public static final Block CALIBRATED_SCULK_SENSOR = register(BlockItemIds.CALIBRATED_SCULK_SENSOR, p -> {
        return new CalibratedSculkSensorBlock(ConstantInt.of(5), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(SCULK_SENSOR));
    public static final Block SCULK = register(BlockItemIds.SCULK, SculkBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.2f).sound(BlockSoundSets.SCULK));
    public static final Block SCULK_VEIN = register(BlockItemIds.SCULK_VEIN, SculkVeinBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).forceSolidOn().noCollision().strength(0.2f).sound(BlockSoundSets.SCULK_VEIN).pushReaction(PushReaction.POPPED));
    public static final Block SCULK_CATALYST = register(BlockItemIds.SCULK_CATALYST, p -> {
        return new SculkCatalystBlock(ConstantInt.of(5), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0f, 3.0f).sound(BlockSoundSets.SCULK_CATALYST).lightLevel(state -> {
        return 6;
    }));
    public static final Block SCULK_SHRIEKER = register(BlockItemIds.SCULK_SHRIEKER, p -> {
        return new SculkShriekerBlock(ConstantInt.of(5), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0f, 3.0f).sound(BlockSoundSets.SCULK_SHRIEKER));
    public static final Block CHISELED_SOULSHALE = register(BlockItemIds.CHISELED_SOULSHALE, BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_STEM).strength(2.0f, 6.0f).sound(BlockSoundSets.CHISELED_SOULSHALE));
    public static final WeatheringCopperCollection<Block> COPPER_BLOCK = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_BLOCK, Blocks::register, weatherState, p -> {
        return new Block(p);
    }, WeatheringCopperFullBlock::new, state -> {
        MapColor mapColor;
        NoteBlockInstrument noteBlockInstrument;
        BlockBehaviour.Properties of = BlockBehaviour.Properties.of();
        switch (state) {
            case UNAFFECTED:
                mapColor = MapColor.COLOR_ORANGE;
                break;
            case EXPOSED:
                mapColor = MapColor.TERRACOTTA_LIGHT_GRAY;
                break;
            case WEATHERED:
                mapColor = MapColor.WARPED_STEM;
                break;
            case OXIDIZED:
                mapColor = MapColor.WARPED_NYLIUM;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        BlockBehaviour.Properties strength = of.mapColor(mapColor).requiresCorrectToolForDrops().strength(3.0f, 6.0f);
        switch (state) {
            case UNAFFECTED:
                noteBlockInstrument = NoteBlockInstrument.TRUMPET;
                break;
            case EXPOSED:
                noteBlockInstrument = NoteBlockInstrument.TRUMPET_EXPOSED;
                break;
            case WEATHERED:
                noteBlockInstrument = NoteBlockInstrument.TRUMPET_WEATHERED;
                break;
            case OXIDIZED:
                noteBlockInstrument = NoteBlockInstrument.TRUMPET_OXIDIZED;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        return strength.instrument(noteBlockInstrument).sound(BlockSoundSets.COPPER);
    });
    public static final Block COPPER_ORE = register(BlockItemIds.COPPER_ORE, p -> {
        return new DropExperienceBlock(ConstantInt.of(0), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(IRON_ORE));
    public static final Block DEEPSLATE_COPPER_ORE = register(BlockItemIds.DEEPSLATE_COPPER_ORE, p -> {
        return new DropExperienceBlock(ConstantInt.of(0), p);
    }, BlockBehaviour.Properties.ofLegacyCopy(COPPER_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5f, 3.0f).sound(BlockSoundSets.DEEPSLATE));
    public static final WeatheringCopperCollection<Block> CUT_COPPER = WeatheringCopperCollection.registerBlocks(BlockItemIds.CUT_COPPER, Blocks::register, weatherState, p -> {
        return new Block(p);
    }, WeatheringCopperFullBlock::new, state -> {
        return BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK.weathering().pick(state));
    });
    public static final WeatheringCopperCollection<Block> CHISELED_COPPER = WeatheringCopperCollection.registerBlocks(BlockItemIds.CHISELED_COPPER, Blocks::register, weatherState, p -> {
        return new Block(p);
    }, WeatheringCopperFullBlock::new, state -> {
        return BlockBehaviour.Properties.ofFullCopy(COPPER_BLOCK.weathering().pick(state));
    });
    public static final WeatheringCopperCollection<Block> CUT_COPPER_STAIRS = WeatheringCopperCollection.registerBlocks(BlockItemIds.CUT_COPPER_STAIRS, Blocks::register, state, p -> {
        return new StairBlock(CUT_COPPER.waxed().pick(state).defaultBlockState(), p);
    }, state2, p2 -> {
        return new WeatheringCopperStairBlock(state2, CUT_COPPER.weathering().pick(state2).defaultBlockState(), p2);
    }, state3 -> {
        return BlockBehaviour.Properties.ofFullCopy(CUT_COPPER.weathering().pick(state3)).isViewBlocking(NEAR_PLANE_INTERSECTS_OUTLINE);
    });
    public static final WeatheringCopperCollection<Block> CUT_COPPER_SLAB = WeatheringCopperCollection.registerBlocks(BlockItemIds.CUT_COPPER_SLAB, Blocks::register, weatherState, p -> {
        return new SlabBlock(p);
    }, WeatheringCopperSlabBlock::new, state -> {
        return BlockBehaviour.Properties.ofFullCopy(CUT_COPPER.weathering().pick(state)).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS);
    });
    public static final WeatheringCopperCollection<Block> COPPER_DOOR = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_DOOR, Blocks::register, weatherState, p -> {
        return new DoorBlock(BlockSetType.COPPER, p);
    }, state, p2 -> {
        return new WeatheringCopperDoorBlock(BlockSetType.COPPER, state, p2);
    }, state2 -> {
        return BlockBehaviour.Properties.of().mapColor(blockState -> {
            return COPPER_BLOCK.weathering().pick(state2).defaultMapColor();
        }).strength(3.0f, 6.0f).noOcclusion().pushReaction(PushReaction.POPPED);
    });
    public static final WeatheringCopperCollection<Block> COPPER_TRAPDOOR = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_TRAPDOOR, Blocks::register, weatherState, p -> {
        return new TrapDoorBlock(BlockSetType.COPPER, p);
    }, state, p2 -> {
        return new WeatheringCopperTrapDoorBlock(BlockSetType.COPPER, state, p2);
    }, state2 -> {
        return BlockBehaviour.Properties.of().mapColor(blockState -> {
            return COPPER_BLOCK.weathering().pick(state2).defaultMapColor();
        }).strength(3.0f, 6.0f).requiresCorrectToolForDrops().noOcclusion().isValidSpawn(Blocks::never);
    });
    public static final WeatheringCopperCollection<Block> COPPER_GRATE = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_GRATE, Blocks::register, weatherState, p -> {
        return new WaterloggedTransparentBlock(p);
    }, WeatheringCopperGrateBlock::new, state -> {
        return BlockBehaviour.Properties.of().strength(3.0f, 6.0f).sound(BlockSoundSets.COPPER_GRATE).mapColor(blockState -> {
            return COPPER_BLOCK.weathering().pick(state).defaultMapColor();
        }).noOcclusion().requiresCorrectToolForDrops().isValidSpawn(Blocks::never).isRedstoneConductor(Blocks::never).isSuffocating(Blocks::never);
    });
    public static final WeatheringCopperCollection<Block> COPPER_BULB = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_BULB, Blocks::register, s, p -> {
        return new CopperBulbBlock(p);
    }, WeatheringCopperBulbBlock::new, p2 -> {
        int i;
        BlockBehaviour.Properties isRedstoneConductor = BlockBehaviour.Properties.of().mapColor(blockState -> {
            return COPPER_BLOCK.waxed().pick(p2).defaultMapColor();
        }).strength(3.0f, 6.0f).sound(BlockSoundSets.COPPER_BULB).requiresCorrectToolForDrops().isRedstoneConductor(Blocks::never);
        switch (p2) {
            case UNAFFECTED:
                i = 15;
                break;
            case EXPOSED:
                i = 12;
                break;
            case WEATHERED:
                i = 8;
                break;
            case OXIDIZED:
                i = 4;
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        return isRedstoneConductor.lightLevel(litBlockEmission(i));
    });
    public static final WeatheringCopperCollection<Block> COPPER_CHEST = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_CHEST, Blocks::register, state, p -> {
        return new CopperChestBlock(state, CopperChestBlock.getHingeSound(state, true), CopperChestBlock.getHingeSound(state, false), p);
    }, state2, p2 -> {
        return new WeatheringCopperChestBlock(state2, CopperChestBlock.getHingeSound(state2, true), CopperChestBlock.getHingeSound(state2, false), p2);
    }, state3 -> {
        return BlockBehaviour.Properties.of().mapColor(blockState -> {
            return COPPER_BLOCK.weathering().pick(state3).defaultMapColor();
        }).strength(3.0f, 6.0f).sound(BlockSoundSets.COPPER).requiresCorrectToolForDrops();
    });
    public static final WeatheringCopperCollection<Block> COPPER_GOLEM_STATUE = WeatheringCopperCollection.registerBlocks(BlockItemIds.COPPER_GOLEM_STATUE, Blocks::register, CopperGolemStatueBlock::new, WeatheringCopperGolemStatueBlock::new, state -> {
        return BlockBehaviour.Properties.of().mapColor(blockState -> {
            return COPPER_BLOCK.weathering().pick(state).defaultMapColor();
        }).strength(3.0f, 6.0f).sound(BlockSoundSets.COPPER_GOLEM_STATUE).pushReaction(PushReaction.POPPED).noOcclusion();
    });
    public static final WeatheringCopperCollection<Block> LIGHTNING_ROD = WeatheringCopperCollection.registerBlocks(BlockItemIds.LIGHTNING_ROD, Blocks::register, weatherState, p -> {
        return new LightningRodBlock(p);
    }, WeatheringLightningRodBlock::new, state -> {
        return BlockBehaviour.Properties.of().mapColor(blockState -> {
            return COPPER_BLOCK.weathering().pick(state).defaultMapColor();
        }).forceSolidOn().requiresCorrectToolForDrops().strength(3.0f, 6.0f).sound(BlockSoundSets.COPPER).noOcclusion();
    });
    public static final Block DRIPSTONE_BLOCK = register(BlockItemIds.DRIPSTONE_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).instrument(NoteBlockInstrument.BASEDRUM).sound(BlockSoundSets.DRIPSTONE_BLOCK).requiresCorrectToolForDrops().strength(1.5f, 1.0f));
    public static final Block ICICLE = register(BlockItemIds.ICICLE, p -> {
        return new IcicleBlock(PACKED_ICE.defaultBlockState(), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).forceSolidOn().instrument(NoteBlockInstrument.CHIME).noOcclusion().sound(BlockSoundSets.ICICLE).randomTicks().strength(0.5f, 0.5f).dynamicShape().pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never).noOcclusion());
    public static final Block POINTED_DRIPSTONE = register(BlockItemIds.POINTED_DRIPSTONE, p -> {
        return new PointedDripstoneBlock(DRIPSTONE_BLOCK.defaultBlockState(), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).noOcclusion().sound(BlockSoundSets.POINTED_DRIPSTONE).randomTicks().strength(1.5f, 3.0f).dynamicShape().offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never).noOcclusion());
    public static final Block SULFUR_SPIKE = register(BlockItemIds.SULFUR_SPIKE, p -> {
        return new SulfurSpikeBlock(SULFUR.defaultBlockState(), p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).forceSolidOn().instrument(NoteBlockInstrument.BASEDRUM).noOcclusion().sound(BlockSoundSets.SULFUR_SPIKE).randomTicks().strength(1.5f, 3.0f).dynamicShape().offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never).noOcclusion());
    public static final Block CAVE_VINES = register(BlockItemIds.GLOW_BERRY_CROP, CaveVinesBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).randomTicks().noCollision().lightLevel(CaveVines.emission(14)).instabreak().sound(BlockSoundSets.CAVE_VINES).pushReaction(PushReaction.POPPED));
    public static final Block CAVE_VINES_PLANT = register(BlockIds.CAVE_VINES_PLANT, CaveVinesPlantBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().lightLevel(CaveVines.emission(14)).instabreak().sound(BlockSoundSets.CAVE_VINES).pushReaction(PushReaction.POPPED));
    public static final Block SPORE_BLOSSOM = register(BlockItemIds.SPORE_BLOSSOM, SporeBlossomBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).instabreak().noCollision().sound(BlockSoundSets.SPORE_BLOSSOM).pushReaction(PushReaction.POPPED));
    public static final Block AZALEA = register(BlockItemIds.AZALEA, AzaleaBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).forceSolidOff().instabreak().sound(BlockSoundSets.AZALEA).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block FLOWERING_AZALEA = register(BlockItemIds.FLOWERING_AZALEA, AzaleaBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).forceSolidOff().instabreak().sound(BlockSoundSets.FLOWERING_AZALEA).noOcclusion().pushReaction(PushReaction.POPPED));
    public static final Block MOSS_CARPET = register(BlockItemIds.MOSS_CARPET, CarpetBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.1f).sound(BlockSoundSets.MOSS_CARPET).pushReaction(PushReaction.POPPED));
    public static final Block PINK_PETALS = register(BlockItemIds.PINK_PETALS, p -> {
        return new FlowerBedBlock(p, 3);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().sound(BlockSoundSets.PINK_PETALS).pushReaction(PushReaction.POPPED));
    public static final Block WILDFLOWERS = register(BlockItemIds.WILDFLOWERS, p -> {
        return new FlowerBedBlock(p, 3);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().sound(BlockSoundSets.PINK_PETALS).pushReaction(PushReaction.POPPED));
    public static final Block LEAF_LITTER = register(BlockItemIds.LEAF_LITTER, LeafLitterBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).replaceable().noCollision().sound(BlockSoundSets.LEAF_LITTER).pushReaction(PushReaction.POPPED));
    public static final Block MOSS_BLOCK = register(BlockItemIds.MOSS_BLOCK, p -> {
        return new BonemealableFeaturePlacerBlock(CaveFeatures.MOSS_PATCH_BONEMEAL, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.1f).sound(BlockSoundSets.MOSS).pushReaction(PushReaction.POPPED));
    public static final Block BIG_DRIPLEAF = register(BlockItemIds.BIG_DRIPLEAF, BigDripleafBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).forceSolidOff().strength(0.1f).sound(BlockSoundSets.BIG_DRIPLEAF).pushReaction(PushReaction.POPPED));
    public static final Block BIG_DRIPLEAF_STEM = register(BlockIds.BIG_DRIPLEAF_STEM, BigDripleafStemBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().strength(0.1f).sound(BlockSoundSets.BIG_DRIPLEAF).pushReaction(PushReaction.POPPED));
    public static final Block SMALL_DRIPLEAF = register(BlockItemIds.SMALL_DRIPLEAF, SmallDripleafBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.SMALL_DRIPLEAF).offsetType(BlockBehaviour.OffsetType.XYZ).pushReaction(PushReaction.POPPED));
    public static final Block HANGING_ROOTS = register(BlockItemIds.HANGING_ROOTS, HangingRootsBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).replaceable().noCollision().instabreak().sound(BlockSoundSets.HANGING_ROOTS).offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.POPPED));
    public static final Block ROOTED_DIRT = register(BlockItemIds.ROOTED_DIRT, RootedDirtBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5f).sound(BlockSoundSets.ROOTED_DIRT));
    public static final Block MUD = register(BlockItemIds.MUD, MudBlock::new, BlockBehaviour.Properties.ofLegacyCopy(DIRT).mapColor(MapColor.TERRACOTTA_CYAN).isValidSpawn(Blocks::always).isRedstoneConductor(Blocks::always).isSuffocating(Blocks::always).sound(BlockSoundSets.MUD));
    public static final Block DEEPSLATE = register(BlockItemIds.DEEPSLATE, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 6.0f).sound(BlockSoundSets.DEEPSLATE));
    public static final Block COBBLED_DEEPSLATE = register(BlockItemIds.COBBLED_DEEPSLATE, BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE).strength(3.5f, 6.0f));
    public static final Block COBBLED_DEEPSLATE_STAIRS = registerLegacyStair(BlockItemIds.COBBLED_DEEPSLATE_STAIRS, COBBLED_DEEPSLATE);
    public static final Block COBBLED_DEEPSLATE_SLAB = registerSlab(BlockItemIds.COBBLED_DEEPSLATE_SLAB, COBBLED_DEEPSLATE);
    public static final Block COBBLED_DEEPSLATE_WALL = registerWall(BlockItemIds.COBBLED_DEEPSLATE_WALL, COBBLED_DEEPSLATE);
    public static final Block POLISHED_DEEPSLATE = register(BlockItemIds.POLISHED_DEEPSLATE, BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE).sound(BlockSoundSets.POLISHED_DEEPSLATE));
    public static final Block POLISHED_DEEPSLATE_STAIRS = registerLegacyStair(BlockItemIds.POLISHED_DEEPSLATE_STAIRS, POLISHED_DEEPSLATE);
    public static final Block POLISHED_DEEPSLATE_SLAB = registerSlab(BlockItemIds.POLISHED_DEEPSLATE_SLAB, POLISHED_DEEPSLATE);
    public static final Block POLISHED_DEEPSLATE_WALL = registerWall(BlockItemIds.POLISHED_DEEPSLATE_WALL, POLISHED_DEEPSLATE);
    public static final Block DEEPSLATE_TILES = register(BlockItemIds.DEEPSLATE_TILES, BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE).sound(BlockSoundSets.DEEPSLATE_TILES));
    public static final Block DEEPSLATE_TILE_STAIRS = registerLegacyStair(BlockItemIds.DEEPSLATE_TILE_STAIRS, DEEPSLATE_TILES);
    public static final Block DEEPSLATE_TILE_SLAB = registerSlab(BlockItemIds.DEEPSLATE_TILE_SLAB, DEEPSLATE_TILES);
    public static final Block DEEPSLATE_TILE_WALL = registerWall(BlockItemIds.DEEPSLATE_TILE_WALL, DEEPSLATE_TILES);
    public static final Block DEEPSLATE_BRICKS = register(BlockItemIds.DEEPSLATE_BRICKS, BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE).sound(BlockSoundSets.DEEPSLATE_BRICKS));
    public static final Block DEEPSLATE_BRICK_STAIRS = registerLegacyStair(BlockItemIds.DEEPSLATE_BRICK_STAIRS, DEEPSLATE_BRICKS);
    public static final Block DEEPSLATE_BRICK_SLAB = registerSlab(BlockItemIds.DEEPSLATE_BRICK_SLAB, DEEPSLATE_BRICKS);
    public static final Block DEEPSLATE_BRICK_WALL = registerWall(BlockItemIds.DEEPSLATE_BRICK_WALL, DEEPSLATE_BRICKS);
    public static final Block CHISELED_DEEPSLATE = register(BlockItemIds.CHISELED_DEEPSLATE, BlockBehaviour.Properties.ofLegacyCopy(COBBLED_DEEPSLATE).sound(BlockSoundSets.DEEPSLATE_BRICKS));
    public static final Block CRACKED_DEEPSLATE_BRICKS = register(BlockItemIds.CRACKED_DEEPSLATE_BRICKS, BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE_BRICKS));
    public static final Block CRACKED_DEEPSLATE_TILES = register(BlockItemIds.CRACKED_DEEPSLATE_TILES, BlockBehaviour.Properties.ofLegacyCopy(DEEPSLATE_TILES));
    public static final Block INFESTED_DEEPSLATE = register(BlockItemIds.INFESTED_DEEPSLATE, p -> {
        return new InfestedRotatedPillarBlock(DEEPSLATE, p);
    }, BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).sound(BlockSoundSets.DEEPSLATE));
    public static final Block SMOOTH_BASALT = register(BlockItemIds.SMOOTH_BASALT, BlockBehaviour.Properties.ofLegacyCopy(BASALT));
    public static final Block RAW_IRON_BLOCK = register(BlockItemIds.RAW_IRON_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.RAW_IRON).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0f, 6.0f));
    public static final Block RAW_COPPER_BLOCK = register(BlockItemIds.RAW_COPPER_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0f, 6.0f));
    public static final Block RAW_GOLD_BLOCK = register(BlockItemIds.RAW_GOLD_BLOCK, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(5.0f, 6.0f));
    public static final Block POTTED_AZALEA = register(BlockIds.POTTED_AZALEA_BUSH, p -> {
        return new FlowerPotBlock(AZALEA, p);
    }, flowerPotProperties());
    public static final Block POTTED_FLOWERING_AZALEA = register(BlockIds.POTTED_FLOWERING_AZALEA_BUSH, p -> {
        return new FlowerPotBlock(FLOWERING_AZALEA, p);
    }, flowerPotProperties());
    public static final Block OCHRE_FROGLIGHT = register(BlockItemIds.OCHRE_FROGLIGHT, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.3f).lightLevel(state -> {
        return 15;
    }).sound(BlockSoundSets.FROGLIGHT));
    public static final Block VERDANT_FROGLIGHT = register(BlockItemIds.VERDANT_FROGLIGHT, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GLOW_LICHEN).strength(0.3f).lightLevel(state -> {
        return 15;
    }).sound(BlockSoundSets.FROGLIGHT));
    public static final Block PEARLESCENT_FROGLIGHT = register(BlockItemIds.PEARLESCENT_FROGLIGHT, RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.3f).lightLevel(state -> {
        return 15;
    }).sound(BlockSoundSets.FROGLIGHT));
    public static final Block FROGSPAWN = register(BlockItemIds.FROGSPAWN, FrogspawnBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WATER).instabreak().noOcclusion().noCollision().sound(BlockSoundSets.FROGSPAWN).pushReaction(PushReaction.POPPED));
    public static final Block REINFORCED_DEEPSLATE = register(BlockItemIds.REINFORCED_DEEPSLATE, BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).sound(BlockSoundSets.DEEPSLATE).strength(55.0f, 1200.0f).pushReaction(PushReaction.IMMOVEABLE));
    public static final Block DECORATED_POT = register(BlockItemIds.DECORATED_POT, DecoratedPotBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(0.0f, 0.0f).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final Block CRAFTER = register(BlockItemIds.CRAFTER, CrafterBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5f, 3.5f));
    public static final Block TRIAL_SPAWNER = register(BlockItemIds.TRIAL_SPAWNER, TrialSpawnerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).lightLevel(state -> {
        return ((TrialSpawnerState) state.getValue(TrialSpawnerBlock.STATE)).lightLevel();
    }).strength(50.0f).sound(BlockSoundSets.TRIAL_SPAWNER).noOcclusion());
    public static final Block VAULT = register(BlockItemIds.VAULT, VaultBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).noOcclusion().sound(BlockSoundSets.VAULT).lightLevel(state -> {
        return ((VaultState) state.getValue(VaultBlock.STATE)).lightLevel();
    }).strength(50.0f));
    public static final Block HEAVY_CORE = register(BlockItemIds.HEAVY_CORE, HeavyCoreBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.SNARE).sound(BlockSoundSets.HEAVY_CORE).strength(10.0f).pushReaction(PushReaction.PUSH_PULL).explosionResistance(1200.0f));
    public static final Block PALE_MOSS_BLOCK = register(BlockItemIds.PALE_MOSS_BLOCK, p -> {
        return new BonemealableFeaturePlacerBlock(VegetationFeatures.PALE_MOSS_PATCH_BONEMEAL, p);
    }, BlockBehaviour.Properties.of().ignitedByLava().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.1f).sound(BlockSoundSets.MOSS).pushReaction(PushReaction.POPPED));
    public static final Block PALE_MOSS_CARPET = register(BlockItemIds.PALE_MOSS_CARPET, MossyCarpetBlock::new, BlockBehaviour.Properties.of().ignitedByLava().mapColor(PALE_MOSS_BLOCK.defaultMapColor()).strength(0.1f).sound(BlockSoundSets.MOSS_CARPET).pushReaction(PushReaction.POPPED).noOcclusion());
    public static final Block PALE_HANGING_MOSS = register(BlockItemIds.PALE_HANGING_MOSS, HangingMossBlock::new, BlockBehaviour.Properties.of().ignitedByLava().mapColor(PALE_MOSS_BLOCK.defaultMapColor()).noCollision().sound(BlockSoundSets.MOSS_CARPET).pushReaction(PushReaction.POPPED));
    public static final Block OPEN_EYEBLOSSOM = register(BlockItemIds.OPEN_EYEBLOSSOM, p -> {
        return new EyeblossomBlock(EyeblossomBlock.Type.OPEN, p);
    }, BlockBehaviour.Properties.of().mapColor(CREAKING_HEART.defaultMapColor()).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED).randomTicks());
    public static final Block CLOSED_EYEBLOSSOM = register(BlockItemIds.CLOSED_EYEBLOSSOM, p -> {
        return new EyeblossomBlock(EyeblossomBlock.Type.CLOSED, p);
    }, BlockBehaviour.Properties.of().mapColor(PALE_OAK_LEAVES.defaultMapColor()).noCollision().instabreak().sound(BlockSoundSets.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.POPPED).randomTicks());
    public static final Block POTTED_OPEN_EYEBLOSSOM = register(BlockIds.POTTED_OPEN_EYEBLOSSOM, p -> {
        return new FlowerPotBlock(OPEN_EYEBLOSSOM, p);
    }, flowerPotProperties().randomTicks());
    public static final Block POTTED_CLOSED_EYEBLOSSOM = register(BlockIds.POTTED_CLOSED_EYEBLOSSOM, p -> {
        return new FlowerPotBlock(CLOSED_EYEBLOSSOM, p);
    }, flowerPotProperties().randomTicks());
    public static final Block FIREFLY_BUSH = register(BlockItemIds.FIREFLY_BUSH, FireflyBushBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).ignitedByLava().lightLevel(state -> {
        return 2;
    }).noCollision().instabreak().sound(BlockSoundSets.SWEET_BERRY_BUSH).pushReaction(PushReaction.POPPED));

    static {
        SolidDebugger.runAndDump(() -> {
            for (Block block : BuiltInRegistries.BLOCK) {
                UnmodifiableIterator it = block.getStateDefinition().getPossibleStates().iterator();
                while (it.hasNext()) {
                    BlockState state = (BlockState) it.next();
                    Block.BLOCK_STATE_REGISTRY.add(state);
                    state.initCache();
                }
            }
        });
    }

    private static ToIntFunction<BlockState> litBlockEmission(final int lightEmission) {
        return state -> {
            if (((Boolean) state.getValue(BlockStateProperties.LIT)).booleanValue()) {
                return lightEmission;
            }
            return 0;
        };
    }

    private static Function<BlockState, MapColor> waterloggedMapColor(final MapColor mapColor) {
        return blockState -> {
            return ((Boolean) blockState.getValue(BlockStateProperties.WATERLOGGED)).booleanValue() ? MapColor.WATER : mapColor;
        };
    }

    private static Boolean never(final BlockState state, final BlockGetter blockGetter, final BlockPos blockPos, final EntityType<?> entityType) {
        return false;
    }

    private static Boolean always(final BlockState state, final BlockGetter blockGetter, final BlockPos blockPos, final EntityType<?> entityType) {
        return true;
    }

    private static Boolean ocelotOrParrot(final BlockState state, final BlockGetter blockGetter, final BlockPos blockPos, final EntityType<?> entityType) {
        return Boolean.valueOf(entityType == EntityTypes.OCELOT || entityType == EntityTypes.PARROT);
    }

    private static BlockBehaviour.Properties logProperties(final MapColor topColor, final MapColor sideColor, final ResourceKey<BlockSoundSet> blockSoundSet) {
        return BlockBehaviour.Properties.of().mapColor(state -> {
            return state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? topColor : sideColor;
        }).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(blockSoundSet).ignitedByLava();
    }

    private static BlockBehaviour.Properties netherStemProperties(final MapColor mapColor) {
        return BlockBehaviour.Properties.of().mapColor(state -> {
            return mapColor;
        }).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(BlockSoundSets.STEM);
    }

    private static boolean always(final BlockState state, final BlockGetter blockGetter, final BlockPos blockPos) {
        return true;
    }

    private static boolean never(final BlockState state, final BlockGetter blockGetter, final BlockPos blockPos) {
        return false;
    }

    private static BlockPos postProcessSelf(final BlockState state, final BlockGetter blockGetter, final BlockPos blockPos) {
        return blockPos;
    }

    private static BlockPos postProcessAbove(final BlockState state, final BlockGetter blockGetter, final BlockPos blockPos) {
        return blockPos.above();
    }

    private static BlockBehaviour.Properties leavesProperties(final ResourceKey<BlockSoundSet> blockSoundSet) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks().sound(blockSoundSet).noOcclusion().isValidSpawn(Blocks::ocelotOrParrot).isSuffocating(Blocks::never).ignitedByLava().pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static BlockBehaviour.Properties shulkerBoxProperties(final MapColor mapColor) {
        return BlockBehaviour.Properties.of().mapColor(mapColor).forceSolidOn().strength(2.0f).dynamicShape().noOcclusion().isSuffocating(NOT_CLOSED_SHULKER).pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties pistonProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5f).isRedstoneConductor(Blocks::never).isSuffocating(NOT_EXTENDED_PISTON).pushReaction(PushReaction.IMMOVEABLE);
    }

    private static BlockBehaviour.Properties buttonProperties() {
        return BlockBehaviour.Properties.of().noCollision().strength(0.5f).pushReaction(PushReaction.POPPED);
    }

    private static BlockBehaviour.Properties flowerPotProperties() {
        return BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.POPPED);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static BlockBehaviour.Properties candleProperties(final MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).noOcclusion().strength(0.1f).sound(BlockSoundSets.CANDLE).lightLevel(CandleBlock.LIGHT_EMISSION).pushReaction(PushReaction.POPPED);
    }

    private static Block registerLegacyStair(final BlockItemId id, final Block base) {
        return register(id.block(), p -> {
            return new StairBlock(base.defaultBlockState(), p);
        }, BlockBehaviour.Properties.ofLegacyCopy(base).isViewBlocking(NEAR_PLANE_INTERSECTS_OUTLINE));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Block registerStair(final BlockItemId id, final Block base) {
        return register(id, p -> {
            return new StairBlock(base.defaultBlockState(), p);
        }, BlockBehaviour.Properties.ofFullCopy(base).isViewBlocking(NEAR_PLANE_INTERSECTS_OUTLINE));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Block registerSlab(final BlockItemId id, final Block base) {
        return register(id, SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(base).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS));
    }

    private static Block registerSlab(final BlockItemId id, final Block base, final float destroyTime) {
        return register(id, SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(base).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS).destroyTime(destroyTime));
    }

    private static Block registerSlab(final BlockItemId id, final Block base, final float destroyTime, final float explosionResistance) {
        return register(id, SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(base).isViewBlocking(NEAR_PLANE_INTERSECTS_BOUNDS).strength(destroyTime, explosionResistance));
    }

    private static Block registerWall(final BlockItemId id, final Block base) {
        return register(id, WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(base).forceSolidOn());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static BlockBehaviour.Properties wallVariant(final Block standingBlock, final boolean copyName) {
        BlockBehaviour.Properties wallProperties = BlockBehaviour.Properties.ofFullCopy(standingBlock).overrideLootTable(standingBlock.getLootTable());
        if (copyName) {
            wallProperties = wallProperties.overrideDescription(standingBlock.getDescriptionId());
        }
        return wallProperties;
    }

    private static Block register(final BlockItemId id, final Function<BlockBehaviour.Properties, Block> factory, final BlockBehaviour.Properties properties) {
        return register(id.block(), factory, properties);
    }

    private static Block register(final ResourceKey<Block> id, final Function<BlockBehaviour.Properties, Block> factory, final BlockBehaviour.Properties properties) {
        Block block = factory.apply(properties.setId(id));
        return (Block) Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    private static Block register(final BlockItemId id, final BlockBehaviour.Properties properties) {
        return register(id.block(), properties);
    }

    private static Block register(final ResourceKey<Block> id, final BlockBehaviour.Properties properties) {
        return register(id, Block::new, properties);
    }
}
