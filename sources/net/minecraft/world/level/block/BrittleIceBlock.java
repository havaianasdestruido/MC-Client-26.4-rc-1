package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;

/* loaded from: client (1).jar:net/minecraft/world/level/block/BrittleIceBlock.class */
public class BrittleIceBlock extends CrackingIceBlock {
    private static final int TICK_DELAY = 24;

    public BrittleIceBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override // net.minecraft.world.level.block.Block
    public void stepOn(final Level level, final BlockPos pos, final BlockState onState, final Entity entity) {
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            if (shouldEntityIncreaseCracking(entity, pos, serverLevel) && !serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
                if (slightlyMelt(onState, serverLevel, pos)) {
                    propagateMelting(serverLevel, pos, serverLevel.getRandom());
                }
                serverLevel.scheduleTick(pos, this, getTickDelay(serverLevel.getRandom()));
            }
        }
    }

    protected boolean shouldEntityIncreaseCracking(final Entity entity, final BlockPos pos, final ServerLevel level) {
        if (!(entity instanceof LivingEntity) || entity.is((TagKey) EntityTypeTags.DOES_NOT_BREAK_BRITTLE_ICE)) {
            return false;
        }
        if (entity instanceof Player) {
            Player player = (Player) entity;
            return !level.getServer().isUnderSpawnProtection(level, pos, player);
        }
        return ((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue();
    }

    @Override // net.minecraft.world.level.block.CrackingIceBlock
    protected int getTickDelay(final RandomSource random) {
        return 24;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.IceBlock
    public void melt(final BlockState state, final Level level, final BlockPos pos) {
        level.destroyBlock(pos, false);
    }

    @Override // net.minecraft.world.level.block.CrackingIceBlock
    protected void playCrackingIceParticle(final BlockState state, final Level level, final BlockPos pos) {
        int age = ((Integer) state.getValue(AGE)).intValue();
        if (age == 0) {
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, getId(state));
        }
    }

    @Override // net.minecraft.world.level.block.CrackingIceBlock
    protected SoundEvent getCrackingIceSound() {
        return SoundEvents.BRITTLE_ICE_CRACK;
    }

    @Override // net.minecraft.world.level.block.IceBlock
    public BlockState meltsInto() {
        return Blocks.AIR.defaultBlockState();
    }
}
