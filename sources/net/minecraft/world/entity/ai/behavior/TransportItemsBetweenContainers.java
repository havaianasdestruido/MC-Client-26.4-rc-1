package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.function.TriConsumer;

/* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers.class */
public class TransportItemsBetweenContainers extends Behavior<PathfinderMob> {
    public static final int TARGET_INTERACTION_TIME = 60;
    private static final int VISITED_POSITIONS_MEMORY_TIME = 6000;
    private static final int TRANSPORTED_ITEM_MAX_STACK_SIZE = 16;
    private static final int MAX_VISITED_POSITIONS = 10;
    private static final int MAX_UNREACHABLE_POSITIONS = 50;
    private static final int PASSENGER_MOB_TARGET_SEARCH_DISTANCE = 1;
    private static final int IDLE_COOLDOWN = 140;
    private static final double CLOSE_ENOUGH_TO_START_QUEUING_DISTANCE = 3.0d;
    private static final double CLOSE_ENOUGH_TO_START_INTERACTING_WITH_TARGET_DISTANCE = 0.5d;
    private static final double CLOSE_ENOUGH_TO_START_INTERACTING_WITH_TARGET_PATH_END_DISTANCE = 1.0d;
    private static final double CLOSE_ENOUGH_TO_CONTINUE_INTERACTING_WITH_TARGET = 2.0d;
    private final float speedModifier;
    private final int horizontalSearchDistance;
    private final int verticalSearchDistance;
    private final Predicate<BlockState> sourceBlockType;
    private final Predicate<BlockState> destinationBlockType;
    private final Predicate<TransportItemTarget> shouldQueueForTarget;
    private final Consumer<PathfinderMob> onStartTravelling;
    private final Map<ContainerInteractionState, OnTargetReachedInteraction> onTargetInteractionActions;
    private TransportItemTarget target;
    private TransportItemState state;
    private ContainerInteractionState interactionState;
    private int ticksSinceReachingTarget;

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers$ContainerInteractionState.class */
    public enum ContainerInteractionState {
        PICKUP_ITEM,
        PICKUP_NO_ITEM,
        PLACE_ITEM,
        PLACE_NO_ITEM
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers$OnTargetReachedInteraction.class */
    public interface OnTargetReachedInteraction extends TriConsumer<PathfinderMob, TransportItemTarget, Integer> {
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers$TransportItemState.class */
    public enum TransportItemState {
        TRAVELLING,
        QUEUING,
        INTERACTING
    }

