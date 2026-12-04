package net.minecraft.gametest.framework;

import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypeIds;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/gametest/framework/StructureUtils.class */
public class StructureUtils {
    public static final int DEFAULT_Y_SEARCH_RADIUS = 10;
    public static Path testStructuresTargetDir;
    public static Path testStructuresSourceDir;

    public static Rotation getRotationForRotationSteps(final int rotationSteps) {
        switch (rotationSteps) {
            case 0:
                return Rotation.NONE;
            case 1:
                return Rotation.CLOCKWISE_90;
            case 2:
                return Rotation.CLOCKWISE_180;
            case 3:
                return Rotation.COUNTERCLOCKWISE_90;
            default:
                throw new IllegalArgumentException("rotationSteps must be a value from 0-3. Got value " + rotationSteps);
        }
    }

    public static int getRotationStepsForRotation(final Rotation rotation) {
        switch (rotation) {
            case NONE:
                return 0;
            case CLOCKWISE_90:
                return 1;
            case CLOCKWISE_180:
                return 2;
            case COUNTERCLOCKWISE_90:
                return 3;
            default:
                throw new IllegalArgumentException("Unknown rotation value, don't know how many steps it represents: " + String.valueOf(rotation));
        }
    }

    public static TestInstanceBlockEntity createNewEmptyTest(final Identifier id, final BlockPos structurePos, final Vec3i size, final Rotation rotation, final ServerLevel level) {
        BoundingBox structureBoundingBox = getStructureBoundingBox(TestInstanceBlockEntity.getStructurePos(structurePos), size, rotation);
        clearSpaceForStructure(structureBoundingBox, level);
        level.setBlockAndUpdate(structurePos, Blocks.TEST_INSTANCE_BLOCK.defaultBlockState());
        TestInstanceBlockEntity test = (TestInstanceBlockEntity) level.getBlockEntity(structurePos);
        ResourceKey<GameTestInstance> key = ResourceKey.create(Registries.TEST_INSTANCE, id);
        test.set(new TestInstanceBlockEntity.Data(Optional.of(key), size, rotation, false, TestInstanceBlockEntity.Status.CLEARED, Optional.empty()));
        return test;
    }

    public static void clearSpaceForStructure(final BoundingBox structureBoundingBox, final ServerLevel level) {
        int groundHeight = structureBoundingBox.minY() - 1;
        BlockPos.betweenClosedStream(structureBoundingBox).forEach(pos -> {
            clearBlock(groundHeight, pos, level);
        });
        level.getBlockTicks().clearArea(structureBoundingBox);
        level.clearBlockEvents(structureBoundingBox);
        AABB bounds = AABB.of(structureBoundingBox);
        List<Entity> livingEntities = level.getEntitiesOfClass(Entity.class, bounds, GameTestHelper::isNonPlayerEntity);
        livingEntities.forEach((v0) -> {
            v0.discard();
        });
    }

    public static BlockPos getTransformedFarCorner(final BlockPos structurePosition, final Vec3i size, final Rotation rotation) {
        BlockPos farCornerBeforeTransform = structurePosition.offset(size).offset(-1, -1, -1);
        return StructureTemplate.transform(farCornerBeforeTransform, Mirror.NONE, rotation, structurePosition);
    }

    public static BoundingBox getStructureBoundingBox(final BlockPos northWestCorner, final Vec3i size, final Rotation rotation) {
        BlockPos farCorner = getTransformedFarCorner(northWestCorner, size, rotation);
        BoundingBox boundingBox = BoundingBox.fromCorners(northWestCorner, farCorner);
        int currentNorthWestCornerX = Math.min(boundingBox.minX(), boundingBox.maxX());
        int currentNorthWestCornerZ = Math.min(boundingBox.minZ(), boundingBox.maxZ());
        return boundingBox.move(northWestCorner.getX() - currentNorthWestCornerX, 0, northWestCorner.getZ() - currentNorthWestCornerZ);
    }

    public static Optional<BlockPos> findTestContainingPos(final BlockPos pos, final int searchRadius, final ServerLevel level) {
        return findTestBlocks(pos, searchRadius, level).filter(testBlockPosToCheck -> {
            return doesStructureContain(testBlockPosToCheck, pos, level);
        }).findFirst();
    }

    public static Optional<BlockPos> findNearestTest(final BlockPos relativeToPos, final int searchRadius, final ServerLevel level) {
        Comparator<BlockPos> distanceToPlayer = Comparator.comparingInt(pos -> {
            return pos.distManhattan(relativeToPos);
        });
        return findTestBlocks(relativeToPos, searchRadius, level).min(distanceToPlayer);
    }

    public static Stream<BlockPos> findTestBlocks(final BlockPos centerPos, final int searchRadius, final ServerLevel level) {
        return level.getPoiManager().findAll(p -> {
            return p.is(PoiTypeIds.TEST_INSTANCE);
        }, p2 -> {
            return true;
        }, centerPos, searchRadius, PoiManager.Occupancy.ANY).map((v0) -> {
            return v0.immutable();
        });
    }

    public static Stream<BlockPos> lookedAtTestPos(final BlockPos pos, final Entity camera, final ServerLevel level) {
        Vec3 start = camera.getEyePosition();
        Vec3 end = start.add(camera.getLookAngle().scale(250.0d));
        Stream map = findTestBlocks(pos, 250, level).map(blockPos -> {
            return level.getBlockEntity(blockPos, BlockEntityTypes.TEST_INSTANCE_BLOCK);
        }).flatMap((v0) -> {
            return v0.stream();
        }).filter(blockEntity -> {
            return blockEntity.getStructureBounds().clip(start, end).isPresent();
        }).map((v0) -> {
            return v0.getBlockPos();
        });
        Objects.requireNonNull(pos);
        return map.sorted(Comparator.comparing((v1) -> {
            return r1.distSqr(v1);
        })).limit(1L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void clearBlock(final int airIfAboveThisY, final BlockPos pos, final ServerLevel level) {
        BlockState blockState;
        if (pos.getY() < airIfAboveThisY) {
            blockState = Blocks.STONE.defaultBlockState();
        } else {
            blockState = Blocks.AIR.defaultBlockState();
        }
        BlockInput blockInput = new BlockInput(blockState, Collections.emptySet(), null);
        blockInput.place(level, pos, 818);
        level.updateNeighborsAt(pos, blockState.getBlock());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean doesStructureContain(final BlockPos testInstanceBlockPos, final BlockPos pos, final ServerLevel level) {
        BlockEntity blockEntity = level.getBlockEntity(testInstanceBlockPos);
        if (blockEntity instanceof TestInstanceBlockEntity) {
            TestInstanceBlockEntity blockEntity2 = (TestInstanceBlockEntity) blockEntity;
            return blockEntity2.getStructureBoundingBox().isInside(pos);
        }
        return false;
    }
}
