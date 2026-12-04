package net.minecraft.world.level.block;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CopperChestBlock.class */
public class CopperChestBlock extends ChestBlock {
    private static final Supplier<Map<Block, Block>> COPPER_TO_COPPER_CHEST_MAPPING = Suppliers.memoize(() -> {
        ImmutableMap.Builder<Block, Block> result = ImmutableMap.builder();
        WeatheringCopperCollection<Block> weatheringCopperCollection = Blocks.COPPER_BLOCK;
        WeatheringCopperCollection<Block> weatheringCopperCollection2 = Blocks.COPPER_CHEST;
        Objects.requireNonNull(result);
        WeatheringCopperCollection.zipApply(weatheringCopperCollection, weatheringCopperCollection2, (v1, v2) -> {
            r2.put(v1, v2);
        });
        return result.buildOrThrow();
    });
    private final WeatheringCopper.WeatherState weatherState;

    public CopperChestBlock(final WeatheringCopper.WeatherState weatherState, final SoundEvent openSound, final SoundEvent closeSound, final BlockBehaviour.Properties properties) {
        super(() -> {
            return BlockEntityTypes.CHEST;
        }, openSound, closeSound, properties);
        this.weatherState = weatherState;
    }

    public static SoundEvent getHingeSound(final WeatheringCopper.WeatherState state, final boolean open) {
        switch (state) {
            case WEATHERED:
                return open ? SoundEvents.COPPER_CHEST_WEATHERED_OPEN : SoundEvents.COPPER_CHEST_WEATHERED_CLOSE;
            case OXIDIZED:
                return open ? SoundEvents.COPPER_CHEST_OXIDIZED_OPEN : SoundEvents.COPPER_CHEST_OXIDIZED_CLOSE;
            default:
                return open ? SoundEvents.COPPER_CHEST_OPEN : SoundEvents.COPPER_CHEST_CLOSE;
        }
    }

    @Override // net.minecraft.world.level.block.ChestBlock
    public boolean chestCanConnectTo(final BlockState blockState) {
        return blockState.is((TagKey) BlockTags.COPPER_CHESTS) && blockState.hasProperty(ChestBlock.TYPE);
    }

    @Override // net.minecraft.world.level.block.ChestBlock, net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return getLeastOxidizedChestOfConnectedBlocks(state, context.getLevel(), context.getClickedPos());
    }

    private static BlockState getLeastOxidizedChestOfConnectedBlocks(final BlockState state, final Level level, final BlockPos pos) {
        BlockState connectedState = level.getBlockState(pos.relative(getConnectedDirection(state)));
        if (!((ChestType) state.getValue(ChestBlock.TYPE)).equals(ChestType.SINGLE)) {
            Block block = state.getBlock();
            if (block instanceof CopperChestBlock) {
                CopperChestBlock copperChestBlock = (CopperChestBlock) block;
                Block block2 = connectedState.getBlock();
                if (block2 instanceof CopperChestBlock) {
                    CopperChestBlock connectedCopperChestBlock = (CopperChestBlock) block2;
                    BlockState updatedBlockState = state;
                    BlockState connectedPredictedBlockState = connectedState;
                    if (copperChestBlock.isWaxed() != connectedCopperChestBlock.isWaxed()) {
                        updatedBlockState = unwaxBlock(copperChestBlock, state).orElse(updatedBlockState);
                        connectedPredictedBlockState = unwaxBlock(connectedCopperChestBlock, connectedState).orElse(connectedPredictedBlockState);
                    }
                    Block leastOxidizedBlock = copperChestBlock.weatherState.ordinal() <= connectedCopperChestBlock.weatherState.ordinal() ? updatedBlockState.getBlock() : connectedPredictedBlockState.getBlock();
                    return leastOxidizedBlock.withPropertiesOf(updatedBlockState);
                }
            }
        }
        return state;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.ChestBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        BlockState blockState = super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        if (chestCanConnectTo(neighbourState)) {
            ChestType chestType = (ChestType) blockState.getValue(ChestBlock.TYPE);
            if (!chestType.equals(ChestType.SINGLE) && getConnectedDirection(blockState) == directionToNeighbour) {
                return neighbourState.getBlock().withPropertiesOf(blockState);
            }
        }
        return blockState;
    }

    private static Optional<BlockState> unwaxBlock(final CopperChestBlock copperChestBlock, final BlockState state) {
        if (!copperChestBlock.isWaxed()) {
            return Optional.of(state);
        }
        return Optional.ofNullable((Block) HoneycombItem.WAX_OFF_BY_BLOCK.get().get(state.getBlock())).map(b -> {
            return b.withPropertiesOf(state);
        });
    }

    public WeatheringCopper.WeatherState getState() {
        return this.weatherState;
    }

    public static BlockState getFromCopperBlock(final Block copperBlock, final Direction facing, final Level level, final BlockPos pos) {
        CopperChestBlock block = (CopperChestBlock) COPPER_TO_COPPER_CHEST_MAPPING.get().getOrDefault(copperBlock, Blocks.COPPER_CHEST.weathering().unaffected());
        ChestType chestType = block.getChestType(level, pos, facing);
        BlockState state = block.defaultBlockState().setValue(FACING, facing).setValue(TYPE, chestType);
        return getLeastOxidizedChestOfConnectedBlocks(state, level, pos);
    }

    public boolean isWaxed() {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public boolean shouldChangedStateKeepBlockEntity(final BlockState oldState) {
        return oldState.is((TagKey) BlockTags.COPPER_CHESTS);
    }
}
