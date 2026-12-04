package net.minecraft.world.level.lighting;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.BlockLightSectionStorage;
import net.minecraft.world.level.lighting.LightEngine;

/* loaded from: client (1).jar:net/minecraft/world/level/lighting/BlockLightEngine.class */
public final class BlockLightEngine extends LightEngine<BlockLightSectionStorage.BlockDataLayerStorageMap, BlockLightSectionStorage> {
    private final BlockPos.MutableBlockPos mutablePos;

    public BlockLightEngine(final LightChunkGetter chunkSource) {
        this(chunkSource, new BlockLightSectionStorage(chunkSource));
    }

    @VisibleForTesting
    public BlockLightEngine(final LightChunkGetter chunkSource, final BlockLightSectionStorage storage) {
        super(chunkSource, storage);
        this.mutablePos = new BlockPos.MutableBlockPos();
    }

    @Override // net.minecraft.world.level.lighting.LightEngine
    protected void checkNode(final long blockNode) {
        long sectionNode = SectionPos.blockToSection(blockNode);
        if (!((BlockLightSectionStorage) this.storage).storingLightForSection(sectionNode)) {
            return;
        }
        BlockState state = getState(this.mutablePos.set(blockNode));
        int lightEmission = getEmission(blockNode, state);
        int oldLevel = ((BlockLightSectionStorage) this.storage).getStoredLevel(blockNode);
        if (lightEmission < oldLevel) {
            ((BlockLightSectionStorage) this.storage).setStoredLevel(blockNode, 0);
            enqueueDecrease(blockNode, LightEngine.QueueEntry.decreaseAllDirections(oldLevel));
        } else {
            enqueueDecrease(blockNode, PULL_LIGHT_IN_ENTRY);
        }
        if (lightEmission > 0) {
            enqueueIncrease(blockNode, LightEngine.QueueEntry.increaseLightFromEmission(lightEmission, isEmptyShape(state)));
        }
    }

    @Override // net.minecraft.world.level.lighting.LightEngine
    protected void propagateIncrease(final long fromNode, final long increaseData, final int fromLevel) {
        Direction[] directionArr;
        BlockState fromState = null;
        for (Direction propagationDirection : PROPAGATION_DIRECTIONS) {
            if (LightEngine.QueueEntry.shouldPropagateInDirection(increaseData, propagationDirection)) {
                long toNode = BlockPos.offset(fromNode, propagationDirection);
                if (((BlockLightSectionStorage) this.storage).storingLightForSection(SectionPos.blockToSection(toNode))) {
                    int toLevel = ((BlockLightSectionStorage) this.storage).getStoredLevel(toNode);
                    int maxPossibleNewToLevel = fromLevel - 1;
                    if (maxPossibleNewToLevel > toLevel) {
                        this.mutablePos.set(toNode);
                        BlockState toState = getState(this.mutablePos);
                        int newToLevel = fromLevel - getOpacity(toState);
                        if (newToLevel > toLevel) {
                            if (fromState == null) {
                                fromState = LightEngine.QueueEntry.isFromEmptyShape(increaseData) ? Blocks.AIR.defaultBlockState() : getState(this.mutablePos.set(fromNode));
                            }
                            if (!shapeOccludes(fromState, toState, propagationDirection)) {
                                ((BlockLightSectionStorage) this.storage).setStoredLevel(toNode, newToLevel);
                                if (newToLevel > 1) {
                                    enqueueIncrease(toNode, LightEngine.QueueEntry.increaseSkipOneDirection(newToLevel, isEmptyShape(toState), propagationDirection.getOpposite()));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override // net.minecraft.world.level.lighting.LightEngine
    protected void propagateDecrease(final long fromNode, final long decreaseData) {
        Direction[] directionArr;
        int toLevel;
        int oldFromLevel = LightEngine.QueueEntry.getFromLevel(decreaseData);
        for (Direction propagationDirection : PROPAGATION_DIRECTIONS) {
            if (LightEngine.QueueEntry.shouldPropagateInDirection(decreaseData, propagationDirection)) {
                long toNode = BlockPos.offset(fromNode, propagationDirection);
                if (((BlockLightSectionStorage) this.storage).storingLightForSection(SectionPos.blockToSection(toNode)) && (toLevel = ((BlockLightSectionStorage) this.storage).getStoredLevel(toNode)) != 0) {
                    if (toLevel <= oldFromLevel - 1) {
                        BlockState toState = getState(this.mutablePos.set(toNode));
                        int toEmission = getEmission(toNode, toState);
                        ((BlockLightSectionStorage) this.storage).setStoredLevel(toNode, 0);
                        if (toEmission < toLevel) {
                            enqueueDecrease(toNode, LightEngine.QueueEntry.decreaseSkipOneDirection(toLevel, propagationDirection.getOpposite()));
                        }
                        if (toEmission > 0) {
                            enqueueIncrease(toNode, LightEngine.QueueEntry.increaseLightFromEmission(toEmission, isEmptyShape(toState)));
                        }
                    } else {
                        enqueueIncrease(toNode, LightEngine.QueueEntry.increaseOnlyOneDirection(toLevel, false, propagationDirection.getOpposite()));
                    }
                }
            }
        }
    }

    private int getEmission(final long blockNode, final BlockState state) {
        int emission = state.getLightEmission();
        if (emission > 0 && ((BlockLightSectionStorage) this.storage).lightOnInSection(SectionPos.blockToSection(blockNode))) {
            return emission;
        }
        return 0;
    }

    @Override // net.minecraft.world.level.lighting.LightEventListener
    public void propagateLightSources(final ChunkPos pos) {
        setLightEnabled(pos, true);
        LightChunk chunk = this.chunkSource.getChunkForLighting(pos.x(), pos.z());
        if (chunk != null) {
            chunk.findBlockLightSources(lightPos, state -> {
                int lightEmission = state.getLightEmission();
                enqueueIncrease(lightPos.asLong(), LightEngine.QueueEntry.increaseLightFromEmission(lightEmission, isEmptyShape(state)));
            });
        }
    }
}
