package net.minecraft.world.entity.boss.enderdragon;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.DragonFlightHistory;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.BinaryHeap;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/entity/boss/enderdragon/EnderDragon.class */
public class EnderDragon extends Mob implements Enemy {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(EnderDragon.class, EntityDataSerializers.INT);
    private static final TargetingConditions CRYSTAL_DESTROY_TARGETING = TargetingConditions.forCombat().range(64.0d);
    private static final int GROWL_INTERVAL_MIN = 200;
    private static final int GROWL_INTERVAL_MAX = 400;
    private static final float SITTING_ALLOWED_DAMAGE_PERCENTAGE = 0.25f;
    private static final String DRAGON_DEATH_TIME_KEY = "DragonDeathTime";
    private static final String DRAGON_PHASE_KEY = "DragonPhase";
    private static final String SITTING_DAMAGE_RECEIVED_KEY = "sitting_damage_received";
    private static final int DEFAULT_DEATH_TIME = 0;
    public final DragonFlightHistory flightHistory;
    private final EnderDragonPart[] subEntities;
    public final EnderDragonPart head;
    private final EnderDragonPart neck;
    private final EnderDragonPart body;
    private final EnderDragonPart tail1;
    private final EnderDragonPart tail2;
    private final EnderDragonPart tail3;
    private final EnderDragonPart wing1;
    private final EnderDragonPart wing2;
    public float oFlapTime;
    public float flapTime;
    public boolean inWall;
    public int dragonDeathTime;
    public float yRotA;
    public EndCrystal nearestCrystal;
    private EnderDragonFight dragonFight;
    private BlockPos fightOrigin;
    private final EnderDragonPhaseManager phaseManager;
    private int growlTime;
    private float sittingDamageReceived;
    private final Node[] nodes;
    private final int[] nodeAdjacency;
    private final BinaryHeap openSet;

    public EnderDragon(final EntityType<? extends EnderDragon> type, final Level level) {
        super(EntityTypes.ENDER_DRAGON, level);
        this.flightHistory = new DragonFlightHistory();
        this.dragonDeathTime = 0;
        this.fightOrigin = BlockPos.ZERO;
        this.growlTime = 100;
        this.nodes = new Node[24];
        this.nodeAdjacency = new int[24];
        this.openSet = new BinaryHeap();
        this.head = new EnderDragonPart(this, PartNames.HEAD, 1.0f, 1.0f);
        this.neck = new EnderDragonPart(this, PartNames.NECK, 3.0f, 3.0f);
        this.body = new EnderDragonPart(this, PartNames.BODY, 5.0f, 3.0f);
        this.tail1 = new EnderDragonPart(this, PartNames.TAIL, 2.0f, 2.0f);
        this.tail2 = new EnderDragonPart(this, PartNames.TAIL, 2.0f, 2.0f);
        this.tail3 = new EnderDragonPart(this, PartNames.TAIL, 2.0f, 2.0f);
        this.wing1 = new EnderDragonPart(this, "wing", 4.0f, 2.0f);
        this.wing2 = new EnderDragonPart(this, "wing", 4.0f, 2.0f);
        this.subEntities = new EnderDragonPart[]{this.head, this.neck, this.body, this.tail1, this.tail2, this.tail3, this.wing1, this.wing2};
        setHealth(getMaxHealth());
        this.noPhysics = true;
        this.phaseManager = new EnderDragonPhaseManager(this);
    }

    public void setDragonFight(final EnderDragonFight fight) {
        this.dragonFight = fight;
    }

    public void setFightOrigin(final BlockPos fightOrigin) {
        this.fightOrigin = fightOrigin;
    }

