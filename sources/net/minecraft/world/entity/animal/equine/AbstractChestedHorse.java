package net.minecraft.world.entity.animal.equine;

import java.util.Objects;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/equine/AbstractChestedHorse.class */
public abstract class AbstractChestedHorse extends AbstractHorse {
    private static final EntityDataAccessor<Boolean> DATA_ID_CHEST = SynchedEntityData.defineId(AbstractChestedHorse.class, EntityDataSerializers.BOOLEAN);
    private static final boolean DEFAULT_HAS_CHEST = false;
    private final EntityDimensions babyDimensions;

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractChestedHorse(final EntityType<? extends AbstractChestedHorse> type, final Level level) {
        super(type, level);
        this.canGallop = false;
        this.babyDimensions = type.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, type.getHeight() + 0.03125f, -0.3125f)).scale(0.5f);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    protected void randomizeAttributes(final RandomSource random) {
        AttributeInstance attribute = getAttribute(Attributes.MAX_HEALTH);
        Objects.requireNonNull(random);
        attribute.setBaseValue(generateMaxHealth(this::nextInt));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_ID_CHEST, false);
    }

    public static AttributeSupplier.Builder createBaseChestedHorseAttributes() {
        return createBaseHorseAttributes().add(Attributes.MOVEMENT_SPEED, 0.17499999701976776d).add(Attributes.JUMP_STRENGTH, 0.5d);
    }

    public boolean hasChest() {
        return ((Boolean) this.entityData.get(DATA_ID_CHEST)).booleanValue();
    }

    public void setChest(final boolean flag) {
        this.entityData.set(DATA_ID_CHEST, Boolean.valueOf(flag));
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? this.babyDimensions : super.getDefaultDimensions(pose);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity
    public void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        if (hasChest()) {
            spawnAtLocation(level, Blocks.CHEST);
            setChest(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("ChestedHorse", hasChest());
        if (hasChest()) {
            ValueOutput.TypedOutputList<ItemStackWithSlot> items = output.list(ContainerHelper.TAG_ITEMS, ItemStackWithSlot.CODEC);
            for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                ItemStack stack = this.inventory.getItem(i);
                if (!stack.isEmpty()) {
                    items.add(new ItemStackWithSlot(i, stack));
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setChest(input.getBooleanOr("ChestedHorse", false));
        createInventory();
        if (hasChest()) {
            for (ItemStackWithSlot item : input.listOrEmpty(ContainerHelper.TAG_ITEMS, ItemStackWithSlot.CODEC)) {
                if (item.isValidInContainer(this.inventory.getContainerSize())) {
                    this.inventory.setItem(item.slot(), item.stack());
                }
            }
        }
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.world.entity.SlotProvider
    public SlotAccess getSlot(final int slot) {
        if (slot == 499) {
            return new SlotAccess(this) { // from class: net.minecraft.world.entity.animal.equine.AbstractChestedHorse.1
                final /* synthetic */ AbstractChestedHorse this$0;

                {
                    Objects.requireNonNull(this);
                    this.this$0 = this;
                }

                @Override // net.minecraft.world.entity.SlotAccess
                public ItemStack get() {
                    return this.this$0.hasChest() ? new ItemStack(Items.CHEST) : ItemStack.EMPTY;
                }

                @Override // net.minecraft.world.entity.SlotAccess
                public boolean set(final ItemStack itemStack) {
                    if (itemStack.isEmpty()) {
                        if (this.this$0.hasChest()) {
                            this.this$0.setChest(false);
                            this.this$0.createInventory();
                            return true;
                        }
                        return true;
                    } else if (itemStack.is((ItemStack) Items.CHEST)) {
                        if (!this.this$0.hasChest()) {
                            this.this$0.setChest(true);
                            this.this$0.createInventory();
                            return true;
                        }
                        return true;
                    } else {
                        return false;
                    }
                }
            };
        }
        return super.getSlot(slot);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        boolean shouldOpenInventory = !isBaby() && isTamed() && player.isSecondaryUseActive();
        if (isVehicle() || shouldOpenInventory || (isBaby() && player.isHolding(Items.GOLDEN_DANDELION))) {
            return super.mobInteract(player, hand);
        }
        ItemStack itemStack = player.getItemInHand(hand);
        if (!itemStack.isEmpty()) {
            if (isFood(itemStack)) {
                return fedFood(player, itemStack);
            }
            if (!isTamed()) {
                makeMad();
                return InteractionResult.SUCCESS;
            } else if (!hasChest() && itemStack.is((ItemStack) Items.CHEST)) {
                equipChest(player, itemStack);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    private void equipChest(final Player player, final ItemStack itemStack) {
        setChest(true);
        playChestEquipsSound();
        itemStack.consume(1, player);
        createInventory();
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse, net.minecraft.world.entity.Leashable
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.04d, 0.41d, 0.18d, 0.73d);
    }

    public SoundEvent getChestEquipSound() {
        return SoundEvents.DONKEY_CHEST;
    }

    public final void playChestEquipsSound() {
        playSound(getChestEquipSound(), 1.0f, ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f) + 1.0f);
    }

    @Override // net.minecraft.world.entity.animal.equine.AbstractHorse
    public int getInventoryColumns() {
        return hasChest() ? 5 : 0;
    }
}
