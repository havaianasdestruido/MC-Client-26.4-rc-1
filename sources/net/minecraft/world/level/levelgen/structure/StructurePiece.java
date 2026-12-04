package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootTable;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/StructurePiece.class */
public abstract class StructurePiece {
    protected BoundingBox boundingBox;
    private Direction orientation;
    private Mirror mirror;
    private Rotation rotation;
    protected int genDepth;
    private final StructurePieceType type;
    protected static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();
    private static final Set<Block> SHAPE_CHECK_BLOCKS = ImmutableSet.builder().add(Blocks.NETHER_BRICK_FENCE).add(Blocks.TORCH).add(Blocks.WALL_TORCH).add(Blocks.OAK_FENCE).add(Blocks.SPRUCE_FENCE).add(Blocks.DARK_OAK_FENCE).add(Blocks.PALE_OAK_FENCE).add(Blocks.ACACIA_FENCE).add(Blocks.BIRCH_FENCE).add(Blocks.JUNGLE_FENCE).add(Blocks.LADDER).add(Blocks.IRON_BARS).build();

    protected abstract void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag);

    public abstract void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox chunkBB, final ChunkPos chunkPos, final BlockPos referencePos);

    /* JADX INFO: Access modifiers changed from: protected */
    public StructurePiece(final StructurePieceType type, final int genDepth, final BoundingBox boundingBox) {
        this.type = type;
        this.genDepth = genDepth;
        this.boundingBox = boundingBox;
    }

    public StructurePiece(final StructurePieceType type, final CompoundTag tag) {
        this(type, tag.getIntOr("GD", 0), (BoundingBox) tag.read("BB", BoundingBox.CODEC).orElseThrow());
        int orientation = tag.getIntOr("O", 0);
        setOrientation(orientation == -1 ? null : Direction.from2DDataValue(orientation));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static BoundingBox makeBoundingBox(final int x, final int y, final int z, final Direction direction, final int width, final int height, final int depth) {
        if (direction.getAxis() == Direction.Axis.Z) {
            return new BoundingBox(x, y, z, (x + width) - 1, (y + height) - 1, (z + depth) - 1);
        }
        return new BoundingBox(x, y, z, (x + depth) - 1, (y + height) - 1, (z + width) - 1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static Direction getRandomHorizontalDirection(final RandomSource random) {
        return Direction.Plane.HORIZONTAL.getRandomDirection(random);
    }

    public final CompoundTag createTag(final StructurePieceSerializationContext context) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", BuiltInRegistries.STRUCTURE_PIECE.getKey(getType()).toString());
        tag.store("BB", (Codec<Codec<BoundingBox>>) BoundingBox.CODEC, (Codec<BoundingBox>) this.boundingBox);
        Direction orientation = getOrientation();
        tag.putInt("O", orientation == null ? -1 : orientation.get2DDataValue());
        tag.putInt("GD", this.genDepth);
        addAdditionalSaveData(context, tag);
        return tag;
    }

    public void addChildren(final StructurePiece startPiece, final StructurePiecesBuilder builder, final RandomSource random) {
    }

    public BoundingBox getBoundingBox() {
        return this.boundingBox;
    }

    public int getGenDepth() {
        return this.genDepth;
    }

    public void setGenDepth(final int genDepth) {
        this.genDepth = genDepth;
    }

    public boolean isCloseToChunk(final ChunkPos pos, final int distance) {
        int cx = pos.getMinBlockX();
        int cz = pos.getMinBlockZ();
        return this.boundingBox.intersects(cx - distance, cz - distance, cx + 15 + distance, cz + 15 + distance);
    }

    public BlockPos getLocatorPosition() {
        return this.boundingBox.getCenter();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockPos.MutableBlockPos getWorldPos(final int x, final int y, final int z) {
        return new BlockPos.MutableBlockPos(getWorldX(x, z), getWorldY(y), getWorldZ(x, z));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getWorldX(final int x, final int z) {
        Direction orientation = getOrientation();
        if (orientation == null) {
            return x;
        }
        switch (orientation) {
            case NORTH:
            case SOUTH:
                return this.boundingBox.minX() + x;
            case WEST:
                return this.boundingBox.maxX() - z;
            case EAST:
                return this.boundingBox.minX() + z;
            default:
                return x;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getWorldY(final int y) {
        if (getOrientation() == null) {
            return y;
        }
        return y + this.boundingBox.minY();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getWorldZ(final int x, final int z) {
        Direction orientation = getOrientation();
        if (orientation == null) {
            return z;
        }
        switch (orientation) {
            case NORTH:
                return this.boundingBox.maxZ() - z;
            case SOUTH:
                return this.boundingBox.minZ() + z;
            case WEST:
            case EAST:
                return this.boundingBox.minZ() + x;
            default:
                return z;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void placeBlock(final WorldGenLevel level, BlockState blockState, final int x, final int y, final int z, final BoundingBox chunkBB) {
        BlockPos pos = getWorldPos(x, y, z);
        if (!chunkBB.isInside(pos) || !canBeReplaced(level, x, y, z, chunkBB)) {
            return;
        }
        if (this.mirror != Mirror.NONE) {
            blockState = blockState.mirror(this.mirror);
        }
        if (this.rotation != Rotation.NONE) {
            blockState = blockState.rotate(this.rotation);
        }
        level.setBlock(pos, blockState, 2);
        FluidState fluidState = level.getFluidState(pos);
        if (!fluidState.isEmpty()) {
            level.scheduleTick(pos, fluidState.getType(), 0);
        }
        if (SHAPE_CHECK_BLOCKS.contains(blockState.getBlock())) {
            level.getChunk(pos).markPosForPostProcessing(pos);
        }
    }

    protected boolean canBeReplaced(final LevelReader level, final int x, final int y, final int z, final BoundingBox chunkBB) {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BlockState getBlock(final BlockGetter level, final int x, final int y, final int z, final BoundingBox chunkBB) {
        BlockPos blockPos = getWorldPos(x, y, z);
        if (!chunkBB.isInside(blockPos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return level.getBlockState(blockPos);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isInterior(final LevelReader level, final int x, final int y, final int z, final BoundingBox chunkBB) {
        BlockPos pos = getWorldPos(x, y + 1, z);
        return chunkBB.isInside(pos) && pos.getY() < level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, pos.getX(), pos.getZ());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void generateAirBox(final WorldGenLevel level, final BoundingBox chunkBB, final int x0, final int y0, final int z0, final int x1, final int y1, final int z1) {
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    placeBlock(level, Blocks.AIR.defaultBlockState(), x, y, z, chunkBB);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void generateBox(final WorldGenLevel level, final BoundingBox chunkBB, final int x0, final int y0, final int z0, final int x1, final int y1, final int z1, final BlockState edgeBlock, final BlockState fillBlock, final boolean skipAir) {
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    if (!skipAir || !getBlock(level, x, y, z, chunkBB).isAir()) {
                        if (y == y0 || y == y1 || x == x0 || x == x1 || z == z0 || z == z1) {
                            placeBlock(level, edgeBlock, x, y, z, chunkBB);
                        } else {
                            placeBlock(level, fillBlock, x, y, z, chunkBB);
                        }
                    }
                }
            }
        }
    }

    protected void generateBox(final WorldGenLevel level, final BoundingBox chunkBB, final BoundingBox boxBB, final BlockState edgeBlock, final BlockState fillBlock, final boolean skipAir) {
        generateBox(level, chunkBB, boxBB.minX(), boxBB.minY(), boxBB.minZ(), boxBB.maxX(), boxBB.maxY(), boxBB.maxZ(), edgeBlock, fillBlock, skipAir);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void generateBox(final WorldGenLevel level, final BoundingBox chunkBB, final int x0, final int y0, final int z0, final int x1, final int y1, final int z1, final boolean skipAir, final RandomSource random, final BlockSelector selector) {
        int y = y0;
        while (y <= y1) {
            int x = x0;
            while (x <= x1) {
                int z = z0;
                while (z <= z1) {
                    if (!skipAir || !getBlock(level, x, y, z, chunkBB).isAir()) {
                        selector.next(random, x, y, z, y == y0 || y == y1 || x == x0 || x == x1 || z == z0 || z == z1);
                        placeBlock(level, selector.getNext(), x, y, z, chunkBB);
                    }
                    z++;
                }
                x++;
            }
            y++;
        }
    }

    protected void generateBox(final WorldGenLevel level, final BoundingBox chunkBB, final BoundingBox boxBB, final boolean skipAir, final RandomSource random, final BlockSelector selector) {
        generateBox(level, chunkBB, boxBB.minX(), boxBB.minY(), boxBB.minZ(), boxBB.maxX(), boxBB.maxY(), boxBB.maxZ(), skipAir, random, selector);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void generateMaybeBox(final WorldGenLevel level, final BoundingBox chunkBB, final RandomSource random, final float probability, final int x0, final int y0, final int z0, final int x1, final int y1, final int z1, final BlockState edgeBlock, final BlockState fillBlock, final boolean skipAir, final boolean hasToBeInside) {
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    if (random.nextFloat() <= probability && ((!skipAir || !getBlock(level, x, y, z, chunkBB).isAir()) && (!hasToBeInside || isInterior(level, x, y, z, chunkBB)))) {
                        if (y == y0 || y == y1 || x == x0 || x == x1 || z == z0 || z == z1) {
                            placeBlock(level, edgeBlock, x, y, z, chunkBB);
                        } else {
                            placeBlock(level, fillBlock, x, y, z, chunkBB);
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void maybeGenerateBlock(final WorldGenLevel level, final BoundingBox chunkBB, final RandomSource random, final float probability, final int x, final int y, final int z, final BlockState blockState) {
        if (random.nextFloat() < probability) {
            placeBlock(level, blockState, x, y, z, chunkBB);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void generateUpperHalfSphere(final WorldGenLevel level, final BoundingBox chunkBB, final int x0, final int y0, final int z0, final int x1, final int y1, final int z1, final BlockState fillBlock, final boolean skipAir) {
        float diagX = (x1 - x0) + 1;
        float diagY = (y1 - y0) + 1;
        float diagZ = (z1 - z0) + 1;
        float cx = x0 + (diagX / 2.0f);
        float cz = z0 + (diagZ / 2.0f);
        for (int y = y0; y <= y1; y++) {
            float normalizedYDistance = (y - y0) / diagY;
            for (int x = x0; x <= x1; x++) {
                float normalizedXDistance = (x - cx) / (diagX * 0.5f);
                for (int z = z0; z <= z1; z++) {
                    float normalizedZDistance = (z - cz) / (diagZ * 0.5f);
                    if (!skipAir || !getBlock(level, x, y, z, chunkBB).isAir()) {
                        float dist = (normalizedXDistance * normalizedXDistance) + (normalizedYDistance * normalizedYDistance) + (normalizedZDistance * normalizedZDistance);
                        if (dist <= 1.05f) {
                            placeBlock(level, fillBlock, x, y, z, chunkBB);
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void fillColumnDown(final WorldGenLevel level, final BlockState blockState, final int x, final int startY, final int z, final BoundingBox chunkBB) {
        BlockPos.MutableBlockPos pos = getWorldPos(x, startY, z);
        if (!chunkBB.isInside(pos)) {
            return;
        }
        while (isReplaceableByStructures(level.getBlockState(pos)) && pos.getY() > level.getMinY() + 1) {
            level.setBlock(pos, blockState, 2);
            pos.move(Direction.DOWN);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isReplaceableByStructures(final BlockState state) {
        return state.isAir() || state.liquid() || state.is((BlockState) Blocks.GLOW_LICHEN) || state.is((BlockState) Blocks.SEAGRASS) || state.is((BlockState) Blocks.TALL_SEAGRASS);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean createChest(final WorldGenLevel level, final BoundingBox chunkBB, final RandomSource random, final int x, final int y, final int z, final ResourceKey<LootTable> lootTable) {
        return createChest(level, chunkBB, random, getWorldPos(x, y, z), lootTable, null);
    }

    /* JADX WARN: Code restructure failed: missing block: B:17:0x005a, code lost:
        if (r7 == null) goto L21;
     */
    /* JADX WARN: Code restructure failed: missing block: B:19:0x006b, code lost:
        return r6.setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, r7.getOpposite());
     */
    /* JADX WARN: Code restructure failed: missing block: B:20:0x006c, code lost:
        r8 = (net.minecraft.core.Direction) r6.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING);
        r9 = r5.relative(r8);
     */
    /* JADX WARN: Code restructure failed: missing block: B:21:0x008b, code lost:
        if (r4.getBlockState(r9).isSolidRender() == false) goto L24;
     */
    /* JADX WARN: Code restructure failed: missing block: B:22:0x008e, code lost:
        r8 = r8.getOpposite();
        r9 = r5.relative(r8);
     */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x00a8, code lost:
        if (r4.getBlockState(r9).isSolidRender() == false) goto L27;
     */
    /* JADX WARN: Code restructure failed: missing block: B:25:0x00ab, code lost:
        r8 = r8.getClockWise();
        r9 = r5.relative(r8);
     */
    /* JADX WARN: Code restructure failed: missing block: B:27:0x00c5, code lost:
        if (r4.getBlockState(r9).isSolidRender() == false) goto L30;
     */
    /* JADX WARN: Code restructure failed: missing block: B:28:0x00c8, code lost:
        r8 = r8.getOpposite();
        r0 = r5.relative(r8);
     */
    /* JADX WARN: Code restructure failed: missing block: B:30:0x00e3, code lost:
        return r6.setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, r8);
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static net.minecraft.world.level.block.state.BlockState reorient(final net.minecraft.world.level.BlockGetter r4, final net.minecraft.core.BlockPos r5, final net.minecraft.world.level.block.state.BlockState r6) {
        /*
            r0 = 0
            r7 = r0
            net.minecraft.core.Direction$Plane r0 = net.minecraft.core.Direction.Plane.HORIZONTAL
            java.util.Iterator r0 = r0.iterator()
            r8 = r0
        La:
            r0 = r8
            boolean r0 = r0.hasNext()
            if (r0 == 0) goto L59
            r0 = r8
            java.lang.Object r0 = r0.next()
            net.minecraft.core.Direction r0 = (net.minecraft.core.Direction) r0
            r9 = r0
            r0 = r5
            r1 = r9
            net.minecraft.core.BlockPos r0 = r0.relative(r1)
            r10 = r0
            r0 = r4
            r1 = r10
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            r11 = r0
            r0 = r11
            net.minecraft.world.level.block.Block r1 = net.minecraft.world.level.block.Blocks.CHEST
            boolean r0 = r0.is(r1)
            if (r0 == 0) goto L3f
            r0 = r6
            return r0
        L3f:
            r0 = r11
            boolean r0 = r0.isSolidRender()
            if (r0 == 0) goto L56
            r0 = r7
            if (r0 != 0) goto L51
            r0 = r9
            r7 = r0
            goto L56
        L51:
            r0 = 0
            r7 = r0
            goto L59
        L56:
            goto La
        L59:
            r0 = r7
            if (r0 == 0) goto L6c
            r0 = r6
            net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> r1 = net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING
            r2 = r7
            net.minecraft.core.Direction r2 = r2.getOpposite()
            java.lang.Object r0 = r0.setValue(r1, r2)
            net.minecraft.world.level.block.state.BlockState r0 = (net.minecraft.world.level.block.state.BlockState) r0
            return r0
        L6c:
            r0 = r6
            net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> r1 = net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING
            java.lang.Comparable r0 = r0.getValue(r1)
            net.minecraft.core.Direction r0 = (net.minecraft.core.Direction) r0
            r8 = r0
            r0 = r5
            r1 = r8
            net.minecraft.core.BlockPos r0 = r0.relative(r1)
            r9 = r0
            r0 = r4
            r1 = r9
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            boolean r0 = r0.isSolidRender()
            if (r0 == 0) goto L9d
            r0 = r8
            net.minecraft.core.Direction r0 = r0.getOpposite()
            r8 = r0
            r0 = r5
            r1 = r8
            net.minecraft.core.BlockPos r0 = r0.relative(r1)
            r9 = r0
        L9d:
            r0 = r4
            r1 = r9
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            boolean r0 = r0.isSolidRender()
            if (r0 == 0) goto Lba
            r0 = r8
            net.minecraft.core.Direction r0 = r0.getClockWise()
            r8 = r0
            r0 = r5
            r1 = r8
            net.minecraft.core.BlockPos r0 = r0.relative(r1)
            r9 = r0
        Lba:
            r0 = r4
            r1 = r9
            net.minecraft.world.level.block.state.BlockState r0 = r0.getBlockState(r1)
            boolean r0 = r0.isSolidRender()
            if (r0 == 0) goto Ld7
            r0 = r8
            net.minecraft.core.Direction r0 = r0.getOpposite()
            r8 = r0
            r0 = r5
            r1 = r8
            net.minecraft.core.BlockPos r0 = r0.relative(r1)
            r9 = r0
        Ld7:
            r0 = r6
            net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> r1 = net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING
            r2 = r8
            java.lang.Object r0 = r0.setValue(r1, r2)
            net.minecraft.world.level.block.state.BlockState r0 = (net.minecraft.world.level.block.state.BlockState) r0
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.StructurePiece.reorient(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState):net.minecraft.world.level.block.state.BlockState");
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean createChest(final ServerLevelAccessor level, final BoundingBox chunkBB, final RandomSource random, final BlockPos pos, final ResourceKey<LootTable> lootTable, BlockState blockState) {
        if (!chunkBB.isInside(pos) || level.getBlockState(pos).is((BlockState) Blocks.CHEST)) {
            return false;
        }
        if (blockState == null) {
            blockState = reorient(level, pos, Blocks.CHEST.defaultBlockState());
        }
        level.setBlock(pos, blockState, 2);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ChestBlockEntity) {
            ChestBlockEntity chestBlockEntity = (ChestBlockEntity) blockEntity;
            chestBlockEntity.setLootTable(lootTable, random.nextLong());
            return true;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean createDispenser(final WorldGenLevel level, final BoundingBox chunkBB, final RandomSource random, final int x, final int y, final int z, final Direction facing, final ResourceKey<LootTable> lootTable) {
        BlockPos pos = getWorldPos(x, y, z);
        if (chunkBB.isInside(pos) && !level.getBlockState(pos).is((BlockState) Blocks.DISPENSER)) {
            placeBlock(level, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, facing), x, y, z, chunkBB);
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof DispenserBlockEntity) {
                DispenserBlockEntity dispenserBlockEntity = (DispenserBlockEntity) blockEntity;
                dispenserBlockEntity.setLootTable(lootTable, random.nextLong());
                return true;
            }
            return true;
        }
        return false;
    }

    public void move(final int dx, final int dy, final int dz) {
        this.boundingBox.move(dx, dy, dz);
    }

    public static BoundingBox createBoundingBox(final Stream<StructurePiece> pieces) {
        Stream<R> map = pieces.map((v0) -> {
            return v0.getBoundingBox();
        });
        Objects.requireNonNull(map);
        return BoundingBox.encapsulatingBoxes(this::iterator).orElseThrow(() -> {
            return new IllegalStateException("Unable to calculate boundingbox without pieces");
        });
    }

    public static StructurePiece findCollisionPiece(final List<StructurePiece> pieces, final BoundingBox box) {
        for (StructurePiece piece : pieces) {
            if (piece.getBoundingBox().intersects(box)) {
                return piece;
            }
        }
        return null;
    }

    public Direction getOrientation() {
        return this.orientation;
    }

    public void setOrientation(final Direction orientation) {
        this.orientation = orientation;
        if (orientation == null) {
            this.rotation = Rotation.NONE;
            this.mirror = Mirror.NONE;
            return;
        }
        switch (orientation) {
            case SOUTH:
                this.mirror = Mirror.LEFT_RIGHT;
                this.rotation = Rotation.NONE;
                return;
            case WEST:
                this.mirror = Mirror.LEFT_RIGHT;
                this.rotation = Rotation.CLOCKWISE_90;
                return;
            case EAST:
                this.mirror = Mirror.NONE;
                this.rotation = Rotation.CLOCKWISE_90;
                return;
            default:
                this.mirror = Mirror.NONE;
                this.rotation = Rotation.NONE;
                return;
        }
    }

    public Rotation getRotation() {
        return this.rotation;
    }

    public Mirror getMirror() {
        return this.mirror;
    }

    public StructurePieceType getType() {
        return this.type;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/StructurePiece$BlockSelector.class */
    public static abstract class BlockSelector {
        protected BlockState next = Blocks.AIR.defaultBlockState();

        public abstract void next(RandomSource random, int worldX, int worldY, int worldZ, boolean isEdge);

        public BlockState getNext() {
            return this.next;
        }
    }
}
