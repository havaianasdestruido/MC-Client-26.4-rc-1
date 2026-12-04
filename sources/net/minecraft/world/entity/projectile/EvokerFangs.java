package net.minecraft.world.entity.projectile;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/entity/projectile/EvokerFangs.class */
public class EvokerFangs extends Entity implements TraceableEntity {
    public static final int ATTACK_DURATION = 20;
    public static final int LIFE_OFFSET = 2;
    public static final int ATTACK_TRIGGER_TICKS = 14;
    private static final int DEFAULT_WARMUP_DELAY = 0;
    private int warmupDelayTicks;
    private boolean sentSpikeEvent;
    private int lifeTicks;
    private boolean clientSideAttackStarted;
    private EntityReference<LivingEntity> owner;

    public EvokerFangs(final EntityType<? extends EvokerFangs> type, final Level level) {
        super(type, level);
        this.warmupDelayTicks = 0;
        this.lifeTicks = 22;
    }

    public EvokerFangs(final Level level, final double x, final double y, final double z, final float rotaionRadians, final int warmupDelayTicks, final LivingEntity owner) {
        this(EntityTypes.EVOKER_FANGS, level);
        this.warmupDelayTicks = warmupDelayTicks;
        setOwner(owner);
        setYRot(rotaionRadians * 57.295776f);
        setPos(x, y, z);
    }

    @Override // net.minecraft.world.entity.Entity
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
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
        this.warmupDelayTicks = input.getIntOr("Warmup", 0);
        this.owner = EntityReference.read(input, "Owner");
    }

    @Override // net.minecraft.world.entity.Entity
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putInt("Warmup", this.warmupDelayTicks);
        EntityReference.store(this.owner, output, "Owner");
    }

    @Override // net.minecraft.world.entity.Entity
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (this.clientSideAttackStarted) {
                this.lifeTicks--;
                if (this.lifeTicks == 14) {
                    for (int i = 0; i < 12; i++) {
                        double x = getX() + (((this.random.nextDouble() * 2.0d) - 1.0d) * getBbWidth() * 0.5d);
                        double y = getY() + 0.05d + this.random.nextDouble();
                        double z = getZ() + (((this.random.nextDouble() * 2.0d) - 1.0d) * getBbWidth() * 0.5d);
                        double xd = ((this.random.nextDouble() * 2.0d) - 1.0d) * 0.3d;
                        double yd = 0.3d + (this.random.nextDouble() * 0.3d);
                        double zd = ((this.random.nextDouble() * 2.0d) - 1.0d) * 0.3d;
                        level().addParticle(ParticleTypes.CRIT, x, y + 1.0d, z, xd, yd, zd);
                    }
                    return;
                }
                return;
            }
            return;
        }
        int i2 = this.warmupDelayTicks - 1;
        this.warmupDelayTicks = i2;
        if (i2 < 0) {
            if (this.warmupDelayTicks == -8) {
                List<LivingEntity> entities = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d));
                for (LivingEntity entity : entities) {
                    dealDamageTo(entity);
                }
            }
            if (!this.sentSpikeEvent) {
                level().broadcastEntityEvent(this, (byte) 4);
                this.sentSpikeEvent = true;
            }
            int i3 = this.lifeTicks - 1;
            this.lifeTicks = i3;
            if (i3 < 0) {
                discard();
            }
        }
    }

    private void dealDamageTo(final LivingEntity entity) {
        LivingEntity currentOwner = getOwner();
        if (!entity.isAlive() || entity.isInvulnerable() || entity == currentOwner) {
            return;
        }
        if (currentOwner == null) {
            entity.hurt(damageSources().magic(), 6.0f);
        } else if (currentOwner.isAlliedTo(entity)) {
        } else {
            DamageSource damageSource = damageSources().indirectMagic(this, currentOwner);
            Level level = level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                if (entity.hurtServer(serverLevel, damageSource, 6.0f)) {
                    EnchantmentHelper.doPostAttackEffects(serverLevel, entity, damageSource);
                }
            }
        }
    }

    @Override // net.minecraft.world.entity.Entity
    public void handleEntityEvent(final byte id) {
        super.handleEntityEvent(id);
        if (id == 4) {
            this.clientSideAttackStarted = true;
            if (!isSilent()) {
                level().playLocalSound(getX(), getY(), getZ(), SoundEvents.EVOKER_FANGS_ATTACK, getSoundSource(), 1.0f, (this.random.nextFloat() * 0.2f) + 0.85f, false);
            }
        }
    }

    public float getAnimationProgress(final float a) {
        if (!this.clientSideAttackStarted) {
            return 0.0f;
        }
        int remainingLife = this.lifeTicks - 2;
        if (remainingLife <= 0) {
            return 1.0f;
        }
        return 1.0f - ((remainingLife - a) / 20.0f);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        return false;
    }
}
