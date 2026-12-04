package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SculkSpreader.class */
public class SculkSpreader {
    public static final int MAX_GROWTH_RATE_RADIUS = 24;
    public static final int MAX_CHARGE = 1000;
    public static final float MAX_DECAY_FACTOR = 0.5f;
    private static final int MAX_CURSORS = 32;
    public static final int SHRIEKER_PLACEMENT_RATE = 11;
    public static final int MAX_CURSOR_DISTANCE = 1024;
    private final boolean isWorldGeneration;
    private final TagKey<Block> replaceableBlocks;
    private final int growthSpawnCost;
    private final int noGrowthRadius;
    private final int chargeDecayRate;
    private final int additionalDecayRate;
    private final boolean canPlaceShriekers;
    private List<ChargeCursor> cursors;

    public SculkSpreader(final boolean isWorldGeneration, final TagKey<Block> replaceableBlocks, final int growthSpawnCost, final int noGrowthRadius, final int chargeDecayRate, final int additionalDecayRate) {
        this(isWorldGeneration, replaceableBlocks, growthSpawnCost, noGrowthRadius, chargeDecayRate, additionalDecayRate, true);
    }

    public SculkSpreader(final boolean isWorldGeneration, final TagKey<Block> replaceableBlocks, final int growthSpawnCost, final int noGrowthRadius, final int chargeDecayRate, final int additionalDecayRate, final boolean canPlaceShriekers) {
        this.cursors = new ArrayList();
        this.isWorldGeneration = isWorldGeneration;
        this.replaceableBlocks = replaceableBlocks;
        this.growthSpawnCost = growthSpawnCost;
        this.noGrowthRadius = noGrowthRadius;
        this.chargeDecayRate = chargeDecayRate;
        this.additionalDecayRate = additionalDecayRate;
        this.canPlaceShriekers = canPlaceShriekers;
    }

    public static SculkSpreader createLevelSpreader() {
        return createLevelSpreader(true);
    }

    public static SculkSpreader createLevelSpreader(final boolean canPlaceShriekers) {
        return new SculkSpreader(false, BlockTags.SCULK_REPLACEABLE, 10, 4, 10, 5, canPlaceShriekers);
    }

    public static SculkSpreader createWorldGenSpreader() {
        return new SculkSpreader(true, BlockTags.SCULK_REPLACEABLE_WORLD_GEN, 50, 1, 5, 10);
    }

    public TagKey<Block> replaceableBlocks() {
        return this.replaceableBlocks;
    }

    public int growthSpawnCost() {
        return this.growthSpawnCost;
    }

    public int noGrowthRadius() {
        return this.noGrowthRadius;
    }

    public int chargeDecayRate() {
        return this.chargeDecayRate;
    }

    public int additionalDecayRate() {
        return this.additionalDecayRate;
    }

    public boolean isWorldGeneration() {
        return this.isWorldGeneration;
    }

    public boolean canPlaceShriekers() {
        return this.canPlaceShriekers;
    }

    @VisibleForTesting
    public List<ChargeCursor> getCursors() {
        return this.cursors;
    }

    public void clear() {
        this.cursors.clear();
    }

    public void load(final ValueInput input) {
        this.cursors.clear();
        ((List) input.read("cursors", ChargeCursor.CODEC.sizeLimitedListOf(32)).orElse(List.of())).forEach(this::addCursor);
    }

