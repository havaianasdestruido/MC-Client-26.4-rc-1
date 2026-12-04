package net.minecraft.world.level.levelgen.structure.structures;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces.class */
public class WoodlandMansionPieces {

    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$WoodlandMansionPiece.class */
    public static class WoodlandMansionPiece extends TemplateStructurePiece {
        public WoodlandMansionPiece(final StructureTemplateManager structureTemplateManager, final String templateName, final BlockPos position, final Rotation rotation) {
            this(structureTemplateManager, templateName, position, rotation, Mirror.NONE);
        }

        public WoodlandMansionPiece(final StructureTemplateManager structureTemplateManager, final String templateName, final BlockPos position, final Rotation rotation, final Mirror mirror) {
            super(StructurePieceType.WOODLAND_MANSION_PIECE, 0, structureTemplateManager, makeLocation(templateName), templateName, makeSettings(mirror, rotation), position);
        }

        public WoodlandMansionPiece(final StructureTemplateManager structureTemplateManager, final CompoundTag tag) {
            super(StructurePieceType.WOODLAND_MANSION_PIECE, tag, structureTemplateManager, location -> {
                return makeSettings((Mirror) tag.read("Mi", Mirror.LEGACY_CODEC).orElseThrow(), (Rotation) tag.read("Rot", Rotation.LEGACY_CODEC).orElseThrow());
            });
        }

        @Override // net.minecraft.world.level.levelgen.structure.TemplateStructurePiece
        protected Identifier makeTemplateLocation() {
            return makeLocation(this.templateName);
        }

