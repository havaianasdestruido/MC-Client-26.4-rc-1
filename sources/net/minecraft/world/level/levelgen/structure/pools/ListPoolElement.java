package net.minecraft.world.level.levelgen.structure.pools;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.CornerConstraint;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/pools/ListPoolElement.class */
public class ListPoolElement extends StructurePoolElement {
    public static final MapCodec<ListPoolElement> CODEC = RecordCodecBuilder.mapCodec(i -> {
        return i.group(StructurePoolElement.CODEC.listOf().fieldOf("elements").forGetter(e -> {
            return e.elements;
        }), projectionCodec(), cornerConstraintCodec()).apply(i, ListPoolElement::new);
    });
    private final List<StructurePoolElement> elements;

    public ListPoolElement(final List<StructurePoolElement> elements, final StructureTemplatePool.Projection projection, final Optional<CornerConstraint> cornerConstraint) {
        super(projection, cornerConstraint);
        if (elements.isEmpty()) {
            throw new IllegalArgumentException("Elements are empty");
        }
        this.elements = elements;
        setProjectionOnEachElement(projection);
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public Vec3i getSize(final StructureTemplateManager structureTemplateManager, final Rotation rotation) {
        int sizeX = 0;
        int sizeY = 0;
        int sizeZ = 0;
        for (StructurePoolElement element : this.elements) {
            Vec3i size = element.getSize(structureTemplateManager, rotation);
            sizeX = Math.max(sizeX, size.getX());
            sizeY = Math.max(sizeY, size.getY());
            sizeZ = Math.max(sizeZ, size.getZ());
        }
        return new Vec3i(sizeX, sizeY, sizeZ);
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(final StructureTemplateManager structureTemplateManager, final BlockPos position, final Rotation rotation, final RandomSource random) {
        return this.elements.get(0).getShuffledJigsawBlocks(structureTemplateManager, position, rotation, random);
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public BoundingBox getBoundingBox(final StructureTemplateManager structureTemplateManager, final BlockPos position, final Rotation rotation) {
        Stream<R> map = this.elements.stream().filter(e -> {
            return e != EmptyPoolElement.INSTANCE;
        }).map(e2 -> {
            return e2.getBoundingBox(structureTemplateManager, position, rotation);
        });
        Objects.requireNonNull(map);
        return BoundingBox.encapsulatingBoxes(this::iterator).orElseThrow(() -> {
            return new IllegalStateException("Unable to calculate boundingbox for ListPoolElement");
        });
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public boolean place(final StructureTemplateManager structureTemplateManager, final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final BlockPos position, final BlockPos referencePos, final Rotation rotation, final BoundingBox chunkBB, final RandomSource random, final LiquidSettings liquidSettings, final boolean keepJigsaws) {
        for (StructurePoolElement element : this.elements) {
            if (!element.place(structureTemplateManager, level, structureManager, generator, position, referencePos, rotation, chunkBB, random, liquidSettings, keepJigsaws)) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public StructurePoolElementType<?> getType() {
        return StructurePoolElementType.LIST;
    }

    @Override // net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
    public StructurePoolElement setProjection(final StructureTemplatePool.Projection projection) {
        super.setProjection(projection);
        setProjectionOnEachElement(projection);
        return this;
    }

    public String toString() {
        return "List[" + ((String) this.elements.stream().map((v0) -> {
            return v0.toString();
        }).collect(Collectors.joining(ComponentUtils.DEFAULT_SEPARATOR_TEXT))) + "]";
    }

    private void setProjectionOnEachElement(final StructureTemplatePool.Projection projection) {
        this.elements.forEach(k -> {
            k.setProjection(projection);
        });
    }

    @VisibleForTesting
    public List<StructurePoolElement> getElements() {
        return this.elements;
    }
}
