package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/BlockAgeProcessor.class */
public class BlockAgeProcessor implements StructureProcessor {
    private static final float PROBABILITY_OF_REPLACING_FULL_BLOCK = 0.5f;
    private static final float PROBABILITY_OF_REPLACING_STAIRS = 0.5f;
    private static final float PROBABILITY_OF_REPLACING_OBSIDIAN = 0.15f;
    private final float mossiness;
    public static final MapCodec<BlockAgeProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Codec.FLOAT.fieldOf("mossiness").forGetter(p -> {
            return Float.valueOf(p.mossiness);
        })).apply(i, (v1) -> {
            return new BlockAgeProcessor(v1);
        });
    });
    private static final BlockState[] NON_MOSSY_REPLACEMENTS = {Blocks.STONE_SLAB.defaultBlockState(), Blocks.STONE_BRICK_SLAB.defaultBlockState()};

    public BlockAgeProcessor(final float mossiness) {
        this.mossiness = mossiness;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos targetPosition, final BlockPos referencePos, final BlockPos templateRelativePos, final StructureTemplate.StructureBlockInfo processedBlockInfo, final StructurePlaceSettings settings) {
        RandomSource random = settings.getRandom(processedBlockInfo.pos());
        BlockState state = processedBlockInfo.state();
        BlockPos pos = processedBlockInfo.pos();
        BlockState newState = null;
        if (state.is((BlockState) Blocks.STONE_BRICKS) || state.is((BlockState) Blocks.STONE) || state.is((BlockState) Blocks.CHISELED_STONE_BRICKS)) {
            newState = maybeReplaceFullStoneBlock(random);
        } else if (state.is((TagKey) BlockTags.STAIRS)) {
            newState = maybeReplaceStairs(state, random);
        } else if (state.is((TagKey) BlockTags.SLABS)) {
            newState = maybeReplaceSlab(state, random);
        } else if (state.is((TagKey) BlockTags.WALLS)) {
            newState = maybeReplaceWall(state, random);
        } else if (state.is((BlockState) Blocks.OBSIDIAN)) {
            newState = maybeReplaceObsidian(random);
        }
        if (newState != null) {
            return new StructureTemplate.StructureBlockInfo(pos, newState, processedBlockInfo.nbt());
        }
        return processedBlockInfo;
    }

    private BlockState maybeReplaceFullStoneBlock(final RandomSource random) {
        if (random.nextFloat() >= 0.5f) {
            return null;
        }
        BlockState[] nonMossyReplacements = {Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), getRandomFacingStairs(random, Blocks.STONE_BRICK_STAIRS)};
        BlockState[] mossyReplacements = {Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), getRandomFacingStairs(random, Blocks.MOSSY_STONE_BRICK_STAIRS)};
        return getRandomBlock(random, nonMossyReplacements, mossyReplacements);
    }

    private BlockState maybeReplaceStairs(final BlockState blockState, final RandomSource random) {
        if (random.nextFloat() >= 0.5f) {
            return null;
        }
        BlockState[] mossyReplacements = {Blocks.MOSSY_STONE_BRICK_STAIRS.withPropertiesOf(blockState), Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState()};
        return getRandomBlock(random, NON_MOSSY_REPLACEMENTS, mossyReplacements);
    }

    private BlockState maybeReplaceSlab(final BlockState blockState, final RandomSource random) {
        if (random.nextFloat() < this.mossiness) {
            return Blocks.MOSSY_STONE_BRICK_SLAB.withPropertiesOf(blockState);
        }
        return null;
    }

    private BlockState maybeReplaceWall(final BlockState blockState, final RandomSource random) {
        if (random.nextFloat() < this.mossiness) {
            return Blocks.MOSSY_STONE_BRICK_WALL.withPropertiesOf(blockState);
        }
        return null;
    }

    private BlockState maybeReplaceObsidian(final RandomSource random) {
        if (random.nextFloat() < 0.15f) {
            return Blocks.CRYING_OBSIDIAN.defaultBlockState();
        }
        return null;
    }

    private static BlockState getRandomFacingStairs(final RandomSource random, final Block stairBlock) {
        return stairBlock.defaultBlockState().setValue(StairBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random)).setValue(StairBlock.HALF, (Half) Util.getRandom(Half.values(), random));
    }

    private BlockState getRandomBlock(final RandomSource random, final BlockState[] nonMossyBlocks, final BlockState[] mossyBlocks) {
        if (random.nextFloat() < this.mossiness) {
            return getRandomBlock(random, mossyBlocks);
        }
        return getRandomBlock(random, nonMossyBlocks);
    }

    private static BlockState getRandomBlock(final RandomSource random, final BlockState[] blocks) {
        return blocks[random.nextInt(blocks.length)];
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public MapCodec<BlockAgeProcessor> codec() {
        return MAP_CODEC;
    }
}