    public TransportItemsBetweenContainers(final float speedModifier, final Predicate<BlockState> sourceBlockType, final Predicate<BlockState> destinationBlockType, final int horizontalSearchDistance, final int verticalSearchDistance, final Map<ContainerInteractionState, OnTargetReachedInteraction> onTargetInteractionActions, final Consumer<PathfinderMob> onStartTravelling, final Predicate<TransportItemTarget> shouldQueueForTarget) {
        super(ImmutableMap.of(MemoryModuleType.VISITED_BLOCK_POSITIONS, MemoryStatus.REGISTERED, MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS, MemoryStatus.REGISTERED, MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, MemoryStatus.VALUE_ABSENT, MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT));
        this.target = null;
        this.speedModifier = speedModifier;
        this.sourceBlockType = sourceBlockType;
        this.destinationBlockType = destinationBlockType;
        this.horizontalSearchDistance = horizontalSearchDistance;
        this.verticalSearchDistance = verticalSearchDistance;
        this.onStartTravelling = onStartTravelling;
        this.shouldQueueForTarget = shouldQueueForTarget;
        this.onTargetInteractionActions = onTargetInteractionActions;
        this.state = TransportItemState.TRAVELLING;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void start(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        PathNavigation navigation = body.getNavigation();
        if (navigation instanceof GroundPathNavigation) {
            GroundPathNavigation pathNavigation = (GroundPathNavigation) navigation;
            pathNavigation.setCanPathToTargetsBelowSurface(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean checkExtraStartConditions(final ServerLevel level, final PathfinderMob body) {
        return !body.isLeashed();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean canStillUse(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        return (!body.getBrain().getMemory(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS).isEmpty() || body.isPanicking() || body.isLeashed()) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public boolean timedOut(final long timestamp) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void tick(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        boolean updatedInvalidTarget = updateInvalidTarget(level, body);
        if (this.target == null) {
            stop(level, body, timestamp);
        } else if (updatedInvalidTarget) {
        } else {
            if (this.state.equals(TransportItemState.QUEUING)) {
                onQueuingForTarget(this.target, level, body);
            }
            if (this.state.equals(TransportItemState.TRAVELLING)) {
                onTravelToTarget(this.target, level, body);
            }
            if (this.state.equals(TransportItemState.INTERACTING)) {
                onReachedTarget(this.target, level, body);
            }
        }
    }

    private boolean updateInvalidTarget(final ServerLevel level, final PathfinderMob body) {
        if (!hasValidTarget(level, body)) {
            stopTargetingCurrentTarget(body);
            Optional<TransportItemTarget> targetBlockPosition = getTransportTarget(level, body);
            if (targetBlockPosition.isPresent()) {
                this.target = targetBlockPosition.get();
                onStartTravelling(body);
                setVisitedBlockPos(body, level, this.target.pos);
                return true;
            }
            enterCooldownAfterNoMatchingTargetFound(body);
            return true;
        }
        return false;
    }

    private void onQueuingForTarget(final TransportItemTarget target, final Level level, final PathfinderMob body) {
        if (!isAnotherMobInteractingWithTarget(target, level)) {
            resumeTravelling(body);
        }
    }

    protected void onTravelToTarget(final TransportItemTarget target, final Level level, final PathfinderMob body) {
        if (isWithinTargetDistance(3.0d, target, level, body, getCenterPos(body)) && isAnotherMobInteractingWithTarget(target, level)) {
            startQueuing(body);
        } else if (isWithinTargetDistance(getInteractionRange(body), target, level, body, getCenterPos(body))) {
            startOnReachedTargetInteraction(target, level, body);
        } else {
            walkTowardsTarget(body);
        }
    }

    private Vec3 getCenterPos(final PathfinderMob body) {
        return setMiddleYPosition(body, body.position());
    }

    protected void onReachedTarget(final TransportItemTarget target, final Level level, final PathfinderMob body) {
        if (!isWithinTargetDistance(CLOSE_ENOUGH_TO_CONTINUE_INTERACTING_WITH_TARGET, target, level, body, getCenterPos(body))) {
            onStartTravelling(body);
            return;
        }
        this.ticksSinceReachingTarget++;
        onTargetInteraction(target, body);
        if (this.ticksSinceReachingTarget >= 60) {
            Container container = target.getBlockEntityContainer(level);
            if (container != null) {
                doReachedTargetInteraction(body, container, this::pickUpItems, pathfinderMob, container2 -> {
                    stopTargetingCurrentTarget(body);
                }, this::putDownItem, pathfinderMob2, container3 -> {
                    stopTargetingCurrentTarget(body);
                });
                onStartTravelling(body);
                return;
            }
            stopTargetingCurrentTarget(body);
        }
    }

    private void startQueuing(final PathfinderMob body) {
        stopInPlace(body);
        setTransportingState(TransportItemState.QUEUING);
    }

    private void resumeTravelling(final PathfinderMob body) {
        setTransportingState(TransportItemState.TRAVELLING);
        walkTowardsTarget(body);
    }

    private void walkTowardsTarget(final PathfinderMob body) {
        if (this.target != null) {
            BehaviorUtils.setWalkAndLookTargetMemories(body, this.target.pos, this.speedModifier, 0);
        }
    }

    private void startOnReachedTargetInteraction(final TransportItemTarget target, final Level level, final PathfinderMob body) {
        Container container = target.getBlockEntityContainer(level);
        if (container != null) {
            doReachedTargetInteraction(body, container, onReachedInteraction(ContainerInteractionState.PICKUP_ITEM), onReachedInteraction(ContainerInteractionState.PICKUP_NO_ITEM), onReachedInteraction(ContainerInteractionState.PLACE_ITEM), onReachedInteraction(ContainerInteractionState.PLACE_NO_ITEM));
            setTransportingState(TransportItemState.INTERACTING);
            return;
        }
        stopTargetingCurrentTarget(body);
    }

    private void onStartTravelling(final PathfinderMob body) {
        this.onStartTravelling.accept(body);
        setTransportingState(TransportItemState.TRAVELLING);
        this.interactionState = null;
        this.ticksSinceReachingTarget = 0;
    }

    private BiConsumer<PathfinderMob, Container> onReachedInteraction(final ContainerInteractionState state) {
        return mob, container -> {
            setInteractionState(state);
        };
    }

    private void setTransportingState(final TransportItemState state) {
        this.state = state;
    }

    private void setInteractionState(final ContainerInteractionState state) {
        this.interactionState = state;
    }

    private void onTargetInteraction(final TransportItemTarget target, final PathfinderMob body) {
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.LOOK_TARGET, (MemoryModuleType) new BlockPosTracker(target.pos));
        stopInPlace(body);
        if (this.interactionState != null) {
            Optional.ofNullable(this.onTargetInteractionActions.get(this.interactionState)).ifPresent(action -> {
                action.accept(body, target, Integer.valueOf(this.ticksSinceReachingTarget));
            });
        }
    }

    private void doReachedTargetInteraction(final PathfinderMob body, final Container container, final BiConsumer<PathfinderMob, Container> onPickupSuccess, final BiConsumer<PathfinderMob, Container> onPickupFailure, final BiConsumer<PathfinderMob, Container> onPlaceSuccess, final BiConsumer<PathfinderMob, Container> onPlaceFailure) {
        if (isPickingUpItems(body)) {
            if (matchesGettingItemsRequirement(container)) {
                onPickupSuccess.accept(body, container);
            } else {
                onPickupFailure.accept(body, container);
            }
        } else if (matchesLeavingItemsRequirement(body, container)) {
            onPlaceSuccess.accept(body, container);
        } else {
            onPlaceFailure.accept(body, container);
        }
    }

    private Optional<TransportItemTarget> getTransportTarget(final ServerLevel level, final PathfinderMob body) {
        TransportItemTarget targetValidToPick;
        AABB targetBlockSearchArea = getTargetSearchArea(body);
        Set<GlobalPos> visitedPositions = getVisitedPositions(body);
        Set<GlobalPos> unreachablePositions = getUnreachablePositions(body);
        List<ChunkPos> list = ChunkPos.rangeClosed(ChunkPos.containing(body.blockPosition()), Math.floorDiv(getHorizontalSearchDistance(body), 16) + 1).toList();
        TransportItemTarget target = null;
        double closestDistance = 3.4028234663852886E38d;
        for (ChunkPos chunkPos : list) {
            LevelChunk levelChunk = level.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
            if (levelChunk != null) {
                for (BlockEntity potentialTarget : levelChunk.getBlockEntities().values()) {
                    if (potentialTarget instanceof ChestBlockEntity) {
                        ChestBlockEntity chestBlockEntity = (ChestBlockEntity) potentialTarget;
                        double distance = chestBlockEntity.getBlockPos().distToCenterSqr(body.position());
                        if (distance < closestDistance && (targetValidToPick = isTargetValidToPick(body, level, chestBlockEntity, visitedPositions, unreachablePositions, targetBlockSearchArea)) != null) {
                            target = targetValidToPick;
                            closestDistance = distance;
                        }
                    }
                }
            }
        }
        return target == null ? Optional.empty() : Optional.of(target);
    }

    private TransportItemTarget isTargetValidToPick(final PathfinderMob body, final Level level, final BlockEntity blockEntity, final Set<GlobalPos> visitedPositions, final Set<GlobalPos> unreachablePositions, final AABB targetBlockSearchArea) {
        TransportItemTarget transportItemTarget;
        BlockPos blockPos = blockEntity.getBlockPos();
        boolean isWithinSearchArea = targetBlockSearchArea.contains(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        if (!isWithinSearchArea || (transportItemTarget = TransportItemTarget.tryCreatePossibleTarget(blockEntity, level)) == null) {
            return null;
        }
        boolean isValidTarget = (!isWantedBlock(body, transportItemTarget.state) || isPositionAlreadyVisited(visitedPositions, unreachablePositions, transportItemTarget, level) || isContainerLocked(transportItemTarget)) ? false : true;
        if (isValidTarget) {
            return transportItemTarget;
        }
        return null;
    }

    private boolean isContainerLocked(final TransportItemTarget transportItemTarget) {
        BlockEntity blockEntity = transportItemTarget.blockEntity;
        if (blockEntity instanceof BaseContainerBlockEntity) {
            BaseContainerBlockEntity blockEntity2 = (BaseContainerBlockEntity) blockEntity;
            if (blockEntity2.isLocked()) {
                return true;
            }
        }
        return false;
    }

    private boolean hasValidTarget(final Level level, final PathfinderMob body) {
        boolean targetIsOfValidType = this.target != null && isWantedBlock(body, this.target.state) && targetHasNotChanged(level, this.target);
        if (targetIsOfValidType && !isTargetBlocked(level, this.target)) {
            if (!this.state.equals(TransportItemState.TRAVELLING) || hasValidTravellingPath(level, this.target, body)) {
                return true;
            }
            markVisitedBlockPosAsUnreachable(body, level, this.target.pos);
            return false;
        }
        return false;
    }

    private boolean hasValidTravellingPath(final Level level, final TransportItemTarget target, final PathfinderMob body) {
        Path path = body.getNavigation().getPath() == null ? body.getNavigation().createPath(target.pos, 0) : body.getNavigation().getPath();
        Vec3 posFromWhichToReachTarget = getPositionToReachTargetFrom(path, body);
        boolean canReachTarget = isWithinTargetDistance(getInteractionRange(body), target, level, body, posFromWhichToReachTarget);
        boolean hasNotYetCreatedPathToTarget = path == null && !canReachTarget;
        return hasNotYetCreatedPathToTarget || targetIsReachableFromPosition(level, canReachTarget, posFromWhichToReachTarget, target, body);
    }

    private Vec3 getPositionToReachTargetFrom(final Path path, final PathfinderMob body) {
        boolean haveNoValidPath = path == null || path.getEndNode() == null;
        Vec3 bottomCenter = haveNoValidPath ? body.position() : Vec3.atBottomCenterOf(path.getEndNode().asBlockPos());
        return setMiddleYPosition(body, bottomCenter);
    }

    private Vec3 setMiddleYPosition(final PathfinderMob body, final Vec3 pos) {
        return pos.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, body.getBoundingBox().getYsize() / CLOSE_ENOUGH_TO_CONTINUE_INTERACTING_WITH_TARGET, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    private boolean isTargetBlocked(final Level level, final TransportItemTarget target) {
        return ChestBlock.isChestBlockedAt(level, target.pos);
    }

    private boolean targetHasNotChanged(final Level level, final TransportItemTarget target) {
        return target.blockEntity.equals(level.getBlockEntity(target.pos));
    }

    private Stream<TransportItemTarget> getConnectedTargets(final TransportItemTarget target, final Level level) {
        if (target.state.getValueOrElse(ChestBlock.TYPE, ChestType.SINGLE) != ChestType.SINGLE) {
            TransportItemTarget connectedTarget = TransportItemTarget.tryCreatePossibleTarget(ChestBlock.getConnectedBlockPos(target.pos, target.state), level);
            return connectedTarget != null ? Stream.of((Object[]) new TransportItemTarget[]{target, connectedTarget}) : Stream.of(target);
        }
        return Stream.of(target);
    }

    private AABB getTargetSearchArea(final PathfinderMob mob) {
        int horizontalSearchDistance = getHorizontalSearchDistance(mob);
        return new AABB(mob.blockPosition()).inflate(horizontalSearchDistance, getVerticalSearchDistance(mob), horizontalSearchDistance);
    }

    private int getHorizontalSearchDistance(final PathfinderMob mob) {
        if (mob.isPassenger()) {
            return 1;
        }
        return this.horizontalSearchDistance;
    }

    private int getVerticalSearchDistance(final PathfinderMob mob) {
        if (mob.isPassenger()) {
            return 1;
        }
        return this.verticalSearchDistance;
    }

    private static Set<GlobalPos> getVisitedPositions(final PathfinderMob mob) {
        return (Set) mob.getBrain().getMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS).orElse(Set.of());
    }

    private static Set<GlobalPos> getUnreachablePositions(final PathfinderMob mob) {
        return (Set) mob.getBrain().getMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS).orElse(Set.of());
    }

    private boolean isPositionAlreadyVisited(final Set<GlobalPos> visitedPositions, final Set<GlobalPos> unreachablePositions, final TransportItemTarget target, final Level level) {
        return getConnectedTargets(target, level).map(transportItemTarget -> {
            return new GlobalPos(level.dimension(), transportItemTarget.pos);
        }).anyMatch(pos -> {
            return visitedPositions.contains(pos) || unreachablePositions.contains(pos);
        });
    }

    private static boolean hasFinishedPath(final PathfinderMob body) {
        return body.getNavigation().getPath() != null && body.getNavigation().getPath().isDone();
    }

    protected void setVisitedBlockPos(final PathfinderMob body, final Level level, final BlockPos target) {
        HashSet hashSet = new HashSet(getVisitedPositions(body));
        hashSet.add(new GlobalPos(level.dimension(), target));
        if (hashSet.size() > 10) {
            enterCooldownAfterNoMatchingTargetFound(body);
        } else {
            body.getBrain().setMemoryWithExpiry(MemoryModuleType.VISITED_BLOCK_POSITIONS, hashSet, 6000L);
        }
    }

    protected void markVisitedBlockPosAsUnreachable(final PathfinderMob body, final Level level, final BlockPos target) {
        HashSet hashSet = new HashSet(getVisitedPositions(body));
        hashSet.remove(new GlobalPos(level.dimension(), target));
        HashSet hashSet2 = new HashSet(getUnreachablePositions(body));
        hashSet2.add(new GlobalPos(level.dimension(), target));
        if (hashSet2.size() > 50) {
            enterCooldownAfterNoMatchingTargetFound(body);
            return;
        }
        body.getBrain().setMemoryWithExpiry(MemoryModuleType.VISITED_BLOCK_POSITIONS, hashSet, 6000L);
        body.getBrain().setMemoryWithExpiry(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS, hashSet2, 6000L);
    }

    private boolean isWantedBlock(final PathfinderMob mob, final BlockState block) {
        return isPickingUpItems(mob) ? this.sourceBlockType.test(block) : this.destinationBlockType.test(block);
    }

    private static double getInteractionRange(final PathfinderMob body) {
        return hasFinishedPath(body) ? 1.0d : 0.5d;
    }

    private boolean isWithinTargetDistance(final double distance, final TransportItemTarget target, final Level level, final PathfinderMob body, final Vec3 fromPos) {
        AABB boundingBox = body.getBoundingBox();
        AABB movedBoundBox = AABB.ofSize(fromPos, boundingBox.getXsize(), boundingBox.getYsize(), boundingBox.getZsize());
        return target.state.getCollisionShape(level, target.pos).bounds().inflate(distance, 0.5d, distance).move(target.pos).intersects(movedBoundBox);
    }

    private boolean targetIsReachableFromPosition(final Level level, final boolean canReachTarget, final Vec3 pos, final TransportItemTarget target, final PathfinderMob body) {
        return canReachTarget && canSeeAnyTargetSide(target, level, body, pos);
    }

    private boolean canSeeAnyTargetSide(final TransportItemTarget target, final Level level, final PathfinderMob body, final Vec3 eyePosition) {
        Vec3 center = Vec3.atCenterOf(target.pos);
        return Direction.stream().map(direction -> {
            return center.add(0.5d * direction.getStepX(), 0.5d * direction.getStepY(), 0.5d * direction.getStepZ());
        }).map(hitTarget -> {
            return level.clip(new ClipContext(eyePosition, hitTarget, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, body));
        }).anyMatch(hitResult -> {
            return hitResult.getType() == HitResult.Type.BLOCK && hitResult.getBlockPos().equals(target.pos);
        });
    }

    private boolean isAnotherMobInteractingWithTarget(final TransportItemTarget target, final Level level) {
        return getConnectedTargets(target, level).anyMatch(this.shouldQueueForTarget);
    }

    private static boolean isPickingUpItems(final PathfinderMob body) {
        return body.getMainHandItem().isEmpty();
    }

    private static boolean matchesGettingItemsRequirement(final Container container) {
        return !container.isEmpty();
    }

    private static boolean matchesLeavingItemsRequirement(final PathfinderMob body, final Container container) {
        return container.isEmpty() || hasItemMatchingHandItem(body, container);
    }

    private static boolean hasItemMatchingHandItem(final PathfinderMob body, final Container container) {
        ItemStack mainHandItem = body.getMainHandItem();
        for (ItemStack itemStack : container) {
            if (ItemStack.isSameItem(itemStack, mainHandItem)) {
                return true;
            }
        }
        return false;
    }

    private void pickUpItems(final PathfinderMob body, final Container container) {
        body.setItemSlot(EquipmentSlot.MAINHAND, pickupItemFromContainer(container));
        body.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        container.setChanged();
        clearMemoriesAfterMatchingTargetFound(body);
    }

    private void putDownItem(final PathfinderMob body, final Container container) {
        ItemStack itemsLeftAfterVisitingChest = addItemsToContainer(body, container);
        container.setChanged();
        body.setItemSlot(EquipmentSlot.MAINHAND, itemsLeftAfterVisitingChest);
        if (itemsLeftAfterVisitingChest.isEmpty()) {
            clearMemoriesAfterMatchingTargetFound(body);
        } else {
            stopTargetingCurrentTarget(body);
        }
    }

    private static ItemStack pickupItemFromContainer(final Container container) {
        int slot = 0;
        for (ItemStack itemStack : container) {
            if (!itemStack.isEmpty()) {
                int itemCount = Math.min(itemStack.getCount(), 16);
                return container.removeItem(slot, itemCount);
            }
            slot++;
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack addItemsToContainer(final PathfinderMob body, final Container container) {
        int slot = 0;
        ItemStack itemStack = body.getMainHandItem();
        for (ItemStack containerItemStack : container) {
            if (containerItemStack.isEmpty()) {
                container.setItem(slot, itemStack);
                return ItemStack.EMPTY;
            }
            if (ItemStack.isSameItemSameComponents(containerItemStack, itemStack) && containerItemStack.getCount() < containerItemStack.getMaxStackSize()) {
                int countThatCanBeAdded = containerItemStack.getMaxStackSize() - containerItemStack.getCount();
                int countToAdd = Math.min(countThatCanBeAdded, itemStack.getCount());
                containerItemStack.setCount(containerItemStack.getCount() + countToAdd);
                itemStack.setCount(itemStack.getCount() - countThatCanBeAdded);
                container.setItem(slot, containerItemStack);
                if (itemStack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
            slot++;
        }
        return itemStack;
    }

    protected void stopTargetingCurrentTarget(final PathfinderMob body) {
        this.ticksSinceReachingTarget = 0;
        this.target = null;
        body.getNavigation().stop();
        body.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    protected void clearMemoriesAfterMatchingTargetFound(final PathfinderMob body) {
        stopTargetingCurrentTarget(body);
        body.getBrain().eraseMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        body.getBrain().eraseMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS);
    }

    private void enterCooldownAfterNoMatchingTargetFound(final PathfinderMob body) {
        stopTargetingCurrentTarget(body);
        body.getBrain().setMemory((MemoryModuleType<MemoryModuleType>) MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, (MemoryModuleType) 140);
        body.getBrain().eraseMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        body.getBrain().eraseMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.ai.behavior.Behavior
    public void stop(final ServerLevel level, final PathfinderMob body, final long timestamp) {
        onStartTravelling(body);
        PathNavigation navigation = body.getNavigation();
        if (navigation instanceof GroundPathNavigation) {
            GroundPathNavigation pathNavigation = (GroundPathNavigation) navigation;
            pathNavigation.setCanPathToTargetsBelowSurface(false);
        }
    }

    private void stopInPlace(final PathfinderMob mob) {
        mob.getNavigation().stop();
        mob.setXxa(0.0f);
        mob.setYya(0.0f);
        mob.setSpeed(0.0f);
        mob.setDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, mob.getDeltaMovement().y, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers$TransportItemTarget.class */
    public static final class TransportItemTarget extends Record {
        private final BlockPos pos;
        private final BlockEntity blockEntity;
        private final BlockState state;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers.TransportItemTarget.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers.TransportItemTarget.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers.TransportItemTarget.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers.TransportItemTarget.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers.TransportItemTarget.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers.TransportItemTarget.equals(java.lang.Object):boolean");
        }

        public TransportItemTarget(BlockPos pos, BlockEntity blockEntity, BlockState state) {
            this.pos = pos;
            this.blockEntity = blockEntity;
            this.state = state;
        }

        public BlockPos pos() {
            return this.pos;
        }

        public BlockEntity blockEntity() {
            return this.blockEntity;
        }

        public BlockState state() {
            return this.state;
        }

        public static TransportItemTarget tryCreatePossibleTarget(final BlockEntity blockEntity, final Level level) {
            BlockPos blockPos = blockEntity.getBlockPos();
            BlockState blockState = blockEntity.getBlockState();
            if (isPossibleTarget(blockEntity, blockState, level, blockPos)) {
                return new TransportItemTarget(blockPos, blockEntity, blockState);
            }
            return null;
        }

        public static TransportItemTarget tryCreatePossibleTarget(final BlockPos blockPos, final Level level) {
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (blockEntity == null) {
                return null;
            }
            return tryCreatePossibleTarget(blockEntity, level);
        }

        private static boolean isPossibleTarget(final BlockEntity blockEntity, final BlockState state, final Level level, final BlockPos pos) {
            return getBlockEntityContainer(blockEntity, state, level, pos) != null;
        }

        private static Container getBlockEntityContainer(final BlockEntity blockEntity, final BlockState blockState, final Level level, final BlockPos blockPos) {
            Block block = blockState.getBlock();
            if (block instanceof ChestBlock) {
                ChestBlock chestBlock = (ChestBlock) block;
                return ChestBlock.getContainer(chestBlock, blockState, level, blockPos, false);
            } else if (blockEntity instanceof Container) {
                Container container = (Container) blockEntity;
                return container;
            } else {
                return null;
            }
        }

        public Container getBlockEntityContainer(final Level level) {
            return getBlockEntityContainer(this.blockEntity, this.state, level, this.pos);
        }
    }
}
