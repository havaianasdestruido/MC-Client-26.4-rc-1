package net.minecraft.world.level.block;

import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.scores.Scoreboard;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CarvedPumpkinBlock.class */
public class CarvedPumpkinBlock extends HorizontalDirectionalBlock {
    private BlockPattern snowGolemBase;
    private BlockPattern snowGolemFull;
    private BlockPattern ironGolemBase;
    private BlockPattern ironGolemFull;
    private BlockPattern copperGolemBase;
    private BlockPattern copperGolemFull;
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final Predicate<BlockState> PUMPKINS_PREDICATE = input -> {
        return input.is((BlockState) Blocks.CARVED_PUMPKIN) || input.is((BlockState) Blocks.JACK_O_LANTERN);
    };

    /* JADX INFO: Access modifiers changed from: protected */
    public CarvedPumpkinBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (oldState.is((BlockState) state.getBlock())) {
            return;
        }
        trySpawnGolem(level, pos);
    }

    public boolean canSpawnGolem(final LevelReader level, final BlockPos topPos) {
        return (getOrCreateSnowGolemBase().find(level, topPos) == null && getOrCreateIronGolemBase().find(level, topPos) == null && getOrCreateCopperGolemBase().find(level, topPos) == null) ? false : true;
    }

    private void trySpawnGolem(final Level level, final BlockPos topPos) {
        CopperGolem copperGolem;
        IronGolem ironGolem;
        SnowGolem snowGolem;
        BlockPattern.BlockPatternMatch snowGolemMatch = getOrCreateSnowGolemFull().find(level, topPos);
        if (snowGolemMatch != null && (snowGolem = EntityTypes.SNOW_GOLEM.create(level, EntitySpawnReason.TRIGGERED)) != null) {
            spawnGolemInWorld(level, snowGolemMatch, snowGolem, snowGolemMatch.getBlock(0, 2, 0).getPos());
            return;
        }
        BlockPattern.BlockPatternMatch ironGolemMatch = getOrCreateIronGolemFull().find(level, topPos);
        if (ironGolemMatch != null && (ironGolem = EntityTypes.IRON_GOLEM.create(level, EntitySpawnReason.TRIGGERED)) != null) {
            ironGolem.setPlayerCreated(true);
            spawnGolemInWorld(level, ironGolemMatch, ironGolem, ironGolemMatch.getBlock(1, 2, 0).getPos());
            return;
        }
        BlockPattern.BlockPatternMatch copperGolemMatch = getOrCreateCopperGolemFull().find(level, topPos);
        if (copperGolemMatch != null && (copperGolem = EntityTypes.COPPER_GOLEM.create(level, EntitySpawnReason.TRIGGERED)) != null) {
            spawnGolemInWorld(level, copperGolemMatch, copperGolem, copperGolemMatch.getBlock(0, 0, 0).getPos());
            replaceCopperBlockWithChest(level, copperGolemMatch);
            copperGolem.spawn(getWeatherStateFromPattern(copperGolemMatch));
        }
    }

    private WeatheringCopper.WeatherState getWeatherStateFromPattern(final BlockPattern.BlockPatternMatch copperGolemMatch) {
        BlockState state = copperGolemMatch.getBlock(0, 1, 0).getState();
        Block block = state.getBlock();
        if (block instanceof WeatheringCopper) {
            WeatheringCopper copper = (WeatheringCopper) block;
            return copper.getAge();
        }
        return ((WeatheringCopper) Optional.ofNullable((Block) HoneycombItem.WAX_OFF_BY_BLOCK.get().get(state.getBlock())).filter(weatheringCopper -> {
            return weatheringCopper instanceof WeatheringCopper;
        }).map(weatheringCopper2 -> {
            return (WeatheringCopper) weatheringCopper2;
        }).orElse((WeatheringCopper) Blocks.COPPER_BLOCK.weathering().unaffected())).getAge();
    }

    private static void spawnGolemInWorld(final Level level, final BlockPattern.BlockPatternMatch match, final Entity golem, final BlockPos spawnPos) {
        clearPatternBlocks(level, match);
        golem.snapTo(spawnPos.getX() + 0.5d, spawnPos.getY() + 0.05d, spawnPos.getZ() + 0.5d, 0.0f, 0.0f);
        level.addFreshEntity(golem);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, golem.getBoundingBox().inflate(5.0d))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, golem);
        }
        updatePatternBlocks(level, match);
    }

    public static void clearPatternBlocks(final Level level, final BlockPattern.BlockPatternMatch match) {
        for (int x = 0; x < match.getWidth(); x++) {
            for (int y = 0; y < match.getHeight(); y++) {
                BlockInWorld block = match.getBlock(x, y, 0);
                level.setBlock(block.getPos(), Blocks.AIR.defaultBlockState(), 2);
                level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, block.getPos(), Block.getId(block.getState()));
            }
        }
    }

    public static void updatePatternBlocks(final Level level, final BlockPattern.BlockPatternMatch match) {
        for (int x = 0; x < match.getWidth(); x++) {
            for (int y = 0; y < match.getHeight(); y++) {
                BlockInWorld block = match.getBlock(x, y, 0);
                level.updateNeighborsAt(block.getPos(), Blocks.AIR);
            }
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    private BlockPattern getOrCreateSnowGolemBase() {
        if (this.snowGolemBase == null) {
            this.snowGolemBase = BlockPatternBuilder.start().aisle(" ", Scoreboard.HIDDEN_SCORE_PREFIX, Scoreboard.HIDDEN_SCORE_PREFIX).where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK))).build();
        }
        return this.snowGolemBase;
    }

    private BlockPattern getOrCreateSnowGolemFull() {
        if (this.snowGolemFull == null) {
            this.snowGolemFull = BlockPatternBuilder.start().aisle("^", Scoreboard.HIDDEN_SCORE_PREFIX, Scoreboard.HIDDEN_SCORE_PREFIX).where('^', BlockInWorld.hasState(PUMPKINS_PREDICATE)).where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK))).build();
        }
        return this.snowGolemFull;
    }

    private BlockPattern getOrCreateIronGolemBase() {
        if (this.ironGolemBase == null) {
            this.ironGolemBase = BlockPatternBuilder.start().aisle("~ ~", "###", "~#~").where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK))).where('~', BlockInWorld.hasState((v0) -> {
                return v0.isAir();
            })).build();
        }
        return this.ironGolemBase;
    }

    private BlockPattern getOrCreateIronGolemFull() {
        if (this.ironGolemFull == null) {
            this.ironGolemFull = BlockPatternBuilder.start().aisle("~^~", "###", "~#~").where('^', BlockInWorld.hasState(PUMPKINS_PREDICATE)).where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK))).where('~', BlockInWorld.hasState((v0) -> {
                return v0.isAir();
            })).build();
        }
        return this.ironGolemFull;
    }

    private BlockPattern getOrCreateCopperGolemBase() {
        if (this.copperGolemBase == null) {
            this.copperGolemBase = BlockPatternBuilder.start().aisle(" ", Scoreboard.HIDDEN_SCORE_PREFIX).where('#', BlockInWorld.hasState(block -> {
                return block.is((TagKey) BlockTags.COPPER);
            })).build();
        }
        return this.copperGolemBase;
    }

    private BlockPattern getOrCreateCopperGolemFull() {
        if (this.copperGolemFull == null) {
            this.copperGolemFull = BlockPatternBuilder.start().aisle("^", Scoreboard.HIDDEN_SCORE_PREFIX).where('^', BlockInWorld.hasState(PUMPKINS_PREDICATE)).where('#', BlockInWorld.hasState(block -> {
                return block.is((TagKey) BlockTags.COPPER);
            })).build();
        }
        return this.copperGolemFull;
    }

    public void replaceCopperBlockWithChest(final Level level, final BlockPattern.BlockPatternMatch match) {
        BlockInWorld copperBlock = match.getBlock(0, 1, 0);
        BlockInWorld pumpkinBlock = match.getBlock(0, 0, 0);
        Direction facing = (Direction) pumpkinBlock.getState().getValue(FACING);
        BlockState blockState = CopperChestBlock.getFromCopperBlock(copperBlock.getState().getBlock(), facing, level, copperBlock.getPos());
        level.setBlock(copperBlock.getPos(), blockState, 2);
    }
}
