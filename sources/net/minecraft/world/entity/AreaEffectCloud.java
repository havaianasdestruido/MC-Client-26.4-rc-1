package net.minecraft.world.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/AreaEffectCloud.class */
public class AreaEffectCloud extends Entity implements TraceableEntity {
    private static final int TIME_BETWEEN_APPLICATIONS = 5;
    private static final float MAX_RADIUS = 32.0f;
    private static final int DEFAULT_AGE = 0;
    private static final int DEFAULT_DURATION_ON_USE = 0;
    private static final float DEFAULT_RADIUS_ON_USE = 0.0f;
    private static final float DEFAULT_RADIUS_PER_TICK = 0.0f;
    private static final float DEFAULT_POTION_DURATION_SCALE = 1.0f;
    private static final float MINIMAL_RADIUS = 0.5f;
    private static final float DEFAULT_RADIUS = 3.0f;
    public static final float DEFAULT_WIDTH = 6.0f;
    public static final float HEIGHT = 0.5f;
    public static final int INFINITE_DURATION = -1;
    public static final int DEFAULT_LINGERING_DURATION = 600;
    private static final int DEFAULT_WAIT_TIME = 20;
    private static final int DEFAULT_REAPPLICATION_DELAY = 20;
    private ParticleOptions customParticle;
    private PotionContents potionContents;
    private float potionDurationScale;
    private final Map<Entity, Integer> victims;
    private int duration;
    private int waitTime;
    private int reapplicationDelay;
    private int durationOnUse;
    private float radiusOnUse;
    private float radiusPerTick;
    private EntityReference<LivingEntity> owner;
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(AreaEffectCloud.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_WAITING = SynchedEntityData.defineId(AreaEffectCloud.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ParticleOptions> DATA_PARTICLE = SynchedEntityData.defineId(AreaEffectCloud.class, EntityDataSerializers.PARTICLE);
    private static final ColorParticleOption DEFAULT_PARTICLE = ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, -1);

    public AreaEffectCloud(final EntityType<? extends AreaEffectCloud> type, final Level level) {
        super(type, level);
        this.potionContents = PotionContents.EMPTY;
        this.potionDurationScale = 1.0f;
        this.victims = new HashMap();
        this.duration = -1;
        this.waitTime = 20;
        this.reapplicationDelay = 20;
        this.durationOnUse = 0;
        this.radiusOnUse = 0.0f;
        this.radiusPerTick = 0.0f;
        this.noPhysics = true;
    }

    public AreaEffectCloud(final Level level, final double x, final double y, final double z) {
        this(EntityTypes.AREA_EFFECT_CLOUD, level);
        setPos(x, y, z);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        entityData.define(DATA_RADIUS, Float.valueOf(3.0f));
        entityData.define(DATA_WAITING, false);
        entityData.define(DATA_PARTICLE, DEFAULT_PARTICLE);
    }

    public void setRadius(final float radius) {
        if (!level().isClientSide()) {
            getEntityData().set(DATA_RADIUS, Float.valueOf(Math.clamp(radius, 0.0f, MAX_RADIUS)));
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void refreshDimensions() {
        double x = getX();
        double y = getY();
        double z = getZ();
        super.refreshDimensions();
        setPos(x, y, z);
    }

    public float getRadius() {
        return ((Float) getEntityData().get(DATA_RADIUS)).floatValue();
    }

    public void setPotionContents(final PotionContents contents) {
        this.potionContents = contents;
        updateParticle();
    }

    public void setCustomParticle(final ParticleOptions customParticle) {
        this.customParticle = customParticle;
        updateParticle();
    }

    public void setPotionDurationScale(final float scale) {
        this.potionDurationScale = scale;
    }

    private void updateParticle() {
        if (this.customParticle != null) {
            this.entityData.set(DATA_PARTICLE, this.customParticle);
            return;
        }
        int color = ARGB.opaque(this.potionContents.getColor());
        this.entityData.set(DATA_PARTICLE, ColorParticleOption.create(DEFAULT_PARTICLE.getType(), color));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void doWaterSplashEffect() {
    }

    public void addEffect(final MobEffectInstance effect) {
        setPotionContents(this.potionContents.withEffectAdded(effect));
    }

    public ParticleOptions getParticle() {
        return (ParticleOptions) getEntityData().get(DATA_PARTICLE);
    }

    protected void setWaiting(final boolean waiting) {
        getEntityData().set(DATA_WAITING, Boolean.valueOf(waiting));
    }

    public boolean isWaiting() {
        return ((Boolean) getEntityData().get(DATA_WAITING)).booleanValue();
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(final int duration) {
        this.duration = duration;
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            serverTick(serverLevel);
            return;
        }
        clientTick();
    }

    private void clientTick() {
        int particleCount;
        float particleRadius;
        boolean isWaiting = isWaiting();
        float radius = getRadius();
        if (isWaiting && this.random.nextBoolean()) {
            return;
        }
        ParticleOptions particle = getParticle();
        if (isWaiting) {
            particleCount = 2;
            particleRadius = 0.2f;
        } else {
            particleCount = Mth.ceil(3.1415927f * radius * radius);
            particleRadius = radius;
        }
        for (int i = 0; i < particleCount; i++) {
            float angle = this.random.nextFloat() * 6.2831855f;
            float distance = Mth.sqrt(this.random.nextFloat()) * particleRadius;
            double x = getX() + (Mth.cos(angle) * distance);
            double y = getY();
            double z = getZ() + (Mth.sin(angle) * distance);
            if (particle.getType() == ParticleTypes.ENTITY_EFFECT) {
                if (isWaiting && this.random.nextBoolean()) {
                    level().addAlwaysVisibleParticle(DEFAULT_PARTICLE, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                } else {
                    level().addAlwaysVisibleParticle(particle, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                }
            } else if (isWaiting) {
                level().addAlwaysVisibleParticle(particle, x, y, z, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            } else {
                level().addAlwaysVisibleParticle(particle, x, y, z, (0.5d - this.random.nextDouble()) * 0.15d, 0.009999999776482582d, (0.5d - this.random.nextDouble()) * 0.15d);
            }
        }
    }

    private void serverTick(final ServerLevel serverLevel) {
        if (this.duration != -1 && this.tickCount - this.waitTime >= this.duration) {
            discard();
            return;
        }
        boolean isWaiting = isWaiting();
        boolean shouldWait = this.tickCount < this.waitTime;
        if (isWaiting != shouldWait) {
            setWaiting(shouldWait);
        }
        if (shouldWait) {
            return;
        }
        float radius = getRadius();
        if (this.radiusPerTick != 0.0f) {
            radius += this.radiusPerTick;
            if (radius < 0.5f) {
                discard();
                return;
            }
            setRadius(radius);
        }
        if (this.tickCount % 5 == 0) {
            this.victims.entrySet().removeIf(entry -> {
                return this.tickCount >= ((Integer) entry.getValue()).intValue();
            });
            if (!this.potionContents.hasEffects()) {
                this.victims.clear();
                return;
            }
            List<MobEffectInstance> allEffects = new ArrayList<>();
            PotionContents potionContents = this.potionContents;
            Objects.requireNonNull(allEffects);
            potionContents.forEachEffect((v1) -> {
                r1.add(v1);
            }, this.potionDurationScale);
            List<LivingEntity> entities = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox());
            if (!entities.isEmpty()) {
                for (LivingEntity entity : entities) {
                    if (!this.victims.containsKey(entity) && entity.isAffectedByPotions()) {
                        Stream<MobEffectInstance> stream = allEffects.stream();
                        Objects.requireNonNull(entity);
                        if (stream.noneMatch(this::canBeAffected)) {
                            continue;
                        } else {
                            double xd = entity.getX() - getX();
                            double zd = entity.getZ() - getZ();
                            double dist = (xd * xd) + (zd * zd);
                            if (dist <= radius * radius) {
                                this.victims.put(entity, Integer.valueOf(this.tickCount + this.reapplicationDelay));
                                for (MobEffectInstance effect : allEffects) {
                                    if (effect.getEffect().value().isInstantaneous()) {
                                        effect.getEffect().value().applyInstantaneousEffect(serverLevel, this, getOwner(), entity, effect.getAmplifier(), 0.5d);
                                    } else {
                                        entity.addEffect(new MobEffectInstance(effect), this);
                                    }
                                }
                                if (this.radiusOnUse != 0.0f) {
                                    radius += this.radiusOnUse;
                                    if (radius < 0.5f) {
                                        discard();
                                        return;
                                    }
                                    setRadius(radius);
                                }
                                if (this.durationOnUse != 0 && this.duration != -1) {
                                    this.duration += this.durationOnUse;
                                    if (this.duration <= 0) {
                                        discard();
                                        return;
                                    }
                                }
                            } else {
                                continue;
                            }
                        }
                    }
                }
            }
        }
    }

    public float getRadiusOnUse() {
        return this.radiusOnUse;
    }

    public void setRadiusOnUse(final float radiusOnUse) {
        this.radiusOnUse = radiusOnUse;
    }

    public float getRadiusPerTick() {
        return this.radiusPerTick;
    }

    public void setRadiusPerTick(final float radiusPerTick) {
        this.radiusPerTick = radiusPerTick;
    }

    public int getDurationOnUse() {
        return this.durationOnUse;
    }

    public void setDurationOnUse(final int durationOnUse) {
        this.durationOnUse = durationOnUse;
    }

    public int getWaitTime() {
        return this.waitTime;
    }

    public void setWaitTime(final int waitTime) {
        this.waitTime = waitTime;
    }

    public void setOwner(final LivingEntity owner) {
        this.owner = EntityReference.of(owner);
    }

    @Override // net.minecraft.world.entity.TraceableEntity
    public LivingEntity getOwner() {
        return EntityReference.getLivingEntity(this.owner, level());
    }

    @Override // net.minecraft.world.entity.Entity
    protected void readAdditionalSaveData(final ValueInput input) {
        this.tickCount = input.getIntOr("Age", 0);
        this.duration = input.getIntOr("Duration", -1);
        this.waitTime = input.getIntOr("WaitTime", 20);
        this.reapplicationDelay = input.getIntOr("ReapplicationDelay", 20);
        this.durationOnUse = input.getIntOr("DurationOnUse", 0);
        this.radiusOnUse = input.getFloatOr("RadiusOnUse", 0.0f);
        this.radiusPerTick = input.getFloatOr("RadiusPerTick", 0.0f);
        setRadius(input.getFloatOr("Radius", 3.0f));
        this.owner = EntityReference.read(input, "Owner");
        setCustomParticle((ParticleOptions) input.read("custom_particle", ParticleTypes.CODEC).orElse(null));
        setPotionContents((PotionContents) input.read("potion_contents", PotionContents.CODEC).orElse(PotionContents.EMPTY));
        this.potionDurationScale = input.getFloatOr("potion_duration_scale", 1.0f);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putInt("Age", this.tickCount);
        output.putInt("Duration", this.duration);
        output.putInt("WaitTime", this.waitTime);
        output.putInt("ReapplicationDelay", this.reapplicationDelay);
        output.putInt("DurationOnUse", this.durationOnUse);
        output.putFloat("RadiusOnUse", this.radiusOnUse);
        output.putFloat("RadiusPerTick", this.radiusPerTick);
        output.putFloat("Radius", getRadius());
        output.storeNullable("custom_particle", ParticleTypes.CODEC, this.customParticle);
        EntityReference.store(this.owner, output, "Owner");
        if (!this.potionContents.equals(PotionContents.EMPTY)) {
            output.store("potion_contents", PotionContents.CODEC, this.potionContents);
        }
        if (this.potionDurationScale != 1.0f) {
            output.putFloat("potion_duration_scale", this.potionDurationScale);
        }
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_RADIUS.equals(accessor)) {
            refreshDimensions();
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override // net.minecraft.world.entity.Entity
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    @Override // net.minecraft.world.entity.Entity
    public EntityDimensions getDimensions(final Pose pose) {
        return EntityDimensions.scalable(getRadius() * 2.0f, 0.5f);
    }

    @Override // net.minecraft.world.entity.Entity
    public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity, net.minecraft.core.component.DataComponentGetter
    public <T> T get(final DataComponentType<? extends T> type) {
        if (type == DataComponents.POTION_CONTENTS) {
            return (T) castComponentValue(type, this.potionContents);
        }
        if (type == DataComponents.POTION_DURATION_SCALE) {
            return (T) castComponentValue(type, Float.valueOf(this.potionDurationScale));
        }
        return (T) super.get(type);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public void applyImplicitComponents(final DataComponentGetter components) {
        applyImplicitComponentIfPresent(components, DataComponents.POTION_CONTENTS);
        applyImplicitComponentIfPresent(components, DataComponents.POTION_DURATION_SCALE);
        super.applyImplicitComponents(components);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Entity
    public <T> boolean applyImplicitComponent(final DataComponentType<T> type, final T value) {
        if (type == DataComponents.POTION_CONTENTS) {
            setPotionContents((PotionContents) castComponentValue(DataComponents.POTION_CONTENTS, value));
            return true;
        } else if (type == DataComponents.POTION_DURATION_SCALE) {
            setPotionDurationScale(((Float) castComponentValue(DataComponents.POTION_DURATION_SCALE, value)).floatValue());
            return true;
        } else {
            return super.applyImplicitComponent(type, value);
        }
    }
}
