package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/placement/DimensionOriginStructurePlacement.class */
public class DimensionOriginStructurePlacement implements StructurePlacement {
    public static final DimensionOriginStructurePlacement INSTANCE = new DimensionOriginStructurePlacement();
    public static final MapCodec<DimensionOriginStructurePlacement> CODEC = MapCodec.unit(INSTANCE);

    private DimensionOriginStructurePlacement() {
    }

    @Override // net.minecraft.world.level.levelgen.structure.placement.StructurePlacement
    public boolean isStructureChunk(final ChunkGeneratorStructureState state, final int sourceX, final int sourceZ) {
        ChunkPos origin = state.getDimensionOrigin();
        return origin.x() == sourceX && origin.z() == sourceZ;
    }

    @Override // net.minecraft.world.level.levelgen.structure.placement.StructurePlacement
    public MapCodec<DimensionOriginStructurePlacement> codec() {
        return CODEC;
    }
}