    public BlockPos getFightOrigin() {
        return this.fightOrigin;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 200.0d).add(Attributes.CAMERA_DISTANCE, 16.0d);
    }

    @Override // net.minecraft.world.entity.Entity
    public boolean isFlapping() {
        float flap = Mth.cos(this.flapTime * 6.2831855f);
        float oldFlap = Mth.cos(this.oFlapTime * 6.2831855f);
        return oldFlap <= -0.3f && flap >= -0.3f;
    }

    @Override // net.minecraft.world.entity.Entity
    public void onFlap() {
        if (level().isClientSide() && !isSilent()) {
            level().playLocalSound(getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_FLAP, getSoundSource(), 5.0f, 0.8f + (this.random.nextFloat() * 0.3f), false);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_PHASE, Integer.valueOf(EnderDragonPhase.HOVERING.getId()));
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public void aiStep() {
        EnderDragonFight maybeOurFight;
        processFlappingMovement();
        if (level().isClientSide()) {
            setHealth(getHealth());
            if (!isSilent() && !this.phaseManager.getCurrentPhase().isSitting()) {
                int i = this.growlTime - 1;
                this.growlTime = i;
                if (i < 0) {
                    level().playLocalSound(getX(), getY(), getZ(), SoundEvents.ENDER_DRAGON_GROWL, getSoundSource(), 2.5f, 0.8f + (this.random.nextFloat() * 0.3f), false);
                    this.growlTime = 200 + this.random.nextInt(200);
                }
            }
        }
        if (this.dragonFight == null) {
            Level level = level();
            if ((level instanceof ServerLevel) && (maybeOurFight = ((ServerLevel) level).getDragonFight()) != null && getUUID().equals(maybeOurFight.dragonUUID())) {
                this.dragonFight = maybeOurFight;
            }
        }
        this.oFlapTime = this.flapTime;
        if (isDeadOrDying()) {
            float xo = (this.random.nextFloat() - 0.5f) * 8.0f;
            float yo = (this.random.nextFloat() - 0.5f) * 4.0f;
            float zo = (this.random.nextFloat() - 0.5f) * 8.0f;
            level().addParticle(ParticleTypes.EXPLOSION, getX() + xo, getY() + 2.0d + yo, getZ() + zo, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            return;
        }
        checkCrystals();
        Vec3 movement = getDeltaMovement();
        float flapSpeed = (0.2f / ((((float) movement.horizontalDistance()) * 10.0f) + 1.0f)) * ((float) Math.pow(2.0d, movement.y));
        if (this.phaseManager.getCurrentPhase().isSitting()) {
            this.flapTime += 0.1f;
        } else if (this.inWall) {
            this.flapTime += flapSpeed * 0.5f;
        } else {
            this.flapTime += flapSpeed;
        }
        setYRot(Mth.wrapDegrees(getYRot()));
        if (isNoAi()) {
            this.flapTime = 0.5f;
            return;
        }
        this.flightHistory.record(getY(), getYRot());
        Level level2 = level();
        if (!(level2 instanceof ServerLevel)) {
            this.phaseManager.getCurrentPhase().doClientTick();
        } else {
            ServerLevel level3 = (ServerLevel) level2;
            DragonPhaseInstance currentPhase = this.phaseManager.getCurrentPhase();
            currentPhase.doServerTick(level3);
            if (this.phaseManager.getCurrentPhase() != currentPhase) {
                currentPhase = this.phaseManager.getCurrentPhase();
                currentPhase.doServerTick(level3);
            }
            Vec3 targetLocation = currentPhase.getFlyTargetLocation();
            if (targetLocation != null) {
                double xdd = targetLocation.x - getX();
                double ydd = targetLocation.y - getY();
                double zdd = targetLocation.z - getZ();
                double distToTarget = (xdd * xdd) + (ydd * ydd) + (zdd * zdd);
                float max = currentPhase.getFlySpeed();
                double horizontalDist = Math.sqrt((xdd * xdd) + (zdd * zdd));
                if (horizontalDist > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                    ydd = Math.clamp(ydd / horizontalDist, -max, max);
                }
                addDeltaMovement(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, ydd * 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
                setYRot(Mth.wrapDegrees(getYRot()));
                Vec3 aim = targetLocation.subtract(getX(), getY(), getZ()).normalize();
                Vec3 dir = new Vec3(Mth.sin(getYRot() * 0.017453292f), getDeltaMovement().y, -Mth.cos(getYRot() * 0.017453292f)).normalize();
                float dot = Math.max((((float) dir.dot(aim)) + 0.5f) / 1.5f, 0.0f);
                if (Math.abs(xdd) > 9.999999747378752E-6d || Math.abs(zdd) > 9.999999747378752E-6d) {
                    float yRotD = Math.clamp(Mth.wrapDegrees((180.0f - (((float) Mth.atan2(xdd, zdd)) * 57.295776f)) - getYRot()), -50.0f, 50.0f);
                    this.yRotA *= 0.8f;
                    this.yRotA += yRotD * currentPhase.getTurnSpeed();
                    setYRot(getYRot() + (this.yRotA * 0.1f));
                }
                float span = (float) (2.0d / (distToTarget + 1.0d));
                moveRelative(0.06f * ((dot * span) + (1.0f - span)), new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -1.0d));
                if (this.inWall) {
                    move(MoverType.SELF, getDeltaMovement().scale(0.800000011920929d));
                } else {
                    move(MoverType.SELF, getDeltaMovement());
                }
                Vec3 actual = getDeltaMovement().normalize();
                double slide = 0.8d + ((0.15d * (actual.dot(dir) + 1.0d)) / 2.0d);
                setDeltaMovement(getDeltaMovement().multiply(slide, 0.9100000262260437d, slide));
            }
        }
        if (!level().isClientSide()) {
            applyEffectsFromBlocks();
        }
        this.yBodyRot = getYRot();
        Vec3[] oldPos = new Vec3[this.subEntities.length];
        for (int i2 = 0; i2 < this.subEntities.length; i2++) {
            oldPos[i2] = new Vec3(this.subEntities[i2].getX(), this.subEntities[i2].getY(), this.subEntities[i2].getZ());
        }
        float tilt = ((float) (this.flightHistory.get(5).y() - this.flightHistory.get(10).y())) * 10.0f * 0.017453292f;
        float ccTilt = Mth.cos(tilt);
        float ssTilt = Mth.sin(tilt);
        float rot1 = getYRot() * 0.017453292f;
        float ss1 = Mth.sin(rot1);
        float cc1 = Mth.cos(rot1);
        tickPart(this.body, ss1 * 0.5f, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (-cc1) * 0.5f);
        tickPart(this.wing1, cc1 * 4.5f, 2.0d, ss1 * 4.5f);
        tickPart(this.wing2, cc1 * (-4.5f), 2.0d, ss1 * (-4.5f));
        Level level4 = level();
        if (level4 instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level4;
            if (!wasHurtRecently()) {
                knockBack(serverLevel, serverLevel.getEntities(this, this.wing1.getBoundingBox().inflate(4.0d, 2.0d, 4.0d).move(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                knockBack(serverLevel, serverLevel.getEntities(this, this.wing2.getBoundingBox().inflate(4.0d, 2.0d, 4.0d).move(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -2.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                hurt(serverLevel, serverLevel.getEntities(this, this.head.getBoundingBox().inflate(1.0d), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                hurt(serverLevel, serverLevel.getEntities(this, this.neck.getBoundingBox().inflate(1.0d), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
            }
        }
        float ss2 = Mth.sin((getYRot() * 0.017453292f) - (this.yRotA * 0.01f));
        float cc2 = Mth.cos((getYRot() * 0.017453292f) - (this.yRotA * 0.01f));
        float yOffset = getHeadYOffset();
        tickPart(this.head, ss2 * 6.5f * ccTilt, yOffset + (ssTilt * 6.5f), (-cc2) * 6.5f * ccTilt);
        tickPart(this.neck, ss2 * 5.5f * ccTilt, yOffset + (ssTilt * 5.5f), (-cc2) * 5.5f * ccTilt);
        DragonFlightHistory.Sample p1 = this.flightHistory.get(5);
        for (int i3 = 0; i3 < 3; i3++) {
            EnderDragonPart part = null;
            if (i3 == 0) {
                part = this.tail1;
            }
            if (i3 == 1) {
                part = this.tail2;
            }
            if (i3 == 2) {
                part = this.tail3;
            }
            DragonFlightHistory.Sample p0 = this.flightHistory.get(12 + (i3 * 2));
            float rot = (getYRot() * 0.017453292f) + (rotWrap(p0.yRot() - p1.yRot()) * 0.017453292f);
            float ss = Mth.sin(rot);
            float cc = Mth.cos(rot);
            float dd = (i3 + 1) * 2.0f;
            tickPart(part, (-((ss1 * 1.5f) + (ss * dd))) * ccTilt, ((p0.y() - p1.y()) - ((dd + 1.5f) * ssTilt)) + 1.5d, ((cc1 * 1.5f) + (cc * dd)) * ccTilt);
        }
        Level level5 = level();
        if (level5 instanceof ServerLevel) {
            ServerLevel level6 = (ServerLevel) level5;
            this.inWall = checkWalls(level6, this.head.getBoundingBox()) | checkWalls(level6, this.neck.getBoundingBox()) | checkWalls(level6, this.body.getBoundingBox());
            if (this.dragonFight != null) {
                this.dragonFight.updateDragon(this);
            }
        }
        for (int i4 = 0; i4 < this.subEntities.length; i4++) {
            this.subEntities[i4].xo = oldPos[i4].x;
            this.subEntities[i4].yo = oldPos[i4].y;
            this.subEntities[i4].zo = oldPos[i4].z;
            this.subEntities[i4].xOld = oldPos[i4].x;
            this.subEntities[i4].yOld = oldPos[i4].y;
            this.subEntities[i4].zOld = oldPos[i4].z;
        }
    }

    private void tickPart(final EnderDragonPart part, final double x, final double y, final double z) {
        part.setPos(getX() + x, getY() + y, getZ() + z);
    }

    private float getHeadYOffset() {
        if (this.phaseManager.getCurrentPhase().isSitting()) {
            return -1.0f;
        }
        DragonFlightHistory.Sample p0 = this.flightHistory.get(5);
        DragonFlightHistory.Sample p1 = this.flightHistory.get(0);
        return (float) (p0.y() - p1.y());
    }

    private void checkCrystals() {
        if (this.nearestCrystal != null) {
            if (this.nearestCrystal.isRemoved()) {
                this.nearestCrystal = null;
            } else if (this.tickCount % 10 == 0 && getHealth() < getMaxHealth()) {
                setHealth(getHealth() + 1.0f);
            }
        }
        if (this.random.nextInt(10) == 0) {
            List<EndCrystal> crystals = level().getEntitiesOfClass(EndCrystal.class, getBoundingBox().inflate(32.0d));
            EndCrystal nearest = null;
            double distance = Double.MAX_VALUE;
            for (EndCrystal crystal : crystals) {
                double dist = crystal.distanceToSqr(this);
                if (dist < distance) {
                    distance = dist;
                    nearest = crystal;
                }
            }
            this.nearestCrystal = nearest;
        }
    }

    private void knockBack(final ServerLevel serverLevel, final List<Entity> entities) {
        double xm = (this.body.getBoundingBox().minX + this.body.getBoundingBox().maxX) / 2.0d;
        double zm = (this.body.getBoundingBox().minZ + this.body.getBoundingBox().maxZ) / 2.0d;
        for (Entity entity : entities) {
            if (entity instanceof LivingEntity) {
                LivingEntity livingTarget = (LivingEntity) entity;
                double xd = entity.getX() - xm;
                double zd = entity.getZ() - zm;
                double dd = Math.max((xd * xd) + (zd * zd), 0.1d);
                entity.push((xd / dd) * 4.0d, 0.20000000298023224d, (zd / dd) * 4.0d);
                if (!this.phaseManager.getCurrentPhase().isSitting() && livingTarget.getLastHurtByMobTimestamp() < entity.tickCount - 2 && doTeamsAllowDamage(livingTarget)) {
                    DamageSource damageSource = damageSources().mobAttack(this);
                    entity.hurtServer(serverLevel, damageSource, 5.0f);
                    EnchantmentHelper.doPostAttackEffects(serverLevel, entity, damageSource);
                }
            }
        }
    }

    private void hurt(final ServerLevel level, final List<Entity> entities) {
        for (Entity target : entities) {
            if ((target instanceof LivingEntity) && doTeamsAllowDamage(target)) {
                DamageSource damageSource = damageSources().mobAttack(this);
                target.hurtServer(level, damageSource, 10.0f);
                EnchantmentHelper.doPostAttackEffects(level, target, damageSource);
            }
        }
    }

    private float rotWrap(final double d) {
        return (float) Mth.wrapDegrees(d);
    }

    private boolean checkWalls(final ServerLevel level, final AABB bb) {
        int x0 = Mth.floor(bb.minX);
        int y0 = Mth.floor(bb.minY);
        int z0 = Mth.floor(bb.minZ);
        int x1 = Mth.floor(bb.maxX);
        int y1 = Mth.floor(bb.maxY);
        int z1 = Mth.floor(bb.maxZ);
        boolean hitWall = false;
        boolean destroyedBlock = false;
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    BlockPos blockPos = new BlockPos(x, y, z);
                    BlockState state = level.getBlockState(blockPos);
                    if (!state.isAir() && !state.is((TagKey) BlockTags.DRAGON_TRANSPARENT)) {
                        if (!((Boolean) level.getGameRules().get(GameRules.MOB_GRIEFING)).booleanValue() || state.is((TagKey) BlockTags.DRAGON_IMMUNE)) {
                            hitWall = true;
                        } else {
                            destroyedBlock = level.removeBlock(blockPos, false) || destroyedBlock;
                        }
                    }
                }
            }
        }
        if (destroyedBlock) {
            BlockPos randomPos = new BlockPos(x0 + this.random.nextInt((x1 - x0) + 1), y0 + this.random.nextInt((y1 - y0) + 1), z0 + this.random.nextInt((z1 - z0) + 1));
            level.levelEvent(LevelEvent.PARTICLES_DRAGON_BLOCK_BREAK, randomPos, 0);
        }
        return hitWall;
    }

    public boolean hurt(final ServerLevel level, final EnderDragonPart part, final DamageSource source, float damage) {
        if (this.phaseManager.getCurrentPhase().getPhase() == EnderDragonPhase.DYING) {
            return false;
        }
        float damage2 = this.phaseManager.getCurrentPhase().onHurt(source, damage);
        if (part != this.head && part != this.neck) {
            damage2 = (damage2 / 4.0f) + Math.min(damage2, 1.0f);
        }
        if (damage2 < 0.01f) {
            return false;
        }
        if ((source.getEntity() instanceof Player) || source.is(DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS)) {
            float healthBefore = getHealth();
            reallyHurt(level, source, damage2);
            if (this.phaseManager.getCurrentPhase().isSitting()) {
                this.sittingDamageReceived = (this.sittingDamageReceived + healthBefore) - getHealth();
                if (this.sittingDamageReceived > 0.25f * getMaxHealth()) {
                    this.sittingDamageReceived = 0.0f;
                    this.phaseManager.setPhase(EnderDragonPhase.TAKEOFF);
                    return true;
                }
                return true;
            }
            return true;
        }
        return true;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
        return hurt(level, this.body, source, damage);
    }

    protected void reallyHurt(final ServerLevel level, final DamageSource source, final float damage) {
        super.hurtServer(level, source, damage);
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected void handleKillingBlow() {
        if (!this.phaseManager.getCurrentPhase().isSitting()) {
            setHealth(1.0f);
            this.phaseManager.setPhase(EnderDragonPhase.DYING);
        }
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public void knockback(final double power, final double xd, final double zd, final DamageSource source, final float damage, final boolean comesFromEffect) {
        if (this.phaseManager.getCurrentPhase().isSitting()) {
            return;
        }
        super.knockback(power, xd, zd, source, damage, comesFromEffect);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void kill(final ServerLevel level) {
        remove(Entity.RemovalReason.KILLED);
        gameEvent(GameEvent.ENTITY_DIE);
        if (this.dragonFight != null) {
            this.dragonFight.updateDragon(this);
            this.dragonFight.setDragonKilled(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public void tickDeath() {
        EnderDragonPart[] enderDragonPartArr;
        if (this.dragonFight != null) {
            this.dragonFight.updateDragon(this);
        }
        this.dragonDeathTime++;
        if (this.dragonDeathTime >= 180 && this.dragonDeathTime <= 200) {
            float xo = (this.random.nextFloat() - 0.5f) * 8.0f;
            float yo = (this.random.nextFloat() - 0.5f) * 4.0f;
            float zo = (this.random.nextFloat() - 0.5f) * 8.0f;
            level().addParticle(ParticleTypes.EXPLOSION_EMITTER, getX() + xo, getY() + 2.0d + yo, getZ() + zo, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        int xpCount = 500;
        if (this.dragonFight != null && !this.dragonFight.hasPreviouslyKilledDragon()) {
            xpCount = 12000;
        }
        Level level = level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel) level;
            if (this.dragonDeathTime > 150 && this.dragonDeathTime % 5 == 0 && ((Boolean) level2.getGameRules().get(GameRules.MOB_DROPS)).booleanValue()) {
                ExperienceOrb.award(level2, position(), Mth.floor(xpCount * 0.08f));
            }
            if (this.dragonDeathTime == 1 && !isSilent()) {
                level2.globalLevelEvent(1028, blockPosition(), 0);
            }
        }
        Vec3 deathMove = new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.10000000149011612d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        move(MoverType.SELF, deathMove);
        for (EnderDragonPart dragonPart : this.subEntities) {
            dragonPart.setOldPosAndRot();
            dragonPart.setPos(dragonPart.position().add(deathMove));
        }
        if (this.dragonDeathTime >= 200) {
            Level level3 = level();
            if (level3 instanceof ServerLevel) {
                ServerLevel level4 = (ServerLevel) level3;
                if (((Boolean) level4.getGameRules().get(GameRules.MOB_DROPS)).booleanValue()) {
                    ExperienceOrb.award(level4, position(), Mth.floor(xpCount * 0.2f));
                }
                if (this.dragonFight != null) {
                    this.dragonFight.setDragonKilled(this);
                }
                remove(Entity.RemovalReason.KILLED);
                gameEvent(GameEvent.ENTITY_DIE);
            }
        }
    }

    public int findClosestNode() {
        int nodeX;
        int nodeZ;
        if (this.nodes[0] == null) {
            for (int i = 0; i < 24; i++) {
                int yAdjustment = 5;
                int multiplier = i;
                if (i < 12) {
                    nodeX = Mth.floor(60.0f * Mth.cos(2.0f * ((-3.1415927f) + (0.2617994f * multiplier))));
                    nodeZ = Mth.floor(60.0f * Mth.sin(2.0f * ((-3.1415927f) + (0.2617994f * multiplier))));
                } else if (i < 20) {
                    int multiplier2 = multiplier - 12;
                    nodeX = Mth.floor(40.0f * Mth.cos(2.0f * ((-3.1415927f) + (0.3926991f * multiplier2))));
                    nodeZ = Mth.floor(40.0f * Mth.sin(2.0f * ((-3.1415927f) + (0.3926991f * multiplier2))));
                    yAdjustment = 5 + 10;
                } else {
                    int multiplier3 = multiplier - 20;
                    nodeX = Mth.floor(20.0f * Mth.cos(2.0f * ((-3.1415927f) + (0.7853982f * multiplier3))));
                    nodeZ = Mth.floor(20.0f * Mth.sin(2.0f * ((-3.1415927f) + (0.7853982f * multiplier3))));
                }
                int nodeY = Math.max(73, level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(nodeX, 0, nodeZ)).getY() + yAdjustment);
                this.nodes[i] = new Node(nodeX, nodeY, nodeZ);
            }
            this.nodeAdjacency[0] = 6146;
            this.nodeAdjacency[1] = 8197;
            this.nodeAdjacency[2] = 8202;
            this.nodeAdjacency[3] = 16404;
            this.nodeAdjacency[4] = 32808;
            this.nodeAdjacency[5] = 32848;
            this.nodeAdjacency[6] = 65696;
            this.nodeAdjacency[7] = 131392;
            this.nodeAdjacency[8] = 131712;
            this.nodeAdjacency[9] = 263424;
            this.nodeAdjacency[10] = 526848;
            this.nodeAdjacency[11] = 525313;
            this.nodeAdjacency[12] = 1581057;
            this.nodeAdjacency[13] = 3166214;
            this.nodeAdjacency[14] = 2138120;
            this.nodeAdjacency[15] = 6373424;
            this.nodeAdjacency[16] = 4358208;
            this.nodeAdjacency[17] = 12910976;
            this.nodeAdjacency[18] = 9044480;
            this.nodeAdjacency[19] = 9706496;
            this.nodeAdjacency[20] = 15216640;
            this.nodeAdjacency[21] = 13688832;
            this.nodeAdjacency[22] = 11763712;
            this.nodeAdjacency[23] = 8257536;
        }
        return findClosestNode(getX(), getY(), getZ());
    }

    public int findClosestNode(final double tX, final double tY, final double tZ) {
        float closestDist = 10000.0f;
        int closestIndex = 0;
        Node currentPos = new Node(Mth.floor(tX), Mth.floor(tY), Mth.floor(tZ));
        int startIndex = 0;
        startIndex = (this.dragonFight == null || this.dragonFight.aliveCrystals() == 0) ? 12 : 12;
        for (int i = startIndex; i < 24; i++) {
            if (this.nodes[i] != null) {
                float dist = this.nodes[i].distanceToSqr(currentPos);
                if (dist < closestDist) {
                    closestDist = dist;
                    closestIndex = i;
                }
            }
        }
        return closestIndex;
    }

    public Path findPath(final int startIndex, final int endIndex, final Node finalNode) {
        for (int i = 0; i < 24; i++) {
            Node node = this.nodes[i];
            node.closed = false;
            node.f = 0.0f;
            node.g = 0.0f;
            node.h = 0.0f;
            node.cameFrom = null;
            node.heapIdx = -1;
        }
        Node from = this.nodes[startIndex];
        Node to = this.nodes[endIndex];
        from.g = 0.0f;
        from.h = from.distanceTo(to);
        from.f = from.h;
        this.openSet.clear();
        this.openSet.insert(from);
        Node closest = from;
        int minimumNodeIndex = 0;
        minimumNodeIndex = (this.dragonFight == null || this.dragonFight.aliveCrystals() == 0) ? 12 : 12;
        while (!this.openSet.isEmpty()) {
            Node openNode = this.openSet.pop();
            if (openNode.equals(to)) {
                if (finalNode != null) {
                    finalNode.cameFrom = to;
                    to = finalNode;
                }
                return reconstructPath(from, to);
            }
            if (openNode.distanceTo(to) < closest.distanceTo(to)) {
                closest = openNode;
            }
            openNode.closed = true;
            int xIndex = 0;
            int i2 = 0;
            while (true) {
                if (i2 < 24) {
                    if (this.nodes[i2] != openNode) {
                        i2++;
                    } else {
                        xIndex = i2;
                        break;
                    }
                } else {
                    break;
                }
            }
            for (int i3 = minimumNodeIndex; i3 < 24; i3++) {
                if ((this.nodeAdjacency[xIndex] & (1 << i3)) > 0) {
                    Node adjacentNode = this.nodes[i3];
                    if (!adjacentNode.closed) {
                        float tentativeGScore = openNode.g + openNode.distanceTo(adjacentNode);
                        if (!adjacentNode.inOpenSet() || tentativeGScore < adjacentNode.g) {
                            adjacentNode.cameFrom = openNode;
                            adjacentNode.g = tentativeGScore;
                            adjacentNode.h = adjacentNode.distanceTo(to);
                            if (adjacentNode.inOpenSet()) {
                                this.openSet.changeCost(adjacentNode, adjacentNode.g + adjacentNode.h);
                            } else {
                                adjacentNode.f = adjacentNode.g + adjacentNode.h;
                                this.openSet.insert(adjacentNode);
                            }
                        }
                    }
                }
            }
        }
        if (closest == from) {
            return null;
        }
        LOGGER.debug("Failed to find path from {} to {}", Integer.valueOf(startIndex), Integer.valueOf(endIndex));
        if (finalNode != null) {
            finalNode.cameFrom = closest;
            closest = finalNode;
        }
        return reconstructPath(from, closest);
    }

    private Path reconstructPath(final Node from, final Node to) {
        List<Node> nodes = new ArrayList<>();
        Node node = to;
        nodes.add(0, node);
        while (node.cameFrom != null) {
            node = node.cameFrom;
            nodes.add(0, node);
        }
        return new Path(nodes, new BlockPos(to.x, to.y, to.z), true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(DRAGON_PHASE_KEY, this.phaseManager.getCurrentPhase().getPhase().getId());
        output.putInt(DRAGON_DEATH_TIME_KEY, this.dragonDeathTime);
        output.putFloat(SITTING_DAMAGE_RECEIVED_KEY, this.sittingDamageReceived);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getInt(DRAGON_PHASE_KEY).ifPresent(phaseId -> {
            this.phaseManager.setPhase(EnderDragonPhase.getById(phaseId.intValue()));
        });
        this.dragonDeathTime = input.getIntOr(DRAGON_DEATH_TIME_KEY, 0);
        this.sittingDamageReceived = input.getFloatOr(SITTING_DAMAGE_RECEIVED_KEY, 0.0f);
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.Entity
    public void checkDespawn() {
    }

    public EnderDragonPart[] getSubEntities() {
        return this.subEntities;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean isPickable() {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.Mob
    public SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected SoundEvent getHurtSound(final DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.entity.LivingEntity
    public float getSoundVolume() {
        return 5.0f;
    }

    public Vec3 getHeadLookVector(final float a) {
        Vec3 result;
        DragonPhaseInstance phaseInstance = this.phaseManager.getCurrentPhase();
        EnderDragonPhase<? extends DragonPhaseInstance> phase = phaseInstance.getPhase();
        if (phase == EnderDragonPhase.LANDING || phase == EnderDragonPhase.TAKEOFF) {
            BlockPos egg = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EnderDragonFight.getPodiumLocation(this.fightOrigin));
            float dist = Math.max(((float) Math.sqrt(egg.distToCenterSqr(position()))) / 4.0f, 1.0f);
            float yOffset = 6.0f / dist;
            float xRotOld = getXRot();
            setXRot((-yOffset) * 1.5f * 5.0f);
            result = getViewVector(a);
            setXRot(xRotOld);
        } else if (phaseInstance.isSitting()) {
            float xRotOld2 = getXRot();
            setXRot(-45.0f);
            result = getViewVector(a);
            setXRot(xRotOld2);
        } else {
            result = getViewVector(a);
        }
        return result;
    }

    public void onCrystalDestroyed(final ServerLevel level, final EndCrystal crystal, final BlockPos pos, final DamageSource source) {
        Player player;
        Entity entity = source.getEntity();
        if (entity instanceof Player) {
            Player playerSource = (Player) entity;
            player = playerSource;
        } else {
            player = level.getNearestPlayer(CRYSTAL_DESTROY_TARGETING, pos.getX(), pos.getY(), pos.getZ());
        }
        if (crystal == this.nearestCrystal) {
            hurt(level, this.head, damageSources().explosion(crystal, player), 10.0f);
        }
        this.phaseManager.getCurrentPhase().onCrystalDestroyed(crystal, pos, source, player);
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity, net.minecraft.network.syncher.SyncedDataHolder
    public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
        if (DATA_PHASE.equals(accessor) && level().isClientSide()) {
            this.phaseManager.setPhase(EnderDragonPhase.getById(((Integer) getEntityData().get(DATA_PHASE)).intValue()));
        }
        super.onSyncedDataUpdated(accessor);
    }

    public EnderDragonPhaseManager getPhaseManager() {
        return this.phaseManager;
    }

    public EnderDragonFight getDragonFight() {
        return this.dragonFight;
    }

    @Override // net.minecraft.world.entity.LivingEntity
    public boolean addEffect(final MobEffectInstance newEffect, final Entity source) {
        return false;
    }

    @Override // net.minecraft.world.entity.Entity
    protected boolean canRide(final Entity vehicle) {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public boolean canUsePortal(final boolean ignorePassenger) {
        return false;
    }

    @Override // net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        EnderDragonPart[] subEntities = getSubEntities();
        for (int i = 0; i < subEntities.length; i++) {
            subEntities[i].setId(i + packet.getId() + 1);
        }
    }

    @Override // net.minecraft.world.entity.Mob, net.minecraft.world.entity.LivingEntity
    public boolean canAttack(final LivingEntity target) {
        return target.canBeSeenAsEnemy();
    }

    @Override // net.minecraft.world.entity.LivingEntity
    protected float sanitizeScale(final float scale) {
        return 1.0f;
    }

    @Override // net.minecraft.world.entity.Entity
    public MoveSimulationType getMoveSimulationType() {
        if (isDeadOrDying()) {
            return MoveSimulationType.SERVER_AND_CLIENT;
        }
        return super.getMoveSimulationType();
    }
}
