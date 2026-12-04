package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.IdMapper;
import net.minecraft.core.Vec3i;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate.class */
public class StructureTemplate {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final StructureTemplate EMPTY = new StructureTemplate();
    public static final String PALETTE_TAG = "palette";
    public static final String PALETTE_LIST_TAG = "palettes";
    public static final String ENTITIES_TAG = "entities";
    public static final String BLOCKS_TAG = "blocks";
    public static final String BLOCK_TAG_POS = "pos";
    public static final String BLOCK_TAG_STATE = "state";
    public static final String BLOCK_TAG_NBT = "nbt";
    public static final String ENTITY_TAG_POS = "pos";
    public static final String ENTITY_TAG_BLOCKPOS = "blockPos";
    public static final String ENTITY_TAG_NBT = "nbt";
    public static final String SIZE_TAG = "size";
    private final List<Palette> palettes = new ArrayList();
    private final List<StructureEntityInfo> entityInfoList = new ArrayList();
    private Vec3i size = Vec3i.ZERO;
    private String author = "?";

    private StructureTemplate() {
    }

    public Vec3i getSize() {
        return this.size;
    }

    public String getAuthor() {
        return this.author;
    }

    public static StructureTemplate createFromWorld(final ServerLevel level, final BlockPos pos, final Vec3i structureSize, final String author, final boolean includeEntities, final List<Block> ignoreBlocks) {
        StructureTemplate template = new StructureTemplate();
        template.fillFromWorld(level, pos, structureSize, includeEntities, ignoreBlocks);
        template.author = author;
        return template;
    }

    private void fillFromWorld(final Level level, final BlockPos position, final Vec3i size, final boolean includeEntities, final List<Block> ignoreBlocks) {
        if (size.getX() < 1 || size.getY() < 1 || size.getZ() < 1) {
            return;
        }
        BlockPos corner2 = position.offset(size).offset(-1, -1, -1);
        List<StructureBlockInfo> fullBlockList = new ArrayList<>();
        List<StructureBlockInfo> blockEntitiesList = new ArrayList<>();
        List<StructureBlockInfo> otherBlocksList = new ArrayList<>();
        BlockPos minCorner = new BlockPos(Math.min(position.getX(), corner2.getX()), Math.min(position.getY(), corner2.getY()), Math.min(position.getZ(), corner2.getZ()));
        BlockPos maxCorner = new BlockPos(Math.max(position.getX(), corner2.getX()), Math.max(position.getY(), corner2.getY()), Math.max(position.getZ(), corner2.getZ()));
        this.size = size;
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(LOGGER);
        try {
            level.findBlocksIn(minCorner, maxCorner).filterState(state -> {
                return !ignoreBlocks.contains(state.getBlock());
            }).forEach(pos, state2 -> {
                StructureBlockInfo info;
                BlockPos relativePos = pos.subtract((Vec3i) minCorner);
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity != null) {
                    TagValueOutput output = TagValueOutput.createWithContext(reporter, level.registryAccess());
                    blockEntity.saveWithId(output);
                    info = new StructureBlockInfo(relativePos, state2, output.buildResult());
                } else {
                    info = new StructureBlockInfo(relativePos, state2, null);
                }
                addToLists(info, fullBlockList, blockEntitiesList, otherBlocksList);
            });
            List<StructureBlockInfo> blockInfoList = buildInfoList(fullBlockList, blockEntitiesList, otherBlocksList);
            this.palettes.clear();
            this.palettes.add(new Palette(blockInfoList));
            if (includeEntities) {
                fillEntityList(level, minCorner, maxCorner, reporter);
            } else {
                this.entityInfoList.clear();
            }
            reporter.close();
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    private static void addToLists(final StructureBlockInfo info, final List<StructureBlockInfo> fullBlockList, final List<StructureBlockInfo> blockEntitiesList, final List<StructureBlockInfo> otherBlocksList) {
        if (info.nbt != null) {
            blockEntitiesList.add(info);
        } else if (!info.state.getBlock().hasDynamicShape() && info.state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
            fullBlockList.add(info);
        } else {
            otherBlocksList.add(info);
        }
    }

    private static List<StructureBlockInfo> buildInfoList(final List<StructureBlockInfo> fullBlockList, final List<StructureBlockInfo> blockEntitiesList, final List<StructureBlockInfo> otherBlocksList) {
        Comparator<? super StructureBlockInfo> thenComparingInt = Comparator.comparingInt(o -> {
            return o.pos.getY();
        }).thenComparingInt(o2 -> {
            return o2.pos.getX();
        }).thenComparingInt(o3 -> {
            return o3.pos.getZ();
        });
        fullBlockList.sort(thenComparingInt);
        otherBlocksList.sort(thenComparingInt);
        blockEntitiesList.sort(thenComparingInt);
        List<StructureBlockInfo> blockInfoList = new ArrayList<>();
        blockInfoList.addAll(fullBlockList);
        blockInfoList.addAll(otherBlocksList);
        blockInfoList.addAll(blockEntitiesList);
        return blockInfoList;
    }

    private void fillEntityList(final Level level, final BlockPos minCorner, final BlockPos maxCorner, final ProblemReporter reporter) {
        BlockPos containing;
        List<Entity> entities = level.getEntitiesOfClass(Entity.class, AABB.encapsulatingFullBlocks(minCorner, maxCorner), input -> {
            return !(input instanceof Player);
        });
        this.entityInfoList.clear();
        for (Entity entity : entities) {
            Vec3 pos = new Vec3(entity.getX() - minCorner.getX(), entity.getY() - minCorner.getY(), entity.getZ() - minCorner.getZ());
            TagValueOutput output = TagValueOutput.createWithContext(reporter.forChild(entity.problemPath()), entity.registryAccess());
            entity.save(output);
            if (entity instanceof Painting) {
                Painting painting = (Painting) entity;
                containing = painting.getPos().subtract((Vec3i) minCorner);
            } else {
                containing = BlockPos.containing(pos);
            }
            BlockPos blockPos = containing;
            this.entityInfoList.add(new StructureEntityInfo(pos, blockPos, output.buildResult().copy()));
        }
    }

    public List<StructureBlockInfo> filterBlocks(final BlockPos position, final StructurePlaceSettings settings, final Block block) {
        return filterBlocks(position, settings, block, true);
    }

    public List<JigsawBlockInfo> getJigsaws(final BlockPos position, final Rotation rotation) {
        if (this.palettes.isEmpty()) {
            return new ArrayList();
        }
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation);
        List<JigsawBlockInfo> jigsaws = settings.getRandomPalette(this.palettes, position).jigsaws();
        List<JigsawBlockInfo> result = new ArrayList<>(jigsaws.size());
        for (JigsawBlockInfo jigsaw : jigsaws) {
            result.add(jigsaw.withInfo(calculateRelativePosition(settings, jigsaw.pos).offset((Vec3i) position), jigsaw.state.rotate(settings.getRotation())));
        }
        return result;
    }

