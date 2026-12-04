package net.minecraft.world.level.levelgen.structure;

import java.util.Optional;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/SinglePieceStructure.class */
public abstract class SinglePieceStructure extends Structure {
    private final PieceConstructor constructor;
    private final int width;
    private final int depth;

    /* JADX INFO: Access modifiers changed from: protected */
    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/SinglePieceStructure$PieceConstructor.class */
    public interface PieceConstructor {
        StructurePiece construct(WorldgenRandom random, int x, int z);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public SinglePieceStructure(final PieceConstructor constructor, final int width, final int depth, final Structure.StructureSettings settings) {
        super(settings);
        this.constructor = constructor;
        this.width = width;
        this.depth = depth;
    }

    @Override // net.minecraft.world.level.levelgen.structure.Structure
    public Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
        if (!context.couldValidBiomeExistOnTopOfChunkCenter()) {
            return Optional.empty();
        }
        if (getLowestY(context, this.width, this.depth) < context.chunkGenerator().getSeaLevel()) {
            return Optional.empty();
        }
        return onTopOfChunkCenterWithoutBiomeCheck(context, Heightmap.Types.WORLD_SURFACE_WG, builder -> {
            generatePieces(builder, context);
        });
    }

    private void generatePieces(final StructurePiecesBuilder builder, final Structure.GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        builder.addPiece(this.constructor.construct(context.random(), chunkPos.getMinBlockX(), chunkPos.getMinBlockZ()));
    }
}
