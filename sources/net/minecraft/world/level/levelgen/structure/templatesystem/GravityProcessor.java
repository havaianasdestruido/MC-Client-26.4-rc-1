package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/GravityProcessor.class */
public class GravityProcessor implements StructureProcessor {
    public static final MapCodec<GravityProcessor> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(Heightmap.Types.CODEC.optionalFieldOf("heightmap", Heightmap.Types.WORLD_SURFACE_WG).forGetter(p -> {
            return p.heightmap;
        }), Codec.INT.optionalFieldOf("offset", 0).forGetter(p2 -> {
            return Integer.valueOf(p2.offset);
        })).apply(i, (v1, v2) -> {
            return new GravityProcessor(v1, v2);
        });
    });
    private final Heightmap.Types heightmap;
    private final int offset;

    public GravityProcessor(final Heightmap.Types heightmap, final int offset) {
        this.heightmap = heightmap;
        this.offset = offset;
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public StructureTemplate.StructureBlockInfo processBlock(final LevelReader level, final BlockPos targetPosition, final BlockPos referencePos, final BlockPos templateRelativePos, final StructureTemplate.StructureBlockInfo processedBlockInfo, final StructurePlaceSettings settings) {
        Heightmap.Types heightmap;
        if (level instanceof ServerLevel) {
            if (this.heightmap == Heightmap.Types.WORLD_SURFACE_WG) {
                heightmap = Heightmap.Types.WORLD_SURFACE;
            } else if (this.heightmap == Heightmap.Types.OCEAN_FLOOR_WG) {
                heightmap = Heightmap.Types.OCEAN_FLOOR;
            } else {
                heightmap = this.heightmap;
            }
        } else {
            heightmap = this.heightmap;
        }
        BlockPos pos = processedBlockInfo.pos();
        int height = level.getHeight(heightmap, pos.getX(), pos.getZ()) + this.offset;
        int delta = templateRelativePos.getY();
        return new StructureTemplate.StructureBlockInfo(new BlockPos(pos.getX(), height + delta, pos.getZ()), processedBlockInfo.state(), processedBlockInfo.nbt());
    }

    @Override // net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
    public MapCodec<GravityProcessor> codec() {
        return MAP_CODEC;
    }
}
