package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.SharedConstants;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/JigsawReplacementProcessor.class */
public class JigsawReplacementProcessor implements StructureProcessor {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<JigsawReplacementProcessor> MAP_CODEC = MapCodec.unit(() -> {
        return INSTANCE;
    });
    public static final JigsawReplacementProcessor INSTANCE = new JigsawReplacementProcessor();

    private JigsawReplacementProcessor() {
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos targetPosition, final BlockPos referencePos, final BlockPos templateRelativePos, final StructureTemplate.StructureBlockInfo processedBlockInfo, final StructurePlaceSettings settings) {
        BlockState state = processedBlockInfo.state();
        if (!state.is((BlockState) Blocks.JIGSAW) || SharedConstants.DEBUG_KEEP_JIGSAW_BLOCKS_DURING_STRUCTURE_GEN) {
            return processedBlockInfo;
        }
        if (processedBlockInfo.nbt() == null) {
            LOGGER.warn("Jigsaw block at {} is missing nbt, will not replace", targetPosition);
            return processedBlockInfo;
        }
        String stateString = processedBlockInfo.nbt().getStringOr(JigsawBlockEntity.FINAL_STATE, JigsawBlockEntity.DEFAULT_FINAL_STATE);
        try {
            BlockStateParser.BlockResult result = BlockStateParser.parseForBlock((HolderGetter<Block>) level.holderLookup(Registries.BLOCK), stateString, true);
            BlockState blockState = result.blockState();
            if (blockState.is((BlockState) Blocks.STRUCTURE_VOID)) {
                return null;
            }
            return new StructureTemplate.StructureBlockInfo(processedBlockInfo.pos(), blockState, null);
        } catch (CommandSyntaxException e) {
            LOGGER.error("Failed to parse jigsaw replacement state '{}' at {}: {}", new Object[]{stateString, targetPosition, e.getMessage()});
            return null;
        }
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public MapCodec<JigsawReplacementProcessor> codec() {
        return MAP_CODEC;
    }
}
