package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SculkBlock.class */
public class SculkBlock extends DropExperienceBlock implements SculkBehaviour {
    public static final int GROWTH_INHIBITOR_RANGE = 4;

    public SculkBlock(final BlockBehaviour.Properties properties) {
        super(ConstantInt.of(1), properties);
    }

    @Override // net.minecraft.world.level.block.SculkBehaviour
    public int attemptUseCharge(final SculkSpreader.ChargeCursor cursor, final LevelAccessor level, final BlockPos originPos, final RandomSource random, final SculkSpreader spreader, final boolean spreadVein) {
        int charge = cursor.getCharge();
        if (charge == 0 || random.nextInt(spreader.chargeDecayRate()) != 0) {
            return charge;
        }
        BlockPos chargePos = cursor.getPos();
        boolean isCloseToCatalyst = chargePos.closerThan(originPos, spreader.noGrowthRadius());
        if (isCloseToCatalyst || !canPlaceGrowth(level, chargePos)) {
            if (random.nextInt(spreader.additionalDecayRate()) != 0) {
                return charge;
            }
            return charge - (isCloseToCatalyst ? 1 : getDecayPenalty(spreader, chargePos, originPos, charge));
        }
        int xpPerGrowthSpawn = spreader.growthSpawnCost();
        if (random.nextInt(xpPerGrowthSpawn) < charge) {
            BlockPos growthPlacement = chargePos.above();
            BlockState growthState = getRandomGrowthState(level, growthPlacement, random, spreader);
            BlockSoundSet blockSoundSet = growthState.getSounds(level);
            level.setBlockAndUpdate(growthPlacement, growthState);
            blockSoundSet.placeSound().ifPresent(placeSound -> {
                level.playSound((Entity) null, chargePos, placeSound, SoundSource.BLOCKS);
            });
        }
        return Math.max(0, charge - xpPerGrowthSpawn);
    }

    private static int getDecayPenalty(final SculkSpreader spreader, final BlockPos pos, final BlockPos originPos, final int charge) {
        int noGrowthRadius = spreader.noGrowthRadius();
        float outerDistanceSquared = Mth.square(((float) Math.sqrt(pos.distSqr(originPos))) - noGrowthRadius);
        int maxReachSquared = Mth.square(24 - noGrowthRadius);
        float distanceFactor = Math.min(1.0f, outerDistanceSquared / maxReachSquared);
        return Math.max(1, (int) (charge * distanceFactor * 0.5f));
    }

    private BlockState getRandomGrowthState(final LevelAccessor level, final BlockPos pos, final RandomSource random, final SculkSpreader spreader) {
        BlockState state;
        if (spreader.canPlaceShriekers() && random.nextInt(11) == 0) {
            state = Blocks.SCULK_SHRIEKER.defaultBlockState().setValue(SculkShriekerBlock.CAN_SUMMON, Boolean.valueOf(spreader.isWorldGeneration()));
        } else {
            state = Blocks.SCULK_SENSOR.defaultBlockState();
        }
        if (state.hasProperty(BlockStateProperties.WATERLOGGED) && !level.getFluidState(pos).isEmpty()) {
            return state.setValue(BlockStateProperties.WATERLOGGED, true);
        }
        return state;
    }

    private static boolean canPlaceGrowth(final LevelAccessor level, final BlockPos pos) {
        BlockState stateAbove = level.getBlockState(pos.above());
        if (!stateAbove.isAir() && (!stateAbove.is((BlockState) Blocks.WATER) || !stateAbove.getFluidState().isSourceOfType(Fluids.WATER))) {
            return false;
        }
        return level.findBlocksIn(pos.offset(-4, 0, -4), pos.offset(4, 2, 4)).filterState(state -> {
            return state.is((TagKey) BlockTags.SCULK_GROWTH_INHIBITORS);
        }).atMostMatched(2);
    }

    @Override // net.minecraft.world.level.block.SculkBehaviour
    public boolean canChangeBlockStateOnSpread() {
        return false;
    }
}