    public void save(final ValueOutput output) {
        output.store("cursors", ChargeCursor.CODEC.listOf(), this.cursors);
        if (SharedConstants.DEBUG_SCULK_CATALYST) {
            int charge = ((Integer) getCursors().stream().map((v0) -> {
                return v0.getCharge();
            }).reduce(0, (v0, v1) -> {
                return Integer.sum(v0, v1);
            })).intValue();
            int charges = ((Integer) getCursors().stream().map(c -> {
                return 1;
            }).reduce(0, (v0, v1) -> {
                return Integer.sum(v0, v1);
            })).intValue();
            int max = ((Integer) getCursors().stream().map((v0) -> {
                return v0.getCharge();
            }).reduce(0, (v0, v1) -> {
                return Math.max(v0, v1);
            })).intValue();
            output.putInt("stats.total", charge);
            output.putInt("stats.count", charges);
            output.putInt("stats.max", max);
            output.putInt("stats.avg", charge / (charges + 1));
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/SculkSpreader$ChargeCursor.class */
    public static class ChargeCursor {
        public static final int MAX_CURSOR_DECAY_DELAY = 1;
        private static final int MAX_WORLDGEN_SPREAD = 12;
        private BlockPos pos;
        private int charge;
        private int updateDelay;
        private int decayDelay;
        private Set<Direction> facings;
        private static final ObjectArrayList<Vec3i> NON_CORNER_NEIGHBOURS = (ObjectArrayList) Util.make(new ObjectArrayList(18), list -> {
            Stream<R> map = BlockPos.betweenClosedStream(new BlockPos(-1, -1, -1), new BlockPos(1, 1, 1)).filter(position -> {
                return (position.getX() == 0 || position.getY() == 0 || position.getZ() == 0) && !position.equals(BlockPos.ZERO);
            }).map((v0) -> {
                return v0.immutable();
            });
            Objects.requireNonNull(list);
            map.forEach((v1) -> {
                r1.add(v1);
            });
        });
        private static final Codec<Set<Direction>> DIRECTION_SET = Direction.CODEC.listOf().xmap(l -> {
            return Sets.newEnumSet(l, Direction.class);
        }, (v1) -> {
            return new ArrayList(v1);
        });
        public static final Codec<ChargeCursor> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(BlockPos.CODEC.fieldOf("pos").forGetter((v0) -> {
                return v0.getPos();
            }), Codec.intRange(0, 1000).optionalFieldOf("charge", 0).forGetter((v0) -> {
                return v0.getCharge();
            }), Codec.intRange(0, 1).optionalFieldOf("decay_delay", 1).forGetter((v0) -> {
                return v0.getDecayDelay();
            }), Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("update_delay", 0).forGetter(o -> {
                return Integer.valueOf(o.updateDelay);
            }), DIRECTION_SET.lenientOptionalFieldOf("facings").forGetter(o2 -> {
                return Optional.ofNullable(o2.getFacingData());
            })).apply(i, (v1, v2, v3, v4, v5) -> {
                return new ChargeCursor(v1, v2, v3, v4, v5);
            });
        });

        private ChargeCursor(final BlockPos pos, final int charge, final int decayDelay, final int updateDelay, final Optional<Set<Direction>> facings) {
            this.pos = pos;
            this.charge = charge;
            this.decayDelay = decayDelay;
            this.updateDelay = updateDelay;
            this.facings = facings.orElse(null);
        }

        public ChargeCursor(final BlockPos pos, final int charge) {
            this(pos, charge, 1, 0, Optional.empty());
        }

        public BlockPos getPos() {
            return this.pos;
        }

        private boolean isPosUnreasonable(final BlockPos originPos) {
            return this.pos.distChessboard(originPos) > 1024;
        }

        public int getCharge() {
            return this.charge;
        }

        public int getDecayDelay() {
            return this.decayDelay;
        }

        public Set<Direction> getFacingData() {
            return this.facings;
        }

        private boolean shouldUpdate(final LevelAccessor level, final BlockPos pos, final boolean isWorldGen) {
            if (this.charge <= 0) {
                return false;
            }
            if (isWorldGen) {
                return true;
            }
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                return serverLevel.shouldTickBlocksAt(pos);
            }
            return false;
        }

