package net.minecraft.world.entity;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/Leashable.class */
public interface Leashable {
    public static final String LEASH_TAG = "leash";
    public static final double LEASH_TOO_FAR_DIST = 12.0d;
    public static final double LEASH_ELASTIC_DIST = 6.0d;
    public static final double MAXIMUM_ALLOWED_LEASHED_DIST = 16.0d;
    public static final float SPRING_DAMPENING = 0.7f;
    public static final double TORSIONAL_ELASTICITY = 10.0d;
    public static final double STIFFNESS = 0.11d;
    public static final Vec3 AXIS_SPECIFIC_ELASTICITY = new Vec3(0.8d, 0.2d, 0.8d);
    public static final List<Vec3> ENTITY_ATTACHMENT_POINT = ImmutableList.of(new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, 0.5d));
    public static final List<Vec3> LEASHER_ATTACHMENT_POINT = ImmutableList.of(new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
    public static final List<Vec3> SHARED_QUAD_ATTACHMENT_POINTS = ImmutableList.of(new Vec3(-0.5d, 0.5d, 0.5d), new Vec3(-0.5d, 0.5d, -0.5d), new Vec3(0.5d, 0.5d, -0.5d), new Vec3(0.5d, 0.5d, 0.5d));

    LeashData getLeashData();

    void setLeashData(LeashData leashData);

    default boolean isLeashed() {
        return (getLeashData() == null || getLeashData().leashHolder == null) ? false : true;
    }

    default boolean mayBeLeashed() {
        return getLeashData() != null;
    }

    default boolean canHaveALeashAttachedTo(final Entity entity) {
        if (this == entity || leashDistanceTo(entity) > leashSnapDistance()) {
            return false;
        }
        return canBeLeashed();
    }

    default double leashDistanceTo(final Entity entity) {
        return entity.getBoundingBox().getCenter().distanceTo(((Entity) this).getBoundingBox().getCenter());
    }

    default boolean canBeLeashed() {
        return true;
    }

    default void setDelayedLeashHolderId(final int entityId) {
        setLeashData(new LeashData(entityId));
        dropLeash((Entity) this, false, false);
    }

    default void readLeashData(final ValueInput input) {
        LeashData newLeashData = (LeashData) input.read(LEASH_TAG, LeashData.CODEC).orElse(null);
        if (getLeashData() != null && newLeashData == null) {
            removeLeash();
        }
        setLeashData(newLeashData);
    }

    default void writeLeashData(final ValueOutput output, final LeashData leashData) {
        output.storeNullable(LEASH_TAG, LeashData.CODEC, leashData);
    }

    private static <E extends Entity & Leashable> void restoreLeashFromSave(final E entity, final LeashData leashData) {
        if (leashData.delayedLeashInfo != null) {
            Level level = entity.level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel) level;
                Optional<UUID> leashUuid = leashData.delayedLeashInfo.left();
                Optional<BlockPos> pos = leashData.delayedLeashInfo.right();
                if (leashUuid.isPresent()) {
                    Entity leasher = serverLevel.getEntity(leashUuid.get());
                    if (leasher != null) {
                        setLeashedTo(entity, leasher, true);
                        return;
                    }
                } else if (pos.isPresent()) {
                    setLeashedTo(entity, LeashFenceKnotEntity.getOrCreateKnot(serverLevel, pos.get()), true);
                    return;
                }
                if (entity.tickCount > 100) {
                    entity.spawnAtLocation(serverLevel, Items.LEAD);
                    entity.setLeashData(null);
                }
            }
        }
    }

    default void dropLeash() {
        dropLeash((Entity) this, true, true);
    }

    default void removeLeash() {
        dropLeash((Entity) this, true, false);
    }

    default void onLeashRemoved() {
    }

    private static <E extends Entity & Leashable> void dropLeash(final E entity, final boolean sendPacket, final boolean dropLead) {
        LeashData leashData = entity.getLeashData();
        if (leashData != null && leashData.leashHolder != null) {
            entity.setLeashData(null);
            entity.onLeashRemoved();
            Level level = entity.level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                if (dropLead) {
                    entity.spawnAtLocation(level2, Items.LEAD);
                }
                if (sendPacket) {
                    level2.getChunkSource().sendToTrackingPlayers(entity, new ClientboundSetEntityLinkPacket(entity, null));
                }
                leashData.leashHolder.notifyLeasheeRemoved(entity);
            }
        }
    }

    static <E extends Entity & Leashable> void tickLeash(final ServerLevel level, final E entity) {
        LeashData leashData = entity.getLeashData();
        if (leashData != null && leashData.delayedLeashInfo != null) {
            restoreLeashFromSave(entity, leashData);
        }
        if (leashData == null || leashData.leashHolder == null) {
            return;
        }
        if (!entity.canInteractWithLevel() || !leashData.leashHolder.canInteractWithLevel()) {
            if (((Boolean) level.getGameRules().get(GameRules.ENTITY_DROPS)).booleanValue()) {
                entity.dropLeash();
            } else {
                entity.removeLeash();
            }
        }
        Entity leashHolder = entity.getLeashHolder();
        if (leashHolder != null && leashHolder.level() == entity.level()) {
            double distanceTo = entity.leashDistanceTo(leashHolder);
            entity.whenLeashedTo(leashHolder);
            if (distanceTo > entity.leashSnapDistance()) {
                level.playSound((Entity) null, leashHolder.getX(), leashHolder.getY(), leashHolder.getZ(), SoundEvents.LEAD_BREAK, SoundSource.NEUTRAL);
                entity.leashTooFarBehaviour();
            } else if (distanceTo > (entity.leashElasticDistance() - leashHolder.getBbWidth()) - entity.getBbWidth() && entity.checkElasticInteractions(leashHolder, leashData)) {
                entity.onElasticLeashPull();
            } else {
                entity.closeRangeLeashBehaviour(leashHolder);
            }
            entity.setYRot((float) (entity.getYRot() - leashData.angularMomentum));
            leashData.angularMomentum *= angularFriction(entity);
        }
    }

    default void onElasticLeashPull() {
        Entity entity = (Entity) this;
        entity.checkFallDistanceAccumulation();
    }

    default double leashSnapDistance() {
        return 12.0d;
    }

    default double leashElasticDistance() {
        return 6.0d;
    }

    static <E extends Entity & Leashable> float angularFriction(final E entity) {
        if (entity.onGround()) {
            return entity.level().getBlockState(entity.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.91f;
        }
        if (entity.isInLiquid()) {
            return 0.8f;
        }
        return 0.91f;
    }

    default void whenLeashedTo(final Entity leashHolder) {
        leashHolder.notifyLeashHolder(this);
    }

    default void leashTooFarBehaviour() {
        dropLeash();
    }

    default void closeRangeLeashBehaviour(final Entity leashHolder) {
    }

    default boolean checkElasticInteractions(final Entity leashHolder, final LeashData leashData) {
        boolean quadConnection = leashHolder.supportQuadLeashAsHolder() && supportQuadLeash();
        List<Wrench> wrenches = computeElasticInteraction((Entity) this, leashHolder, quadConnection ? SHARED_QUAD_ATTACHMENT_POINTS : ENTITY_ATTACHMENT_POINT, quadConnection ? SHARED_QUAD_ATTACHMENT_POINTS : LEASHER_ATTACHMENT_POINT);
        if (wrenches.isEmpty()) {
            return false;
        }
        Wrench result = Wrench.accumulate(wrenches).scale(quadConnection ? 0.25d : 1.0d);
        leashData.angularMomentum += 10.0d * result.torque();
        Vec3 relativeVelocityToLeasher = getHolderMovement(leashHolder).subtract(((Entity) this).getKnownMovement());
        ((Entity) this).addDeltaMovement(result.force().multiply(AXIS_SPECIFIC_ELASTICITY).add(relativeVelocityToLeasher.scale(0.11d)));
        return true;
    }

    private static Vec3 getHolderMovement(final Entity leashHolder) {
        if (leashHolder instanceof Mob) {
            Mob mob = (Mob) leashHolder;
            if (mob.isNoAi()) {
                return Vec3.ZERO;
            }
        }
        return leashHolder.getKnownMovement();
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static <E extends Entity & Leashable> List<Wrench> computeElasticInteraction(final E entity, final Entity leashHolder, final List<Vec3> entityAttachmentPoints, final List<Vec3> leasherAttachmentPoints) {
        double slackDistance = entity.leashElasticDistance();
        Vec3 currentMovement = getHolderMovement(entity);
        float entityYRot = entity.getYRot() * 0.017453292f;
        Vec3 entityDimensions = new Vec3(entity.getBbWidth(), entity.getBbHeight(), entity.getBbWidth());
        float leashHolderYRot = leashHolder.getYRot() * 0.017453292f;
        Vec3 leasherDimensions = new Vec3(leashHolder.getBbWidth(), leashHolder.getBbHeight(), leashHolder.getBbWidth());
        List<Wrench> wrenches = new ArrayList<>();
        for (int i = 0; i < entityAttachmentPoints.size(); i++) {
            Vec3 entityAttachVector = entityAttachmentPoints.get(i).multiply(entityDimensions).yRot(-entityYRot);
            Vec3 entityAttachPos = entity.position().add(entityAttachVector);
            Vec3 leasherAttachVector = leasherAttachmentPoints.get(i).multiply(leasherDimensions).yRot(-leashHolderYRot);
            Vec3 leasherAttachPos = leashHolder.position().add(leasherAttachVector);
            Optional<Wrench> computeDampenedSpringInteraction = computeDampenedSpringInteraction(leasherAttachPos, entityAttachPos, slackDistance, currentMovement, entityAttachVector);
            Objects.requireNonNull(wrenches);
            computeDampenedSpringInteraction.ifPresent((v1) -> {
                r1.add(v1);
            });
        }
        return wrenches;
    }

    private static Optional<Wrench> computeDampenedSpringInteraction(final Vec3 pivotPoint, final Vec3 objectPosition, final double springSlack, final Vec3 objectMotion, final Vec3 leverArm) {
        double distance = objectPosition.distanceTo(pivotPoint);
        if (distance < springSlack) {
            return Optional.empty();
        }
        Vec3 displacement = pivotPoint.subtract(objectPosition).normalize().scale(distance - springSlack);
        double torque = Wrench.torqueFromForce(leverArm, displacement);
        boolean sameDirectionToMovement = objectMotion.dot(displacement) >= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        if (sameDirectionToMovement) {
            displacement = displacement.scale(0.30000001192092896d);
        }
        return Optional.of(new Wrench(displacement, torque));
    }

    default boolean supportQuadLeash() {
        return false;
    }

    default Vec3[] getQuadLeashOffsets() {
        return createQuadLeashOffsets((Entity) this, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.5d, 0.5d, 0.5d);
    }

    static Vec3[] createQuadLeashOffsets(final Entity entity, final double frontOffset, final double frontBack, final double leftRight, final double height) {
        float width = entity.getBbWidth();
        double frontOffsetScaled = frontOffset * width;
        double frontBackScaled = frontBack * width;
        double leftRightScaled = leftRight * width;
        double heightScaled = height * entity.getBbHeight();
        return new Vec3[]{new Vec3(-leftRightScaled, heightScaled, frontBackScaled + frontOffsetScaled), new Vec3(-leftRightScaled, heightScaled, (-frontBackScaled) + frontOffsetScaled), new Vec3(leftRightScaled, heightScaled, (-frontBackScaled) + frontOffsetScaled), new Vec3(leftRightScaled, heightScaled, frontBackScaled + frontOffsetScaled)};
    }

    default Vec3 getLeashOffset(final float partialTicks) {
        return getLeashOffset();
    }

    default Vec3 getLeashOffset() {
        Entity entity = (Entity) this;
        return new Vec3(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, entity.getEyeHeight(), entity.getBbWidth() * 0.4f);
    }

    default void setLeashedTo(final Entity holder, final boolean synch) {
        if (this == holder) {
            return;
        }
        setLeashedTo((Entity) this, holder, synch);
    }

    private static <E extends Entity & Leashable> void setLeashedTo(final E entity, final Entity holder, final boolean synch) {
        LeashData leashData = entity.getLeashData();
        if (leashData == null) {
            entity.setLeashData(new LeashData(holder));
        } else {
            Entity oldHolder = leashData.leashHolder;
            leashData.setLeashHolder(holder);
            if (oldHolder != null && oldHolder != holder) {
                oldHolder.notifyLeasheeRemoved(entity);
            }
        }
        if (synch) {
            Level level = entity.level();
            if (level instanceof ServerLevel) {
                ServerLevel level2 = (ServerLevel) level;
                level2.getChunkSource().sendToTrackingPlayers(entity, new ClientboundSetEntityLinkPacket(entity, holder));
            }
        }
        if (entity.isPassenger()) {
            entity.stopRiding();
        }
    }

    default Entity getLeashHolder() {
        return getLeashHolder((Entity) this);
    }

    private static <E extends Entity & Leashable> Entity getLeashHolder(final E entity) {
        LeashData leashData = entity.getLeashData();
        if (leashData == null) {
            return null;
        }
        Entity ntt = entity.level().getEntity(leashData.delayedLeashHolderId);
        if (leashData.delayedLeashHolderId != 0 && entity.level().isClientSide() && ntt != null) {
            leashData.setLeashHolder(ntt);
        }
        return leashData.leashHolder;
    }

    static List<Leashable> leashableLeashedTo(final Entity entity) {
        return leashableInArea(entity, l -> {
            return l.getLeashHolder() == entity;
        });
    }

    static List<Leashable> leashableInArea(final Entity entity, final Predicate<Leashable> test) {
        return leashableInArea(entity.level(), entity.getBoundingBox().getCenter(), test);
    }

    static List<Leashable> leashableInArea(final Level level, final Vec3 pos, final Predicate<Leashable> test) {
        AABB scanArea = AABB.ofSize(pos, 32.0d, 32.0d, 32.0d);
        Stream stream = level.getEntitiesOfClass(Entity.class, scanArea, e -> {
            if (e instanceof Leashable) {
                Leashable leashable = (Leashable) e;
                if (test.test(leashable)) {
                    return true;
                }
            }
            return false;
        }).stream();
        Objects.requireNonNull(Leashable.class);
        return stream.map((v1) -> {
            return r1.cast(v1);
        }).toList();
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/Leashable$LeashData.class */
    public static final class LeashData {
        public static final Codec<LeashData> CODEC = Codec.xor(UUIDUtil.CODEC.fieldOf(Entity.TAG_UUID).codec(), BlockPos.CODEC).xmap(LeashData::new, data -> {
            Entity patt0$temp = data.leashHolder;
            if (patt0$temp instanceof LeashFenceKnotEntity) {
                LeashFenceKnotEntity leashKnot = (LeashFenceKnotEntity) patt0$temp;
                return Either.right(leashKnot.getPos());
            } else if (data.leashHolder != null) {
                return Either.left(data.leashHolder.getUUID());
            } else {
                return (Either) Objects.requireNonNull(data.delayedLeashInfo, "Invalid LeashData had no attachment");
            }
        });
        private int delayedLeashHolderId;
        public Entity leashHolder;
        public Either<UUID, BlockPos> delayedLeashInfo;
        public double angularMomentum;

        private LeashData(final Either<UUID, BlockPos> delayedLeashInfo) {
            this.delayedLeashInfo = delayedLeashInfo;
        }

        private LeashData(final Entity entity) {
            this.leashHolder = entity;
        }

        private LeashData(final int entityId) {
            this.delayedLeashHolderId = entityId;
        }

        public void setLeashHolder(final Entity leashHolder) {
            this.leashHolder = leashHolder;
            this.delayedLeashInfo = null;
            this.delayedLeashHolderId = 0;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/entity/Leashable$Wrench.class */
    public static final class Wrench extends Record {
        private final Vec3 force;
        private final double torque;
        public static final Wrench ZERO = new Wrench(Vec3.ZERO, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.Leashable.Wrench.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Leashable.Wrench.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.Leashable.Wrench.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Leashable.Wrench.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.Leashable.Wrench.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.Leashable.Wrench.equals(java.lang.Object):boolean");
        }

        public Wrench(Vec3 force, double torque) {
            this.force = force;
            this.torque = torque;
        }

        public Vec3 force() {
            return this.force;
        }

        public double torque() {
            return this.torque;
        }

        public static double torqueFromForce(final Vec3 leverArm, final Vec3 force) {
            return (leverArm.z * force.x) - (leverArm.x * force.z);
        }

        public static Wrench accumulate(final List<Wrench> wrenches) {
            if (wrenches.isEmpty()) {
                return ZERO;
            }
            double x = 0.0d;
            double y = 0.0d;
            double z = 0.0d;
            double t = 0.0d;
            for (Wrench wrench : wrenches) {
                Vec3 force = wrench.force;
                x += force.x;
                y += force.y;
                z += force.z;
                t += wrench.torque;
            }
            return new Wrench(new Vec3(x, y, z), t);
        }

        public Wrench scale(final double scale) {
            return new Wrench(this.force.scale(scale), this.torque * scale);
        }
    }
}
