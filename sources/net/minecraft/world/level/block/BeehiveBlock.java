package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BeehiveBlock.class */
public class BeehiveBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty HONEY_LEVEL = BlockStateProperties.LEVEL_HONEY;
    public static final int MAX_HONEY_LEVELS = 5;

    public BeehiveBlock(final BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(HONEY_LEVEL, 0).setValue(FACING, Direction.NORTH));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return ((Integer) state.getValue(HONEY_LEVEL)).intValue();
    }

    @Override // net.minecraft.world.level.block.Block
    public void playerDestroy(final ServerLevel level, final ServerPlayer player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack destroyedWith) {
        super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);
        if (blockEntity instanceof BeehiveBlockEntity) {
            BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity) blockEntity;
            if (!EnchantmentHelper.hasTag(destroyedWith, EnchantmentTags.PREVENTS_BEE_SPAWNS_WHEN_MINING)) {
                beehiveBlockEntity.emptyAllLivingFromHive(player, state, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
                Containers.updateNeighboursAfterDestroy(state, level, pos);
                angerNearbyBees(level, pos);
            }
            CriteriaTriggers.BEE_NEST_DESTROYED.trigger(player, state, destroyedWith, beehiveBlockEntity.getOccupantCount());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> onHit) {
        super.onExplosionHit(state, level, pos, explosion, onHit);
        angerNearbyBees(level, pos);
    }

    private void angerNearbyBees(final Level level, final BlockPos pos) {
        AABB areaAroundBeehive = new AABB(pos).inflate(8.0d, 6.0d, 8.0d);
        List<Bee> beesToAnger = level.getEntitiesOfClass(Bee.class, areaAroundBeehive);
        if (!beesToAnger.isEmpty()) {
            List<Player> playersToBeAngryAt = level.getEntitiesOfClass(Player.class, areaAroundBeehive);
            if (playersToBeAngryAt.isEmpty()) {
                return;
            }
            for (Bee bee : beesToAnger) {
                if (bee.getTarget() == null) {
                    Player angerTarget = (Player) Util.getRandom(playersToBeAngryAt, level.getRandom());
                    bee.setTarget(angerTarget);
                }
            }
        }
    }

    public static void dropHoneycomb(final ServerLevel level, final ItemStack tool, final BlockState blockState, final BlockEntity blockEntity, final Entity entity, final BlockPos pos) {
        dropFromBlockInteractLootTable(level, BuiltInLootTables.HARVEST_BEEHIVE, pos, blockState, blockEntity, tool, entity, serverLevel, stack -> {
            popResource(serverLevel, pos, stack);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        int honeyLevel = ((Integer) state.getValue(HONEY_LEVEL)).intValue();
        boolean hiveEmptied = false;
        if (honeyLevel >= 5) {
            Item item = itemStack.getItem();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                if (itemStack.is((ItemStack) Items.SHEARS)) {
                    dropHoneycomb(serverLevel, itemStack, state, level.getBlockEntity(pos), player, pos);
                    level.playSound((Entity) null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS);
                    itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                    hiveEmptied = true;
                    level.gameEvent(player, GameEvent.SHEAR, pos);
                    if (!level.isClientSide() && hiveEmptied) {
                        player.awardStat(Stats.ITEM_USED.get(item));
                    }
                }
            }
            if (itemStack.is((ItemStack) Items.GLASS_BOTTLE)) {
                itemStack.shrink(1);
                level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS);
                if (itemStack.isEmpty()) {
                    player.setItemInHand(hand, new ItemStack(Items.HONEY_BOTTLE));
                } else if (!player.getInventory().add(new ItemStack(Items.HONEY_BOTTLE))) {
                    player.drop(new ItemStack(Items.HONEY_BOTTLE), false, Prediction.PREDICTED);
                }
                hiveEmptied = true;
                level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            }
            if (!level.isClientSide()) {
                player.awardStat(Stats.ITEM_USED.get(item));
            }
        }
        if (hiveEmptied) {
            if (!CampfireBlock.isSmokeyPos(level, pos)) {
                if (hiveContainsBees(level, pos)) {
                    angerNearbyBees(level, pos);
                }
                releaseBeesAndResetHoneyLevel(level, state, pos, player, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
            } else {
                resetHoneyLevel(level, state, pos);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    private boolean hiveContainsBees(final Level level, final BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof BeehiveBlockEntity) {
            BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity) blockEntity;
            return !beehiveBlockEntity.isEmpty();
        }
        return false;
    }

    public void releaseBeesAndResetHoneyLevel(final Level level, final BlockState state, final BlockPos pos, final Player player, final BeehiveBlockEntity.BeeReleaseStatus beeReleaseStatus) {
        resetHoneyLevel(level, state, pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof BeehiveBlockEntity) {
            BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity) blockEntity;
            beehiveBlockEntity.emptyAllLivingFromHive(player, state, beeReleaseStatus);
        }
    }

    public void resetHoneyLevel(final Level level, final BlockState state, final BlockPos pos) {
        level.setBlockAndUpdate(pos, state.setValue(HONEY_LEVEL, 0));
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (((Integer) state.getValue(HONEY_LEVEL)).intValue() >= 5) {
            for (int i = 0; i < random.nextInt(1) + 1; i++) {
                trySpawnDripParticles(level, pos, state);
            }
        }
    }

    private void trySpawnDripParticles(final Level level, final BlockPos pos, final BlockState state) {
        if (!state.getFluidState().isEmpty() || level.getRandom().nextFloat() < 0.3f) {
            return;
        }
        VoxelShape collisionShape = state.getCollisionShape(level, pos);
        double topSideHeight = collisionShape.max(Direction.Axis.Y);
        if (topSideHeight >= 1.0d && !state.is((TagKey) BlockTags.IMPERMEABLE)) {
            double bottomSideHeight = collisionShape.min(Direction.Axis.Y);
            if (bottomSideHeight > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                spawnParticle(level, pos, collisionShape, (pos.getY() + bottomSideHeight) - 0.05d);
                return;
            }
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);
            VoxelShape belowShape = belowState.getCollisionShape(level, below);
            double belowTopSideHeight = belowShape.max(Direction.Axis.Y);
            if ((belowTopSideHeight < 1.0d || !belowState.isCollisionShapeFullBlock(level, below)) && belowState.getFluidState().isEmpty()) {
                spawnParticle(level, pos, collisionShape, pos.getY() - 0.05d);
            }
        }
    }

    private void spawnParticle(final Level level, final BlockPos pos, final VoxelShape dripShape, final double height) {
        spawnFluidParticle(level, pos.getX() + dripShape.min(Direction.Axis.X), pos.getX() + dripShape.max(Direction.Axis.X), pos.getZ() + dripShape.min(Direction.Axis.Z), pos.getZ() + dripShape.max(Direction.Axis.Z), height);
    }

    private void spawnFluidParticle(final Level level, final double x1, final double x2, final double z1, final double z2, final double y) {
        level.addParticle(ParticleTypes.DRIPPING_HONEY, Mth.lerp(level.getRandom().nextDouble(), x1, x2), y, Mth.lerp(level.getRandom().nextDouble(), z1, z2), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.Block
    public void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HONEY_LEVEL, FACING);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
        return new BeehiveBlockEntity(worldPosition, blockState);
    }

    @Override // net.minecraft.world.level.block.EntityBlock
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, BlockEntityTypes.BEEHIVE, BeehiveBlockEntity::serverTick);
    }

    @Override // net.minecraft.world.level.block.Block
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (player.preventsBlockDrops() && ((Boolean) serverLevel.getGameRules().get(GameRules.BLOCK_DROPS)).booleanValue()) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof BeehiveBlockEntity) {
                    BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity) blockEntity;
                    int honeyLevel = ((Integer) state.getValue(HONEY_LEVEL)).intValue();
                    boolean hasBees = !beehiveBlockEntity.isEmpty();
                    if (hasBees || honeyLevel > 0) {
                        ItemStack itemStack = new ItemStack(this);
                        itemStack.applyComponents(beehiveBlockEntity.collectComponents());
                        itemStack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with((Property<IntegerProperty>) HONEY_LEVEL, (IntegerProperty) Integer.valueOf(honeyLevel)));
                        ItemEntity entity = new ItemEntity(level, pos.getX(), pos.getY(), pos.getZ(), itemStack);
                        entity.setDefaultPickUpDelay();
                        level.addFreshEntity(entity);
                    }
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        Entity entity = (Entity) params.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if ((entity instanceof PrimedTnt) || (entity instanceof Creeper) || (entity instanceof WitherSkull) || (entity instanceof WitherBoss) || (entity instanceof MinecartTNT)) {
            BlockEntity blockEntity = (BlockEntity) params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
            if (blockEntity instanceof BeehiveBlockEntity) {
                BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity) blockEntity;
                beehiveBlockEntity.emptyAllLivingFromHive(null, state, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
            }
        }
        return super.getDrops(state, params);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        ItemStack itemStack = super.getCloneItemStack(level, pos, state, includeData);
        if (includeData) {
            itemStack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with((Property<IntegerProperty>) HONEY_LEVEL, (IntegerProperty) ((Integer) state.getValue(HONEY_LEVEL))));
        }
        return itemStack;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (level.getBlockState(neighbourPos).getBlock() instanceof FireBlock) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof BeehiveBlockEntity) {
                BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity) blockEntity;
                beehiveBlockEntity.emptyAllLivingFromHive(null, state, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
            }
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return state.setValue(FACING, rotation.rotate((Direction) state.getValue(FACING)));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation((Direction) state.getValue(FACING)));
    }
}
