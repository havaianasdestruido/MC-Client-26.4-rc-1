package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/BlockIgnoreProcessor.class */
public class BlockIgnoreProcessor implements StructureProcessor {
    private static final Codec<Block> WEIRD_BLOCK_STATE_CODEC = BlockState.CODEC.xmap((v0) -> {
        return v0.getBlock();
    }, (v0) -> {
        return v0.defaultBlockState();
    });
    public static final MapCodec<BlockIgnoreProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(WEIRD_BLOCK_STATE_CODEC.listOf().fieldOf(StructureTemplate.BLOCKS_TAG).forGetter(o -> {
            return o.toIgnore;
        })).apply(i, BlockIgnoreProcessor::new);
    });
    public static final BlockIgnoreProcessor STRUCTURE_BLOCK = new BlockIgnoreProcessor(ImmutableList.of(Blocks.STRUCTURE_BLOCK));
    public static final BlockIgnoreProcessor AIR = new BlockIgnoreProcessor(ImmutableList.of(Blocks.AIR));
    public static final BlockIgnoreProcessor STRUCTURE_AND_AIR = new BlockIgnoreProcessor(ImmutableList.of(Blocks.AIR, Blocks.STRUCTURE_BLOCK));
    private final ImmutableList<Block> toIgnore;

    public BlockIgnoreProcessor(final List<Block> toIgnore) {
        this.toIgnore = ImmutableList.copyOf(toIgnore);
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos targetPosition, final BlockPos referencePos, final BlockPos templateRelativePos, final StructureTemplate.StructureBlockInfo processedBlockInfo, final StructurePlaceSettings settings) {
        if (this.toIgnore.contains(processedBlockInfo.state().getBlock())) {
            return null;
        }
        return processedBlockInfo;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public MapCodec<BlockIgnoreProcessor> codec() {
        return MAP_CODEC;
    }
}
