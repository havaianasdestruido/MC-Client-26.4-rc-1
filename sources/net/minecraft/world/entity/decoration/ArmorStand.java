package net.minecraft.world.entity.decoration;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Rotations;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/decoration/ArmorStand.class */
public class ArmorStand extends LivingEntity {
    public static final int WOBBLE_TIME = 5;
    private static final boolean ENABLE_ARMS = true;
    private static final double FEET_OFFSET = 0.1d;
    private static final double CHEST_OFFSET = 0.9d;
    private static final double LEGS_OFFSET = 0.4d;
    private static final double HEAD_OFFSET = 1.6d;
    public static final int DISABLE_TAKING_OFFSET = 8;
    public static final int DISABLE_PUTTING_OFFSET = 16;
    public static final int CLIENT_FLAG_SMALL = 1;
    public static final int CLIENT_FLAG_SHOW_ARMS = 4;
    public static final int CLIENT_FLAG_NO_BASEPLATE = 8;
    public static final int CLIENT_FLAG_MARKER = 16;
    private static final boolean DEFAULT_INVISIBLE = false;
    private static final int DEFAULT_DISABLED_SLOTS = 0;
    private static final boolean DEFAULT_SMALL = false;
    private static final boolean DEFAULT_SHOW_ARMS = false;
    private static final boolean DEFAULT_NO_BASE_PLATE = false;
    private static final boolean DEFAULT_MARKER = false;
    private boolean invisible;
    public long lastHit;
    private int disabledSlots;
    public static final Rotations DEFAULT_HEAD_POSE = new Rotations(0.0f, 0.0f, 0.0f);
    public static final Rotations DEFAULT_BODY_POSE = new Rotations(0.0f, 0.0f, 0.0f);
    public static final Rotations DEFAULT_LEFT_ARM_POSE = new Rotations(-10.0f, 0.0f, -10.0f);
    public static final Rotations DEFAULT_RIGHT_ARM_POSE = new Rotations(-15.0f, 0.0f, 10.0f);
    public static final Rotations DEFAULT_LEFT_LEG_POSE = new Rotations(-1.0f, 0.0f, -1.0f);
    public static final Rotations DEFAULT_RIGHT_LEG_POSE = new Rotations(1.0f, 0.0f, 1.0f);
    private static final EntityDimensions MARKER_DIMENSIONS = EntityDimensions.fixed(0.0f, 0.0f);
    private static final EntityDimensions BABY_DIMENSIONS = EntityTypes.ARMOR_STAND.getDimensions().scale(0.5f).withEyeHeight(0.9875f);
    public static final EntityDataAccessor<Byte> DATA_CLIENT_FLAGS = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.BYTE);
    public static final EntityDataAccessor<Rotations> DATA_HEAD_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
    public static final EntityDataAccessor<Rotations> DATA_BODY_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
    public static final EntityDataAccessor<Rotations> DATA_LEFT_ARM_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
    public static final EntityDataAccessor<Rotations> DATA_RIGHT_ARM_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
    public static final EntityDataAccessor<Rotations> DATA_LEFT_LEG_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
    public static final EntityDataAccessor<Rotations> DATA_RIGHT_LEG_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
    private static final Predicate<Entity> RIDABLE_MINECARTS = entity -> {
        if (entity instanceof AbstractMinecart) {
            AbstractMinecart minecart = (AbstractMinecart) entity;
            if (minecart.isRideable()) {
                return true;
            }
        }
        return false;
    };

    public ArmorStand(final EntityType<? extends ArmorStand> type, final Level level) {
        super(type, level);
        this.invisible = false;
        this.disabledSlots = 0;
    }

    public ArmorStand(final Level level, final double x, final double y, final double z) {
        this(EntityTypes.ARMOR_STAND, level);
        setPos(x, y, z);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createLivingAttributes().add(Attributes.STEP_HEIGHT, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
    }

    @Override // net.minecraft.world.entity.Entity
    public void refreshDimensions() {
        double oldX = getX();
        double oldY = getY();
        double oldZ = getZ();
        super.refreshDimensions();
        setPos(oldX, oldY, oldZ);
    }

    private boolean hasPhysics() {
        return (isMarker() || isNoGravity()) ? false : true;
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && hasPhysics();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_CLIENT_FLAGS, (byte) 0);
        entityData.define(DATA_HEAD_POSE, DEFAULT_HEAD_POSE);
        entityData.define(DATA_BODY_POSE, DEFAULT_BODY_POSE);
        entityData.define(DATA_LEFT_ARM_POSE, DEFAULT_LEFT_ARM_POSE);
        entityData.define(DATA_RIGHT_ARM_POSE, DEFAULT_RIGHT_ARM_POSE);
        entityData.define(DATA_LEFT_LEG_POSE, DEFAULT_LEFT_LEG_POSE);
        entityData.define(DATA_RIGHT_LEG_POSE, DEFAULT_RIGHT_LEG_POSE);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canUseSlot(final EquipmentSlot slot) {
        return (slot == EquipmentSlot.BODY || slot == EquipmentSlot.SADDLE || isDisabled(slot)) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Invisible", isInvisible());
        output.putBoolean("Small", isSmall());
        output.putBoolean("ShowArms", showArms());
        output.putInt("DisabledSlots", this.disabledSlots);
        output.putBoolean("NoBasePlate", !showBasePlate());
        if (isMarker()) {
            output.putBoolean("Marker", isMarker());
        }
        output.store("Pose", ArmorStandPose.CODEC, getArmorStandPose());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setInvisible(input.getBooleanOr("Invisible", false));
        setSmall(input.getBooleanOr("Small", false));
        setShowArms(input.getBooleanOr("ShowArms", false));
        this.disabledSlots = input.getIntOr("DisabledSlots", 0);
        setNoBasePlate(input.getBooleanOr("NoBasePlate", false));
        setMarker(input.getBooleanOr("Marker", false));
        this.noPhysics = !hasPhysics();
        input.read("Pose", ArmorStandPose.CODEC).ifPresent(this::setArmorStandPose);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isPushable() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void doPush(final Entity entity) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void pushEntities() {
        List<Entity> entities = level().getEntities(this, getBoundingBox(), RIDABLE_MINECARTS);
        for (Entity entity : entities) {
            if (distanceToSqr(entity) <= 0.2d) {
                entity.push(this);
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public InteractionResult interact(final Player player, final InteractionHand hand, final Vec3 location) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (isMarker() || itemStack.is((ItemStack) Items.NAME_TAG)) {
            return super.interact(player, hand, location);
        }
        if (player.isSpectator()) {
            return InteractionResult.SUCCESS;
        }
        if (player.level().isClientSide()) {
            return InteractionResult.SUCCESS_SERVER;
        }
        EquipmentSlot itemInHandSlot = getEquipmentSlotForItem(itemStack);
        if (itemStack.isEmpty()) {
            EquipmentSlot clickedSlot = getClickedSlot(location);
            EquipmentSlot targetSlot = isDisabled(clickedSlot) ? itemInHandSlot : clickedSlot;
            if (hasItemInSlot(targetSlot) && swapItem(player, targetSlot, itemStack, hand)) {
                return InteractionResult.SUCCESS_SERVER;
            }
        } else if (isDisabled(itemInHandSlot)) {
            return InteractionResult.FAIL;
        } else {
            if (itemInHandSlot.getType() == EquipmentSlot.Type.HAND && !showArms()) {
                return InteractionResult.FAIL;
            }
            if (swapItem(player, itemInHandSlot, itemStack, hand)) {
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        return super.interact(player, hand, location);
    }

    private EquipmentSlot getClickedSlot(final Vec3 location) {
        EquipmentSlot slotClicked = EquipmentSlot.MAINHAND;
        boolean small = isSmall();
        double clickYPosition = location.y / (getScale() * getAgeScale());
        EquipmentSlot feet = EquipmentSlot.FEET;
        if (clickYPosition >= 0.1d) {
            if (clickYPosition < 0.1d + (small ? 0.8d : 0.45d) && hasItemInSlot(feet)) {
                slotClicked = EquipmentSlot.FEET;
                return slotClicked;
            }
        }
        if (clickYPosition >= CHEST_OFFSET + (small ? 0.3d : RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE)) {
            if (clickYPosition < CHEST_OFFSET + (small ? 1.0d : 0.7d) && hasItemInSlot(EquipmentSlot.CHEST)) {
                slotClicked = EquipmentSlot.CHEST;
                return slotClicked;
            }
        }
        if (clickYPosition >= LEGS_OFFSET) {
            if (clickYPosition < LEGS_OFFSET + (small ? 1.0d : 0.8d) && hasItemInSlot(EquipmentSlot.LEGS)) {
                slotClicked = EquipmentSlot.LEGS;
                return slotClicked;
            }
        }
        if (clickYPosition >= HEAD_OFFSET && hasItemInSlot(EquipmentSlot.HEAD)) {
            slotClicked = EquipmentSlot.HEAD;
        } else if (!hasItemInSlot(EquipmentSlot.MAINHAND) && hasItemInSlot(EquipmentSlot.OFFHAND)) {
            slotClicked = EquipmentSlot.OFFHAND;
        }
        return slotClicked;
    }

    private boolean isDisabled(final EquipmentSlot slot) {
        return (this.disabledSlots & (1 << slot.getFilterBit(0))) != 0 || (slot.getType() == EquipmentSlot.Type.HAND && !showArms());
    }

    private boolean swapItem(final Player player, final EquipmentSlot slot, final ItemStack playerItemStack, final InteractionHand hand) {
        ItemStack itemStack = getItemBySlot(slot);
        if (!itemStack.isEmpty() && (this.disabledSlots & (1 << slot.getFilterBit(8))) != 0) {
            return false;
        }
        if (itemStack.isEmpty() && (this.disabledSlots & (1 << slot.getFilterBit(16))) != 0) {
            return false;
        }
        if (player.hasInfiniteMaterials() && itemStack.isEmpty() && !playerItemStack.isEmpty()) {
            setItemSlot(slot, playerItemStack.copyWithCount(1));
            return true;
        } else if (!playerItemStack.isEmpty() && playerItemStack.getCount() > 1) {
            if (!itemStack.isEmpty()) {
                return false;
            }
            setItemSlot(slot, playerItemStack.split(1));
            return true;
        } else {
            setItemSlot(slot, playerItemStack);
            player.setItemInHand(hand, itemStack);
            return true;
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        if (isRemoved()) {
            return false;
        }
        if (!((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() && (source.getEntity() instanceof Mob)) {
            return false;
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            kill(level, source);
            return false;
        } else if (isInvulnerableTo(level, source) || this.invisible || isMarker()) {
            return false;
        } else {
            if (source.is(DamageTypeTags.IS_EXPLOSION)) {
                brokenByAnything(level, source);
                kill(level, source);
                return false;
            } else if (source.is(DamageTypeTags.IGNITES_ARMOR_STANDS)) {
                if (isOnFire()) {
                    causeDamage(level, source, 0.15f);
                    return false;
                }
                igniteForSeconds(5.0f);
                return false;
            } else if (source.is(DamageTypeTags.BURNS_ARMOR_STANDS) && getHealth() > 0.5f) {
                causeDamage(level, source, 4.0f);
                return false;
            } else {
                boolean allowIncrementalBreaking = source.is(DamageTypeTags.CAN_BREAK_ARMOR_STAND);
                boolean shouldKill = source.is(DamageTypeTags.ALWAYS_KILLS_ARMOR_STANDS);
                if (!allowIncrementalBreaking && !shouldKill) {
                    return false;
                }
                Entity entity = source.getEntity();
                if (entity instanceof Player) {
                    Player player = (Player) entity;
                    if (!player.getAbilities().mayBuild) {
                        return false;
                    }
                }
                if (source.isCreativePlayer()) {
                    playBrokenSound();
                    showBreakingParticles();
                    kill(level, source);
                    return true;
                }
                long time = level.getGameTime();
                if (time - this.lastHit <= 5 || shouldKill) {
                    brokenByPlayer(level, source);
                    showBreakingParticles();
                    kill(level, source);
                    return true;
                }
                level.broadcastEntityEvent(this, (byte) 32);
                gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
                this.lastHit = time;
                return true;
            }
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        if (id == 32) {
            if (level().isClientSide()) {
                level().playLocalSound(getX(), getY(), getZ(), SoundEvents.ARMOR_STAND_HIT, getSoundSource(), 0.3f, 1.0f, false);
                this.lastHit = level().getGameTime();
                return;
            }
            return;
        }
        super.handleEntityEvent(id);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double size = getBoundingBox().getSize() * 4.0d;
        if (Double.isNaN(size) || size == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            size = 4.0d;
        }
        double size2 = size * 64.0d;
        return distance < size2 * size2;
    }

    private void showBreakingParticles() {
        if (level() instanceof ServerLevel) {
            ((ServerLevel) level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_PLANKS.defaultBlockState()), getX(), getY(0.6666666666666666d), getZ(), 10, getBbWidth() / 4.0f, getBbHeight() / 4.0f, getBbWidth() / 4.0f, 0.05d);
        }
    }

    private void causeDamage(final ServerLevel level, final DamageSource source, final float dmg) {
        float health = getHealth() - dmg;
        if (health <= 0.5f) {
            brokenByAnything(level, source);
            kill(level, source);
            return;
        }
        setHealth(health);
        gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
    }

    private void brokenByPlayer(final ServerLevel level, final DamageSource source) {
        ItemStack result = new ItemStack(Items.ARMOR_STAND);
        result.set(DataComponents.CUSTOM_NAME, getCustomName());
        Block.popResource(level(), blockPosition(), result);
        brokenByAnything(level, source);
    }

    private void brokenByAnything(final ServerLevel level, final DamageSource source) {
        playBrokenSound();
        dropAllDeathLoot(level, source);
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack itemStack = this.equipment.set(slot, ItemStack.EMPTY);
            if (!itemStack.isEmpty() && !EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                Block.popResource(level(), blockPosition().above(), itemStack);
            }
        }
    }

    private void playBrokenSound() {
        level().playSound((Entity) null, getX(), getY(), getZ(), SoundEvents.ARMOR_STAND_BREAK, getSoundSource());
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void tickHeadTurn(final float yBodyRotT) {
        this.yBodyRotO = this.yRotO;
        this.yBodyRot = getYRot();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void travel(final Vec3 input) {
        if (!hasPhysics()) {
            return;
        }
        super.travel(input);
    }

    private void snapToYRot(final float yRot) {
        this.yBodyRot = yRot;
        this.yBodyRotO = yRot;
        this.yHeadRot = yRot;
        this.yHeadRotO = yRot;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void setYBodyRot(final float yBodyRot) {
        snapToYRot(yBodyRot);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void setYHeadRot(final float yHeadRot) {
        snapToYRot(yHeadRot);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        snapToYRot(getYRot());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void updateInvisibilityStatus() {
        setInvisible(this.invisible);
    }

    @Override // net.minecraft.world.entity.Entity
    public void setInvisible(final boolean invisible) {
        this.invisible = invisible;
        super.setInvisible(invisible);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isBaby() {
        return isSmall();
    }

    protected void kill(final ServerLevel level, final DamageSource source) {
        setLastDamageSource(source);
        kill(level);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void kill(final ServerLevel level) {
        remove(Entity.RemovalReason.KILLED);
        gameEvent(GameEvent.ENTITY_DIE);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean ignoreExplosion(final Explosion explosion) {
        if (explosion.shouldAffectBlocklikeEntities()) {
            return isInvisible();
        }
        return true;
    }

    @Override // net.minecraft.world.entity.Entity
    public PushReaction getPistonPushReaction() {
        if (isMarker()) {
            return PushReaction.IGNORE_ENTITY;
        }
        return super.getPistonPushReaction();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isIgnoringBlockTriggers() {
        return isMarker();
    }

    private void setSmall(final boolean value) {
        this.entityData.set(DATA_CLIENT_FLAGS, Byte.valueOf(setBit(((Byte) this.entityData.get(DATA_CLIENT_FLAGS)).byteValue(), 1, value)));
    }

    public boolean isSmall() {
        return (((Byte) this.entityData.get(DATA_CLIENT_FLAGS)).byteValue() & 1) != 0;
    }

    public void setShowArms(final boolean value) {
        this.entityData.set(DATA_CLIENT_FLAGS, Byte.valueOf(setBit(((Byte) this.entityData.get(DATA_CLIENT_FLAGS)).byteValue(), 4, value)));
    }

    public boolean showArms() {
        return (((Byte) this.entityData.get(DATA_CLIENT_FLAGS)).byteValue() & 4) != 0;
    }

    public void setNoBasePlate(final boolean value) {
        this.entityData.set(DATA_CLIENT_FLAGS, Byte.valueOf(setBit(((Byte) this.entityData.get(DATA_CLIENT_FLAGS)).byteValue(), 8, value)));
    }

    public boolean showBasePlate() {
        return (((Byte) this.entityData.get(DATA_CLIENT_FLAGS)).byteValue() & 8) == 0;
    }

    private void setMarker(final boolean value) {
        this.entityData.set(DATA_CLIENT_FLAGS, Byte.valueOf(setBit(((Byte) this.entityData.get(DATA_CLIENT_FLAGS)).byteValue(), 16, value)));
    }

    public boolean isMarker() {
        return (((Byte) this.entityData.get(DATA_CLIENT_FLAGS)).byteValue() & 16) != 0;
    }

    private byte setBit(byte data, final int bit, final boolean value) {
        byte data2;
        if (value) {
            data2 = (byte) (data | bit);
        } else {
            data2 = (byte) (data & (bit ^ (-1)));
        }
        return data2;
    }

    public void setHeadPose(final Rotations headPose) {
        this.entityData.set(DATA_HEAD_POSE, headPose);
    }

    public void setBodyPose(final Rotations bodyPose) {
        this.entityData.set(DATA_BODY_POSE, bodyPose);
    }

    public void setLeftArmPose(final Rotations leftArmPose) {
        this.entityData.set(DATA_LEFT_ARM_POSE, leftArmPose);
    }

    public void setRightArmPose(final Rotations rightArmPose) {
        this.entityData.set(DATA_RIGHT_ARM_POSE, rightArmPose);
    }

    public void setLeftLegPose(final Rotations leftLegPose) {
        this.entityData.set(DATA_LEFT_LEG_POSE, leftLegPose);
    }

    public void setRightLegPose(final Rotations rightLegPose) {
        this.entityData.set(DATA_RIGHT_LEG_POSE, rightLegPose);
    }

    public Rotations getHeadPose() {
        return (Rotations) this.entityData.get(DATA_HEAD_POSE);
    }

    public Rotations getBodyPose() {
        return (Rotations) this.entityData.get(DATA_BODY_POSE);
    }

    public Rotations getLeftArmPose() {
        return (Rotations) this.entityData.get(DATA_LEFT_ARM_POSE);
    }

    public Rotations getRightArmPose() {
        return (Rotations) this.entityData.get(DATA_RIGHT_ARM_POSE);
    }

    public Rotations getLeftLegPose() {
        return (Rotations) this.entityData.get(DATA_LEFT_LEG_POSE);
    }

    public Rotations getRightLegPose() {
        return (Rotations) this.entityData.get(DATA_RIGHT_LEG_POSE);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return super.isPickable() && !isMarker();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean skipAttackInteraction(final Entity source) {
        if (source instanceof Player) {
            Player playerSource = (Player) source;
            if (!level().mayInteract(playerSource, blockPosition())) {
                return true;
            }
        }
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public LivingEntity.Fallsounds getFallSounds() {
        return new LivingEntity.Fallsounds(SoundEvents.ARMOR_STAND_FALL, SoundEvents.ARMOR_STAND_FALL);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.ARMOR_STAND_HIT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.ARMOR_STAND_BREAK;
    }

    @Override // net.minecraft.world.entity.Entity
    public void thunderHit(final ServerLevel level, final LightningBolt lightningBolt) {
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isAffectedByPotions() {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_CLIENT_FLAGS.equals(accessor)) {
            refreshDimensions();
            this.blocksBuilding = !isMarker();
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean attackable() {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return getDimensionsMarker(isMarker());
    }

    private EntityDimensions getDimensionsMarker(final boolean isMarker) {
        if (isMarker) {
            return MARKER_DIMENSIONS;
        }
        return isBaby() ? BABY_DIMENSIONS : getType().getDimensions();
    }

    @Override // net.minecraft.world.entity.Entity
    public Vec3 getLightProbePosition(final float partialTickTime) {
        if (isMarker()) {
            AABB box = getDimensionsMarker(false).makeBoundingBox(position());
            BlockPos probePos = blockPosition();
            int brightestLight = Integer.MIN_VALUE;
            for (BlockPos pos : BlockPos.betweenClosed(box)) {
                int blockBrightness = Math.max(level().getBrightness(LightLayer.BLOCK, pos), level().getBrightness(LightLayer.SKY, pos));
                if (blockBrightness == 15) {
                    return Vec3.atCenterOf(pos);
                }
                if (blockBrightness > brightestLight) {
                    brightestLight = blockBrightness;
                    probePos = pos.immutable();
                }
            }
            return Vec3.atCenterOf(probePos);
        }
        return super.getLightProbePosition(partialTickTime);
    }

    @Override // net.minecraft.world.entity.Entity
    public ItemStack getPickResult() {
        return new ItemStack(Items.ARMOR_STAND);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean canBeSeenByAnyone() {
        return (isInvisible() || isMarker()) ? false : true;
    }

    public void setArmorStandPose(final ArmorStandPose pose) {
        setHeadPose(pose.head());
        setBodyPose(pose.body());
        setLeftArmPose(pose.leftArm());
        setRightArmPose(pose.rightArm());
        setLeftLegPose(pose.leftLeg());
        setRightLegPose(pose.rightLeg());
    }

    public ArmorStandPose getArmorStandPose() {
        return new ArmorStandPose(getHeadPose(), getBodyPose(), getLeftArmPose(), getRightArmPose(), getLeftLegPose(), getRightLegPose());
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/decoration/ArmorStand$ArmorStandPose.class */
    public static final class ArmorStandPose extends Record {
        private final Rotations head;
        private final Rotations body;
        private final Rotations leftArm;
        private final Rotations rightArm;
        private final Rotations leftLeg;
        private final Rotations rightLeg;
        public static final ArmorStandPose DEFAULT = new ArmorStandPose(ArmorStand.DEFAULT_HEAD_POSE, ArmorStand.DEFAULT_BODY_POSE, ArmorStand.DEFAULT_LEFT_ARM_POSE, ArmorStand.DEFAULT_RIGHT_ARM_POSE, ArmorStand.DEFAULT_LEFT_LEG_POSE, ArmorStand.DEFAULT_RIGHT_LEG_POSE);
        public static final Codec<ArmorStandPose> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(Rotations.CODEC.optionalFieldOf("Head", ArmorStand.DEFAULT_HEAD_POSE).forGetter((v0) -> {
                return v0.head();
            }), Rotations.CODEC.optionalFieldOf("Body", ArmorStand.DEFAULT_BODY_POSE).forGetter((v0) -> {
                return v0.body();
            }), Rotations.CODEC.optionalFieldOf("LeftArm", ArmorStand.DEFAULT_LEFT_ARM_POSE).forGetter((v0) -> {
                return v0.leftArm();
            }), Rotations.CODEC.optionalFieldOf("RightArm", ArmorStand.DEFAULT_RIGHT_ARM_POSE).forGetter((v0) -> {
                return v0.rightArm();
            }), Rotations.CODEC.optionalFieldOf("LeftLeg", ArmorStand.DEFAULT_LEFT_LEG_POSE).forGetter((v0) -> {
                return v0.leftLeg();
            }), Rotations.CODEC.optionalFieldOf("RightLeg", ArmorStand.DEFAULT_RIGHT_LEG_POSE).forGetter((v0) -> {
                return v0.rightLeg();
            })).apply(i, ArmorStandPose::new);
        });

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.decoration.ArmorStand.ArmorStandPose.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.decoration.ArmorStand.ArmorStandPose.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.decoration.ArmorStand.ArmorStandPose.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.decoration.ArmorStand.ArmorStandPose.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.decoration.ArmorStand.ArmorStandPose.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.decoration.ArmorStand.ArmorStandPose.equals(java.lang.Object):boolean");
        }

        public ArmorStandPose(Rotations head, Rotations body, Rotations leftArm, Rotations rightArm, Rotations leftLeg, Rotations rightLeg) {
            this.head = head;
            this.body = body;
            this.leftArm = leftArm;
            this.rightArm = rightArm;
            this.leftLeg = leftLeg;
            this.rightLeg = rightLeg;
        }

        public Rotations head() {
            return this.head;
        }

        public Rotations body() {
            return this.body;
        }

        public Rotations leftArm() {
            return this.leftArm;
        }

        public Rotations rightArm() {
            return this.rightArm;
        }

        public Rotations leftLeg() {
            return this.leftLeg;
        }

        public Rotations rightLeg() {
            return this.rightLeg;
        }
    }
}
