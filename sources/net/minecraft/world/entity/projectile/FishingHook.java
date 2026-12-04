package net.minecraft.world.entity.projectile;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collections;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/FishingHook.class */
public class FishingHook extends Projectile {
    private final RandomSource synchronizedRandom;
    private boolean biting;
    private int outOfWaterTime;
    private static final int MAX_OUT_OF_WATER_TIME = 10;
    private int life;
    private int nibble;
    private int timeUntilLured;
    private int timeUntilHooked;
    private float fishAngle;
    private boolean openWater;
    private static final float GRAVITY = 0.03f;
    private Entity hookedIn;
    private FishHookState currentState;
    private final int luck;
    private final int lureSpeed;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EntityDataAccessor<Integer> DATA_HOOKED_ENTITY = SynchedEntityData.defineId(FishingHook.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_BITING = SynchedEntityData.defineId(FishingHook.class, EntityDataSerializers.BOOLEAN);

    /* loaded from: client (1).jar:net/minecraft/world/entity/projectile/FishingHook$FishHookState.class */
    private enum FishHookState {
        FLYING,
        HOOKED_IN_ENTITY,
        BOBBING
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/projectile/FishingHook$OpenWaterType.class */
    public enum OpenWaterType {
        ABOVE_WATER,
        INSIDE_WATER,
        INVALID
    }

    private FishingHook(final EntityType<? extends FishingHook> type, final Level level, final int luck, final int lureSpeed) {
        super(type, level);
        this.synchronizedRandom = RandomSource.create(0L);
        this.openWater = true;
        this.currentState = FishHookState.FLYING;
        this.luck = Math.max(0, luck);
        this.lureSpeed = Math.max(0, lureSpeed);
    }

    public FishingHook(final EntityType<? extends FishingHook> type, final Level level) {
        this(type, level, 0, 0);
    }

    public FishingHook(final Player player, final Level level, final int luck, final int lureSpeed) {
        this(EntityTypes.FISHING_BOBBER, level, luck, lureSpeed);
        setOwner(player);
        float xRot1 = player.getXRot();
        float yRot1 = player.getYRot();
        float yCos = Mth.cos(((-yRot1) * 0.017453292f) - 3.1415927f);
        float ySin = Mth.sin(((-yRot1) * 0.017453292f) - 3.1415927f);
        float xCos = -Mth.cos((-xRot1) * 0.017453292f);
        float xSin = Mth.sin((-xRot1) * 0.017453292f);
        double x1 = player.getX() - (ySin * 0.3d);
        double y1 = player.getEyeY();
        double z1 = player.getZ() - (yCos * 0.3d);
        snapTo(x1, y1, z1, yRot1, xRot1);
        Vec3 newMovement = new Vec3(-ySin, Math.clamp(-(xSin / xCos), -5.0f, 5.0f), -yCos);
        double dist = newMovement.length();
        Vec3 newMovement2 = newMovement.multiply((0.6d / dist) + this.random.triangle(0.5d, 0.0103365d), (0.6d / dist) + this.random.triangle(0.5d, 0.0103365d), (0.6d / dist) + this.random.triangle(0.5d, 0.0103365d));
        setDeltaMovement(newMovement2);
        setYRot((float) (Mth.atan2(newMovement2.x, newMovement2.z) * 57.2957763671875d));
        setXRot((float) (Mth.atan2(newMovement2.y, newMovement2.horizontalDistance()) * 57.2957763671875d));
        this.yRotO = getYRot();
        this.xRotO = getXRot();
    }

    @Override // net.minecraft.world.entity.Entity
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_HOOKED_ENTITY, 0);
        entityData.define(DATA_BITING, false);
    }

