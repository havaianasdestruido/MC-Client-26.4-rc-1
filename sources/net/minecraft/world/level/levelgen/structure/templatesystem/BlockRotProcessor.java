package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/BlockRotProcessor.class */
public class BlockRotProcessor implements StructureProcessor {
    public static final MapCodec<BlockRotProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(RegistryCodecs.holderSet(Registries.BLOCK).optionalFieldOf("rottable_blocks").forGetter(t -> {
            return t.rottableBlocks;
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("integrity").forGetter(t2 -> {
            return Float.valueOf(t2.integrity);
        })).apply(i, (v1, v2) -> {
            return new BlockRotProcessor(v1, v2);
        });
    });
    private final Optional<HolderSet<Block>> rottableBlocks;
    private final float integrity;

    public BlockRotProcessor(final HolderSet<Block> tag, final float integrity) {
        this(Optional.of(tag), integrity);
    }

    public BlockRotProcessor(final float integrity) {
        this(Optional.empty(), integrity);
    }

    private BlockRotProcessor(final Optional<HolderSet<Block>> blockTagKey, final float integrity) {
        this.integrity = integrity;
        this.rottableBlocks = blockTagKey;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos targetPosition, final BlockPos referencePos, final BlockPos templateRelativePos, final StructureTemplate.StructureBlockInfo processedBlockInfo, final StructurePlaceSettings settings) {
        RandomSource random = settings.getRandom(processedBlockInfo.pos());
        if ((this.rottableBlocks.isPresent() && !processedBlockInfo.state().is((HolderSet) this.rottableBlocks.get())) || random.nextFloat() <= this.integrity) {
            return processedBlockInfo;
        }
        return null;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public MapCodec<BlockRotProcessor> codec() {
        return MAP_CODEC;
    }
}
