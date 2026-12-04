package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/* loaded from: client (1).jar:net/minecraft/world/level/block/CauldronBlock.class */
public class CauldronBlock extends AbstractCauldronBlock {
    private static final float RAIN_FILL_CHANCE = 0.05f;
    private static final float POWDER_SNOW_FILL_CHANCE = 0.1f;

    public CauldronBlock(final BlockBehaviour.Properties properties) {
        super(properties, CauldronInteractions.EMPTY);
    }

    @Override // net.minecraft.world.level.block.AbstractCauldronBlock
    public boolean isFull(final BlockState state) {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean shouldHandlePrecipitation(final Level level, final Biome.Precipitation precipitation) {
        return precipitation == Biome.Precipitation.RAIN ? level.getRandom().nextFloat() < 0.05f : precipitation == Biome.Precipitation.SNOW && level.getRandom().nextFloat() < 0.1f;
    }

    @Override // net.minecraft.world.level.block.Block
    public void handlePrecipitation(final BlockState state, final Level level, final BlockPos pos, final Biome.Precipitation precipitation) {
        if (!shouldHandlePrecipitation(level, precipitation)) {
            return;
        }
        if (precipitation == Biome.Precipitation.RAIN) {
            level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState());
            level.gameEvent((Entity) null, GameEvent.BLOCK_CHANGE, pos);
        } else if (precipitation == Biome.Precipitation.SNOW) {
            level.setBlockAndUpdate(pos, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState());
            level.gameEvent((Entity) null, GameEvent.BLOCK_CHANGE, pos);
        }
    }

    @Override // net.minecraft.world.level.block.AbstractCauldronBlock
    protected boolean canReceiveStalactiteDrip(final Fluid fluid) {
        return true;
    }

    @Override // net.minecraft.world.level.block.AbstractCauldronBlock
    protected void receiveStalactiteDrip(final BlockState state, final Level level, final BlockPos pos, final Fluid fluid) {
        if (fluid == Fluids.WATER) {
            BlockState newState = Blocks.WATER_CAULDRON.defaultBlockState();
            level.setBlockAndUpdate(pos, newState);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newState));
            level.levelEvent(LevelEvent.SOUND_DRIP_WATER_INTO_CAULDRON, pos, 0);
        } else if (fluid == Fluids.LAVA) {
            BlockState newState2 = Blocks.LAVA_CAULDRON.defaultBlockState();
            level.setBlockAndUpdate(pos, newState2);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newState2));
            level.levelEvent(LevelEvent.SOUND_DRIP_LAVA_INTO_CAULDRON, pos, 0);
        }
    }
}
