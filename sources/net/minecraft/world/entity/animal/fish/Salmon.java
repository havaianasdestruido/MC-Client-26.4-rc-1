package net.minecraft.world.entity.animal.fish;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.EnumStreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/Salmon.class */
public class Salmon extends AbstractSchoolingFish {
    private static final String TAG_TYPE = "type";
    private static final EntityDataAccessor<Integer> DATA_TYPE = SynchedEntityData.defineId(Salmon.class, EntityDataSerializers.INT);

    public Salmon(final EntityType<? extends Salmon> type, final Level level) {
        super(type, level);
        refreshDimensions();
    }

    @Override // net.minecraft.world.entity.animal.fish.AbstractSchoolingFish
    public int getMaxSchoolSize() {
        return 5;
    }

    @Override // net.minecraft.world.entity.Bucketable
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.SALMON_BUCKET);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.SALMON_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getDeathSound() {
        return SoundEvents.SALMON_DEATH;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.SALMON_HURT;
    }

    @Override // net.minecraft.world.entity.animal.fish.AbstractFish
    protected SoundEvent getFlopSound() {
        return SoundEvents.SALMON_FLOP;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_TYPE, Integer.valueOf(Variant.DEFAULT.id()));
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_TYPE.equals(accessor)) {
            refreshDimensions();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("type", Variant.CODEC, getVariant());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setVariant((Variant) input.read("type", Variant.CODEC).orElse(Variant.DEFAULT));
    }

    @Override // net.minecraft.world.entity.animal.fish.AbstractFish, net.minecraft.world.entity.Bucketable
    public void saveToBucketTag(final ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        bucket.copyFrom(DataComponents.SALMON_SIZE, this);
    }

    private void setVariant(final Variant variant) {
        this.entityData.set(DATA_TYPE, Integer.valueOf(variant.id));
    }

    public Variant getVariant() {
        return Variant.byId(((Integer) this.entityData.get(DATA_TYPE)).intValue());
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.SALMON_SIZE) {
            return (T) castComponentValue(type, getVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.SALMON_SIZE);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.SALMON_SIZE) {
            setVariant((Variant) castComponentValue(DataComponents.SALMON_SIZE, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }

    @Override // net.minecraft.world.entity.animal.fish.AbstractSchoolingFish, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        WeightedList.Builder<Variant> builder = WeightedList.builder();
        builder.add(Variant.SMALL, 30);
        builder.add(Variant.MEDIUM, 50);
        builder.add(Variant.LARGE, 15);
        builder.build().getRandom(this.random).ifPresent(this::setVariant);
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    public float getSalmonScale() {
        return getVariant().boundingBoxScale;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return super.getDefaultDimensions(pose).scale(getSalmonScale());
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/animal/fish/Salmon$Variant.class */
    public enum Variant implements StringRepresentable {
        SMALL("small", 0, 0.5f),
        MEDIUM("medium", 1, 1.0f),
        LARGE("large", 2, 1.5f);
        
        private final String name;
        private final int id;
        private final float boundingBoxScale;
        public static final Variant DEFAULT = MEDIUM;
        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);
        public static final EnumStreamCodec<Variant> STREAM_CODEC = ByteBufCodecs.enumCodec(Variant.class, (v0) -> {
            return v0.id();
        }, ByIdMap.OutOfBoundsStrategy.CLAMP);

        Variant(final String name, final int id, final float boundingBoxScale) {
            this.name = name;
            this.id = id;
            this.boundingBoxScale = boundingBoxScale;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }

        private int id() {
            return this.id;
        }

        public static Variant byId(final int id) {
            return STREAM_CODEC.byId(id);
        }
    }
}
