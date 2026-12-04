package net.minecraft.world.level.block;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.Difficulty;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/level/block/EyeblossomBlock.class */
public class EyeblossomBlock extends FlowerBlock {
    private static final int EYEBLOSSOM_XZ_RANGE = 3;
    private static final int EYEBLOSSOM_Y_RANGE = 2;
    private final Type type;

    /* loaded from: client (1).jar:net/minecraft/world/level/block/EyeblossomBlock$Type.class */
    public enum Type {
        OPEN(true, MobEffects.BLINDNESS, 11.0f, SoundEvents.EYEBLOSSOM_OPEN_LONG, SoundEvents.EYEBLOSSOM_OPEN, Creaking.CREAKING_ORANGE),
        CLOSED(false, MobEffects.NAUSEA, 7.0f, SoundEvents.EYEBLOSSOM_CLOSE_LONG, SoundEvents.EYEBLOSSOM_CLOSE, Creaking.CREAKING_GRAY);
        
        private final boolean open;
        private final Holder<MobEffect> effect;
        private final float effectDuration;
        private final SoundEvent longSwitchSound;
        private final SoundEvent shortSwitchSound;
        private final int particleColor;

        Type(final boolean open, final Holder effect, final float duration, final SoundEvent longSwitchSound, final SoundEvent shortSwitchSound, final int particleColor) {
            this.open = open;
            this.effect = effect;
            this.effectDuration = duration;
            this.longSwitchSound = longSwitchSound;
            this.shortSwitchSound = shortSwitchSound;
            this.particleColor = particleColor;
        }

        public Block block() {
            return this.open ? Blocks.OPEN_EYEBLOSSOM : Blocks.CLOSED_EYEBLOSSOM;
        }

        public BlockState state() {
            return block().defaultBlockState();
        }

        public Type transform() {
            return fromBoolean(!this.open);
        }

        public boolean emitSounds() {
            return this.open;
        }

        public static Type fromBoolean(final boolean open) {
            return open ? OPEN : CLOSED;
        }

        public void spawnTransformParticle(final ServerLevel level, final BlockPos pos, final RandomSource random) {
            Vec3 start = Vec3.atCenterOf(pos);
            double lifetime = 0.5d + random.nextDouble();
            Vec3 velocity = new Vec3(random.nextDouble() - 0.5d, random.nextDouble() + 1.0d, random.nextDouble() - 0.5d);
            Vec3 target = start.add(velocity.scale(lifetime));
            TrailParticleOption particle = new TrailParticleOption(target, this.particleColor, (int) (20.0d * lifetime));
            level.sendParticles(particle, start.x, start.y, start.z, 1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }

        public SoundEvent longSwitchSound() {
            return this.longSwitchSound;
        }
    }

    public EyeblossomBlock(final Type type, final BlockBehaviour.Properties properties) {
        super(type.effect, type.effectDuration, properties);
        this.type = type;
    }

    public EyeblossomBlock(final boolean open, final BlockBehaviour.Properties properties) {
        super(Type.fromBoolean(open).effect, Type.fromBoolean(open).effectDuration, properties);
        this.type = Type.fromBoolean(open);
    }

    @Override // net.minecraft.world.level.block.Block
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (this.type.emitSounds() && random.nextInt(700) == 0) {
            BlockState below = level.getBlockState(pos.below());
            if (below.is((BlockState) Blocks.PALE_MOSS_BLOCK)) {
                level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.EYEBLOSSOM_IDLE, SoundSource.AMBIENT, 1.0f, 1.0f, false);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (tryChangingState(state, level, pos, random)) {
            level.playSound((Entity) null, pos, this.type.transform().longSwitchSound, SoundSource.BLOCKS);
        }
        super.randomTick(state, level, pos, random);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (tryChangingState(state, level, pos, random)) {
            level.playSound((Entity) null, pos, this.type.transform().shortSwitchSound, SoundSource.BLOCKS);
        }
        super.tick(state, level, pos, random);
    }

    private boolean tryChangingState(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        boolean shouldBeOpen = ((TriState) level.environmentAttributes().getValue(EnvironmentAttributes.EYEBLOSSOM_OPEN, pos)).toBoolean(this.type.open);
        if (shouldBeOpen == this.type.open) {
            return false;
        }
        Type newType = this.type.transform();
        level.setBlockAndUpdate(pos, newType.state());
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
        newType.spawnTransformParticle(level, pos, random);
        BlockPos minPos = pos.offset(-3, -2, -3);
        BlockPos maxPos = pos.offset(3, 2, 3);
        level.findBlocksIn(minPos, maxPos).filterState(nearbyState -> {
            return nearbyState == state;
        }).forEach(nearbyPos, blockState -> {
            double distance = Math.sqrt(pos.distSqr(nearbyPos));
            int delay = random.nextIntBetweenInclusive((int) (distance * 5.0d), (int) (distance * 10.0d));
            level.scheduleTick(nearbyPos, state.getBlock(), delay);
        });
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.level.block.state.BlockBehaviour
    public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
        if (!level.isClientSide() && level.getDifficulty() != Difficulty.PEACEFUL && (entity instanceof Bee)) {
            Bee bee = (Bee) entity;
            if (Bee.attractsBees(state) && !bee.hasEffect(MobEffects.POISON)) {
                bee.addEffect(getBeeInteractionEffect());
            }
        }
    }

    @Override // net.minecraft.world.level.block.FlowerBlock
    public MobEffectInstance getBeeInteractionEffect() {
        return new MobEffectInstance(MobEffects.POISON, 25);
    }
}
