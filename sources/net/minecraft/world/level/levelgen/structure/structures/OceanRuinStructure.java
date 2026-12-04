package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/OceanRuinStructure.class */
public class OceanRuinStructure extends Structure {
    public static final MapCodec<OceanRuinStructure> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(settingsCodec(i), Type.CODEC.fieldOf("biome_temp").forGetter(c -> {
            return c.biomeTemp;
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("large_probability").forGetter(c2 -> {
            return Float.valueOf(c2.largeProbability);
        }), Codec.floatRange(0.0f, 1.0f).fieldOf("cluster_probability").forGetter(c3 -> {
            return Float.valueOf(c3.clusterProbability);
        })).apply(i, (v1, v2, v3, v4) -> {
            return new OceanRuinStructure(v1, v2, v3, v4);
        });
    });
    public final Type biomeTemp;
    public final float largeProbability;
    public final float clusterProbability;

    public OceanRuinStructure(final Structure.StructureSettings settings, final Type biomeTemp, final float largeProbability, final float clusterProbability) {
        super(settings);
        this.biomeTemp = biomeTemp;
        this.largeProbability = largeProbability;
        this.clusterProbability = clusterProbability;
    }

    @Override // net.minecraft.world.level.levelgen.structure.Structure
    public Optional<Structure.GenerationStub> findGenerationPoint(final Structure.GenerationContext context) {
        return onTopOfChunkCenter(context, Heightmap.Types.OCEAN_FLOOR_WG, builder -> {
            generatePieces(builder, context);
        });
    }

    private void generatePieces(final StructurePiecesBuilder builder, final Structure.GenerationContext context) {
        BlockPos offset = new BlockPos(context.chunkPos().getMinBlockX(), 90, context.chunkPos().getMinBlockZ());
        Rotation rotation = Rotation.getRandom(context.random());
        OceanRuinPieces.addPieces(context.structureTemplateManager(), offset, rotation, builder, context.random(), this);
    }

    @Override // net.minecraft.world.level.levelgen.structure.Structure
    public StructureType<?> type() {
        return StructureType.OCEAN_RUIN;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/OceanRuinStructure$Type.class */
    public enum Type implements StringRepresentable {
        WARM("warm"),
        COLD("cold");
        
        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);
        @Deprecated
        public static final Codec<Type> LEGACY_CODEC = ExtraCodecs.legacyEnum(Type::valueOf);
        private final String name;

        Type(final String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}
