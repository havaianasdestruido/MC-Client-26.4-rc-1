package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/AbstractCandleBlock.class */
public abstract class AbstractCandleBlock extends Block {
    public static final int LIGHT_PER_CANDLE = 3;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    protected abstract Iterable<Vec3> getParticleOffsets(final BlockState state);

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractCandleBlock(final BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static boolean isLit(final BlockState state) {
        return ((Boolean) state.getValueOrElse(LIT, false)).booleanValue() && (state.is((TagKey) BlockTags.CANDLES) || state.is((TagKey) BlockTags.CANDLE_CAKES));
    }

    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult blockHit, final Projectile projectile) {
        if (!level.isClientSide() && projectile.isOnFire() && canBeLit(state)) {
            setLit(level, state, blockHit.getBlockPos(), true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean canBeLit(final BlockState state) {
        return !((Boolean) state.getValue(LIT)).booleanValue();
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (!((Boolean) state.getValue(LIT)).booleanValue()) {
            return;
        }
        getParticleOffsets(state).forEach(particlePos -> {
            addParticlesAndSound(level, particlePos.add(pos.getX(), pos.getY(), pos.getZ()), random);
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void addParticlesAndSound(final Level level, final Vec3 pos, final RandomSource random) {
        float chance = random.nextFloat();
        if (chance < 0.3f) {
            level.addParticle(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            if (chance < 0.17f) {
                level.playLocalSound(pos.x + 0.5d, pos.y + 0.5d, pos.z + 0.5d, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS, 1.0f + random.nextFloat(), (random.nextFloat() * 0.7f) + 0.3f, false);
            }
        }
        level.addParticle(ParticleTypes.SMALL_FLAME, pos.x, pos.y, pos.z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    public static void extinguish(final Player player, final BlockState state, final LevelAccessor level, final BlockPos pos) {
        setLit(level, state, pos, false);
        if (state.getBlock() instanceof AbstractCandleBlock) {
            ((AbstractCandleBlock) state.getBlock()).getParticleOffsets(state).forEach(particlePos -> {
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + particlePos.x(), pos.getY() + particlePos.y(), pos.getZ() + particlePos.z(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.10000000149011612d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            });
        }
        level.playSound((Entity) null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 1.0f);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
    }

    private static void setLit(final LevelAccessor level, final BlockState state, final BlockPos pos, final boolean lit) {
        level.setBlock(pos, state.setValue(LIT, Boolean.valueOf(lit)), 11);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> onHit) {
        if (explosion.canTriggerBlocks() && ((Boolean) state.getValue(LIT)).booleanValue()) {
            extinguish(null, state, level, pos);
        }
        super.onExplosionHit(state, level, pos, explosion, onHit);
    }
}
