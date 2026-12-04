package net.minecraft.world.level.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;

/* loaded from: client (1).jar:net/minecraft/world/level/block/SpreadingSnowyBlock.class */
public abstract class SpreadingSnowyBlock extends SnowyBlock {
    private final ResourceKey<Block> baseBlock;

    /* JADX INFO: Access modifiers changed from: protected */
    public SpreadingSnowyBlock(final BlockBehaviour.Properties properties, final ResourceKey<Block> baseBlock) {
        super(properties);
        this.baseBlock = baseBlock;
    }

    private static boolean canStayAlive(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        if (aboveState.is((BlockState) Blocks.SNOW) && ((Integer) aboveState.getValue(SnowLayerBlock.LAYERS)).intValue() == 1) {
            return true;
        }
        if (aboveState.getFluidState().isFull()) {
            return false;
        }
        int lightDampeningTopFace = LightEngine.getLightDampeningInto(state, aboveState, Direction.UP, aboveState.getLightDampening());
        return lightDampeningTopFace < 15;
    }

    private static boolean canPropagate(final BlockState state, final LevelReader level, final BlockPos pos) {
        BlockPos above = pos.above();
        return canStayAlive(state, level, pos) && !level.getFluidState(above).is((TagKey) FluidTags.WATER);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        Registry<Block> blocks = level.registryAccess().lookupOrThrow((ResourceKey) Registries.BLOCK);
        Optional<Block> baseBlock = blocks.getOptional(this.baseBlock);
        if (baseBlock.isEmpty()) {
            return;
        }
        if (!canStayAlive(state, level, pos)) {
            level.setBlockAndUpdate(pos, baseBlock.get().defaultBlockState());
        } else if (level.getMaxLocalRawBrightness(pos.above()) >= 9) {
            BlockState defaultBlockState = defaultBlockState();
            for (int i = 0; i < 4; i++) {
                BlockPos testPos = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                if (level.getBlockState(testPos).is((BlockState) baseBlock.get()) && canPropagate(defaultBlockState, level, testPos)) {
                    level.setBlockAndUpdate(testPos, defaultBlockState.setValue(SNOWY, Boolean.valueOf(isSnowySetting(level.getBlockState(testPos.above())))));
                }
            }
        }
    }
}
