package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/FarmlandBlock.class */
public class FarmlandBlock extends Block {
    private final Block baseBlock;
    public static final IntegerProperty MOISTURE = BlockStateProperties.MOISTURE;
    private static final VoxelShape SHAPE = Block.column(16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 15.0d);
    public static final int MAX_MOISTURE = 7;

    /* JADX INFO: Access modifiers changed from: protected */
    public FarmlandBlock(final Block baseBlock, final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(MOISTURE, 0));
        this.baseBlock = baseBlock;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (directionToNeighbour == Direction.UP && !state.canSurvive(level, pos)) {
            ticks.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockState aboveState = level.getBlockState(pos.above());
        return !aboveState.isSolid() || shouldMaintainFarmland(level, pos);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        if (!defaultBlockState().canSurvive(context.getLevel(), context.getClickedPos())) {
            return this.baseBlock.defaultBlockState();
        }
        return super.getStateForPlacement(context);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            turnToBaseBlock(null, state, level, pos);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        int moisture = ((Integer) state.getValue(MOISTURE)).intValue();
        if (isNearWater(level, pos) || level.isRainingAt(pos.above())) {
            if (moisture < 7) {
                level.setBlock(pos, state.setValue(MOISTURE, 7), 2);
            }
        } else if (moisture > 0) {
            level.setBlock(pos, state.setValue(MOISTURE, Integer.valueOf(moisture - 1)), 2);
        } else if (!shouldMaintainFarmland(level, pos)) {
            turnToBaseBlock(null, state, level, pos);
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        boolean booleanValue;
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (level.getRandom().nextFloat() < fallDistance - 0.5d && (entity instanceof LivingEntity)) {
                if (entity instanceof Player) {
                    Player player = (Player) entity;
                    booleanValue = !level.getServer().isUnderSpawnProtection(serverLevel, pos, player);
                } else {
                    booleanValue = ((Boolean) serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue();
                }
                boolean canTrample = booleanValue;
                if (canTrample && entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight() > 0.512f) {
                    turnToBaseBlock(entity, state, level, pos);
                }
            }
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }

    public void turnToBaseBlock(final Entity sourceEntity, final BlockState state, final Level level, final BlockPos pos) {
        BlockState newState = pushEntitiesUp(state, this.baseBlock.defaultBlockState(), level, pos);
        level.setBlockAndUpdate(pos, newState);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(sourceEntity, newState));
    }

    private static boolean shouldMaintainFarmland(final BlockGetter level, final BlockPos pos) {
        return level.getBlockState(pos.above()).is((TagKey) BlockTags.MAINTAINS_FARMLAND);
    }

    private static boolean isNearWater(final LevelReader level, final BlockPos pos) {
        return level.findBlocksIn(pos.offset(-4, 0, -4), pos.offset(4, 1, 4)).filterState(state -> {
            return state.getFluidState().is((TagKey) FluidTags.WATER);
        }).anyMatched();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOISTURE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean isPathfindable(final BlockState state, final PathComputationType type) {
        return false;
    }
}