    public ObjectArrayList<StructureBlockInfo> filterBlocks(final BlockPos position, final StructurePlaceSettings settings, final Block block, final boolean absolute) {
        ObjectArrayList<StructureBlockInfo> result = new ObjectArrayList<>();
        BoundingBox boundingBox = settings.getBoundingBox();
        if (this.palettes.isEmpty()) {
            return result;
        }
        for (StructureBlockInfo blockInfo : settings.getRandomPalette(this.palettes, position).blocks(block)) {
            BlockPos blockPos = absolute ? calculateRelativePosition(settings, blockInfo.pos).offset((Vec3i) position) : blockInfo.pos;
            if (boundingBox == null || boundingBox.isInside(blockPos)) {
                result.add(new StructureBlockInfo(blockPos, blockInfo.state.rotate(settings.getRotation()), blockInfo.nbt));
            }
        }
        return result;
    }

    public BlockPos calculateConnectedPosition(final StructurePlaceSettings settings1, final BlockPos connection1, final StructurePlaceSettings settings2, final BlockPos connection2) {
        BlockPos markerPos1 = calculateRelativePosition(settings1, connection1);
        BlockPos markerPos2 = calculateRelativePosition(settings2, connection2);
        return markerPos1.subtract((Vec3i) markerPos2);
    }

    public static BlockPos calculateRelativePosition(final StructurePlaceSettings settings, final BlockPos pos) {
        return transform(pos, settings.getMirror(), settings.getRotation(), settings.getRotationPivot());
    }

