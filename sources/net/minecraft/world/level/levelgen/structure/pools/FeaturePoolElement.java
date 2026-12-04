package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.CornerConstraint;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/FeaturePoolElement.class */
public class FeaturePoolElement extends StructurePoolElement {
    public static final MapCodec<FeaturePoolElement> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(PlacedFeature.CODEC.fieldOf("feature").forGetter(e -> {
            return e.feature;
        }), projectionCodec(), cornerConstraintCodec()).apply(i, FeaturePoolElement::new);
    });
    private final Holder<PlacedFeature> feature;

    /* JADX INFO: Access modifiers changed from: protected */
    public FeaturePoolElement(final Holder<PlacedFeature> feature, final StructureTemplatePool.Projection projection, final Optional<CornerConstraint> cornerConstraint) {
        super(projection, cornerConstraint);
        this.feature = feature;
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public Vec3i getSize(final StructureTemplateManager structureTemplateManager, final Rotation rotation) {
        return Vec3i.ZERO;
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(final StructureTemplateManager structureTemplateManager, final BlockPos position, final Rotation rotation, final RandomSource random) {
        return List.of(new StructureTemplate.JigsawBlockInfo(position, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(Direction.DOWN, Direction.SOUTH)), JigsawBlockEntity.JointType.ROLLABLE, null, Pools.EMPTY, JigsawBlockEntity.EMPTY_ID, 0, 0));
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public BoundingBox getBoundingBox(final StructureTemplateManager structureTemplateManager, final BlockPos position, final Rotation rotation) {
        Vec3i size = getSize(structureTemplateManager, rotation);
        return new BoundingBox(position.getX(), position.getY(), position.getZ(), position.getX() + size.getX(), position.getY() + size.getY(), position.getZ() + size.getZ());
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public boolean place(final StructureTemplateManager structureTemplateManager, final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final BlockPos position, final BlockPos referencePos, final Rotation rotation, final BoundingBox chunkBB, final RandomSource random, final LiquidSettings liquidSettings, final boolean keepJigsaws) {
        return this.feature.value().place(level, generator, random, position);
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public StructurePoolElementType<?> getType() {
        return StructurePoolElementType.FEATURE;
    }

    public String toString() {
        return "Feature[" + String.valueOf(this.feature) + "]";
    }
}
