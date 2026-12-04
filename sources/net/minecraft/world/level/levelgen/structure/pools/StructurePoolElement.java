package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.CornerConstraint;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/StructurePoolElement.class */
public abstract class StructurePoolElement {
    public static final Codec<StructurePoolElement> CODEC = BuiltInRegistries.STRUCTURE_POOL_ELEMENT.byNameCodec().dispatch("element_type", (v0) -> {
        return v0.getType();
    }, (v0) -> {
        return v0.codec();
    });
    private static final Holder<StructureProcessorList> EMPTY = Holder.direct(new StructureProcessorList(List.of()));
    private volatile StructureTemplatePool.Projection projection;
    private volatile Optional<CornerConstraint> cornerConstraint;

    public abstract Vec3i getSize(StructureTemplateManager structureTemplateManager, Rotation rotation);

    public abstract List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(StructureTemplateManager structureTemplateManager, BlockPos position, Rotation rotation, RandomSource random);

    public abstract BoundingBox getBoundingBox(StructureTemplateManager structureTemplateManager, BlockPos position, Rotation rotation);

    public abstract boolean place(final StructureTemplateManager structureTemplateManager, final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final BlockPos position, final BlockPos referencePos, final Rotation rotation, final BoundingBox chunkBB, final RandomSource random, final LiquidSettings liquidSettings, final boolean keepJigsaws);

    public abstract StructurePoolElementType<?> getType();

    /* JADX INFO: Access modifiers changed from: protected */
    public static <E extends StructurePoolElement> RecordCodecBuilder<E, StructureTemplatePool.Projection> projectionCodec() {
        return StructureTemplatePool.Projection.CODEC.fieldOf("projection").forGetter((v0) -> {
            return v0.getProjection();
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static <E extends StructurePoolElement> RecordCodecBuilder<E, Optional<CornerConstraint>> cornerConstraintCodec() {
        return CornerConstraint.CODEC.optionalFieldOf("corner_constraint").forGetter((v0) -> {
            return v0.getCornerConstraint();
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public StructurePoolElement(final StructureTemplatePool.Projection projection, final Optional<CornerConstraint> cornerConstraint) {
        this.projection = projection;
        this.cornerConstraint = cornerConstraint;
    }

    public void handleDataMarker(final LevelAccessor level, final StructureTemplate.StructureBlockInfo dataMarker, final BlockPos position, final Rotation rotation, final RandomSource random, final BoundingBox chunkBB) {
    }

    public StructurePoolElement setProjection(final StructureTemplatePool.Projection projection) {
        this.projection = projection;
        return this;
    }

    public StructureTemplatePool.Projection getProjection() {
        StructureTemplatePool.Projection projection = this.projection;
        if (projection == null) {
            throw new IllegalStateException();
        }
        return projection;
    }

    public Optional<CornerConstraint> getCornerConstraint() {
        return this.cornerConstraint;
    }

    public int getGroundLevelDelta() {
        return 1;
    }

    public static Function<StructureTemplatePool.Projection, EmptyPoolElement> empty() {
        return p -> {
            return EmptyPoolElement.INSTANCE;
        };
    }

    public static Function<StructureTemplatePool.Projection, LegacySinglePoolElement> legacy(final String location) {
        return p -> {
            return new LegacySinglePoolElement(Either.left(Identifier.parse(location)), EMPTY, p, Optional.empty(), Optional.empty());
        };
    }

    public static Function<StructureTemplatePool.Projection, LegacySinglePoolElement> legacy(final String location, final Holder<StructureProcessorList> processors) {
        return p -> {
            return new LegacySinglePoolElement(Either.left(Identifier.parse(location)), processors, p, Optional.empty(), Optional.empty());
        };
    }

    public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String location) {
        return p -> {
            return new SinglePoolElement(Either.left(Identifier.parse(location)), EMPTY, p, Optional.empty(), Optional.empty());
        };
    }

    public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String location, final Holder<StructureProcessorList> processors) {
        return p -> {
            return new SinglePoolElement(Either.left(Identifier.parse(location)), processors, p, Optional.empty(), Optional.empty());
        };
    }

    public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String location, final LiquidSettings overrideLiquidSettings) {
        return p -> {
            return new SinglePoolElement(Either.left(Identifier.parse(location)), EMPTY, p, Optional.of(overrideLiquidSettings), Optional.empty());
        };
    }

    public static Function<StructureTemplatePool.Projection, SinglePoolElement> single(final String location, final Holder<StructureProcessorList> processors, final LiquidSettings overrideLiquidSettings) {
        return p -> {
            return new SinglePoolElement(Either.left(Identifier.parse(location)), processors, p, Optional.of(overrideLiquidSettings), Optional.empty());
        };
    }

    public static Function<StructureTemplatePool.Projection, FeaturePoolElement> feature(final Holder<PlacedFeature> feature) {
        return p -> {
            return new FeaturePoolElement(feature, p, Optional.empty());
        };
    }

    public static Function<StructureTemplatePool.Projection, ListPoolElement> list(final List<Function<StructureTemplatePool.Projection, ? extends StructurePoolElement>> elements) {
        return p -> {
            return new ListPoolElement((List) elements.stream().map(e -> {
                return (StructurePoolElement) e.apply(p);
            }).collect(Collectors.toList()), p, Optional.empty());
        };
    }
}