    public boolean placeInWorld(final ServerLevelAccessor level, final BlockPos position, final BlockPos referencePos, final StructurePlaceSettings settings, final RandomSource random, final int updateMode) {
        BlockEntity blockEntity;
        BlockEntity blockEntity2;
        if (this.palettes.isEmpty()) {
            return false;
        }
        List<StructureBlockInfo> blockInfoList = settings.getRandomPalette(this.palettes, position).blocks();
        if ((blockInfoList.isEmpty() && (settings.isIgnoreEntities() || this.entityInfoList.isEmpty())) || this.size.getX() < 1 || this.size.getY() < 1 || this.size.getZ() < 1) {
            return false;
        }
        BoundingBox boundingBox = settings.getBoundingBox();
        List<BlockPos> toFill = new ArrayList<>(settings.shouldApplyWaterlogging() ? blockInfoList.size() : 0);
        List<BlockPos> lockedFluids = new ArrayList<>(settings.shouldApplyWaterlogging() ? blockInfoList.size() : 0);
        List<Pair<BlockPos, CompoundTag>> placed = new ArrayList<>(blockInfoList.size());
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        List<StructureBlockInfo> processedBlockInfoList = processBlockInfos(level, position, referencePos, settings, blockInfoList);
        ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(LOGGER);
        try {
            for (StructureBlockInfo blockInfo : processedBlockInfoList) {
                BlockPos blockPos = blockInfo.pos;
                if (boundingBox == null || boundingBox.isInside(blockPos)) {
                    FluidState previousFluidState = settings.shouldApplyWaterlogging() ? level.getFluidState(blockPos) : null;
                    BlockState state = blockInfo.state.mirror(settings.getMirror()).rotate(settings.getRotation());
                    if (blockInfo.nbt != null) {
                        level.setBlock(blockPos, Blocks.BARRIER.defaultBlockState(), 820);
                    }
                    if (level.setBlock(blockPos, state, updateMode)) {
                        minX = Math.min(minX, blockPos.getX());
                        minY = Math.min(minY, blockPos.getY());
                        minZ = Math.min(minZ, blockPos.getZ());
                        maxX = Math.max(maxX, blockPos.getX());
                        maxY = Math.max(maxY, blockPos.getY());
                        maxZ = Math.max(maxZ, blockPos.getZ());
                        placed.add(Pair.of(blockPos, blockInfo.nbt));
                        if (blockInfo.nbt != null && (blockEntity2 = level.getBlockEntity(blockPos)) != null) {
                            if (!SharedConstants.DEBUG_STRUCTURE_EDIT_MODE && (blockEntity2 instanceof RandomizableContainer)) {
                                blockInfo.nbt.putLong(RandomizableContainer.LOOT_TABLE_SEED_TAG, random.nextLong());
                            }
                            blockEntity2.loadWithComponents(TagValueInput.create(reporter.forChild(blockEntity2.problemPath()), level.registryAccess(), blockInfo.nbt));
                        }
                        if (previousFluidState != null) {
                            if (state.getFluidState().isSource()) {
                                lockedFluids.add(blockPos);
                            } else if (state.getBlock() instanceof LiquidBlockContainer) {
                                ((LiquidBlockContainer) state.getBlock()).placeLiquid(level, blockPos, state, previousFluidState);
                                if (!previousFluidState.isSource()) {
                                    toFill.add(blockPos);
                                }
                            }
                        }
                    }
                }
            }
            boolean filled = true;
            Direction[] directions = {Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
            while (filled && !toFill.isEmpty()) {
                filled = false;
                Iterator<BlockPos> iterator = toFill.iterator();
                while (iterator.hasNext()) {
                    BlockPos pos = iterator.next();
                    FluidState toPlace = level.getFluidState(pos);
                    for (int i = 0; i < directions.length && !toPlace.isSource(); i++) {
                        BlockPos neighborPos = pos.relative(directions[i]);
                        FluidState neighbor = level.getFluidState(neighborPos);
                        if (neighbor.isSource() && !lockedFluids.contains(neighborPos)) {
                            toPlace = neighbor;
                        }
                    }
                    if (toPlace.isSource()) {
                        BlockState state2 = level.getBlockState(pos);
                        Block block = state2.getBlock();
                        if (block instanceof LiquidBlockContainer) {
                            LiquidBlockContainer liquidBlockContainer = (LiquidBlockContainer) block;
                            liquidBlockContainer.placeLiquid(level, pos, state2, toPlace);
                            filled = true;
                            iterator.remove();
                        }
                    }
                }
            }
            if (minX <= maxX) {
                if (!settings.getKnownShape()) {
                    DiscreteVoxelShape shape = new BitSetDiscreteVoxelShape((maxX - minX) + 1, (maxY - minY) + 1, (maxZ - minZ) + 1);
                    int startX = minX;
                    int startY = minY;
                    int startZ = minZ;
                    for (Pair<BlockPos, CompoundTag> blockInfo2 : placed) {
                        BlockPos blockPos2 = (BlockPos) blockInfo2.getFirst();
                        shape.fill(blockPos2.getX() - startX, blockPos2.getY() - startY, blockPos2.getZ() - startZ);
                    }
                    updateShapeAtEdge(level, updateMode, shape, startX, startY, startZ);
                }
                for (Pair<BlockPos, CompoundTag> blockInfo3 : placed) {
                    BlockPos blockPos3 = (BlockPos) blockInfo3.getFirst();
                    if (!settings.getKnownShape()) {
                        BlockState state3 = level.getBlockState(blockPos3);
                        BlockState newState = Block.updateFromNeighbourShapes(state3, level, blockPos3);
                        if (state3 != newState) {
                            level.setBlock(blockPos3, newState, (updateMode & (-2)) | 16);
                        }
                        level.updateNeighborsAt(blockPos3, newState.getBlock());
                    }
                    if (blockInfo3.getSecond() != null && (blockEntity = level.getBlockEntity(blockPos3)) != null) {
                        blockEntity.setChanged();
                    }
                }
            }
            if (!settings.isIgnoreEntities()) {
                placeEntities(level, position, settings.getMirror(), settings.getRotation(), settings.getRotationPivot(), boundingBox, settings.shouldFinalizeEntities(), reporter);
            }
            reporter.close();
            return true;
        } catch (Throwable th) {
            try {
                reporter.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static void updateShapeAtEdge(final LevelAccessor level, final int updateMode, final DiscreteVoxelShape shape, final BlockPos pos) {
        updateShapeAtEdge(level, updateMode, shape, pos.getX(), pos.getY(), pos.getZ());
    }

    public static void updateShapeAtEdge(final LevelAccessor level, final int updateMode, final DiscreteVoxelShape shape, final int startX, final int startY, final int startZ) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        shape.forAllFaces(direction, x, y, z -> {
            pos.set(startX + x, startY + y, startZ + z);
            neighborPos.setWithOffset(pos, direction);
            BlockState state = level.getBlockState(pos);
            BlockState neighborState = level.getBlockState(neighborPos);
            BlockState newState = state.updateShape(level, level, pos, direction, neighborPos, neighborState, level.getRandom());
            if (state != newState) {
                level.setBlock(pos, newState, updateMode & (-2));
            }
            BlockState newNeighborState = neighborState.updateShape(level, level, neighborPos, direction.getOpposite(), pos, newState, level.getRandom());
            if (neighborState != newNeighborState) {
                level.setBlock(neighborPos, newNeighborState, updateMode & (-2));
            }
        });
    }

    public static List<StructureBlockInfo> processBlockInfos(final ServerLevelAccessor level, final BlockPos position, final BlockPos referencePos, final StructurePlaceSettings settings, final List<StructureBlockInfo> blockInfoList) {
        List<StructureBlockInfo> originalBlockInfoList = new ArrayList<>();
        List<StructureBlockInfo> processedBlockInfoList = new ArrayList<>();
        boolean processOnlyInCurrentChunk = true;
        Iterator<StructureProcessor> it = settings.getProcessors().iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            StructureProcessor processor = it.next();
            if (processor.evaluatesEntirePieceState()) {
                processOnlyInCurrentChunk = false;
                break;
            }
        }
        BoundingBox chunkBb = settings.getBoundingBox();
        for (StructureBlockInfo blockInfo : blockInfoList) {
            BlockPos blockPos = calculateRelativePosition(settings, blockInfo.pos).offset((Vec3i) position);
            if (!processOnlyInCurrentChunk || chunkBb == null || chunkBb.isInside(blockPos)) {
                StructureBlockInfo processedBlockInfo = new StructureBlockInfo(blockPos, blockInfo.state, blockInfo.nbt != null ? blockInfo.nbt.copy() : null);
                Iterator<StructureProcessor> iterator = settings.getProcessors().iterator();
                while (processedBlockInfo != null && iterator.hasNext()) {
                    processedBlockInfo = iterator.next().processBlock(level, position, referencePos, blockInfo.pos, processedBlockInfo, settings);
                }
                if (processedBlockInfo != null) {
                    processedBlockInfoList.add(processedBlockInfo);
                    originalBlockInfoList.add(blockInfo);
                }
            }
        }
        for (StructureProcessor processor2 : settings.getProcessors()) {
            processedBlockInfoList = processor2.finalizeProcessing(level, position, referencePos, originalBlockInfoList, processedBlockInfoList, settings);
        }
        return processedBlockInfoList;
    }

    private void placeEntities(final ServerLevelAccessor level, final BlockPos position, final Mirror mirror, final Rotation rotation, final BlockPos pivot, final BoundingBox boundingBox, final boolean finalizeEntities, final ProblemReporter problemReporter) {
        for (StructureEntityInfo entityInfo : this.entityInfoList) {
            BlockPos blockPos = transform(entityInfo.blockPos, mirror, rotation, pivot).offset((Vec3i) position);
            if (boundingBox == null || boundingBox.isInside(blockPos)) {
                CompoundTag tag = entityInfo.nbt.copy();
                Vec3 relativePos = transform(entityInfo.pos, mirror, rotation, pivot);
                Vec3 pos = relativePos.add(position.getX(), position.getY(), position.getZ());
                ListTag posTag = new ListTag();
                posTag.add(DoubleTag.valueOf(pos.x));
                posTag.add(DoubleTag.valueOf(pos.y));
                posTag.add(DoubleTag.valueOf(pos.z));
                tag.put(Entity.TAG_POS, posTag);
                tag.remove(Entity.TAG_UUID);
                if (tag.contains(BlockAttachedEntity.TAG_BLOCK_POS)) {
                    tag.store(BlockAttachedEntity.TAG_BLOCK_POS, (Codec<Codec<BlockPos>>) BlockPos.CODEC, (Codec<BlockPos>) blockPos);
                }
                createEntityIgnoreException(problemReporter, level, tag).ifPresent(entity -> {
                    float yRot = entity.rotate(rotation) + (entity.mirror(mirror) - entity.getYRot());
                    entity.snapTo(pos.x, pos.y, pos.z, yRot, entity.getXRot());
                    entity.setYBodyRot(yRot);
                    entity.setYHeadRot(yRot);
                    if (finalizeEntities && (entity instanceof Mob)) {
                        Mob mob = (Mob) entity;
                        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(pos)), EntitySpawnReason.STRUCTURE, null);
                    }
                    level.addFreshEntityWithPassengers(entity);
                });
            }
        }
    }

