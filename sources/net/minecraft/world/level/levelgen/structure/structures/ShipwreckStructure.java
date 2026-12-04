package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.structures.ShipwreckPieces;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/ShipwreckStructure.class */
public class ShipwreckStructure extends Structure {
    public static final MapCodec<ShipwreckStructure> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(settingsCodec(i), Codec.BOOL.fieldOf("is_beached").forGetter(s -> {
            return Boolean.valueOf(s.isBeached);
        })).apply(i, (v1, v2) -> {
            return new ShipwreckStructure(v1, v2);
        });
    });
    public final boolean isBeached;

    public ShipwreckStructure(final Structure.StructureSettings settings, final boolean isBeached) {
        super(settings);
        this.isBeached = isBeached;
    }

    @Override // net.minecraft.world.level.levelgen.structure.Structure
    public Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
        Heightmap.Types type = this.isBeached ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.OCEAN_FLOOR_WG;
        return onTopOfChunkCenter(context, type, builder -> {
            generatePieces(builder, context);
        });
    }

    private void generatePieces(final StructurePiecesBuilder builder, final Structure.GenerationContext context) {
        int height;
        Rotation rotation = Rotation.getRandom(context.random());
        BlockPos offset = new BlockPos(context.chunkPos().getMinBlockX(), 90, context.chunkPos().getMinBlockZ());
        ShipwreckPieces.ShipwreckPiece piece = ShipwreckPieces.addRandomPiece(context.structureTemplateManager(), offset, rotation, builder, context.random(), this.isBeached);
        if (piece.isTooBigToFitInWorldGenRegion()) {
            BoundingBox bb = piece.getBoundingBox();
            if (this.isBeached) {
                int minY = Structure.getLowestY(context, bb.minX(), bb.getXSpan(), bb.minZ(), bb.getZSpan());
                height = piece.calculateBeachedPosition(minY, context.random());
            } else {
                height = Structure.getMeanFirstOccupiedHeight(context, bb.minX(), bb.getXSpan(), bb.minZ(), bb.getZSpan());
            }
            piece.adjustPositionHeight(height);
        }
    }

    @Override // net.minecraft.world.level.levelgen.structure.Structure
    public StructureType<?> type() {
        return StructureType.SHIPWRECK;
    }
}
