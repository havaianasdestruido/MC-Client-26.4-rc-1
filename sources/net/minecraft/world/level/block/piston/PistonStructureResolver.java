package net.minecraft.world.level.block.piston;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

/* loaded from: client (1).jar:net/minecraft/world/level/block/piston/PistonStructureResolver.class */
public class PistonStructureResolver {
    public static final int MAX_PUSH_DEPTH = 12;
    private final Level level;
    private final BlockPos pistonPos;
    private final boolean extending;
    private final BlockPos startPos;
    private final Direction pushDirection;
    private final List<BlockPos> toPush = new ArrayList();
    private final List<BlockPos> toDestroy = new ArrayList();
    private final Direction pistonDirection;

    public PistonStructureResolver(final Level level, final BlockPos pistonPos, final Direction direction, final boolean extending) {
        this.level = level;
        this.pistonPos = pistonPos;
        this.pistonDirection = direction;
        this.extending = extending;
        if (extending) {
            this.pushDirection = direction;
            this.startPos = pistonPos.relative(direction);
            return;
        }
        this.pushDirection = direction.getOpposite();
        this.startPos = pistonPos.relative(direction, 2);
    }

    public boolean resolve() {
        this.toPush.clear();
        this.toDestroy.clear();
        BlockState nextState = this.level.getBlockState(this.startPos);
        if (!PistonBaseBlock.isPushable(nextState, this.level, this.startPos, this.pushDirection, false, this.pistonDirection)) {
            if (this.extending && nextState.getPistonPushReaction() == PushReaction.POPPED) {
                this.toDestroy.add(this.startPos);
                return true;
            }
            return false;
        } else if (!addBlockLine(this.startPos, this.pushDirection)) {
            return false;
        } else {
            for (int i = 0; i < this.toPush.size(); i++) {
                BlockPos pos = this.toPush.get(i);
                if (isSticky(this.level.getBlockState(pos)) && !addBranchingBlocks(pos)) {
                    return false;
                }
            }
            return true;
        }
    }

    private static boolean isSticky(final BlockState state) {
        return state.is((BlockState) Blocks.SLIME_BLOCK) || state.is((BlockState) Blocks.HONEY_BLOCK);
    }

    private static boolean canStickToEachOther(final BlockState state1, final BlockState state2) {
        if (state1.is((BlockState) Blocks.HONEY_BLOCK) && state2.is((BlockState) Blocks.SLIME_BLOCK)) {
            return false;
        }
        if (state1.is((BlockState) Blocks.SLIME_BLOCK) && state2.is((BlockState) Blocks.HONEY_BLOCK)) {
            return false;
        }
        return isSticky(state1) || isSticky(state2);
    }

    private boolean addBlockLine(final BlockPos start, final Direction direction) {
        BlockState nextState = this.level.getBlockState(start);
        if (nextState.isAir() || !PistonBaseBlock.isPushable(nextState, this.level, start, this.pushDirection, false, direction) || start.equals(this.pistonPos) || this.toPush.contains(start)) {
            return true;
        }
        int blockCount = 1;
        if (1 + this.toPush.size() > 12) {
            return false;
        }
        while (isSticky(nextState)) {
            BlockPos pos = start.relative(this.pushDirection.getOpposite(), blockCount);
            BlockState previousState = nextState;
            nextState = this.level.getBlockState(pos);
            if (nextState.isAir() || !canStickToEachOther(previousState, nextState) || !PistonBaseBlock.isPushable(nextState, this.level, pos, this.pushDirection, false, this.pushDirection.getOpposite()) || pos.equals(this.pistonPos)) {
                break;
            }
            blockCount++;
            if (blockCount + this.toPush.size() > 12) {
                return false;
            }
        }
        int blocksAdded = 0;
        for (int i = blockCount - 1; i >= 0; i--) {
            this.toPush.add(start.relative(this.pushDirection.getOpposite(), i));
            blocksAdded++;
        }
        int i2 = 1;
        while (true) {
            BlockPos pos2 = start.relative(this.pushDirection, i2);
            int collisionPos = this.toPush.indexOf(pos2);
            if (collisionPos > -1) {
                reorderListAtCollision(blocksAdded, collisionPos);
                for (int j = 0; j <= collisionPos + blocksAdded; j++) {
                    BlockPos blockPos = this.toPush.get(j);
                    if (isSticky(this.level.getBlockState(blockPos)) && !addBranchingBlocks(blockPos)) {
                        return false;
                    }
                }
                return true;
            }
            BlockState nextState2 = this.level.getBlockState(pos2);
            if (nextState2.isAir()) {
                return true;
            }
            if (!PistonBaseBlock.isPushable(nextState2, this.level, pos2, this.pushDirection, true, this.pushDirection) || pos2.equals(this.pistonPos)) {
                return false;
            }
            if (nextState2.getPistonPushReaction() == PushReaction.POPPED) {
                this.toDestroy.add(pos2);
                return true;
            } else if (this.toPush.size() >= 12) {
                return false;
            } else {
                this.toPush.add(pos2);
                blocksAdded++;
                i2++;
            }
        }
    }

    private void reorderListAtCollision(final int blocksAdded, final int collisionPos) {
        List<BlockPos> head = new ArrayList<>();
        List<BlockPos> lastLineAdded = new ArrayList<>();
        List<BlockPos> collisionToLine = new ArrayList<>();
        head.addAll(this.toPush.subList(0, collisionPos));
        lastLineAdded.addAll(this.toPush.subList(this.toPush.size() - blocksAdded, this.toPush.size()));
        collisionToLine.addAll(this.toPush.subList(collisionPos, this.toPush.size() - blocksAdded));
        this.toPush.clear();
        this.toPush.addAll(head);
        this.toPush.addAll(lastLineAdded);
        this.toPush.addAll(collisionToLine);
    }

    private boolean addBranchingBlocks(final BlockPos fromPos) {
        Direction[] values;
        BlockState fromState = this.level.getBlockState(fromPos);
        for (Direction direction : Direction.values()) {
            if (direction.getAxis() != this.pushDirection.getAxis()) {
                BlockPos neighbourPos = fromPos.relative(direction);
                BlockState neighbourState = this.level.getBlockState(neighbourPos);
                if (canStickToEachOther(neighbourState, fromState) && !addBlockLine(neighbourPos, direction)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Direction getPushDirection() {
        return this.pushDirection;
    }

    public List<BlockPos> getToPush() {
        return this.toPush;
    }

    public List<BlockPos> getToDestroy() {
        return this.toDestroy;
    }
}
