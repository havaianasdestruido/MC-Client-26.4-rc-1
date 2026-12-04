package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.AmbientIceBlockSoundsPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/* loaded from: client (1).jar:net/minecraft/world/level/block/IceBlock.class */
public class IceBlock extends HalfTransparentBlock {
    public IceBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    public BlockState meltsInto() {
        return Blocks.WATER.defaultBlockState();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.HalfTransparentBlock, net.minecraft.world.level.block.state.BlockBehaviour
    public boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
        if (neighborState.is((TagKey) BlockTags.FACE_OCCLUDING_ICE_BLOCKS)) {
            return true;
        }
        return super.skipRendering(state, neighborState, direction);
    }

    @Override // net.minecraft.world.level.block.Block
    public void playerDestroy(final ServerLevel level, final ServerPlayer player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack destroyedWith) {
        super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);
        if (!EnchantmentHelper.hasTag(destroyedWith, EnchantmentTags.PREVENTS_ICE_MELTING)) {
            if (((Boolean) level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)).booleanValue()) {
                level.removeBlock(pos, false);
                return;
            }
            BlockState belowState = level.getBlockState(pos.below());
            if (belowState.is((TagKey) BlockTags.ICE_MELTS_WHEN_DESTROYED_ABOVE) || belowState.liquid()) {
                level.setBlockAndUpdate(pos, meltsInto());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.getBrightness(LightLayer.BLOCK, pos) > 11 - state.getLightDampening()) {
            melt(state, level, pos);
        }
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        AmbientIceBlockSoundsPlayer.playAmbientIceSounds(level, pos, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void melt(final BlockState state, final Level level, final BlockPos pos) {
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
        if (((Boolean) level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)).booleanValue()) {
            level.removeBlock(pos, false);
            return;
        }
        level.setBlockAndUpdate(pos, meltsInto());
        level.neighborChanged(pos, meltsInto().getBlock(), null);
    }
}
