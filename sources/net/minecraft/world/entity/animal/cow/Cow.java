package net.minecraft.world.entity.animal.cow;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/animal/cow/Cow.class */
public class Cow extends AbstractCow {
    private static final EntityDataAccessor<Holder<CowVariant>> DATA_VARIANT_ID = SynchedEntityData.defineId(Cow.class, EntityDataSerializers.COW_VARIANT);
    private static final EntityDataAccessor<Holder<CowSoundVariant>> DATA_SOUND_VARIANT_ID = SynchedEntityData.defineId(Cow.class, EntityDataSerializers.COW_SOUND_VARIANT);
    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.45f, 0.7f).withEyeHeight(0.69f).withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, 0.75f, 0.0f));

    public Cow(final EntityType<? extends Cow> type, final Level level) {
        super(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        Registry<CowSoundVariant> cowSoundVariants = registryAccess().lookupOrThrow((ResourceKey) Registries.COW_SOUND_VARIANT);
        entityData.define(DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(registryAccess(), CowVariants.TEMPERATE));
        EntityDataAccessor<Holder<CowSoundVariant>> entityDataAccessor = DATA_SOUND_VARIANT_ID;
        Optional<Holder.Reference<CowSoundVariant>> optional = cowSoundVariants.get(CowSoundVariants.CLASSIC);
        Objects.requireNonNull(cowSoundVariants);
        entityData.define(entityDataAccessor, (Holder) optional.or(this::getAny).orElseThrow());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, getVariant());
        getSoundVariant().unwrapKey().ifPresent(soundVariant -> {
            output.store("sound_variant", ResourceKey.codec(Registries.COW_SOUND_VARIANT), soundVariant);
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.animal.Animal, net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, Registries.COW_VARIANT).ifPresent(this::setVariant);
        input.read("sound_variant", ResourceKey.codec(Registries.COW_SOUND_VARIANT)).flatMap(soundVariant -> {
            return registryAccess().lookupOrThrow((ResourceKey) Registries.COW_SOUND_VARIANT).get(soundVariant);
        }).ifPresent(this::setSoundVariant);
    }

    @Override // net.minecraft.world.entity.AgeableMob
    public Cow getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        Cow baby = EntityTypes.COW.create(level, EntitySpawnReason.BREEDING);
        if (baby != null && (partner instanceof Cow)) {
            Cow partnerCow = (Cow) partner;
            baby.setVariant(this.random.nextBoolean() ? getVariant() : partnerCow.getVariant());
        }
        return baby;
    }

    @Override // net.minecraft.world.entity.AgeableMob, net.minecraft.world.entity.Mob
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData groupData) {
        VariantUtils.selectVariantToSpawn(SpawnContext.create(level, blockPosition()), Registries.COW_VARIANT).ifPresent((v1) -> {
            setVariant(v1);
        });
        setSoundVariant(CowSoundVariants.pickRandomSoundVariant(registryAccess(), level.getRandom()));
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }

    public void setVariant(final Holder<CowVariant> variant) {
        this.entityData.set(DATA_VARIANT_ID, variant);
    }

    public Holder<CowVariant> getVariant() {
        return (Holder) this.entityData.get(DATA_VARIANT_ID);
    }

    private Holder<CowSoundVariant> getSoundVariant() {
        return (Holder) this.entityData.get(DATA_SOUND_VARIANT_ID);
    }

    private void setSoundVariant(final Holder<CowSoundVariant> soundVariant) {
        this.entityData.set(DATA_SOUND_VARIANT_ID, soundVariant);
    }

    @Override // net.minecraft.world.entity.animal.cow.AbstractCow
    protected CowSoundVariant getSoundSet() {
        return getSoundVariant().value();
    }

    @Override // net.minecraft.world.entity.animal.cow.AbstractCow, net.minecraft.world.entity.LivingEntity
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.COW_VARIANT) {
            return (T) castComponentValue(type, getVariant());
        }
        if (type == DataComponents.COW_SOUND_VARIANT) {
            return (T) castComponentValue(type, getSoundVariant());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.COW_VARIANT);
        applyImplicitComponentIfPresent(components, DataComponents.COW_SOUND_VARIANT);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.COW_VARIANT) {
            setVariant((Holder) castComponentValue(DataComponents.COW_VARIANT, value));
            return true;
        } else if (type == DataComponents.COW_SOUND_VARIANT) {
            setSoundVariant((Holder) castComponentValue(DataComponents.COW_SOUND_VARIANT, value));
            return true;
        } else {
            return super.applyImplicitComponent(type, value);
        }
    }
}
