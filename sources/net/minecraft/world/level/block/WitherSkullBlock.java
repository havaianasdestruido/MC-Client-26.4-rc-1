package net.minecraft.world.level.block;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;

/* loaded from: client (1).jar:net/minecraft/world/level/block/WitherSkullBlock.class */
public class WitherSkullBlock extends SkullBlock {
    private static BlockPattern witherPatternFull;
    private static BlockPattern witherPatternBase;

    /* JADX INFO: Access modifiers changed from: protected */
    public WitherSkullBlock(final BlockBehaviour.Properties properties) {
        super(SkullBlock.Types.WITHER_SKELETON, properties);
    }

    @Override // net.minecraft.world.level.block.Block
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity by, final ItemStack itemStack) {
        checkSpawn(level, pos);
    }

    public static void checkSpawn(final Level level, final BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof SkullBlockEntity) {
            SkullBlockEntity placedSkull = (SkullBlockEntity) blockEntity;
            checkSpawn(level, pos, placedSkull);
        }
    }

    public static void checkSpawn(final Level level, final BlockPos pos, final SkullBlockEntity placedSkull) {
        BlockPattern.BlockPatternMatch match;
        WitherBoss witherBoss;
        if (level.isClientSide()) {
            return;
        }
        BlockState blockState = placedSkull.getBlockState();
        boolean correctBlock = blockState.is((BlockState) Blocks.WITHER_SKELETON_SKULL) || blockState.is((BlockState) Blocks.WITHER_SKELETON_WALL_SKULL);
        if (correctBlock && pos.getY() >= level.getMinY() && level.getDifficulty() != Difficulty.PEACEFUL && (match = getOrCreateWitherFull().find(level, pos)) != null && (witherBoss = EntityTypes.WITHER.create(level, EntitySpawnReason.TRIGGERED)) != null) {
            CarvedPumpkinBlock.clearPatternBlocks(level, match);
            BlockPos spawnPos = match.getBlock(1, 2, 0).getPos();
            witherBoss.snapTo(spawnPos.getX() + 0.5d, spawnPos.getY() + 0.55d, spawnPos.getZ() + 0.5d, match.getForwards().getAxis() == Direction.Axis.X ? 0.0f : 90.0f, 0.0f);
            witherBoss.yBodyRot = match.getForwards().getAxis() == Direction.Axis.X ? 0.0f : 90.0f;
            witherBoss.makeInvulnerable();
            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, witherBoss.getBoundingBox().inflate(50.0d))) {
                CriteriaTriggers.SUMMONED_ENTITY.trigger(player, witherBoss);
            }
            level.addFreshEntity(witherBoss);
            CarvedPumpkinBlock.updatePatternBlocks(level, match);
        }
    }

    public static boolean canSpawnMob(final Level level, final BlockPos pos, final ItemStack itemStack) {
        return (!itemStack.is((ItemStack) Items.WITHER_SKELETON_SKULL) || pos.getY() < level.getMinY() + 2 || level.getDifficulty() == Difficulty.PEACEFUL || level.isClientSide() || getOrCreateWitherBase().find(level, pos) == null) ? false : true;
    }

    private static BlockPattern getOrCreateWitherFull() {
        if (witherPatternFull == null) {
            witherPatternFull = BlockPatternBuilder.start().aisle("^^^", "###", "~#~").where('#', block -> {
                return block.getState().is((TagKey) BlockTags.WITHER_SUMMON_BASE_BLOCKS);
            }).where('^', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.WITHER_SKELETON_SKULL).or(BlockStatePredicate.forBlock(Blocks.WITHER_SKELETON_WALL_SKULL)))).where('~', block2 -> {
                return block2.getState().isAir();
            }).build();
        }
        return witherPatternFull;
    }

    private static BlockPattern getOrCreateWitherBase() {
        if (witherPatternBase == null) {
            witherPatternBase = BlockPatternBuilder.start().aisle("   ", "###", "~#~").where('#', block -> {
                return block.getState().is((TagKey) BlockTags.WITHER_SUMMON_BASE_BLOCKS);
            }).where('~', block2 -> {
                return block2.getState().isAir();
            }).build();
        }
        return witherPatternBase;
    }
}
