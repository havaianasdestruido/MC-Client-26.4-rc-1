package net.minecraft.world.entity.decoration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/decoration/Mannequin.class */
public class Mannequin extends Avatar {
    protected static final EntityDataAccessor<ResolvableProfile> DATA_PROFILE = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.RESOLVABLE_PROFILE);
    private static final EntityDataAccessor<Boolean> DATA_IMMOVABLE = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<Component>> DATA_DESCRIPTION = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.OPTIONAL_COMPONENT);
    private static final byte ALL_LAYERS = (byte) Arrays.stream(PlayerModelPart.values()).mapToInt((v0) -> {
        return v0.getMask();
    }).reduce(0, a, b -> {
        return a | b;
    });
    private static final Set<Pose> VALID_POSES = Set.of(Pose.STANDING, Pose.CROUCHING, Pose.SWIMMING, Pose.FALL_FLYING, Pose.SLEEPING);
    public static final Codec<Pose> POSE_CODEC = Pose.CODEC.validate(pose -> {
        return VALID_POSES.contains(pose) ? DataResult.success(pose) : DataResult.error(() -> {
            return "Invalid pose: " + pose.getSerializedName();
        });
    });
    private static final Codec<Byte> LAYERS_CODEC = PlayerModelPart.CODEC.listOf().xmap(list -> {
        return Byte.valueOf((byte) list.stream().mapToInt((v0) -> {
            return v0.getMask();
        }).reduce(ALL_LAYERS, a, b -> {
            return a & (b ^ (-1));
        }));
    }, mask -> {
        return Arrays.stream(PlayerModelPart.values()).filter(part -> {
            return (mask.byteValue() & part.getMask()) == 0;
        }).toList();
    });
    public static final ResolvableProfile DEFAULT_PROFILE = ResolvableProfile.Static.EMPTY;
    private static final Component DEFAULT_DESCRIPTION = Component.translatable("entity.minecraft.mannequin.label");
    protected static EntityType.EntityFactory<Mannequin> constructor = Mannequin::new;
    private static final String PROFILE_FIELD = "profile";
    private static final String HIDDEN_LAYERS_FIELD = "hidden_layers";
    private static final String MAIN_HAND_FIELD = "main_hand";
    private static final String POSE_FIELD = "pose";
    private static final String IMMOVABLE_FIELD = "immovable";
    private static final String DESCRIPTION_FIELD = "description";
    private static final String HIDE_DESCRIPTION_FIELD = "hide_description";
    private Component description;
    private boolean hideDescription;

    public Mannequin(final EntityType<Mannequin> type, final Level level) {
        super(type, level);
        this.description = DEFAULT_DESCRIPTION;
        this.hideDescription = false;
        this.entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, Byte.valueOf(ALL_LAYERS));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Mannequin(final Level level) {
        this(EntityTypes.MANNEQUIN, level);
    }

    public static Mannequin create(final EntityType<Mannequin> type, final Level level) {
        return constructor.create(type, level);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Avatar, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_PROFILE, DEFAULT_PROFILE);
        entityData.define(DATA_IMMOVABLE, false);
        entityData.define(DATA_DESCRIPTION, Optional.of(DEFAULT_DESCRIPTION));
    }

    @Override // net.minecraft.world.entity.Avatar
    public ResolvableProfile getProfile() {
        return (ResolvableProfile) this.entityData.get(DATA_PROFILE);
    }

    private void setProfile(final ResolvableProfile profile) {
        this.entityData.set(DATA_PROFILE, profile);
    }

    private boolean getImmovable() {
        return ((Boolean) this.entityData.get(DATA_IMMOVABLE)).booleanValue();
    }

    private void setImmovable(final boolean immovable) {
        this.entityData.set(DATA_IMMOVABLE, Boolean.valueOf(immovable));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public Component getDescription() {
        return (Component) ((Optional) this.entityData.get(DATA_DESCRIPTION)).orElse(null);
    }

    private void setDescription(final Component description) {
        this.description = description;
        updateDescription();
    }

    private void setHideDescription(final boolean hideDescription) {
        this.hideDescription = hideDescription;
        updateDescription();
    }

    private void updateDescription() {
        this.entityData.set(DATA_DESCRIPTION, this.hideDescription ? Optional.empty() : Optional.of(this.description));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public boolean isImmobile() {
        return getImmovable() || super.isImmobile();
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isEffectiveAi() {
        return !getImmovable() && super.isEffectiveAi();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store(PROFILE_FIELD, ResolvableProfile.CODEC, getProfile());
        output.store(HIDDEN_LAYERS_FIELD, LAYERS_CODEC, (Byte) this.entityData.get(DATA_PLAYER_MODE_CUSTOMISATION));
        output.store(MAIN_HAND_FIELD, HumanoidArm.CODEC, getMainArm());
        output.store(POSE_FIELD, POSE_CODEC, getPose());
        output.putBoolean(IMMOVABLE_FIELD, getImmovable());
        Component description = getDescription();
        if (description != null) {
            if (!description.equals(DEFAULT_DESCRIPTION)) {
                output.store(DESCRIPTION_FIELD, ComponentSerialization.CODEC, description);
                return;
            }
            return;
        }
        output.putBoolean(HIDE_DESCRIPTION_FIELD, true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read(PROFILE_FIELD, ResolvableProfile.CODEC).ifPresent(this::setProfile);
        this.entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, (Byte) input.read(HIDDEN_LAYERS_FIELD, LAYERS_CODEC).orElse(Byte.valueOf(ALL_LAYERS)));
        setMainArm((HumanoidArm) input.read(MAIN_HAND_FIELD, HumanoidArm.CODEC).orElse(DEFAULT_MAIN_HAND));
        setPose((Pose) input.read(POSE_FIELD, POSE_CODEC).orElse(Pose.STANDING));
        setImmovable(input.getBooleanOr(IMMOVABLE_FIELD, false));
        setHideDescription(input.getBooleanOr(HIDE_DESCRIPTION_FIELD, false));
        setDescription((Component) input.read(DESCRIPTION_FIELD, ComponentSerialization.CODEC).orElse(DEFAULT_DESCRIPTION));
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.PROFILE) {
            return (T) castComponentValue(type, getProfile());
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.PROFILE);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.PROFILE) {
            setProfile((ResolvableProfile) castComponentValue(DataComponents.PROFILE, value));
            return true;
        }
        return super.applyImplicitComponent(type, value);
    }
}
