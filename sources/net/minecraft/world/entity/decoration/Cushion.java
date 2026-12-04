package net.minecraft.world.entity.decoration;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Continuation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/* loaded from: client (1).jar:net/minecraft/world/entity/decoration/Cushion.class */
public class Cushion extends BlockAttachedEntity {
    private static final int LIGHTNING_DROP_INVULNERABLE_TICKS = 20;
    private static final DyeColor DEFAULT_COLOR = DyeColor.WHITE;
    private static final EntityDataAccessor<DyeColor> DATA_COLOR = SynchedEntityData.defineId(Cushion.class, EntityDataSerializers.DYE_COLOR);

    public Cushion(final EntityType<Cushion> type, final Level level) {
        super(type, level);
    }

    public DyeColor getColor() {
        return (DyeColor) this.entityData.get(DATA_COLOR);
    }

    public void setColor(final DyeColor color) {
        this.entityData.set(DATA_COLOR, color);
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    public void dropItem(final ServerLevel level, final Entity causedBy) {
        playSound(SoundEvents.CUSHION_BREAK);
        showBreakingParticles();
        if (!((Boolean) level.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
            return;
        }
        if (causedBy instanceof Player) {
            Player player = (Player) causedBy;
            if (player.hasInfiniteMaterials()) {
                return;
            }
        }
        ItemEntity itemEntity = spawnAtLocation(level, getCushionItemStackWithData());
        if (itemEntity != null && (causedBy instanceof LightningBolt)) {
            itemEntity.setInvulnerableTime(20);
        }
    }

    private static boolean isBreakingDeniedFor(final DamageSource source) {
        Entity entity = source.getEntity();
        if (entity instanceof Player) {
            Player player = (Player) entity;
            if (!player.mayBuild()) {
                return true;
            }
        }
        return false;
    }

    private boolean isBreakingDeniedAtPosFor(final ServerLevel level, final DamageSource source) {
        Entity entity = source.getEntity();
        if (entity instanceof Player) {
            Player player = (Player) entity;
            if (!level.mayInteract(player, this.pos)) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isBreakingDeniedFor(source) || isBreakingDeniedAtPosFor(level, source)) {
            return false;
        }
        return super.hurtServer(level, source, damage);
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public boolean hurtClient(final DamageSource source) {
        if (isBreakingDeniedFor(source)) {
            return false;
        }
        return super.hurtClient(source);
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        if (!player.isSecondaryUseActive() && !isVehicle()) {
            if (!level().isClientSide() && player.startRiding(this)) {
                playSound(SoundEvents.CUSHION_SIT);
                return InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void removePassenger(final Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide() && getRemovalReason() == null) {
            playSound(SoundEvents.CUSHION_GET_UP);
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.CUSHION.pick(getColor()));
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    protected void tickAtCheckInterval() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            BlockPos blockPos = blockPosition();
            FluidState fluidState = level2.getBlockState(blockPos).getFluidState();
            if (collidedWithFluid(fluidState, blockPos, position(), position())) {
                fluidState.entityInside(level2, blockPos, this, this.insideEffectCollector);
                this.insideEffectCollector.applyAndClear(this);
            }
            destroyIfInFire(level2);
        }
    }

    public void destroyIfInFire(final ServerLevel level) {
        if (isRemoved()) {
            return;
        }
        level.findBlocksIn(getBoundingBox().nextDeflated()).filterState(state -> {
            return state.is((TagKey) BlockTags.FIRE);
        }).forEachUntil(blockPos, blockState -> {
            hurtServer(level, damageSources().inFire(), 1.0f);
            return Continuation.ABORT;
        });
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
        if (!isRemoved()) {
            kill(level, damageSources().lightningBolt());
            dropItem(level, lightningBolt);
        }
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void setPos(final double x, final double y, final double z) {
        setPosRaw(x, y, z);
        super.setPos(x, y, z);
    }

    private void showBreakingParticles() {
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            level2.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WOOL.pick(getColor()).defaultBlockState()), getX(), getY(0.6666666666666666d), getZ(), 10, getBbWidth() / 4.0f, getBbHeight() / 4.0f, getBbWidth() / 4.0f, 0.05d);
        }
    }

    public static boolean canBePlacedAt(final Level level, final AABB boundingBox) {
        return wouldSurviveAt(level, boundingBox) && !isAnchorBuried(level, boundingBox);
    }

    public static boolean wouldSurviveAt(final Level level, final AABB boundingBox) {
        return hasAnchorBelow(level, boundingBox) && !isCoveredBySuffocatingBlocks(level, boundingBox);
    }

    private static boolean hasAnchorBelow(final Level level, final AABB boundingBox) {
        AABB anchorBox = new AABB(boundingBox.minX, boundingBox.minY - 0.015625d, boundingBox.minZ, Math.nextDown(boundingBox.maxX), boundingBox.minY, Math.nextDown(boundingBox.maxZ));
        return level.findBlocksIn(anchorBox.expandTowards(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.125d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)).forEachUntil(blockPos, blockState -> {
            VoxelShape shape = blockState.getShape(level, blockPos);
            if (!shape.isEmpty() && shape.bounds().move(blockPos).intersects(anchorBox)) {
                return Continuation.ABORT;
            }
            return Continuation.CONTINUE;
        });
    }

    private static boolean isAnchorBuried(final Level level, final AABB boundingBox) {
        AABB restingSlice = new AABB(boundingBox.minX, boundingBox.minY, boundingBox.minZ, boundingBox.maxX, boundingBox.minY + 0.015625d, boundingBox.maxZ).nextDeflated();
        VoxelShape exposedSurface = Shapes.create(restingSlice);
        for (VoxelShape collider : level.getBlockCollisions(null, restingSlice)) {
            exposedSurface = Shapes.join(exposedSurface, collider, BooleanOp.ONLY_FIRST);
            if (exposedSurface.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCoveredBySuffocatingBlocks(final Level level, final AABB boundingBox) {
        for (BlockPos blockPos : BlockPos.betweenClosed(boundingBox.nextDeflated())) {
            if (!level.getBlockState(blockPos).isSuffocating(level, blockPos)) {
                return false;
            }
        }
        return true;
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    public boolean survives() {
        return wouldSurviveAt(level(), getBoundingBox());
    }

    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity
    protected void recalculateBoundingBox() {
        setBoundingBox(makeBoundingBox());
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_COLOR, DEFAULT_COLOR);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("color", DyeColor.CODEC, getColor());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.decoration.BlockAttachedEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setColor((DyeColor) input.read("color", DyeColor.CODEC).orElse(DEFAULT_COLOR));
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.CUSHION_COLOR) {
            return (T) castComponentValue(type, getColor());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.CUSHION_COLOR);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.CUSHION_COLOR) {
            setColor((DyeColor) castComponentValue(DataComponents.CUSHION_COLOR, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    private ItemStack getCushionItemStackWithData() {
        ItemStack itemStack = new ItemStack(Items.CUSHION.pick(getColor()));
        itemStack.set(DataComponents.CUSTOM_NAME, getCustomName());
        return itemStack;
    }
}