    @Override // net.minecraft.world.entity.projectile.Projectile
    protected boolean shouldBounceOnWorldBorder() {
        return true;
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_HOOKED_ENTITY.equals(accessor)) {
            int id = ((Integer) getEntityData().get(DATA_HOOKED_ENTITY)).intValue();
            this.hookedIn = id > 0 ? level().getEntity(id - 1) : null;
        }
        if (DATA_BITING.equals(accessor)) {
            this.biting = ((Boolean) getEntityData().get(DATA_BITING)).booleanValue();
            if (this.biting) {
                setDeltaMovement(getDeltaMovement().x, (-0.4f) * Mth.nextFloat(this.synchronizedRandom, 0.6f, 1.0f), getDeltaMovement().z);
            }
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        return distance < 4096.0d;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        Player owner = getPlayerOwner();
        if (owner == null) {
            discard();
        } else if (!level().isClientSide() && shouldStopFishing(owner)) {
        } else {
            if (onGround()) {
                this.life++;
                if (this.life >= 1200) {
                    discard();
                    return;
                }
            } else {
                this.life = 0;
            }
            float liquidHeight = 0.0f;
            BlockPos blockPos = blockPosition();
            FluidState fluidState = level().getFluidState(blockPos);
            if (fluidState.is((TagKey) FluidTags.WATER)) {
                liquidHeight = fluidState.getHeight(level(), blockPos);
            }
            boolean isInWater = liquidHeight > 0.0f;
            if (this.currentState == FishHookState.FLYING) {
                if (this.hookedIn != null) {
                    setDeltaMovement(Vec3.ZERO);
                    this.currentState = FishHookState.HOOKED_IN_ENTITY;
                    return;
                } else if (isInWater) {
                    setDeltaMovement(getDeltaMovement().multiply(0.3d, 0.2d, 0.3d));
                    this.currentState = FishHookState.BOBBING;
                    return;
                } else {
                    checkCollision();
                }
            } else if (this.currentState == FishHookState.HOOKED_IN_ENTITY) {
                if (this.hookedIn != null) {
                    if (this.hookedIn.isRemoved() || !this.hookedIn.canInteractWithLevel() || this.hookedIn.level().dimension() != level().dimension()) {
                        setHookedEntity(null);
                        this.currentState = FishHookState.FLYING;
                        return;
                    }
                    setPos(this.hookedIn.getX(), this.hookedIn.getY(0.8d), this.hookedIn.getZ());
                    return;
                }
                return;
            } else if (this.currentState == FishHookState.BOBBING) {
                Vec3 movement = getDeltaMovement();
                double force = ((getY() + movement.y) - blockPos.getY()) - liquidHeight;
                if (Math.abs(force) < 0.01d) {
                    force += Math.signum(force) * 0.1d;
                }
                setDeltaMovement(movement.x * 0.9d, movement.y - ((force * this.random.nextFloat()) * 0.2d), movement.z * 0.9d);
                if (this.nibble > 0 || this.timeUntilHooked > 0) {
                    this.openWater = this.openWater && this.outOfWaterTime < 10 && calculateOpenWater(blockPos);
                } else {
                    this.openWater = true;
                }
                if (isInWater) {
                    this.outOfWaterTime = Math.max(0, this.outOfWaterTime - 1);
                    if (this.biting) {
                        setSynchronizedRandomSeed(this.synchronizedRandom);
                        addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (-0.1d) * this.synchronizedRandom.nextFloat() * this.synchronizedRandom.nextFloat(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                    }
                    if (!level().isClientSide()) {
                        catchingFish(blockPos);
                    }
                } else {
                    this.outOfWaterTime = Math.min(10, this.outOfWaterTime + 1);
                }
            }
            if (!fluidState.is((TagKey) FluidTags.WATER) && !onGround() && this.hookedIn == null) {
                addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -getDefaultGravity(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            }
            move(MoverType.SELF, getDeltaMovement());
            applyEffectsFromBlocks();
            updateRotation();
            if (this.currentState == FishHookState.FLYING && (onGround() || this.horizontalCollision)) {
                setDeltaMovement(Vec3.ZERO);
            }
            setDeltaMovement(getDeltaMovement().scale(0.92d));
            reapplyPosition();
        }
    }

    private boolean shouldStopFishing(final Player owner) {
        if (owner.canInteractWithLevel()) {
            ItemStack selectedItem = owner.getMainHandItem();
            ItemStack selectedItemOffHand = owner.getOffhandItem();
            boolean mainHandIsFishing = selectedItem.is((ItemStack) Items.FISHING_ROD);
            boolean offHandIsFishing = selectedItemOffHand.is((ItemStack) Items.FISHING_ROD);
            if ((mainHandIsFishing || offHandIsFishing) && distanceToSqr(owner) <= 1024.0d) {
                return false;
            }
        }
        discard();
        return true;
    }

    private void checkCollision() {
        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        hitTargetOrDeflectSelf(hitResult);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public boolean canHitEntity(final Entity entity) {
        return super.canHitEntity(entity) || (entity.isAlive() && (entity instanceof ItemEntity));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitEntity(final EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        if (!level().isClientSide()) {
            setHookedEntity(hitResult.getEntity());
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile
    public void onHitBlock(final BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        setDeltaMovement(getDeltaMovement().normalize().scale(hitResult.distanceTo(this)));
    }

    private void setHookedEntity(final Entity hookedIn) {
        this.hookedIn = hookedIn;
        getEntityData().set(DATA_HOOKED_ENTITY, Integer.valueOf(hookedIn == null ? 0 : hookedIn.getId() + 1));
    }

    private void catchingFish(final BlockPos blockPos) {
        ServerLevel serverLevel = (ServerLevel) level();
        int fishingSpeed = 1;
        BlockPos above = blockPos.above();
        if (this.random.nextFloat() < 0.25f && level().isRainingAt(above)) {
            fishingSpeed = 1 + 1;
        }
        if (this.random.nextFloat() < 0.5f && !level().canSeeSky(above)) {
            fishingSpeed--;
        }
        if (this.nibble > 0) {
            this.nibble--;
            if (this.nibble <= 0) {
                this.timeUntilLured = 0;
                this.timeUntilHooked = 0;
                getEntityData().set(DATA_BITING, false);
            }
        } else if (this.timeUntilHooked > 0) {
            this.timeUntilHooked -= fishingSpeed;
            if (this.timeUntilHooked > 0) {
                this.fishAngle += (float) this.random.triangle(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 9.188d);
                float angle = this.fishAngle * 0.017453292f;
                float angleSin = Mth.sin(angle);
                float angleCos = Mth.cos(angle);
                double fishX = getX() + (angleSin * this.timeUntilHooked * 0.1f);
                double fishY = Mth.floor(getY()) + 1.0f;
                double fishZ = getZ() + (angleCos * this.timeUntilHooked * 0.1f);
                FluidState splashFluidState = serverLevel.getFluidState(BlockPos.containing(fishX, fishY - 1.0d, fishZ));
                if (splashFluidState.is((FluidState) Fluids.WATER)) {
                    if (this.random.nextFloat() < 0.15f) {
                        serverLevel.sendParticles(ParticleTypes.BUBBLE, fishX, fishY - 0.10000000149011612d, fishZ, 1, angleSin, 0.1d, angleCos, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                    }
                    float particleXMovement = angleSin * 0.04f;
                    float particleZMovement = angleCos * 0.04f;
                    serverLevel.sendParticles(ParticleTypes.FISHING, fishX, fishY, fishZ, 0, particleZMovement, 0.01d, -particleXMovement, 1.0d);
                    serverLevel.sendParticles(ParticleTypes.FISHING, fishX, fishY, fishZ, 0, -particleZMovement, 0.01d, particleXMovement, 1.0d);
                    return;
                }
                return;
            }
            playSound(SoundEvents.FISHING_BOBBER_SPLASH, 0.25f, 1.0f + ((this.random.nextFloat() - this.random.nextFloat()) * 0.4f));
            double y = getY() + 0.5d;
            serverLevel.sendParticles(ParticleTypes.BUBBLE, getX(), y, getZ(), (int) (1.0f + (getBbWidth() * 20.0f)), getBbWidth(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, getBbWidth(), 0.20000000298023224d);
            serverLevel.sendParticles(ParticleTypes.FISHING, getX(), y, getZ(), (int) (1.0f + (getBbWidth() * 20.0f)), getBbWidth(), RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, getBbWidth(), 0.20000000298023224d);
            this.nibble = Mth.nextInt(this.random, 20, 40);
            getEntityData().set(DATA_BITING, true);
        } else if (this.timeUntilLured > 0) {
            this.timeUntilLured -= fishingSpeed;
            float teaseChance = 0.15f;
            if (this.timeUntilLured < 20) {
                teaseChance = 0.15f + ((20 - this.timeUntilLured) * 0.05f);
            } else if (this.timeUntilLured < 40) {
                teaseChance = 0.15f + ((40 - this.timeUntilLured) * 0.02f);
            } else if (this.timeUntilLured < 60) {
                teaseChance = 0.15f + ((60 - this.timeUntilLured) * 0.01f);
            }
            if (this.random.nextFloat() < teaseChance) {
                float angle2 = Mth.nextFloat(this.random, 0.0f, 360.0f) * 0.017453292f;
                float dist = Mth.nextFloat(this.random, 25.0f, 60.0f);
                double fishX2 = getX() + (Mth.sin(angle2) * dist * 0.1d);
                double fishY2 = Mth.floor(getY()) + 1.0f;
                double fishZ2 = getZ() + (Mth.cos(angle2) * dist * 0.1d);
                FluidState splashFluidState2 = serverLevel.getFluidState(BlockPos.containing(fishX2, fishY2 - 1.0d, fishZ2));
                if (splashFluidState2.is((FluidState) Fluids.WATER)) {
                    serverLevel.sendParticles(ParticleTypes.SPLASH, fishX2, fishY2, fishZ2, 2 + this.random.nextInt(2), 0.10000000149011612d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.10000000149011612d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
            }
            if (this.timeUntilLured <= 0) {
                this.fishAngle = Mth.nextFloat(this.random, 0.0f, 360.0f);
                this.timeUntilHooked = Mth.nextInt(this.random, 20, 80);
            }
        } else {
            this.timeUntilLured = Mth.nextInt(this.random, 100, 600);
            this.timeUntilLured -= this.lureSpeed;
        }
    }

    private boolean calculateOpenWater(final BlockPos blockPos) {
        OpenWaterType previousLayer = OpenWaterType.INVALID;
        for (int y = -1; y <= 2; y++) {
            OpenWaterType layer = getOpenWaterTypeForArea(blockPos.offset(-2, y, -2), blockPos.offset(2, y, 2));
            switch (layer.ordinal()) {
                case 0:
                    if (previousLayer != OpenWaterType.INVALID) {
                        break;
                    } else {
                        return false;
                    }
                case 1:
                    if (previousLayer != OpenWaterType.ABOVE_WATER) {
                        break;
                    } else {
                        return false;
                    }
                case 2:
                    return false;
            }
            previousLayer = layer;
        }
        return true;
    }

    private OpenWaterType getOpenWaterTypeForArea(final BlockPos from, final BlockPos to) {
        return (OpenWaterType) BlockPos.betweenClosedStream(from, to).map(this::getOpenWaterTypeForBlock).reduce(a, b -> {
            return a == b ? a : OpenWaterType.INVALID;
        }).orElse(OpenWaterType.INVALID);
    }

    private OpenWaterType getOpenWaterTypeForBlock(final BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        if (state.isAir() || state.is((BlockState) Blocks.LILY_PAD)) {
            return OpenWaterType.ABOVE_WATER;
        }
        FluidState fluidState = state.getFluidState();
        if (fluidState.is((TagKey) FluidTags.WATER) && fluidState.isSource() && state.getCollisionShape(level(), pos).isEmpty()) {
            return OpenWaterType.INSIDE_WATER;
        }
        return OpenWaterType.INVALID;
    }

    public boolean isOpenWaterFishing() {
        return this.openWater;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
    }

    public int retrieve(final ItemStack rod) {
        Player owner = getPlayerOwner();
        if (level().isClientSide() || owner == null || shouldStopFishing(owner)) {
            return 0;
        }
        int dmg = 0;
        if (this.hookedIn != null) {
            pullEntity(this.hookedIn);
            CriteriaTriggers.FISHING_ROD_HOOKED.trigger((ServerPlayer) owner, rod, this, Collections.emptyList());
            level().broadcastEntityEvent(this, (byte) 31);
            dmg = this.hookedIn instanceof ItemEntity ? 3 : 5;
        } else if (this.nibble > 0) {
            LootParams params = new LootParams.Builder((ServerLevel) level()).withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.TOOL, rod).withParameter(LootContextParams.THIS_ENTITY, this).withLuck(this.luck + owner.getLuck()).create(LootContextParamSets.FISHING);
            LootTable lootTable = level().getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
            ObjectArrayList<ItemStack> randomItems = lootTable.getRandomItems(params);
            CriteriaTriggers.FISHING_ROD_HOOKED.trigger((ServerPlayer) owner, rod, this, randomItems);
            for (ItemStack itemStack : randomItems) {
                ItemEntity entity = new ItemEntity(level(), getX(), getY(), getZ(), itemStack);
                double xa = owner.getX() - getX();
                double ya = owner.getY() - getY();
                double za = owner.getZ() - getZ();
                entity.setDeltaMovement(xa * 0.1d, (ya * 0.1d) + (Math.sqrt(Math.sqrt((xa * xa) + (ya * ya) + (za * za))) * 0.08d), za * 0.1d);
                level().addFreshEntity(entity);
                owner.level().addFreshEntity(new ExperienceOrb(owner.level(), owner.getX(), owner.getY() + 0.5d, owner.getZ() + 0.5d, this.random.nextInt(6) + 1));
                if (itemStack.is((TagKey) ItemTags.FISHES)) {
                    owner.awardStat(Stats.FISH_CAUGHT, 1);
                }
            }
            dmg = 1;
        }
        if (onGround()) {
            dmg = 2;
        }
        discard();
        return dmg;
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 31 && this.hookedIn != null) {
            pullEntity(this.hookedIn);
        }
        super.handleEntityEvent(id);
    }

    @Override // net.minecraft.world.entity.Entity
    protected double getDefaultGravity() {
        return 0.029999999329447746d;
    }

    protected void pullEntity(final Entity entity) {
        Entity owner = getOwner();
        if (owner == null || !entity.canSimulateMovement()) {
            return;
        }
        Vec3 delta = new Vec3(owner.getX() - getX(), owner.getY() - getY(), owner.getZ() - getZ()).scale(0.1d);
        entity.addDeltaMovement(delta);
    }

    @Override // net.minecraft.world.entity.Entity
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override // net.minecraft.world.entity.Entity
    public void remove(final Entity.RemovalReason reason) {
        updateOwnerInfo(null);
        super.remove(reason);
    }

    @Override // net.minecraft.world.entity.Entity
    public void onClientRemoval() {
        updateOwnerInfo(null);
    }

    @Override // net.minecraft.world.entity.projectile.Projectile
    public void setOwner(final Entity owner) {
        super.setOwner(owner);
        updateOwnerInfo(this);
    }

    private void updateOwnerInfo(final FishingHook hook) {
        Player owner = getPlayerOwner();
        if (owner != null) {
            owner.fishing = hook;
        }
    }

    public Player getPlayerOwner() {
        Entity owner = getOwner();
        if (owner instanceof Player) {
            Player player = (Player) owner;
            return player;
        }
        return null;
    }

    public Entity getHookedIn() {
        return this.hookedIn;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean canUsePortal(final boolean ignorePassenger) {
        return false;
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
        Entity owner = getOwner();
        return new ClientboundAddEntityPacket(this, serverEntity, owner == null ? getId() : owner.getId());
    }

    @Override // net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        if (getPlayerOwner() == null) {
            int ownerId = packet.getData();
            LOGGER.error("Failed to recreate fishing hook on client. {} (id: {}) is not a valid owner.", level().getEntity(ownerId), Integer.valueOf(ownerId));
            discard();
        }
    }
}