    private static Optional<Entity> createEntityIgnoreException(final ProblemReporter reporter, final ServerLevelAccessor level, final CompoundTag tag) {
        try {
            return EntityType.create(TagValueInput.create(reporter, level.registryAccess(), tag), level.getLevel(), new EntitySpawnRequest(EntitySpawnReason.STRUCTURE, false));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public Vec3i getSize(final Rotation rotation) {
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                return new Vec3i(this.size.getZ(), this.size.getY(), this.size.getX());
            default:
                return this.size;
        }
    }

    public static BlockPos transform(final BlockPos pos, final Mirror mirror, final Rotation rotation, final BlockPos pivot) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        boolean wasMirrored = true;
        switch (mirror) {
            case LEFT_RIGHT:
                z = -z;
                break;
            case FRONT_BACK:
                x = -x;
                break;
            default:
                wasMirrored = false;
                break;
        }
        int pivotX = pivot.getX();
        int pivotZ = pivot.getZ();
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
                return new BlockPos((pivotX - pivotZ) + z, y, (pivotX + pivotZ) - x);
            case CLOCKWISE_90:
                return new BlockPos((pivotX + pivotZ) - z, y, (pivotZ - pivotX) + x);
            case CLOCKWISE_180:
                return new BlockPos((pivotX + pivotX) - x, y, (pivotZ + pivotZ) - z);
            default:
                return wasMirrored ? new BlockPos(x, y, z) : pos;
        }
    }

    public static Vec3 transform(final Vec3 pos, final Mirror mirror, final Rotation rotation, final BlockPos pivot) {
        double x = pos.x;
        double y = pos.y;
        double z = pos.z;
        boolean wasMirrored = true;
        switch (mirror) {
            case LEFT_RIGHT:
                z = 1.0d - z;
                break;
            case FRONT_BACK:
                x = 1.0d - x;
                break;
            default:
                wasMirrored = false;
                break;
        }
        int pivotX = pivot.getX();
        int pivotZ = pivot.getZ();
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
                return new Vec3((pivotX - pivotZ) + z, y, ((pivotX + pivotZ) + 1) - x);
            case CLOCKWISE_90:
                return new Vec3(((pivotX + pivotZ) + 1) - z, y, (pivotZ - pivotX) + x);
            case CLOCKWISE_180:
                return new Vec3(((pivotX + pivotX) + 1) - x, y, ((pivotZ + pivotZ) + 1) - z);
            default:
                return wasMirrored ? new Vec3(x, y, z) : pos;
        }
    }

    public BlockPos getZeroPositionWithTransform(final BlockPos zeroPos, final Mirror mirror, final Rotation rotation) {
        return getZeroPositionWithTransform(zeroPos, mirror, rotation, getSize().getX(), getSize().getZ());
    }

    public static BlockPos getZeroPositionWithTransform(final BlockPos zeroPos, final Mirror mirror, final Rotation rotation, int sizeX, int sizeZ) {
        BlockPos offset;
        int sizeX2 = sizeX - 1;
        int sizeZ2 = sizeZ - 1;
        int mirrorDeltaX = mirror == Mirror.FRONT_BACK ? sizeX2 : 0;
        int mirrorDeltaZ = mirror == Mirror.LEFT_RIGHT ? sizeZ2 : 0;
        switch (rotation) {
            case COUNTERCLOCKWISE_90:
                offset = zeroPos.offset(mirrorDeltaZ, 0, sizeX2 - mirrorDeltaX);
                break;
            case CLOCKWISE_90:
                offset = zeroPos.offset(sizeZ2 - mirrorDeltaZ, 0, mirrorDeltaX);
                break;
            case CLOCKWISE_180:
                offset = zeroPos.offset(sizeX2 - mirrorDeltaX, 0, sizeZ2 - mirrorDeltaZ);
                break;
            case NONE:
                offset = zeroPos.offset(mirrorDeltaX, 0, mirrorDeltaZ);
                break;
            default:
                throw new MatchException((String) null, (Throwable) null);
        }
        BlockPos targetPos = offset;
        return targetPos;
    }

    public BoundingBox getBoundingBox(final StructurePlaceSettings settings, final BlockPos position) {
        return getBoundingBox(position, settings.getRotation(), settings.getRotationPivot(), settings.getMirror());
    }

    public BoundingBox getBoundingBox(final BlockPos position, final Rotation rotation, final BlockPos pivot, final Mirror mirror) {
        return getBoundingBox(position, rotation, pivot, mirror, this.size);
    }

    @VisibleForTesting
    protected static BoundingBox getBoundingBox(final BlockPos position, final Rotation rotation, final BlockPos pivot, final Mirror mirror, final Vec3i size) {
        Vec3i delta = size.offset(-1, -1, -1);
        BlockPos corner1 = transform(BlockPos.ZERO, mirror, rotation, pivot);
        BlockPos corner2 = transform(BlockPos.ZERO.offset(delta), mirror, rotation, pivot);
        return BoundingBox.fromCorners(corner1, corner2).move(position);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$SimplePalette.class */
    public static class SimplePalette implements Iterable<BlockState> {
        public static final BlockState DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
        private final IdMapper<BlockState> ids = new IdMapper<>(16);
        private int lastId;

        private SimplePalette() {
        }

        public int idFor(final BlockState state) {
            int id = this.ids.getId(state);
            if (id == -1) {
                int i = this.lastId;
                this.lastId = i + 1;
                id = i;
                this.ids.addMapping(state, id);
            }
            return id;
        }

        public BlockState stateFor(final int index) {
            BlockState blockState = this.ids.byId(index);
            return blockState == null ? DEFAULT_BLOCK_STATE : blockState;
        }

        @Override // java.lang.Iterable
        public Iterator<BlockState> iterator() {
            return this.ids.iterator();
        }

        public void addMapping(final BlockState state, final int id) {
            this.ids.addMapping(state, id);
        }
    }

    public CompoundTag save(final CompoundTag tag) {
        if (this.palettes.isEmpty()) {
            tag.put(BLOCKS_TAG, new ListTag());
            tag.put(PALETTE_TAG, new ListTag());
        } else {
            List<SimplePalette> palettes = new ArrayList<>();
            SimplePalette mainPalette = new SimplePalette();
            palettes.add(mainPalette);
            for (int p = 1; p < this.palettes.size(); p++) {
                palettes.add(new SimplePalette());
            }
            ListTag blockList = new ListTag();
            List<StructureBlockInfo> mainPaletteBlocks = this.palettes.get(0).blocks();
            for (int i = 0; i < mainPaletteBlocks.size(); i++) {
                StructureBlockInfo blockInfo = mainPaletteBlocks.get(i);
                CompoundTag blockTag = new CompoundTag();
                blockTag.put("pos", newIntegerList(blockInfo.pos.getX(), blockInfo.pos.getY(), blockInfo.pos.getZ()));
                int id = mainPalette.idFor(blockInfo.state);
                blockTag.putInt(BLOCK_TAG_STATE, id);
                if (blockInfo.nbt != null) {
                    blockTag.put("nbt", blockInfo.nbt);
                }
                blockList.add(blockTag);
                for (int p2 = 1; p2 < this.palettes.size(); p2++) {
                    SimplePalette palette = palettes.get(p2);
                    palette.addMapping(this.palettes.get(p2).blocks().get(i).state, id);
                }
            }
            tag.put(BLOCKS_TAG, blockList);
            if (palettes.size() == 1) {
                ListTag paletteList = new ListTag();
                Iterator<BlockState> it = mainPalette.iterator();
                while (it.hasNext()) {
                    BlockState state = it.next();
                    paletteList.add(NbtUtils.writeBlockState(state));
                }
                tag.put(PALETTE_TAG, paletteList);
            } else {
                ListTag paletteListList = new ListTag();
                for (SimplePalette palette2 : palettes) {
                    ListTag paletteList2 = new ListTag();
                    Iterator<BlockState> it2 = palette2.iterator();
                    while (it2.hasNext()) {
                        BlockState state2 = it2.next();
                        paletteList2.add(NbtUtils.writeBlockState(state2));
                    }
                    paletteListList.add(paletteList2);
                }
                tag.put(PALETTE_LIST_TAG, paletteListList);
            }
        }
        ListTag entityList = new ListTag();
        for (StructureEntityInfo entityInfo : this.entityInfoList) {
            CompoundTag entityTag = new CompoundTag();
            entityTag.put("pos", newDoubleList(entityInfo.pos.x, entityInfo.pos.y, entityInfo.pos.z));
            entityTag.put(ENTITY_TAG_BLOCKPOS, newIntegerList(entityInfo.blockPos.getX(), entityInfo.blockPos.getY(), entityInfo.blockPos.getZ()));
            if (entityInfo.nbt != null) {
                entityTag.put("nbt", entityInfo.nbt);
            }
            entityList.add(entityTag);
        }
        tag.put(ENTITIES_TAG, entityList);
        tag.put(SIZE_TAG, newIntegerList(this.size.getX(), this.size.getY(), this.size.getZ()));
        return NbtUtils.addCurrentDataVersion(tag);
    }

    public static StructureTemplate load(final HolderGetter<Block> blockLookup, final CompoundTag tag) {
        StructureTemplate template = new StructureTemplate();
        template.loadFrom(blockLookup, tag);
        return template;
    }

    private void loadFrom(final HolderGetter<Block> blockLookup, final CompoundTag tag) {
        this.palettes.clear();
        this.entityInfoList.clear();
        ListTag sizeTag = tag.getListOrEmpty(SIZE_TAG);
        this.size = new Vec3i(sizeTag.getIntOr(0, 0), sizeTag.getIntOr(1, 0), sizeTag.getIntOr(2, 0));
        ListTag blockList = tag.getListOrEmpty(BLOCKS_TAG);
        Optional<ListTag> paletteListList = tag.getList(PALETTE_LIST_TAG);
        if (paletteListList.isPresent()) {
            for (int p = 0; p < paletteListList.get().size(); p++) {
                loadPalette(blockLookup, paletteListList.get().getListOrEmpty(p), blockList);
            }
        } else {
            loadPalette(blockLookup, tag.getListOrEmpty(PALETTE_TAG), blockList);
        }
        tag.getListOrEmpty(ENTITIES_TAG).compoundStream().forEach(entityTag -> {
            ListTag posTag = entityTag.getListOrEmpty("pos");
            Vec3 pos = new Vec3(posTag.getDoubleOr(0, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), posTag.getDoubleOr(1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), posTag.getDoubleOr(2, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            ListTag blockPosTag = entityTag.getListOrEmpty(ENTITY_TAG_BLOCKPOS);
            BlockPos blockPos = new BlockPos(blockPosTag.getIntOr(0, 0), blockPosTag.getIntOr(1, 0), blockPosTag.getIntOr(2, 0));
            entityTag.getCompound("nbt").ifPresent(nbt -> {
                this.entityInfoList.add(new StructureEntityInfo(pos, blockPos, nbt));
            });
        });
    }

    private void loadPalette(final HolderGetter<Block> blockLookup, final ListTag paletteList, final ListTag blockList) {
        SimplePalette palette = new SimplePalette();
        for (int i = 0; i < paletteList.size(); i++) {
            palette.addMapping(NbtUtils.readBlockState(blockLookup, paletteList.getCompoundOrEmpty(i)), i);
        }
        List<StructureBlockInfo> fullBlockList = new ArrayList<>();
        List<StructureBlockInfo> blockEntitiesList = new ArrayList<>();
        List<StructureBlockInfo> otherBlocksList = new ArrayList<>();
        blockList.compoundStream().forEach(blockTag -> {
            ListTag posTag = blockTag.getListOrEmpty("pos");
            BlockPos pos = new BlockPos(posTag.getIntOr(0, 0), posTag.getIntOr(1, 0), posTag.getIntOr(2, 0));
            BlockState state = palette.stateFor(blockTag.getIntOr(BLOCK_TAG_STATE, 0));
            CompoundTag nbt = blockTag.getCompound("nbt").orElse(null);
            StructureBlockInfo info = new StructureBlockInfo(pos, state, nbt);
            addToLists(info, fullBlockList, blockEntitiesList, otherBlocksList);
        });
        List<StructureBlockInfo> blockInfoList = buildInfoList(fullBlockList, blockEntitiesList, otherBlocksList);
        this.palettes.add(new Palette(blockInfoList));
    }

    private ListTag newIntegerList(final int... values) {
        ListTag res = new ListTag();
        for (int value : values) {
            res.add(IntTag.valueOf(value));
        }
        return res;
    }

    private ListTag newDoubleList(final double... values) {
        ListTag res = new ListTag();
        for (double value : values) {
            res.add(DoubleTag.valueOf(value));
        }
        return res;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$StructureBlockInfo.class */
    public static final class StructureBlockInfo extends Record {
        private final BlockPos pos;
        private final BlockState state;
        private final CompoundTag nbt;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo.equals(java.lang.Object):boolean");
        }

        public StructureBlockInfo(BlockPos pos, BlockState state, CompoundTag nbt) {
            this.pos = pos;
            this.state = state;
            this.nbt = nbt;
        }

        public BlockPos pos() {
            return this.pos;
        }

        public BlockState state() {
            return this.state;
        }

        public CompoundTag nbt() {
            return this.nbt;
        }

        public String toString() {
            return String.format(Locale.ROOT, "<StructureBlockInfo | %s | %s | %s>", this.pos, this.state, this.nbt);
        }
    }

    public static JigsawBlockEntity.JointType getJointType(final CompoundTag nbt, final BlockState state) {
        return (JigsawBlockEntity.JointType) nbt.read(JigsawBlockEntity.JOINT, JigsawBlockEntity.JointType.CODEC).orElseGet(() -> {
            return getDefaultJointType(state);
        });
    }

    public static JigsawBlockEntity.JointType getDefaultJointType(final BlockState state) {
        return JigsawBlock.getFrontFacing(state).getAxis().isHorizontal() ? JigsawBlockEntity.JointType.ALIGNED : JigsawBlockEntity.JointType.ROLLABLE;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$JigsawBlockInfo.class */
    public static final class JigsawBlockInfo extends Record {
        private final BlockPos pos;
        private final BlockState state;
        private final JigsawBlockEntity.JointType jointType;
        private final Identifier name;
        private final ResourceKey<StructureTemplatePool> pool;
        private final Identifier target;
        private final int placementPriority;
        private final int selectionPriority;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo.equals(java.lang.Object):boolean");
        }

        public JigsawBlockInfo(BlockPos pos, BlockState state, JigsawBlockEntity.JointType jointType, Identifier name, ResourceKey<StructureTemplatePool> pool, Identifier target, int placementPriority, int selectionPriority) {
            this.pos = pos;
            this.state = state;
            this.jointType = jointType;
            this.name = name;
            this.pool = pool;
            this.target = target;
            this.placementPriority = placementPriority;
            this.selectionPriority = selectionPriority;
        }

        public BlockPos pos() {
            return this.pos;
        }

        public BlockState state() {
            return this.state;
        }

        public JigsawBlockEntity.JointType jointType() {
            return this.jointType;
        }

        public Identifier name() {
            return this.name;
        }

        public ResourceKey<StructureTemplatePool> pool() {
            return this.pool;
        }

        public Identifier target() {
            return this.target;
        }

        public int placementPriority() {
            return this.placementPriority;
        }

        public int selectionPriority() {
            return this.selectionPriority;
        }

        public static JigsawBlockInfo parse(final StructureBlockInfo info) {
            CompoundTag nbt = (CompoundTag) Objects.requireNonNull(info.nbt(), () -> {
                return String.valueOf(info) + " nbt was null";
            });
            return new JigsawBlockInfo(info.pos(), info.state(), StructureTemplate.getJointType(nbt, info.state()), (Identifier) nbt.read(JigsawBlockEntity.NAME, Identifier.CODEC).orElse(JigsawBlockEntity.EMPTY_ID), (ResourceKey) nbt.read(JigsawBlockEntity.POOL, JigsawBlockEntity.POOL_CODEC).orElse(Pools.EMPTY), (Identifier) nbt.read(JigsawBlockEntity.TARGET, Identifier.CODEC).orElse(JigsawBlockEntity.EMPTY_ID), nbt.getIntOr(JigsawBlockEntity.PLACEMENT_PRIORITY, 0), nbt.getIntOr(JigsawBlockEntity.SELECTION_PRIORITY, 0));
        }

        public String toString() {
            return String.format(Locale.ROOT, "<JigsawBlockInfo | %s | %s | name: %s | pool: %s | target: %s | placement: %d | selection: %d>", this.pos, this.state, this.name, this.pool.identifier(), this.target, Integer.valueOf(this.placementPriority), Integer.valueOf(this.selectionPriority));
        }

        public JigsawBlockInfo withInfo(final BlockPos pos, final BlockState state) {
            return new JigsawBlockInfo(pos, state, this.jointType, this.name, this.pool, this.target, this.placementPriority, this.selectionPriority);
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$StructureEntityInfo.class */
    public static class StructureEntityInfo {
        public final Vec3 pos;
        public final BlockPos blockPos;
        public final CompoundTag nbt;

        public StructureEntityInfo(final Vec3 pos, final BlockPos blockPos, final CompoundTag nbt) {
            this.pos = pos;
            this.blockPos = blockPos;
            this.nbt = nbt;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$Palette.class */
    public static final class Palette {
        private final List<StructureBlockInfo> blocks;
        private final Map<Block, List<StructureBlockInfo>> cache = new ConcurrentHashMap();
        private final Supplier<List<JigsawBlockInfo>> jigsaws = Suppliers.memoize(() -> {
            return blocks(Blocks.JIGSAW).stream().map(JigsawBlockInfo::parse).toList();
        });

        private Palette(final List<StructureBlockInfo> blocks) {
            this.blocks = blocks;
        }

        public List<JigsawBlockInfo> jigsaws() {
            return (List) this.jigsaws.get();
        }

        public List<StructureBlockInfo> blocks() {
            return this.blocks;
        }

        public List<StructureBlockInfo> blocks(final Block filter) {
            return this.cache.computeIfAbsent(filter, block -> {
                return (List) this.blocks.stream().filter(b -> {
                    return b.state.is((BlockState) block);
                }).collect(Collectors.toList());
            });
        }
    }
}