        public void update(final LevelAccessor level, final BlockPos originPos, final RandomSource random, final SculkSpreader spreader, final boolean spreadVeins) {
            if (!shouldUpdate(level, originPos, spreader.isWorldGeneration)) {
                return;
            }
            if (this.updateDelay > 0) {
                this.updateDelay--;
                return;
            }
            BlockState currentState = level.getBlockState(this.pos);
            SculkBehaviour sculkBehaviour = getBlockBehaviour(currentState);
            if (spreadVeins && sculkBehaviour.attemptSpreadVein(level, this.pos, currentState, this.facings, spreader.isWorldGeneration())) {
                if (sculkBehaviour.canChangeBlockStateOnSpread()) {
                    currentState = level.getBlockState(this.pos);
                    sculkBehaviour = getBlockBehaviour(currentState);
                }
                level.playSound((Entity) null, this.pos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            this.charge = sculkBehaviour.attemptUseCharge(this, level, originPos, random, spreader, spreadVeins);
            if (this.charge <= 0) {
                sculkBehaviour.onDischarged(level, currentState, this.pos, random);
                return;
            }
            BlockPos transferPos = getValidMovementPos(level, this.pos, random, originPos, spreader);
            if (transferPos != null) {
                sculkBehaviour.onDischarged(level, currentState, this.pos, random);
                this.pos = transferPos.immutable();
                currentState = level.getBlockState(transferPos);
            } else if (spreader.isWorldGeneration()) {
                sculkBehaviour.onDischarged(level, currentState, this.pos, random);
                this.charge = 0;
                return;
            }
            if (currentState.getBlock() instanceof SculkBehaviour) {
                this.facings = MultifaceBlock.availableFaces(currentState);
            }
            this.decayDelay = sculkBehaviour.updateDecayDelay(this.decayDelay);
            this.updateDelay = sculkBehaviour.getSculkSpreadDelay();
        }

        private void mergeWith(final ChargeCursor other) {
            this.charge += other.charge;
            other.charge = 0;
            this.updateDelay = Math.min(this.updateDelay, other.updateDelay);
        }

        private static SculkBehaviour getBlockBehaviour(final BlockState state) {
            Block block = state.getBlock();
            if (block instanceof SculkBehaviour) {
                SculkBehaviour behaviour = (SculkBehaviour) block;
                return behaviour;
            }
            return SculkBehaviour.DEFAULT;
        }

        private static List<Vec3i> getRandomizedNonCornerNeighbourOffsets(final RandomSource random) {
            return Util.shuffledCopy(NON_CORNER_NEIGHBOURS, random);
        }

        private static BlockPos getValidMovementPos(final LevelAccessor level, final BlockPos pos, final RandomSource random, final BlockPos originPos, final SculkSpreader spreader) {
            BlockPos.MutableBlockPos sculkPosition = pos.mutable();
            BlockPos.MutableBlockPos neighbour = pos.mutable();
            for (Vec3i offset : getRandomizedNonCornerNeighbourOffsets(random)) {
                neighbour.setWithOffset(pos, offset);
                if (canMoveToPos(originPos, neighbour, spreader)) {
                    BlockState transferee = level.getBlockState(neighbour);
                    if ((transferee.getBlock() instanceof SculkBehaviour) && isMovementUnobstructed(level, pos, neighbour)) {
                        sculkPosition.set(neighbour);
                        if (SculkVeinBlock.hasSubstrateAccess(level, transferee, neighbour)) {
                            break;
                        }
                    }
                }
            }
            if (sculkPosition.equals(pos)) {
                return null;
            }
            return sculkPosition;
        }

        private static boolean canMoveToPos(final BlockPos origin, final BlockPos target, final SculkSpreader spreader) {
            if (!spreader.isWorldGeneration()) {
                return true;
            }
            int distanceSq = Mth.square(origin.getX() - target.getX()) + Mth.square(origin.getZ() - target.getZ());
            return distanceSq <= 144;
        }

        private static boolean isMovementUnobstructed(final LevelAccessor level, final BlockPos from, final BlockPos to) {
            if (from.distManhattan(to) == 1) {
                return true;
            }
            BlockPos delta = to.subtract((Vec3i) from);
            Direction directionX = Direction.fromAxisAndDirection(Direction.Axis.X, delta.getX() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            Direction directionY = Direction.fromAxisAndDirection(Direction.Axis.Y, delta.getY() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            Direction directionZ = Direction.fromAxisAndDirection(Direction.Axis.Z, delta.getZ() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE);
            return delta.getX() == 0 ? isUnobstructed(level, from, directionY) || isUnobstructed(level, from, directionZ) : delta.getY() == 0 ? isUnobstructed(level, from, directionX) || isUnobstructed(level, from, directionZ) : isUnobstructed(level, from, directionX) || isUnobstructed(level, from, directionY);
        }

        private static boolean isUnobstructed(final LevelAccessor level, final BlockPos from, final Direction direction) {
            BlockPos testPos = from.relative(direction);
            return !level.getBlockState(testPos).isFaceSturdy(level, testPos, direction.getOpposite());
        }
    }

    public void addCursors(final BlockPos startPos, int charge) {
        while (charge > 0) {
            int currentCharge = Math.min(charge, 1000);
            addCursor(new ChargeCursor(startPos, currentCharge));
            charge -= currentCharge;
        }
    }

    private void addCursor(final ChargeCursor cursor) {
        if (this.cursors.size() >= 32) {
            return;
        }
        this.cursors.add(cursor);
    }

    public void updateCursors(final LevelAccessor level, final BlockPos originPos, final RandomSource random, final boolean spreadVeins) {
        if (this.cursors.isEmpty()) {
            return;
        }
        List<ChargeCursor> processedCursors = new ArrayList<>();
        Map<BlockPos, ChargeCursor> mergeableCursors = new HashMap<>();
        Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
        for (ChargeCursor cursor : this.cursors) {
            if (!cursor.isPosUnreasonable(originPos)) {
                cursor.update(level, originPos, random, this, spreadVeins);
                if (cursor.charge <= 0) {
                    level.levelEvent(LevelEvent.PARTICLES_SCULK_CHARGE, cursor.getPos(), 0);
                } else {
                    BlockPos pos = cursor.getPos();
                    object2IntOpenHashMap.computeInt(pos, k, count -> {
                        return Integer.valueOf((count == null ? 0 : count.intValue()) + cursor.charge);
                    });
                    ChargeCursor existing = mergeableCursors.get(pos);
                    if (existing == null) {
                        mergeableCursors.put(pos, cursor);
                        processedCursors.add(cursor);
                    } else if (!isWorldGeneration() && cursor.charge + existing.charge <= 1000) {
                        existing.mergeWith(cursor);
                    } else {
                        processedCursors.add(cursor);
                        if (cursor.charge < existing.charge) {
                            mergeableCursors.put(pos, cursor);
                        }
                    }
                }
            }
        }
        ObjectIterator it = object2IntOpenHashMap.object2IntEntrySet().iterator();
        while (it.hasNext()) {
            Object2IntMap.Entry<BlockPos> entry = (Object2IntMap.Entry) it.next();
            BlockPos pos2 = (BlockPos) entry.getKey();
            int charge = entry.getIntValue();
            ChargeCursor cursor2 = mergeableCursors.get(pos2);
            Collection<Direction> faces = cursor2 == null ? null : cursor2.getFacingData();
            if (charge > 0 && faces != null) {
                int numParticles = ((int) (Math.log1p(charge) / 2.299999952316284d)) + 1;
                int data = (numParticles << 6) + MultifaceBlock.pack(faces);
                level.levelEvent(LevelEvent.PARTICLES_SCULK_CHARGE, pos2, data);
            }
        }
        this.cursors = processedCursors;
    }
}