        private static Identifier makeLocation(final String templateName) {
            return Identifier.withDefaultNamespace("woodland_mansion/" + templateName);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static StructurePlaceSettings makeSettings(final Mirror mirror, final Rotation rotation) {
            return new StructurePlaceSettings().setIgnoreEntities(true).setRotation(rotation).setMirror(mirror).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // net.minecraft.world.level.levelgen.structure.TemplateStructurePiece, net.minecraft.world.level.levelgen.structure.StructurePiece
        public void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.store("Rot", (Codec<Codec<Rotation>>) Rotation.LEGACY_CODEC, (Codec<Rotation>) this.placeSettings.getRotation());
            tag.store("Mi", (Codec<Codec<Mirror>>) Mirror.LEGACY_CODEC, (Codec<Mirror>) this.placeSettings.getMirror());
        }

        @Override // net.minecraft.world.level.levelgen.structure.TemplateStructurePiece
        protected void handleDataMarker(final String markerId, final BlockPos position, final ServerLevelAccessor level, final RandomSource random, final BoundingBox chunkBB) {
            if (markerId.startsWith("Chest")) {
                Rotation rot = this.placeSettings.getRotation();
                BlockState chestState = Blocks.CHEST.defaultBlockState();
                if ("ChestWest".equals(markerId)) {
                    chestState = chestState.setValue(ChestBlock.FACING, rot.rotate(Direction.WEST));
                } else if ("ChestEast".equals(markerId)) {
                    chestState = chestState.setValue(ChestBlock.FACING, rot.rotate(Direction.EAST));
                } else if ("ChestSouth".equals(markerId)) {
                    chestState = chestState.setValue(ChestBlock.FACING, rot.rotate(Direction.SOUTH));
                } else if ("ChestNorth".equals(markerId)) {
                    chestState = chestState.setValue(ChestBlock.FACING, rot.rotate(Direction.NORTH));
                }
                createChest(level, chunkBB, random, position, BuiltInLootTables.WOODLAND_MANSION, chestState);
                return;
            }
            List<Mob> mobs = new ArrayList<>();
            boolean z = true;
            switch (markerId.hashCode()) {
                case -1505748702:
                    if (markerId.equals("Warrior")) {
                        z = true;
                        break;
                    }
                    break;
                case -602544126:
                    if (markerId.equals("Group of Allays")) {
                        z = true;
                        break;
                    }
                    break;
                case 2390418:
                    if (markerId.equals("Mage")) {
                        z = false;
                        break;
                    }
                    break;
            }
            switch (z) {
                case false:
                    mobs.add(EntityTypes.EVOKER.create(level.getLevel(), EntitySpawnReason.STRUCTURE));
                    break;
                case true:
                    mobs.add(EntityTypes.VINDICATOR.create(level.getLevel(), EntitySpawnReason.STRUCTURE));
                    break;
                case true:
                    int numberOfAllays = level.getRandom().nextInt(3) + 1;
                    for (int i = 0; i < numberOfAllays; i++) {
                        mobs.add(EntityTypes.ALLAY.create(level.getLevel(), EntitySpawnReason.STRUCTURE));
                    }
                    break;
                default:
                    return;
            }
            for (Mob mob : mobs) {
                if (mob != null) {
                    mob.setPersistenceRequired();
                    mob.snapTo(position, 0.0f, 0.0f);
                    mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.STRUCTURE, null);
                    level.addFreshEntityWithPassengers(mob);
                    level.setBlock(position, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    public static void generateMansion(final StructureTemplateManager structureTemplateManager, final BlockPos origin, final Rotation rotation, final List<WoodlandMansionPiece> pieces, final RandomSource random) {
        MansionGrid grid = new MansionGrid(random);
        MansionPiecePlacer placer = new MansionPiecePlacer(structureTemplateManager, random);
        placer.createMansion(origin, rotation, pieces, grid);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$PlacementData.class */
    public static class PlacementData {
        public Rotation rotation;
        public BlockPos position;
        public String wallType;

        private PlacementData() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$MansionPiecePlacer.class */
    public static class MansionPiecePlacer {
        private final StructureTemplateManager structureTemplateManager;
        private final RandomSource random;
        private int startX;
        private int startY;

        public MansionPiecePlacer(final StructureTemplateManager structureTemplateManager, final RandomSource random) {
            this.structureTemplateManager = structureTemplateManager;
            this.random = random;
        }

        public void createMansion(final BlockPos origin, final Rotation rotation, final List<WoodlandMansionPiece> pieces, final MansionGrid mansion) {
            PlacementData data = new PlacementData();
            data.position = origin;
            data.rotation = rotation;
            data.wallType = "wall_flat";
            PlacementData secondData = new PlacementData();
            entrance(pieces, data);
            secondData.position = data.position.above(8);
            secondData.rotation = data.rotation;
            secondData.wallType = "wall_window";
            if (!pieces.isEmpty()) {
            }
            SimpleGrid baseGrid = mansion.baseGrid;
            SimpleGrid thirdGrid = mansion.thirdFloorGrid;
            this.startX = mansion.entranceX + 1;
            this.startY = mansion.entranceY + 1;
            int endX = mansion.entranceX + 1;
            int endY = mansion.entranceY;
            traverseOuterWalls(pieces, data, baseGrid, Direction.SOUTH, this.startX, this.startY, endX, endY);
            traverseOuterWalls(pieces, secondData, baseGrid, Direction.SOUTH, this.startX, this.startY, endX, endY);
            PlacementData thirdData = new PlacementData();
            thirdData.position = data.position.above(19);
            thirdData.rotation = data.rotation;
            thirdData.wallType = "wall_window";
            boolean done = false;
            for (int y = 0; y < thirdGrid.height && !done; y++) {
                for (int x = thirdGrid.width - 1; x >= 0 && !done; x--) {
                    if (MansionGrid.isHouse(thirdGrid, x, y)) {
                        thirdData.position = thirdData.position.relative(rotation.rotate(Direction.SOUTH), 8 + ((y - this.startY) * 8));
                        thirdData.position = thirdData.position.relative(rotation.rotate(Direction.EAST), (x - this.startX) * 8);
                        traverseWallPiece(pieces, thirdData);
                        traverseOuterWalls(pieces, thirdData, thirdGrid, Direction.SOUTH, x, y, x, y);
                        done = true;
                    }
                }
            }
            createRoof(pieces, origin.above(16), rotation, baseGrid, thirdGrid);
            createRoof(pieces, origin.above(27), rotation, thirdGrid, null);
            if (!pieces.isEmpty()) {
            }
            FloorRoomCollection[] roomCollections = {new FirstFloorRoomCollection(), new SecondFloorRoomCollection(), new ThirdFloorRoomCollection()};
            int floorNum = 0;
            while (floorNum < 3) {
                BlockPos floorOrigin = origin.above((8 * floorNum) + (floorNum == 2 ? 3 : 0));
                SimpleGrid rooms = mansion.floorRooms[floorNum];
                SimpleGrid grid = floorNum == 2 ? thirdGrid : baseGrid;
                String southPiece = floorNum == 0 ? "carpet_south_1" : "carpet_south_2";
                String westPiece = floorNum == 0 ? "carpet_west_1" : "carpet_west_2";
                for (int y2 = 0; y2 < grid.height; y2++) {
                    for (int x2 = 0; x2 < grid.width; x2++) {
                        if (grid.get(x2, y2) == 1) {
                            BlockPos pos = floorOrigin.relative(rotation.rotate(Direction.SOUTH), 8 + ((y2 - this.startY) * 8));
                            BlockPos pos2 = pos.relative(rotation.rotate(Direction.EAST), (x2 - this.startX) * 8);
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "corridor_floor", pos2, rotation));
                            if (grid.get(x2, y2 - 1) == 1 || (rooms.get(x2, y2 - 1) & 8388608) == 8388608) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "carpet_north", pos2.relative(rotation.rotate(Direction.EAST), 1).above(), rotation));
                            }
                            if (grid.get(x2 + 1, y2) == 1 || (rooms.get(x2 + 1, y2) & 8388608) == 8388608) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "carpet_east", pos2.relative(rotation.rotate(Direction.SOUTH), 1).relative(rotation.rotate(Direction.EAST), 5).above(), rotation));
                            }
                            if (grid.get(x2, y2 + 1) == 1 || (rooms.get(x2, y2 + 1) & 8388608) == 8388608) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, southPiece, pos2.relative(rotation.rotate(Direction.SOUTH), 5).relative(rotation.rotate(Direction.WEST), 1), rotation));
                            }
                            if (grid.get(x2 - 1, y2) == 1 || (rooms.get(x2 - 1, y2) & 8388608) == 8388608) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, westPiece, pos2.relative(rotation.rotate(Direction.WEST), 1).relative(rotation.rotate(Direction.NORTH), 1), rotation));
                            }
                        }
                    }
                }
                String wallPiece = floorNum == 0 ? "indoors_wall_1" : "indoors_wall_2";
                String doorPiece = floorNum == 0 ? "indoors_door_1" : "indoors_door_2";
                List<Direction> doorDirs = new ArrayList<>();
                for (int y3 = 0; y3 < grid.height; y3++) {
                    for (int x3 = 0; x3 < grid.width; x3++) {
                        boolean thirdFloorStartRoom = floorNum == 2 && grid.get(x3, y3) == 3;
                        if (grid.get(x3, y3) == 2 || thirdFloorStartRoom) {
                            int roomData = rooms.get(x3, y3);
                            int roomType = roomData & 983040;
                            int roomId = roomData & 65535;
                            boolean thirdFloorStartRoom2 = thirdFloorStartRoom && (roomData & 8388608) == 8388608;
                            doorDirs.clear();
                            if ((roomData & 2097152) == 2097152) {
                                Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
                                while (it.hasNext()) {
                                    Direction direction = it.next();
                                    if (grid.get(x3 + direction.getStepX(), y3 + direction.getStepZ()) == 1) {
                                        doorDirs.add(direction);
                                    }
                                }
                            }
                            Direction doorDir = null;
                            if (!doorDirs.isEmpty()) {
                                doorDir = doorDirs.get(this.random.nextInt(doorDirs.size()));
                            } else if ((roomData & Component.STRING_SIZE_LIMIT) == 1048576) {
                                doorDir = Direction.UP;
                            }
                            BlockPos roomPos = floorOrigin.relative(rotation.rotate(Direction.SOUTH), 8 + ((y3 - this.startY) * 8)).relative(rotation.rotate(Direction.EAST), (-1) + ((x3 - this.startX) * 8));
                            if (MansionGrid.isHouse(grid, x3 - 1, y3) && !mansion.isRoomId(grid, x3 - 1, y3, floorNum, roomId)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, doorDir == Direction.WEST ? doorPiece : wallPiece, roomPos, rotation));
                            }
                            if (grid.get(x3 + 1, y3) == 1 && !thirdFloorStartRoom2) {
                                BlockPos pos3 = roomPos.relative(rotation.rotate(Direction.EAST), 8);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, doorDir == Direction.EAST ? doorPiece : wallPiece, pos3, rotation));
                            }
                            if (MansionGrid.isHouse(grid, x3, y3 + 1) && !mansion.isRoomId(grid, x3, y3 + 1, floorNum, roomId)) {
                                BlockPos pos4 = roomPos.relative(rotation.rotate(Direction.SOUTH), 7);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, doorDir == Direction.SOUTH ? doorPiece : wallPiece, pos4.relative(rotation.rotate(Direction.EAST), 7), rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                            if (grid.get(x3, y3 - 1) == 1 && !thirdFloorStartRoom2) {
                                BlockPos pos5 = roomPos.relative(rotation.rotate(Direction.NORTH), 1);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, doorDir == Direction.NORTH ? doorPiece : wallPiece, pos5.relative(rotation.rotate(Direction.EAST), 7), rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                            if (roomType == 65536) {
                                addRoom1x1(pieces, roomPos, rotation, doorDir, roomCollections[floorNum]);
                            } else if (roomType == 131072 && doorDir != null) {
                                Direction roomDir = mansion.get1x2RoomDirection(grid, x3, y3, floorNum, roomId);
                                boolean isStairsRoom = (roomData & 4194304) == 4194304;
                                addRoom1x2(pieces, roomPos, rotation, roomDir, doorDir, roomCollections[floorNum], isStairsRoom);
                            } else if (roomType == 262144 && doorDir != null && doorDir != Direction.UP) {
                                Direction roomDir2 = doorDir.getClockWise();
                                if (!mansion.isRoomId(grid, x3 + roomDir2.getStepX(), y3 + roomDir2.getStepZ(), floorNum, roomId)) {
                                    roomDir2 = roomDir2.getOpposite();
                                }
                                addRoom2x2(pieces, roomPos, rotation, roomDir2, doorDir, roomCollections[floorNum]);
                            } else if (roomType == 262144 && doorDir == Direction.UP) {
                                addRoom2x2Secret(pieces, roomPos, rotation, roomCollections[floorNum]);
                            }
                        }
                    }
                }
                floorNum++;
            }
        }

        private void traverseOuterWalls(final List<WoodlandMansionPiece> pieces, final PlacementData data, final SimpleGrid grid, Direction gridDirection, final int startX, final int startY, final int endX, final int endY) {
            int gridX = startX;
            int gridY = startY;
            while (true) {
                if (!MansionGrid.isHouse(grid, gridX + gridDirection.getStepX(), gridY + gridDirection.getStepZ())) {
                    traverseTurn(pieces, data);
                    gridDirection = gridDirection.getClockWise();
                    if (gridX != endX || gridY != endY || gridDirection != gridDirection) {
                        traverseWallPiece(pieces, data);
                    }
                } else if (MansionGrid.isHouse(grid, gridX + gridDirection.getStepX(), gridY + gridDirection.getStepZ()) && MansionGrid.isHouse(grid, gridX + gridDirection.getStepX() + gridDirection.getCounterClockWise().getStepX(), gridY + gridDirection.getStepZ() + gridDirection.getCounterClockWise().getStepZ())) {
                    traverseInnerTurn(pieces, data);
                    gridX += gridDirection.getStepX();
                    gridY += gridDirection.getStepZ();
                    gridDirection = gridDirection.getCounterClockWise();
                } else {
                    gridX += gridDirection.getStepX();
                    gridY += gridDirection.getStepZ();
                    if (gridX != endX || gridY != endY || gridDirection != gridDirection) {
                        traverseWallPiece(pieces, data);
                    }
                }
                if (gridX == endX && gridY == endY && gridDirection == gridDirection) {
                    return;
                }
            }
        }

        private void createRoof(final List<WoodlandMansionPiece> pieces, final BlockPos roofOrigin, final Rotation rotation, final SimpleGrid grid, final SimpleGrid aboveGrid) {
            for (int y = 0; y < grid.height; y++) {
                for (int x = 0; x < grid.width; x++) {
                    BlockPos position = roofOrigin.relative(rotation.rotate(Direction.SOUTH), 8 + ((y - this.startY) * 8)).relative(rotation.rotate(Direction.EAST), (x - this.startX) * 8);
                    boolean isAbove = aboveGrid != null && MansionGrid.isHouse(aboveGrid, x, y);
                    if (MansionGrid.isHouse(grid, x, y) && !isAbove) {
                        pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof", position.above(3), rotation));
                        if (!MansionGrid.isHouse(grid, x + 1, y)) {
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", position.relative(rotation.rotate(Direction.EAST), 6), rotation));
                        }
                        if (!MansionGrid.isHouse(grid, x - 1, y)) {
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", position.relative(rotation.rotate(Direction.EAST), 0).relative(rotation.rotate(Direction.SOUTH), 7), rotation.getRotated(Rotation.CLOCKWISE_180)));
                        }
                        if (!MansionGrid.isHouse(grid, x, y - 1)) {
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", position.relative(rotation.rotate(Direction.WEST), 1), rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                        }
                        if (!MansionGrid.isHouse(grid, x, y + 1)) {
                            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_front", position.relative(rotation.rotate(Direction.EAST), 6).relative(rotation.rotate(Direction.SOUTH), 6), rotation.getRotated(Rotation.CLOCKWISE_90)));
                        }
                    }
                }
            }
            if (aboveGrid != null) {
                for (int y2 = 0; y2 < grid.height; y2++) {
                    for (int x2 = 0; x2 < grid.width; x2++) {
                        BlockPos position2 = roofOrigin.relative(rotation.rotate(Direction.SOUTH), 8 + ((y2 - this.startY) * 8)).relative(rotation.rotate(Direction.EAST), (x2 - this.startX) * 8);
                        boolean isAbove2 = MansionGrid.isHouse(aboveGrid, x2, y2);
                        if (MansionGrid.isHouse(grid, x2, y2) && isAbove2) {
                            if (!MansionGrid.isHouse(grid, x2 + 1, y2)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", position2.relative(rotation.rotate(Direction.EAST), 7), rotation));
                            }
                            if (!MansionGrid.isHouse(grid, x2 - 1, y2)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", position2.relative(rotation.rotate(Direction.WEST), 1).relative(rotation.rotate(Direction.SOUTH), 6), rotation.getRotated(Rotation.CLOCKWISE_180)));
                            }
                            if (!MansionGrid.isHouse(grid, x2, y2 - 1)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", position2.relative(rotation.rotate(Direction.WEST), 0).relative(rotation.rotate(Direction.NORTH), 1), rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                            }
                            if (!MansionGrid.isHouse(grid, x2, y2 + 1)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall", position2.relative(rotation.rotate(Direction.EAST), 6).relative(rotation.rotate(Direction.SOUTH), 7), rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                            if (!MansionGrid.isHouse(grid, x2 + 1, y2)) {
                                if (!MansionGrid.isHouse(grid, x2, y2 - 1)) {
                                    pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", position2.relative(rotation.rotate(Direction.EAST), 7).relative(rotation.rotate(Direction.NORTH), 2), rotation));
                                }
                                if (!MansionGrid.isHouse(grid, x2, y2 + 1)) {
                                    pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", position2.relative(rotation.rotate(Direction.EAST), 8).relative(rotation.rotate(Direction.SOUTH), 7), rotation.getRotated(Rotation.CLOCKWISE_90)));
                                }
                            }
                            if (!MansionGrid.isHouse(grid, x2 - 1, y2)) {
                                if (!MansionGrid.isHouse(grid, x2, y2 - 1)) {
                                    pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", position2.relative(rotation.rotate(Direction.WEST), 2).relative(rotation.rotate(Direction.NORTH), 1), rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                                }
                                if (!MansionGrid.isHouse(grid, x2, y2 + 1)) {
                                    pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "small_wall_corner", position2.relative(rotation.rotate(Direction.WEST), 1).relative(rotation.rotate(Direction.SOUTH), 8), rotation.getRotated(Rotation.CLOCKWISE_180)));
                                }
                            }
                        }
                    }
                }
            }
            for (int y3 = 0; y3 < grid.height; y3++) {
                for (int x3 = 0; x3 < grid.width; x3++) {
                    BlockPos position3 = roofOrigin.relative(rotation.rotate(Direction.SOUTH), 8 + ((y3 - this.startY) * 8)).relative(rotation.rotate(Direction.EAST), (x3 - this.startX) * 8);
                    boolean isAbove3 = aboveGrid != null && MansionGrid.isHouse(aboveGrid, x3, y3);
                    if (MansionGrid.isHouse(grid, x3, y3) && !isAbove3) {
                        if (!MansionGrid.isHouse(grid, x3 + 1, y3)) {
                            BlockPos p2 = position3.relative(rotation.rotate(Direction.EAST), 6);
                            if (!MansionGrid.isHouse(grid, x3, y3 + 1)) {
                                BlockPos p3 = p2.relative(rotation.rotate(Direction.SOUTH), 6);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", p3, rotation));
                            } else if (MansionGrid.isHouse(grid, x3 + 1, y3 + 1)) {
                                BlockPos p32 = p2.relative(rotation.rotate(Direction.SOUTH), 5);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", p32, rotation));
                            }
                            if (!MansionGrid.isHouse(grid, x3, y3 - 1)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", p2, rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                            } else if (MansionGrid.isHouse(grid, x3 + 1, y3 - 1)) {
                                BlockPos p33 = position3.relative(rotation.rotate(Direction.EAST), 9);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", p33.relative(rotation.rotate(Direction.NORTH), 2), rotation.getRotated(Rotation.CLOCKWISE_90)));
                            }
                        }
                        if (!MansionGrid.isHouse(grid, x3 - 1, y3)) {
                            BlockPos p22 = position3.relative(rotation.rotate(Direction.EAST), 0).relative(rotation.rotate(Direction.SOUTH), 0);
                            if (!MansionGrid.isHouse(grid, x3, y3 + 1)) {
                                BlockPos p34 = p22.relative(rotation.rotate(Direction.SOUTH), 6);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", p34, rotation.getRotated(Rotation.CLOCKWISE_90)));
                            } else if (MansionGrid.isHouse(grid, x3 - 1, y3 + 1)) {
                                BlockPos p35 = p22.relative(rotation.rotate(Direction.SOUTH), 8);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", p35.relative(rotation.rotate(Direction.WEST), 3), rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
                            }
                            if (!MansionGrid.isHouse(grid, x3, y3 - 1)) {
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_corner", p22, rotation.getRotated(Rotation.CLOCKWISE_180)));
                            } else if (MansionGrid.isHouse(grid, x3 - 1, y3 - 1)) {
                                BlockPos p36 = p22.relative(rotation.rotate(Direction.SOUTH), 1);
                                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "roof_inner_corner", p36, rotation.getRotated(Rotation.CLOCKWISE_180)));
                            }
                        }
                    }
                }
            }
        }

        private void entrance(final List<WoodlandMansionPiece> pieces, final PlacementData data) {
            Direction west = data.rotation.rotate(Direction.WEST);
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "entrance", data.position.relative(west, 9), data.rotation));
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), 16);
        }

        private void traverseWallPiece(final List<WoodlandMansionPiece> pieces, final PlacementData data) {
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, data.wallType, data.position.relative(data.rotation.rotate(Direction.EAST), 7), data.rotation));
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), 8);
        }

        private void traverseTurn(final List<WoodlandMansionPiece> pieces, final PlacementData data) {
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), -1);
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, "wall_corner", data.position, data.rotation));
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), -7);
            data.position = data.position.relative(data.rotation.rotate(Direction.WEST), -6);
            data.rotation = data.rotation.getRotated(Rotation.CLOCKWISE_90);
        }

        private void traverseInnerTurn(final List<WoodlandMansionPiece> pieces, final PlacementData data) {
            data.position = data.position.relative(data.rotation.rotate(Direction.SOUTH), 6);
            data.position = data.position.relative(data.rotation.rotate(Direction.EAST), 8);
            data.rotation = data.rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
        }

        private void addRoom1x1(final List<WoodlandMansionPiece> pieces, final BlockPos roomPos, final Rotation rotation, final Direction doorDir, final FloorRoomCollection rooms) {
            Rotation pieceRot = Rotation.NONE;
            String roomType = rooms.get1x1(this.random);
            if (doorDir != Direction.EAST) {
                if (doorDir == Direction.NORTH) {
                    pieceRot = pieceRot.getRotated(Rotation.COUNTERCLOCKWISE_90);
                } else if (doorDir == Direction.WEST) {
                    pieceRot = pieceRot.getRotated(Rotation.CLOCKWISE_180);
                } else if (doorDir == Direction.SOUTH) {
                    pieceRot = pieceRot.getRotated(Rotation.CLOCKWISE_90);
                } else {
                    roomType = rooms.get1x1Secret(this.random);
                }
            }
            BlockPos orientation = StructureTemplate.getZeroPositionWithTransform(new BlockPos(1, 0, 0), Mirror.NONE, pieceRot, 7, 7);
            Rotation pieceRot2 = pieceRot.getRotated(rotation);
            BlockPos orientation2 = orientation.rotate(rotation);
            BlockPos pos = roomPos.offset(orientation2.getX(), 0, orientation2.getZ());
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, roomType, pos, pieceRot2));
        }

        private void addRoom1x2(final List<WoodlandMansionPiece> pieces, final BlockPos roomPos, final Rotation rotation, final Direction roomDir, final Direction doorDir, final FloorRoomCollection rooms, final boolean isStairsRoom) {
            if (doorDir == Direction.EAST && roomDir == Direction.SOUTH) {
                BlockPos pos = roomPos.relative(rotation.rotate(Direction.EAST), 1);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2SideEntrance(this.random, isStairsRoom), pos, rotation));
            } else if (doorDir == Direction.EAST && roomDir == Direction.NORTH) {
                BlockPos pos2 = roomPos.relative(rotation.rotate(Direction.EAST), 1);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2SideEntrance(this.random, isStairsRoom), pos2.relative(rotation.rotate(Direction.SOUTH), 6), rotation, Mirror.LEFT_RIGHT));
            } else if (doorDir == Direction.WEST && roomDir == Direction.NORTH) {
                BlockPos pos3 = roomPos.relative(rotation.rotate(Direction.EAST), 7);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2SideEntrance(this.random, isStairsRoom), pos3.relative(rotation.rotate(Direction.SOUTH), 6), rotation.getRotated(Rotation.CLOCKWISE_180)));
            } else if (doorDir == Direction.WEST && roomDir == Direction.SOUTH) {
                BlockPos pos4 = roomPos.relative(rotation.rotate(Direction.EAST), 7);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2SideEntrance(this.random, isStairsRoom), pos4, rotation, Mirror.FRONT_BACK));
            } else if (doorDir == Direction.SOUTH && roomDir == Direction.EAST) {
                BlockPos pos5 = roomPos.relative(rotation.rotate(Direction.EAST), 1);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2SideEntrance(this.random, isStairsRoom), pos5, rotation.getRotated(Rotation.CLOCKWISE_90), Mirror.LEFT_RIGHT));
            } else if (doorDir == Direction.SOUTH && roomDir == Direction.WEST) {
                BlockPos pos6 = roomPos.relative(rotation.rotate(Direction.EAST), 7);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2SideEntrance(this.random, isStairsRoom), pos6, rotation.getRotated(Rotation.CLOCKWISE_90)));
            } else if (doorDir == Direction.NORTH && roomDir == Direction.WEST) {
                BlockPos pos7 = roomPos.relative(rotation.rotate(Direction.EAST), 7);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2SideEntrance(this.random, isStairsRoom), pos7.relative(rotation.rotate(Direction.SOUTH), 6), rotation.getRotated(Rotation.CLOCKWISE_90), Mirror.FRONT_BACK));
            } else if (doorDir == Direction.NORTH && roomDir == Direction.EAST) {
                BlockPos pos8 = roomPos.relative(rotation.rotate(Direction.EAST), 1);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2SideEntrance(this.random, isStairsRoom), pos8.relative(rotation.rotate(Direction.SOUTH), 6), rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
            } else if (doorDir == Direction.SOUTH && roomDir == Direction.NORTH) {
                BlockPos pos9 = roomPos.relative(rotation.rotate(Direction.EAST), 1);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2FrontEntrance(this.random, isStairsRoom), pos9.relative(rotation.rotate(Direction.NORTH), 8), rotation));
            } else if (doorDir == Direction.NORTH && roomDir == Direction.SOUTH) {
                BlockPos pos10 = roomPos.relative(rotation.rotate(Direction.EAST), 7);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2FrontEntrance(this.random, isStairsRoom), pos10.relative(rotation.rotate(Direction.SOUTH), 14), rotation.getRotated(Rotation.CLOCKWISE_180)));
            } else if (doorDir == Direction.WEST && roomDir == Direction.EAST) {
                BlockPos pos11 = roomPos.relative(rotation.rotate(Direction.EAST), 15);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2FrontEntrance(this.random, isStairsRoom), pos11, rotation.getRotated(Rotation.CLOCKWISE_90)));
            } else if (doorDir == Direction.EAST && roomDir == Direction.WEST) {
                BlockPos pos12 = roomPos.relative(rotation.rotate(Direction.WEST), 7);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2FrontEntrance(this.random, isStairsRoom), pos12.relative(rotation.rotate(Direction.SOUTH), 6), rotation.getRotated(Rotation.COUNTERCLOCKWISE_90)));
            } else if (doorDir == Direction.UP && roomDir == Direction.EAST) {
                BlockPos pos13 = roomPos.relative(rotation.rotate(Direction.EAST), 15);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2Secret(this.random), pos13, rotation.getRotated(Rotation.CLOCKWISE_90)));
            } else if (doorDir == Direction.UP && roomDir == Direction.SOUTH) {
                BlockPos pos14 = roomPos.relative(rotation.rotate(Direction.EAST), 1);
                pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get1x2Secret(this.random), pos14.relative(rotation.rotate(Direction.NORTH), 0), rotation));
            }
        }

        private void addRoom2x2(final List<WoodlandMansionPiece> pieces, final BlockPos roomPos, final Rotation rotation, final Direction roomDir, final Direction doorDir, final FloorRoomCollection rooms) {
            int east = 0;
            int south = 0;
            Rotation rot = rotation;
            Mirror mirror = Mirror.NONE;
            if (doorDir == Direction.EAST && roomDir == Direction.SOUTH) {
                east = -7;
            } else if (doorDir == Direction.EAST && roomDir == Direction.NORTH) {
                east = -7;
                south = 6;
                mirror = Mirror.LEFT_RIGHT;
            } else if (doorDir == Direction.NORTH && roomDir == Direction.EAST) {
                east = 1;
                south = 14;
                rot = rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
            } else if (doorDir == Direction.NORTH && roomDir == Direction.WEST) {
                east = 7;
                south = 14;
                rot = rotation.getRotated(Rotation.COUNTERCLOCKWISE_90);
                mirror = Mirror.LEFT_RIGHT;
            } else if (doorDir == Direction.SOUTH && roomDir == Direction.WEST) {
                east = 7;
                south = -8;
                rot = rotation.getRotated(Rotation.CLOCKWISE_90);
            } else if (doorDir == Direction.SOUTH && roomDir == Direction.EAST) {
                east = 1;
                south = -8;
                rot = rotation.getRotated(Rotation.CLOCKWISE_90);
                mirror = Mirror.LEFT_RIGHT;
            } else if (doorDir == Direction.WEST && roomDir == Direction.NORTH) {
                east = 15;
                south = 6;
                rot = rotation.getRotated(Rotation.CLOCKWISE_180);
            } else if (doorDir == Direction.WEST && roomDir == Direction.SOUTH) {
                east = 15;
                mirror = Mirror.FRONT_BACK;
            }
            BlockPos pos = roomPos.relative(rotation.rotate(Direction.EAST), east);
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get2x2(this.random), pos.relative(rotation.rotate(Direction.SOUTH), south), rot, mirror));
        }

        private void addRoom2x2Secret(final List<WoodlandMansionPiece> pieces, final BlockPos roomPos, final Rotation rotation, final FloorRoomCollection rooms) {
            BlockPos pos = roomPos.relative(rotation.rotate(Direction.EAST), 1);
            pieces.add(new WoodlandMansionPiece(this.structureTemplateManager, rooms.get2x2Secret(this.random), pos, rotation, Mirror.NONE));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$MansionGrid.class */
    public static class MansionGrid {
        private static final int DEFAULT_SIZE = 11;
        private static final int CLEAR = 0;
        private static final int CORRIDOR = 1;
        private static final int ROOM = 2;
        private static final int START_ROOM = 3;
        private static final int TEST_ROOM = 4;
        private static final int BLOCKED = 5;
        private static final int ROOM_1x1 = 65536;
        private static final int ROOM_1x2 = 131072;
        private static final int ROOM_2x2 = 262144;
        private static final int ROOM_ORIGIN_FLAG = 1048576;
        private static final int ROOM_DOOR_FLAG = 2097152;
        private static final int ROOM_STAIRS_FLAG = 4194304;
        private static final int ROOM_CORRIDOR_FLAG = 8388608;
        private static final int ROOM_TYPE_MASK = 983040;
        private static final int ROOM_ID_MASK = 65535;
        private final RandomSource random;
        private final SimpleGrid thirdFloorGrid;
        private final SimpleGrid[] floorRooms;
        private final int entranceX = 7;
        private final int entranceY = 4;
        private final SimpleGrid baseGrid = new SimpleGrid(11, 11, 5);

        public MansionGrid(final RandomSource random) {
            this.random = random;
            this.baseGrid.set(this.entranceX, this.entranceY, this.entranceX + 1, this.entranceY + 1, 3);
            this.baseGrid.set(this.entranceX - 1, this.entranceY, this.entranceX - 1, this.entranceY + 1, 2);
            this.baseGrid.set(this.entranceX + 2, this.entranceY - 2, this.entranceX + 3, this.entranceY + 3, 5);
            this.baseGrid.set(this.entranceX + 1, this.entranceY - 2, this.entranceX + 1, this.entranceY - 1, 1);
            this.baseGrid.set(this.entranceX + 1, this.entranceY + 2, this.entranceX + 1, this.entranceY + 3, 1);
            this.baseGrid.set(this.entranceX - 1, this.entranceY - 1, 1);
            this.baseGrid.set(this.entranceX - 1, this.entranceY + 2, 1);
            this.baseGrid.set(0, 0, 11, 1, 5);
            this.baseGrid.set(0, 9, 11, 11, 5);
            recursiveCorridor(this.baseGrid, this.entranceX, this.entranceY - 2, Direction.WEST, 6);
            recursiveCorridor(this.baseGrid, this.entranceX, this.entranceY + 3, Direction.WEST, 6);
            recursiveCorridor(this.baseGrid, this.entranceX - 2, this.entranceY - 1, Direction.WEST, 3);
            recursiveCorridor(this.baseGrid, this.entranceX - 2, this.entranceY + 2, Direction.WEST, 3);
            do {
            } while (cleanEdges(this.baseGrid));
            this.floorRooms = new SimpleGrid[3];
            this.floorRooms[0] = new SimpleGrid(11, 11, 5);
            this.floorRooms[1] = new SimpleGrid(11, 11, 5);
            this.floorRooms[2] = new SimpleGrid(11, 11, 5);
            identifyRooms(this.baseGrid, this.floorRooms[0]);
            identifyRooms(this.baseGrid, this.floorRooms[1]);
            this.floorRooms[0].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
            this.floorRooms[1].set(this.entranceX + 1, this.entranceY, this.entranceX + 1, this.entranceY + 1, 8388608);
            this.thirdFloorGrid = new SimpleGrid(this.baseGrid.width, this.baseGrid.height, 5);
            setupThirdFloor();
            identifyRooms(this.thirdFloorGrid, this.floorRooms[2]);
        }

        public static boolean isHouse(final SimpleGrid grid, final int x, final int y) {
            int value = grid.get(x, y);
            return value == 1 || value == 2 || value == 3 || value == 4;
        }

        public boolean isRoomId(final SimpleGrid grid, final int x, final int y, final int floor, final int roomId) {
            return (this.floorRooms[floor].get(x, y) & ROOM_ID_MASK) == roomId;
        }

        public Direction get1x2RoomDirection(final SimpleGrid grid, final int x, final int y, final int floorNum, final int roomId) {
            Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
            while (it.hasNext()) {
                Direction direction = it.next();
                if (isRoomId(grid, x + direction.getStepX(), y + direction.getStepZ(), floorNum, roomId)) {
                    return direction;
                }
            }
            return null;
        }

        private void recursiveCorridor(final SimpleGrid grid, final int x, final int y, final Direction heading, final int depth) {
            if (depth <= 0) {
                return;
            }
            grid.set(x, y, 1);
            grid.setif(x + heading.getStepX(), y + heading.getStepZ(), 0, 1);
            int attempts = 0;
            while (true) {
                if (attempts >= 8) {
                    break;
                }
                Direction nextDir = Direction.from2DDataValue(this.random.nextInt(4));
                if (nextDir != heading.getOpposite() && (nextDir != Direction.EAST || !this.random.nextBoolean())) {
                    int nx = x + heading.getStepX();
                    int ny = y + heading.getStepZ();
                    if (grid.get(nx + nextDir.getStepX(), ny + nextDir.getStepZ()) == 0 && grid.get(nx + (nextDir.getStepX() * 2), ny + (nextDir.getStepZ() * 2)) == 0) {
                        recursiveCorridor(grid, x + heading.getStepX() + nextDir.getStepX(), y + heading.getStepZ() + nextDir.getStepZ(), nextDir, depth - 1);
                        break;
                    }
                }
                attempts++;
            }
            Direction cw = heading.getClockWise();
            Direction ccw = heading.getCounterClockWise();
            grid.setif(x + cw.getStepX(), y + cw.getStepZ(), 0, 2);
            grid.setif(x + ccw.getStepX(), y + ccw.getStepZ(), 0, 2);
            grid.setif(x + heading.getStepX() + cw.getStepX(), y + heading.getStepZ() + cw.getStepZ(), 0, 2);
            grid.setif(x + heading.getStepX() + ccw.getStepX(), y + heading.getStepZ() + ccw.getStepZ(), 0, 2);
            grid.setif(x + (heading.getStepX() * 2), y + (heading.getStepZ() * 2), 0, 2);
            grid.setif(x + (cw.getStepX() * 2), y + (cw.getStepZ() * 2), 0, 2);
            grid.setif(x + (ccw.getStepX() * 2), y + (ccw.getStepZ() * 2), 0, 2);
        }

        private boolean cleanEdges(final SimpleGrid grid) {
            boolean touched = false;
            for (int y = 0; y < grid.height; y++) {
                for (int x = 0; x < grid.width; x++) {
                    if (grid.get(x, y) == 0) {
                        int directNeighbors = 0 + (isHouse(grid, x + 1, y) ? 1 : 0) + (isHouse(grid, x - 1, y) ? 1 : 0) + (isHouse(grid, x, y + 1) ? 1 : 0) + (isHouse(grid, x, y - 1) ? 1 : 0);
                        if (directNeighbors >= 3) {
                            grid.set(x, y, 2);
                            touched = true;
                        } else if (directNeighbors == 2) {
                            int diagonalNeighbors = 0 + (isHouse(grid, x + 1, y + 1) ? 1 : 0);
                            if (diagonalNeighbors + (isHouse(grid, x - 1, y + 1) ? 1 : 0) + (isHouse(grid, x + 1, y - 1) ? 1 : 0) + (isHouse(grid, x - 1, y - 1) ? 1 : 0) <= 1) {
                                grid.set(x, y, 2);
                                touched = true;
                            }
                        }
                    }
                }
            }
            return touched;
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$MansionGrid$GridPos.class */
        public static final class GridPos extends Record {
            private final int x;
            private final int y;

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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.MansionGrid.GridPos.toString():java.lang.String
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
                */
            public final java.lang.String toString() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.MansionGrid.GridPos.toString():java.lang.String");
            }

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
            /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.MansionGrid.GridPos.hashCode():int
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
                */
            public final int hashCode() {
                /*
                    r2 = this;
                    r0 = r2
                    // decode failed: Can't encode constant CLASS as encoded value
                    r1 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.MansionGrid.GridPos.hashCode():int");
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
            /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.MansionGrid.GridPos.equals(java.lang.Object):boolean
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
                */
            public final boolean equals(java.lang.Object r4) {
                /*
                    r3 = this;
                    r0 = r3
                    r1 = r4
                    // decode failed: Can't encode constant CLASS as encoded value
                    r2 = -1
                */
                throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.MansionGrid.GridPos.equals(java.lang.Object):boolean");
            }

            private GridPos(int x, int y) {
                this.x = x;
                this.y = y;
            }

            public int x() {
                return this.x;
            }

            public int y() {
                return this.y;
            }
        }

        private void setupThirdFloor() {
            List<GridPos> potentialRooms = new ArrayList<>();
            SimpleGrid floor = this.floorRooms[1];
            for (int y = 0; y < this.thirdFloorGrid.height; y++) {
                for (int x = 0; x < this.thirdFloorGrid.width; x++) {
                    int roomData = floor.get(x, y);
                    int roomType = roomData & ROOM_TYPE_MASK;
                    if (roomType == 131072 && (roomData & 2097152) == 2097152) {
                        potentialRooms.add(new GridPos(x, y));
                    }
                }
            }
            if (potentialRooms.isEmpty()) {
                this.thirdFloorGrid.set(0, 0, this.thirdFloorGrid.width, this.thirdFloorGrid.height, 5);
                return;
            }
            GridPos roomPos = potentialRooms.get(this.random.nextInt(potentialRooms.size()));
            int roomData2 = floor.get(roomPos.x(), roomPos.y());
            floor.set(roomPos.x(), roomPos.y(), roomData2 | 4194304);
            Direction roomDir = get1x2RoomDirection(this.baseGrid, roomPos.x(), roomPos.y(), 1, roomData2 & ROOM_ID_MASK);
            int roomEndX = roomPos.x() + roomDir.getStepX();
            int roomEndY = roomPos.y() + roomDir.getStepZ();
            for (int y2 = 0; y2 < this.thirdFloorGrid.height; y2++) {
                for (int x2 = 0; x2 < this.thirdFloorGrid.width; x2++) {
                    if (!isHouse(this.baseGrid, x2, y2)) {
                        this.thirdFloorGrid.set(x2, y2, 5);
                    } else if (x2 == roomPos.x() && y2 == roomPos.y()) {
                        this.thirdFloorGrid.set(x2, y2, 3);
                    } else if (x2 == roomEndX && y2 == roomEndY) {
                        this.thirdFloorGrid.set(x2, y2, 3);
                        this.floorRooms[2].set(x2, y2, 8388608);
                    }
                }
            }
            List<Direction> potentialCorridors = new ArrayList<>();
            Iterator<Direction> it = Direction.Plane.HORIZONTAL.iterator();
            while (it.hasNext()) {
                Direction direction = it.next();
                if (this.thirdFloorGrid.get(roomEndX + direction.getStepX(), roomEndY + direction.getStepZ()) == 0) {
                    potentialCorridors.add(direction);
                }
            }
            if (potentialCorridors.isEmpty()) {
                this.thirdFloorGrid.set(0, 0, this.thirdFloorGrid.width, this.thirdFloorGrid.height, 5);
                floor.set(roomPos.x(), roomPos.y(), roomData2);
                return;
            }
            Direction corridorDir = potentialCorridors.get(this.random.nextInt(potentialCorridors.size()));
            recursiveCorridor(this.thirdFloorGrid, roomEndX + corridorDir.getStepX(), roomEndY + corridorDir.getStepZ(), corridorDir, 4);
            do {
            } while (cleanEdges(this.thirdFloorGrid));
        }

        private void identifyRooms(final SimpleGrid fromGrid, final SimpleGrid roomGrid) {
            List<GridPos> roomPos = new ArrayList<>();
            for (int y = 0; y < fromGrid.height; y++) {
                for (int x = 0; x < fromGrid.width; x++) {
                    if (fromGrid.get(x, y) == 2) {
                        roomPos.add(new GridPos(x, y));
                    }
                }
            }
            Util.shuffle(roomPos, this.random);
            int roomId = 10;
            for (GridPos pos : roomPos) {
                int x2 = pos.x();
                int y2 = pos.y();
                if (roomGrid.get(x2, y2) == 0) {
                    int x0 = x2;
                    int x1 = x2;
                    int y0 = y2;
                    int y1 = y2;
                    int type = 65536;
                    if (roomGrid.get(x2 + 1, y2) == 0 && roomGrid.get(x2, y2 + 1) == 0 && roomGrid.get(x2 + 1, y2 + 1) == 0 && fromGrid.get(x2 + 1, y2) == 2 && fromGrid.get(x2, y2 + 1) == 2 && fromGrid.get(x2 + 1, y2 + 1) == 2) {
                        x1++;
                        y1++;
                        type = 262144;
                    } else if (roomGrid.get(x2 - 1, y2) == 0 && roomGrid.get(x2, y2 + 1) == 0 && roomGrid.get(x2 - 1, y2 + 1) == 0 && fromGrid.get(x2 - 1, y2) == 2 && fromGrid.get(x2, y2 + 1) == 2 && fromGrid.get(x2 - 1, y2 + 1) == 2) {
                        x0--;
                        y1++;
                        type = 262144;
                    } else if (roomGrid.get(x2 - 1, y2) == 0 && roomGrid.get(x2, y2 - 1) == 0 && roomGrid.get(x2 - 1, y2 - 1) == 0 && fromGrid.get(x2 - 1, y2) == 2 && fromGrid.get(x2, y2 - 1) == 2 && fromGrid.get(x2 - 1, y2 - 1) == 2) {
                        x0--;
                        y0--;
                        type = 262144;
                    } else if (roomGrid.get(x2 + 1, y2) == 0 && fromGrid.get(x2 + 1, y2) == 2) {
                        x1++;
                        type = 131072;
                    } else if (roomGrid.get(x2, y2 + 1) == 0 && fromGrid.get(x2, y2 + 1) == 2) {
                        y1++;
                        type = 131072;
                    } else if (roomGrid.get(x2 - 1, y2) == 0 && fromGrid.get(x2 - 1, y2) == 2) {
                        x0--;
                        type = 131072;
                    } else if (roomGrid.get(x2, y2 - 1) == 0 && fromGrid.get(x2, y2 - 1) == 2) {
                        y0--;
                        type = 131072;
                    }
                    int doorX = this.random.nextBoolean() ? x0 : x1;
                    int doorY = this.random.nextBoolean() ? y0 : y1;
                    int doorFlag = 2097152;
                    if (!fromGrid.edgesTo(doorX, doorY, 1)) {
                        doorX = doorX == x0 ? x1 : x0;
                        doorY = doorY == y0 ? y1 : y0;
                        if (!fromGrid.edgesTo(doorX, doorY, 1)) {
                            doorY = doorY == y0 ? y1 : y0;
                            if (!fromGrid.edgesTo(doorX, doorY, 1)) {
                                doorX = doorX == x0 ? x1 : x0;
                                doorY = doorY == y0 ? y1 : y0;
                                if (!fromGrid.edgesTo(doorX, doorY, 1)) {
                                    doorFlag = 0;
                                    doorX = x0;
                                    doorY = y0;
                                }
                            }
                        }
                    }
                    for (int ry = y0; ry <= y1; ry++) {
                        for (int rx = x0; rx <= x1; rx++) {
                            if (rx == doorX && ry == doorY) {
                                roomGrid.set(rx, ry, 1048576 | doorFlag | type | roomId);
                            } else {
                                roomGrid.set(rx, ry, type | roomId);
                            }
                        }
                    }
                    roomId++;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$SimpleGrid.class */
    public static class SimpleGrid {
        private final int[][] grid;
        private final int width;
        private final int height;
        private final int valueIfOutside;

        public SimpleGrid(final int width, final int height, final int valueIfOutside) {
            this.width = width;
            this.height = height;
            this.valueIfOutside = valueIfOutside;
            this.grid = new int[width][height];
        }

        public void set(final int x, final int y, final int value) {
            if (x >= 0 && x < this.width && y >= 0 && y < this.height) {
                this.grid[x][y] = value;
            }
        }

        public void set(final int x0, final int y0, final int x1, final int y1, final int value) {
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    set(x, y, value);
                }
            }
        }

        public int get(final int x, final int y) {
            if (x >= 0 && x < this.width && y >= 0 && y < this.height) {
                return this.grid[x][y];
            }
            return this.valueIfOutside;
        }

        public void setif(final int x, final int y, final int ifValue, final int value) {
            if (get(x, y) == ifValue) {
                set(x, y, value);
            }
        }

        public boolean edgesTo(final int x, final int y, final int ifValue) {
            return get(x - 1, y) == ifValue || get(x + 1, y) == ifValue || get(x, y + 1) == ifValue || get(x, y - 1) == ifValue;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$FloorRoomCollection.class */
    public static abstract class FloorRoomCollection {
        public abstract String get1x1(RandomSource random);

        public abstract String get1x1Secret(RandomSource random);

        public abstract String get1x2SideEntrance(RandomSource random, boolean isStairsRoom);

        public abstract String get1x2FrontEntrance(RandomSource random, boolean isStairsRoom);

        public abstract String get1x2Secret(RandomSource random);

        public abstract String get2x2(RandomSource random);

        public abstract String get2x2Secret(RandomSource random);

        private FloorRoomCollection() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$FirstFloorRoomCollection.class */
    public static class FirstFloorRoomCollection extends FloorRoomCollection {
        private FirstFloorRoomCollection() {
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x1(final RandomSource random) {
            return "1x1_a" + (random.nextInt(5) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x1Secret(final RandomSource random) {
            return "1x1_as" + (random.nextInt(4) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x2SideEntrance(final RandomSource random, final boolean isStairsRoom) {
            return "1x2_a" + (random.nextInt(9) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x2FrontEntrance(final RandomSource random, final boolean isStairsRoom) {
            return "1x2_b" + (random.nextInt(5) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x2Secret(final RandomSource random) {
            return "1x2_s" + (random.nextInt(2) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get2x2(final RandomSource random) {
            return "2x2_a" + (random.nextInt(4) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get2x2Secret(final RandomSource random) {
            return "2x2_s1";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$SecondFloorRoomCollection.class */
    public static class SecondFloorRoomCollection extends FloorRoomCollection {
        private SecondFloorRoomCollection() {
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x1(final RandomSource random) {
            return "1x1_b" + (random.nextInt(5) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x1Secret(final RandomSource random) {
            return "1x1_as" + (random.nextInt(4) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x2SideEntrance(final RandomSource random, final boolean isStairsRoom) {
            if (isStairsRoom) {
                return "1x2_c_stairs";
            }
            return "1x2_c" + (random.nextInt(4) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x2FrontEntrance(final RandomSource random, final boolean isStairsRoom) {
            if (isStairsRoom) {
                return "1x2_d_stairs";
            }
            return "1x2_d" + (random.nextInt(5) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get1x2Secret(final RandomSource random) {
            return "1x2_se" + (random.nextInt(1) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get2x2(final RandomSource random) {
            return "2x2_b" + (random.nextInt(5) + 1);
        }

        @Override // net.minecraft.world.level.levelgen.structure.structures.WoodlandMansionPieces.FloorRoomCollection
        public String get2x2Secret(final RandomSource random) {
            return "2x2_s1";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/level/levelgen/structure/structures/WoodlandMansionPieces$ThirdFloorRoomCollection.class */
    public static class ThirdFloorRoomCollection extends SecondFloorRoomCollection {
        private ThirdFloorRoomCollection() {
        }
    }
}
