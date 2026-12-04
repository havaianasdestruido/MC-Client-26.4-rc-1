package net.minecraft.world.level.block;

import java.util.Collection;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SculkVeinBlock.class */
public class SculkVeinBlock extends MultifaceSpreadeableBlock implements SculkBehaviour {
    private final MultifaceSpreader veinSpreader;
    private final MultifaceSpreader sameSpaceSpreader;

    public SculkVeinBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        this.veinSpreader = new MultifaceSpreader(new SculkVeinSpreaderConfig(this, MultifaceSpreader.DEFAULT_SPREAD_ORDER));
        this.sameSpaceSpreader = new MultifaceSpreader(new SculkVeinSpreaderConfig(this, MultifaceSpreader.SpreadType.SAME_POSITION));
    }

    @Override // net.minecraft.world.level.block.MultifaceSpreadeableBlock
    public MultifaceSpreader getSpreader() {
        return this.veinSpreader;
    }

    public MultifaceSpreader getSameSpaceSpreader() {
        return this.sameSpaceSpreader;
    }

    public static boolean regrow(final LevelAccessor level, final BlockPos pos, final BlockState existing, final Collection<Direction> faces) {
        boolean hasAtLeastOneFace = false;
        BlockState newState = Blocks.SCULK_VEIN.defaultBlockState();
        for (Direction face : faces) {
            if (canAttachTo(level, pos, face)) {
                newState = newState.setValue(getFaceProperty(face), true);
                hasAtLeastOneFace = true;
            }
        }
        if (!hasAtLeastOneFace) {
            return false;
        }
        if (!existing.getFluidState().isEmpty()) {
            newState = newState.setValue(MultifaceBlock.WATERLOGGED, true);
        }
        level.setBlockAndUpdate(pos, newState);
        return true;
    }

    @Override // net.minecraft.world.level.block.SculkBehaviour
    public void onDischarged(final LevelAccessor level, BlockState state, final BlockPos pos, final RandomSource random) {
        Direction[] directionArr;
        if (!state.is((BlockState) this)) {
            return;
        }
        for (Direction dir : DIRECTIONS) {
            BooleanProperty sideProperty = getFaceProperty(dir);
            if (((Boolean) state.getValue(sideProperty)).booleanValue() && level.getBlockState(pos.relative(dir)).is((BlockState) Blocks.SCULK)) {
                state = state.setValue(sideProperty, false);
            }
        }
        if (!hasAnyFace(state)) {
            FluidState fluidState = level.getFluidState(pos);
            state = (fluidState.isEmpty() ? Blocks.AIR : Blocks.WATER).defaultBlockState();
        }
        level.setBlockAndUpdate(pos, state);
        super.onDischarged(level, state, pos, random);
    }

    @Override // net.minecraft.world.level.block.SculkBehaviour
    public int attemptUseCharge(final SculkSpreader.ChargeCursor cursor, final LevelAccessor level, final BlockPos originPos, final RandomSource random, final SculkSpreader spreader, final boolean spreadVeins) {
        if (spreadVeins && attemptPlaceSculk(spreader, level, cursor.getPos(), random)) {
            return cursor.getCharge() - 1;
        }
        return random.nextInt(spreader.chargeDecayRate()) == 0 ? Mth.floor(cursor.getCharge() * 0.5f) : cursor.getCharge();
    }

    private boolean attemptPlaceSculk(final SculkSpreader spreader, final LevelAccessor level, final BlockPos pos, final RandomSource random) {
        Direction[] directionArr;
        BlockState state = level.getBlockState(pos);
        TagKey<Block> replaceTag = spreader.replaceableBlocks();
        for (Direction support : Direction.allShuffled(random)) {
            if (hasFace(state, support)) {
                BlockPos supportPos = pos.relative(support);
                BlockState supportState = level.getBlockState(supportPos);
                if (supportState.is((TagKey) replaceTag)) {
                    BlockState defaultSculk = Blocks.SCULK.defaultBlockState();
                    level.setBlockAndUpdate(supportPos, defaultSculk);
                    Block.pushEntitiesUp(supportState, defaultSculk, level, supportPos);
                    level.playSound((Entity) null, supportPos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0f, 1.0f);
                    this.veinSpreader.spreadAll(defaultSculk, level, supportPos, spreader.isWorldGeneration());
                    Direction skip = support.getOpposite();
                    for (Direction veinBlocks : DIRECTIONS) {
                        if (veinBlocks != skip) {
                            BlockPos veinPos = supportPos.relative(veinBlocks);
                            BlockState possibleVeinBlock = level.getBlockState(veinPos);
                            if (possibleVeinBlock.is((BlockState) this)) {
                                onDischarged(level, possibleVeinBlock, veinPos, random);
                            }
                        }
                    }
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean hasSubstrateAccess(final LevelAccessor level, final BlockState state, final BlockPos pos) {
        Direction[] directionArr;
        if (!state.is((BlockState) Blocks.SCULK_VEIN)) {
            return false;
        }
        for (Direction direction : DIRECTIONS) {
            if (hasFace(state, direction) && level.getBlockState(pos.relative(direction)).is((TagKey) BlockTags.SCULK_REPLACEABLE)) {
                return true;
            }
        }
        return false;
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/SculkVeinBlock$SculkVeinSpreaderConfig.class */
    private class SculkVeinSpreaderConfig extends MultifaceSpreader.DefaultSpreaderConfig {
        private final MultifaceSpreader.SpreadType[] spreadTypes;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SculkVeinSpreaderConfig(final SculkVeinBlock this$0, final MultifaceSpreader.SpreadType... spreadTypes) {
            super(this$0);
            Objects.requireNonNull(this$0);
            this.spreadTypes = spreadTypes;
        }

        @Override // net.minecraft.world.level.block.MultifaceSpreader.DefaultSpreaderConfig
        public boolean stateCanBeReplaced(final BlockGetter level, final BlockPos sourcePos, final BlockPos placementPos, final Direction placementDirection, final BlockState existingState) {
            BlockState againstState = level.getBlockState(placementPos.relative(placementDirection));
            if (againstState.is((BlockState) Blocks.SCULK) || againstState.is((BlockState) Blocks.SCULK_CATALYST) || againstState.is((BlockState) Blocks.MOVING_PISTON)) {
                return false;
            }
            if (sourcePos.distManhattan(placementPos) == 2) {
                BlockPos neighourPos = sourcePos.relative(placementDirection.getOpposite());
                if (level.getBlockState(neighourPos).isFaceSturdy(level, neighourPos, placementDirection)) {
                    return false;
                }
            }
            FluidState fluidState = existingState.getFluidState();
            if ((fluidState.isEmpty() || fluidState.isSourceOfType(Fluids.WATER)) && !existingState.is((TagKey) BlockTags.FIRE)) {
                return existingState.canBeReplaced() || super.stateCanBeReplaced(level, sourcePos, placementPos, placementDirection, existingState);
            }
            return false;
        }

        @Override // net.minecraft.world.level.block.MultifaceSpreader.SpreadConfig
        public MultifaceSpreader.SpreadType[] getSpreadTypes() {
            return this.spreadTypes;
        }

        @Override // net.minecraft.world.level.block.MultifaceSpreader.SpreadConfig
        public boolean isOtherBlockValidAsSource(final BlockState state) {
            return !state.is((BlockState) Blocks.SCULK_VEIN);
        }
    }
}
