package net.minecraft.server.level;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/server/level/PlayerSpawnFinder.class */
public class PlayerSpawnFinder {
    private static final EntityDimensions PLAYER_DIMENSIONS = EntityTypes.PLAYER.getDimensions();
    private static final int ABSOLUTE_MAX_ATTEMPTS = 1024;
    private final ServerLevel level;
    private final BlockPos spawnSuggestion;
    private final int radius;
    private final int candidateCount;
    private final int coprime;
    private final int offset;
    private int nextCandidateIndex;
    private final CompletableFuture<Vec3> finishedFuture = new CompletableFuture<>();

    private PlayerSpawnFinder(final ServerLevel level, final BlockPos spawnSuggestion, final int radius) {
        this.level = level;
        this.spawnSuggestion = spawnSuggestion;
        this.radius = radius;
        long squareSide = (radius * 2) + 1;
        this.candidateCount = (int) Math.min(1024L, squareSide * squareSide);
        this.coprime = getCoprime(this.candidateCount);
        this.offset = RandomSource.createThreadLocalInstance().nextInt(this.candidateCount);
    }

    public static CompletableFuture<Vec3> findSpawn(final ServerLevel level, final BlockPos spawnSuggestion) {
        if (level.getServer().getWorldData().getGameType() == GameType.SPECTATOR) {
            return CompletableFuture.completedFuture(Vec3.atBottomCenterOf(spawnSuggestion));
        }
        if (level.getServer().getWorldData().getGameType() == GameType.ADVENTURE) {
            return CompletableFuture.completedFuture(fixupSpawnHeight(level, spawnSuggestion));
        }
        int radius = Math.max(0, ((Integer) level.getGameRules().get(GameRules.RESPAWN_RADIUS)).intValue());
        int distToBorder = Mth.floor(level.getWorldBorder().getDistanceToBorder(spawnSuggestion.getX(), spawnSuggestion.getZ()));
        if (distToBorder < radius) {
            radius = distToBorder;
        }
        if (distToBorder <= 1) {
            radius = 1;
        }
        PlayerSpawnFinder finder = new PlayerSpawnFinder(level, spawnSuggestion, radius);
        finder.scheduleNext();
        return finder.finishedFuture;
    }

    private void scheduleNext() {
        int candidateIndex = this.nextCandidateIndex;
        this.nextCandidateIndex = candidateIndex + 1;
        if (candidateIndex < this.candidateCount) {
            int value = (this.offset + (this.coprime * candidateIndex)) % this.candidateCount;
            int deltaX = value % ((this.radius * 2) + 1);
            int deltaZ = value / ((this.radius * 2) + 1);
            int targetX = (this.spawnSuggestion.getX() + deltaX) - this.radius;
            int targetZ = (this.spawnSuggestion.getZ() + deltaZ) - this.radius;
            scheduleCandidate(targetX, targetZ, candidateIndex, () -> {
                BlockPos spawnPos = getLevelRespawnPos(this.level, targetX, targetZ);
                if (spawnPos != null && noCollisionNoLiquid(this.level, spawnPos)) {
                    return Optional.of(Vec3.atBottomCenterOf(spawnPos));
                }
                return Optional.empty();
            });
            return;
        }
        scheduleCandidate(this.spawnSuggestion.getX(), this.spawnSuggestion.getZ(), candidateIndex, () -> {
            return Optional.of(fixupSpawnHeight(this.level, this.spawnSuggestion));
        });
    }

    private static Vec3 fixupSpawnHeight(final CollisionGetter level, final BlockPos spawnPos) {
        BlockPos.MutableBlockPos mutablePos = spawnPos.mutable();
        while (!noCollisionNoLiquid(level, mutablePos) && mutablePos.getY() < level.getMaxY()) {
            mutablePos.move(Direction.UP);
        }
        mutablePos.move(Direction.DOWN);
        while (noCollisionNoLiquid(level, mutablePos) && mutablePos.getY() > level.getMinY()) {
            mutablePos.move(Direction.DOWN);
        }
        mutablePos.move(Direction.UP);
        return Vec3.atBottomCenterOf(mutablePos);
    }

    private static boolean noCollisionNoLiquid(final CollisionGetter level, final BlockPos pos) {
        return level.noCollision((Entity) null, PLAYER_DIMENSIONS.makeBoundingBox(Vec3.atBottomCenterOf(pos)), true);
    }

    private static int getCoprime(final int possibleOrigins) {
        if (possibleOrigins <= 16) {
            return possibleOrigins - 1;
        }
        return 17;
    }

    private void scheduleCandidate(final int candidateX, final int candidateZ, final int candidateIndex, final Supplier<Optional<Vec3>> candidateChecker) {
        if (this.finishedFuture.isDone()) {
            return;
        }
        int chunkX = SectionPos.blockToSectionCoord(candidateX);
        int chunkZ = SectionPos.blockToSectionCoord(candidateZ);
        this.level.getChunkSource().addTicketAndLoadWithRadius(TicketType.SPAWN_SEARCH, new ChunkPos(chunkX, chunkZ), 0).whenCompleteAsync(ignored, throwable -> {
            if (throwable == null) {
                try {
                    Optional<Vec3> spawnPos = (Optional) candidateChecker.get();
                    if (spawnPos.isPresent()) {
                        this.finishedFuture.complete(spawnPos.get());
                    } else {
                        scheduleNext();
                    }
                } catch (Throwable t) {
                    throwable = t;
                }
            }
            if (throwable != null) {
                CrashReport report = CrashReport.forThrowable(throwable, "Searching for spawn");
                CrashReportCategory details = report.addCategory("Spawn Lookup");
                BlockPos blockPos = this.spawnSuggestion;
                Objects.requireNonNull(blockPos);
                details.setDetail("Origin", this::toString);
                details.setDetail("Radius", () -> {
                    return Integer.toString(this.radius);
                });
                details.setDetail("Candidate", () -> {
                    return "[" + candidateX + "," + candidateZ + "]";
                });
                details.setDetail("Progress", () -> {
                    return candidateIndex + " out of " + this.candidateCount;
                });
                this.finishedFuture.completeExceptionally(new ReportedException(report));
            }
        }, (Executor) this.level.getServer());
    }

    protected static BlockPos getLevelRespawnPos(final ServerLevel level, final int x, final int z) {
        boolean caveWorld = level.dimensionType().hasCeiling();
        LevelChunk chunk = level.getChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
        int topY = caveWorld ? level.getChunkSource().getGenerator().getSpawnHeight(level) : chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15);
        if (topY < level.getMinY()) {
            return null;
        }
        int surface = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
        if (surface <= topY && surface > chunk.getHeight(Heightmap.Types.OCEAN_FLOOR, x & 15, z & 15)) {
            return null;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = topY + 1; y >= level.getMinY(); y--) {
            pos.set(x, y, z);
            BlockState blockState = level.getBlockState(pos);
            if (blockState.getFluidState().isEmpty()) {
                if (Block.isFaceFull(blockState.getCollisionShape(level, pos), Direction.UP)) {
                    return pos.above().immutable();
                }
            } else {
                return null;
            }
        }
        return null;
    }

    public static BlockPos getSpawnPosInChunk(final ServerLevel level, final ChunkPos chunkPos) {
        if (SharedConstants.debugVoidTerrain(chunkPos)) {
            return null;
        }
        for (int x = chunkPos.getMinBlockX(); x <= chunkPos.getMaxBlockX(); x++) {
            for (int z = chunkPos.getMinBlockZ(); z <= chunkPos.getMaxBlockZ(); z++) {
                BlockPos validSpawnPosition = getLevelRespawnPos(level, x, z);
                if (validSpawnPosition != null) {
                    return validSpawnPosition;
                }
            }
        }
        return null;
    }
}
