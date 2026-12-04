package net.minecraft.world.entity.vehicle.minecart;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/NewMinecartBehavior.class */
public class NewMinecartBehavior extends MinecartBehavior {
    public static final int POS_ROT_LERP_TICKS = 3;
    public static final double ON_RAIL_Y_OFFSET = 0.1d;
    public static final double OPPOSING_SLOPES_REST_AT_SPEED_THRESHOLD = 0.005d;
    private StepPartialTicks cacheIndexAlpha;
    private int cachedLerpDelay;
    private float cachedPartialTick;
    private int lerpDelay;
    public final List<MinecartStep> lerpSteps;
    public final List<MinecartStep> currentLerpSteps;
    public double currentLerpStepsTotalWeight;
    public MinecartStep oldLerp;

    /* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/NewMinecartBehavior$MinecartStep.class */
    public static final class MinecartStep extends Record {
        private final Vec3 position;
        private final Vec3 movement;
        private final float yRot;
        private final float xRot;
        private final float weight;
        public static final StreamCodec<ByteBuf, MinecartStep> STREAM_CODEC = StreamCodec.composite(Vec3.STREAM_CODEC, (v0) -> {
            return v0.position();
        }, Vec3.STREAM_CODEC, (v0) -> {
            return v0.movement();
        }, ByteBufCodecs.ROTATION_BYTE, (v0) -> {
            return v0.yRot();
        }, ByteBufCodecs.ROTATION_BYTE, (v0) -> {
            return v0.xRot();
        }, ByteBufCodecs.FLOAT, (v0) -> {
            return v0.weight();
        }, (v1, v2, v3, v4, v5) -> {
            return new MinecartStep(v1, v2, v3, v4, v5);
        });
        public static final MinecartStep ZERO = new MinecartStep(Vec3.ZERO, Vec3.ZERO, 0.0f, 0.0f, 0.0f);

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.MinecartStep.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.MinecartStep.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.MinecartStep.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.MinecartStep.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.MinecartStep.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.MinecartStep.equals(java.lang.Object):boolean");
        }

        public MinecartStep(Vec3 position, Vec3 movement, float yRot, float xRot, float weight) {
            this.position = position;
            this.movement = movement;
            this.yRot = yRot;
            this.xRot = xRot;
            this.weight = weight;
        }

        public Vec3 position() {
            return this.position;
        }

        public Vec3 movement() {
            return this.movement;
        }

        public float yRot() {
            return this.yRot;
        }

        public float xRot() {
            return this.xRot;
        }

        public float weight() {
            return this.weight;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/NewMinecartBehavior$TrackIteration.class */
    public static class TrackIteration {
        public double movementLeft = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        public boolean firstIteration = true;
        public boolean hasGainedSlopeSpeed = false;
        public boolean hasHalted = false;
        public boolean hasBoosted = false;

        private TrackIteration() {
        }

        public boolean shouldIterate() {
            return this.firstIteration || this.movementLeft > 9.999999747378752E-6d;
        }
    }

    public NewMinecartBehavior(final AbstractMinecart minecart) {
        super(minecart);
        this.lerpDelay = 0;
        this.lerpSteps = new ArrayList();
        this.currentLerpSteps = new ArrayList();
        this.currentLerpStepsTotalWeight = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        this.oldLerp = MinecartStep.ZERO;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public void tick() {
        Level level = level();
        if (!(level instanceof ServerLevel)) {
            lerpClientPositionAndRotation();
            boolean onRails = BaseRailBlock.isRail(level().getBlockState(this.minecart.getCurrentBlockPosOrRailBelow()));
            this.minecart.setOnRails(onRails);
            return;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        BlockPos pos = this.minecart.getCurrentBlockPosOrRailBelow();
        BlockState state = level().getBlockState(pos);
        if (this.minecart.isFirstTick()) {
            this.minecart.setOnRails(BaseRailBlock.isRail(state));
            adjustToRails(pos, state, true);
        }
        this.minecart.applyGravity();
        this.minecart.moveAlongTrack(serverLevel);
    }

    private void lerpClientPositionAndRotation() {
        int i = this.lerpDelay - 1;
        this.lerpDelay = i;
        if (i <= 0) {
            setOldLerpValues();
            this.currentLerpSteps.clear();
            if (!this.lerpSteps.isEmpty()) {
                this.currentLerpSteps.addAll(this.lerpSteps);
                this.lerpSteps.clear();
                this.currentLerpStepsTotalWeight = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
                for (MinecartStep minecartStep : this.currentLerpSteps) {
                    this.currentLerpStepsTotalWeight += minecartStep.weight;
                }
                this.lerpDelay = this.currentLerpStepsTotalWeight == RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE ? 0 : 3;
            }
        }
        if (cartHasPosRotLerp()) {
            setPos(getCartLerpPosition(1.0f));
            setDeltaMovement(getCartLerpMovements(1.0f));
            setXRot(getCartLerpXRot(1.0f));
            setYRot(getCartLerpYRot(1.0f));
        }
    }

    public void setOldLerpValues() {
        this.oldLerp = new MinecartStep(position(), getDeltaMovement(), getYRot(), getXRot(), 0.0f);
    }

    public boolean cartHasPosRotLerp() {
        return !this.currentLerpSteps.isEmpty();
    }

    public float getCartLerpXRot(final float partialTicks) {
        StepPartialTicks currentStepPartialTicks = getCurrentLerpStep(partialTicks);
        return Mth.rotLerp(currentStepPartialTicks.partialTicksInStep, currentStepPartialTicks.previousStep.xRot, currentStepPartialTicks.currentStep.xRot);
    }

    public float getCartLerpYRot(final float partialTicks) {
        StepPartialTicks currentStepPartialTicks = getCurrentLerpStep(partialTicks);
        return Mth.rotLerp(currentStepPartialTicks.partialTicksInStep, currentStepPartialTicks.previousStep.yRot, currentStepPartialTicks.currentStep.yRot);
    }

    public Vec3 getCartLerpPosition(final float partialTicks) {
        StepPartialTicks currentStepPartialTicks = getCurrentLerpStep(partialTicks);
        return Mth.lerp(currentStepPartialTicks.partialTicksInStep, currentStepPartialTicks.previousStep.position, currentStepPartialTicks.currentStep.position);
    }

    public Vec3 getCartLerpMovements(final float partialTicks) {
        StepPartialTicks currentStepPartialTicks = getCurrentLerpStep(partialTicks);
        return Mth.lerp(currentStepPartialTicks.partialTicksInStep, currentStepPartialTicks.previousStep.movement, currentStepPartialTicks.currentStep.movement);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/vehicle/minecart/NewMinecartBehavior$StepPartialTicks.class */
    public static final class StepPartialTicks extends Record {
        private final float partialTicksInStep;
        private final MinecartStep currentStep;
        private final MinecartStep previousStep;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.StepPartialTicks.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.StepPartialTicks.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.StepPartialTicks.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.StepPartialTicks.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.StepPartialTicks.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior.StepPartialTicks.equals(java.lang.Object):boolean");
        }

        private StepPartialTicks(float partialTicksInStep, MinecartStep currentStep, MinecartStep previousStep) {
            this.partialTicksInStep = partialTicksInStep;
            this.currentStep = currentStep;
            this.previousStep = previousStep;
        }

        public float partialTicksInStep() {
            return this.partialTicksInStep;
        }

        public MinecartStep currentStep() {
            return this.currentStep;
        }

        public MinecartStep previousStep() {
            return this.previousStep;
        }
    }

    private StepPartialTicks getCurrentLerpStep(final float partialTick) {
        if (partialTick == this.cachedPartialTick && this.lerpDelay == this.cachedLerpDelay && this.cacheIndexAlpha != null) {
            return this.cacheIndexAlpha;
        }
        float alpha = ((3 - this.lerpDelay) + partialTick) / 3.0f;
        float countUp = 0.0f;
        float indexedPartialTick = 1.0f;
        boolean foundIndex = false;
        int index = 0;
        while (true) {
            if (index >= this.currentLerpSteps.size()) {
                break;
            }
            float weight = this.currentLerpSteps.get(index).weight;
            if (weight > 0.0f) {
                countUp += weight;
                if (countUp >= this.currentLerpStepsTotalWeight * alpha) {
                    float current = countUp - weight;
                    indexedPartialTick = (float) (((alpha * this.currentLerpStepsTotalWeight) - current) / weight);
                    foundIndex = true;
                    break;
                }
            }
            index++;
        }
        if (!foundIndex) {
            index = this.currentLerpSteps.size() - 1;
        }
        MinecartStep currentStep = this.currentLerpSteps.get(index);
        MinecartStep previousStep = index > 0 ? this.currentLerpSteps.get(index - 1) : this.oldLerp;
        this.cacheIndexAlpha = new StepPartialTicks(indexedPartialTick, currentStep, previousStep);
        this.cachedLerpDelay = this.lerpDelay;
        this.cachedPartialTick = partialTick;
        return this.cacheIndexAlpha;
    }

    public void adjustToRails(final BlockPos targetBlockPos, final BlockState currentState, final boolean instant) {
        Vec3 targetPosition;
        if (!BaseRailBlock.isRail(currentState)) {
            return;
        }
        RailShape shape = (RailShape) currentState.getValue(((BaseRailBlock) currentState.getBlock()).getShapeProperty());
        Pair<Vec3i, Vec3i> exits = AbstractMinecart.exits(shape);
        Vec3 exit0 = new Vec3((Vec3i) exits.getFirst()).scale(0.5d);
        Vec3 exit1 = new Vec3((Vec3i) exits.getSecond()).scale(0.5d);
        Vec3 horizontalOutDirection = exit0.horizontal();
        Vec3 horizontalInDirection = exit1.horizontal();
        if ((getDeltaMovement().length() > 9.999999747378752E-6d && getDeltaMovement().dot(horizontalOutDirection) < getDeltaMovement().dot(horizontalInDirection)) || isDecending(horizontalInDirection, shape)) {
            horizontalOutDirection = horizontalInDirection;
            horizontalInDirection = horizontalOutDirection;
        }
        float yRot = 180.0f - ((float) ((Math.atan2(horizontalOutDirection.z, horizontalOutDirection.x) * 180.0d) / 3.141592653589793d));
        float yRot2 = yRot + (this.minecart.isFlipped() ? 180.0f : 0.0f);
        Vec3 previousPosition = position();
        boolean inCorner = (exit0.x() == exit1.x() || exit0.z() == exit1.z()) ? false : true;
        if (inCorner) {
            Vec3 from0to1 = exit1.subtract(exit0);
            Vec3 from0toPos = previousPosition.subtract(Vec3.atBottomCenterOf(targetBlockPos)).subtract(exit0);
            Vec3 travelVectorFrom0 = from0to1.scale(from0to1.dot(from0toPos) / from0to1.dot(from0to1));
            targetPosition = Vec3.atBottomCenterOf(targetBlockPos).add(exit0).add(travelVectorFrom0);
            float yRot3 = 180.0f - ((float) ((Math.atan2(travelVectorFrom0.z, travelVectorFrom0.x) * 180.0d) / 3.141592653589793d));
            yRot2 = yRot3 + (this.minecart.isFlipped() ? 180.0f : 0.0f);
        } else {
            boolean zSnap = exit0.subtract(exit1).x != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            boolean xSnap = exit0.subtract(exit1).z != RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            targetPosition = new Vec3(xSnap ? Vec3.atCenterOf(targetBlockPos).x : previousPosition.x, targetBlockPos.getY(), zSnap ? Vec3.atCenterOf(targetBlockPos).z : previousPosition.z);
        }
        Vec3 diffFromBlock = targetPosition.subtract(previousPosition);
        setPos(previousPosition.add(diffFromBlock));
        float xRot = 0.0f;
        boolean inHill = exit0.y() != exit1.y();
        if (inHill) {
            Vec3 inPosition = Vec3.atBottomCenterOf(targetBlockPos).add(horizontalInDirection);
            double horizontalDistanceFromIn = inPosition.distanceTo(position());
            setPos(position().add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, horizontalDistanceFromIn + 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
            xRot = this.minecart.isFlipped() ? 45.0f : -45.0f;
        } else {
            setPos(position().add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE));
        }
        setRotation(yRot2, xRot);
        double adjustDistance = previousPosition.distanceTo(position());
        if (adjustDistance > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            this.lerpSteps.add(new MinecartStep(position(), getDeltaMovement(), getYRot(), getXRot(), instant ? 0.0f : (float) adjustDistance));
        }
    }

    private void setRotation(float yRot, float xRot) {
        double yRotDiff = Math.abs(yRot - getYRot());
        if (yRotDiff >= 175.0d && yRotDiff <= 185.0d) {
            this.minecart.setFlipped(!this.minecart.isFlipped());
            yRot -= 180.0f;
            xRot *= -1.0f;
        }
        setXRot(Math.clamp(xRot, -45.0f, 45.0f) % 360.0f);
        setYRot(yRot % 360.0f);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public void moveAlongTrack(final ServerLevel level) {
        TrackIteration trackIteration = new TrackIteration();
        while (trackIteration.shouldIterate() && this.minecart.isAlive()) {
            Vec3 initialStepDeltaMovement = getDeltaMovement();
            BlockPos currentPos = this.minecart.getCurrentBlockPosOrRailBelow();
            BlockState currentState = level().getBlockState(currentPos);
            boolean onRails = BaseRailBlock.isRail(currentState);
            if (this.minecart.isOnRails() != onRails) {
                this.minecart.setOnRails(onRails);
                adjustToRails(currentPos, currentState, false);
            }
            if (onRails) {
                this.minecart.resetFallDistance();
                this.minecart.setOldPosAndRot();
                if (currentState.is((BlockState) Blocks.ACTIVATOR_RAIL)) {
                    this.minecart.activateMinecart(level, currentPos.getX(), currentPos.getY(), currentPos.getZ(), ((Boolean) currentState.getValue(PoweredRailBlock.POWERED)).booleanValue());
                }
                RailShape shape = (RailShape) currentState.getValue(((BaseRailBlock) currentState.getBlock()).getShapeProperty());
                Vec3 newDeltaMovement = calculateTrackSpeed(level, initialStepDeltaMovement.horizontal(), trackIteration, currentPos, currentState, shape);
                if (trackIteration.firstIteration) {
                    trackIteration.movementLeft = newDeltaMovement.horizontalDistance();
                } else {
                    trackIteration.movementLeft += newDeltaMovement.horizontalDistance() - initialStepDeltaMovement.horizontalDistance();
                }
                setDeltaMovement(newDeltaMovement);
                trackIteration.movementLeft = this.minecart.makeStepAlongTrack(currentPos, shape, trackIteration.movementLeft);
            } else {
                this.minecart.comeOffTrack(level);
                trackIteration.movementLeft = RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            }
            Vec3 stepPosition = position();
            Vec3 stepDelta = stepPosition.subtract(this.minecart.oldPosition());
            double stepLength = stepDelta.length();
            if (stepLength > 9.999999747378752E-6d) {
                if (stepDelta.horizontalDistanceSqr() > 9.999999747378752E-6d) {
                    float yRot = 180.0f - ((float) ((Math.atan2(stepDelta.z, stepDelta.x) * 180.0d) / 3.141592653589793d));
                    float xRot = (!this.minecart.onGround() || this.minecart.isOnRails()) ? 90.0f - ((float) ((Math.atan2(stepDelta.horizontalDistance(), stepDelta.y) * 180.0d) / 3.141592653589793d)) : 0.0f;
                    setRotation(yRot + (this.minecart.isFlipped() ? 180.0f : 0.0f), xRot * (this.minecart.isFlipped() ? -1.0f : 1.0f));
                } else if (!this.minecart.isOnRails()) {
                    setXRot(this.minecart.onGround() ? 0.0f : Mth.rotLerp(0.2f, getXRot(), 0.0f));
                }
                this.lerpSteps.add(new MinecartStep(stepPosition, getDeltaMovement(), getYRot(), getXRot(), (float) Math.min(stepLength, getMaxSpeed(level))));
            } else if (initialStepDeltaMovement.horizontalDistanceSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                this.lerpSteps.add(new MinecartStep(stepPosition, getDeltaMovement(), getYRot(), getXRot(), 1.0f));
            }
            if (stepLength > 9.999999747378752E-6d || trackIteration.firstIteration) {
                this.minecart.applyEffectsFromBlocks();
                this.minecart.applyEffectsFromBlocks();
            }
            trackIteration.firstIteration = false;
        }
    }

    private Vec3 calculateTrackSpeed(final ServerLevel level, final Vec3 deltaMovement, final TrackIteration trackIteration, final BlockPos currentPos, final BlockState currentState, final RailShape shape) {
        Vec3 newDeltaMovement = deltaMovement;
        if (!trackIteration.hasGainedSlopeSpeed) {
            Vec3 slopedDeltaMovement = calculateSlopeSpeed(newDeltaMovement, shape);
            if (slopedDeltaMovement.horizontalDistanceSqr() != newDeltaMovement.horizontalDistanceSqr()) {
                trackIteration.hasGainedSlopeSpeed = true;
                newDeltaMovement = slopedDeltaMovement;
            }
        }
        if (trackIteration.firstIteration) {
            Vec3 playerInputMovement = calculatePlayerInputSpeed(newDeltaMovement);
            if (playerInputMovement.horizontalDistanceSqr() != newDeltaMovement.horizontalDistanceSqr()) {
                trackIteration.hasHalted = true;
                newDeltaMovement = playerInputMovement;
            }
        }
        if (!trackIteration.hasHalted) {
            Vec3 haltedDeltaMovement = calculateHaltTrackSpeed(newDeltaMovement, currentState);
            if (haltedDeltaMovement.horizontalDistanceSqr() != newDeltaMovement.horizontalDistanceSqr()) {
                trackIteration.hasHalted = true;
                newDeltaMovement = haltedDeltaMovement;
            }
        }
        if (trackIteration.firstIteration) {
            newDeltaMovement = this.minecart.applyNaturalSlowdown(newDeltaMovement);
            if (newDeltaMovement.lengthSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
                double speed = Math.min(newDeltaMovement.length(), this.minecart.getMaxSpeed(level));
                newDeltaMovement = newDeltaMovement.normalize().scale(speed);
            }
        }
        if (!trackIteration.hasBoosted) {
            Vec3 boostedDeltaMovement = calculateBoostTrackSpeed(newDeltaMovement, currentPos, currentState);
            if (boostedDeltaMovement.horizontalDistanceSqr() != newDeltaMovement.horizontalDistanceSqr()) {
                trackIteration.hasBoosted = true;
                newDeltaMovement = boostedDeltaMovement;
            }
        }
        return newDeltaMovement;
    }

    private Vec3 calculateSlopeSpeed(final Vec3 deltaMovement, final RailShape shape) {
        double slideSpeed = Math.max(0.0078125d, deltaMovement.horizontalDistance() * 0.02d);
        if (this.minecart.isInWater()) {
            slideSpeed *= 0.2d;
        }
        switch (shape) {
            case ASCENDING_EAST:
                return deltaMovement.add(-slideSpeed, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            case ASCENDING_WEST:
                return deltaMovement.add(slideSpeed, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            case ASCENDING_NORTH:
                return deltaMovement.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, slideSpeed);
            case ASCENDING_SOUTH:
                return deltaMovement.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -slideSpeed);
            default:
                return deltaMovement;
        }
    }

    private Vec3 calculatePlayerInputSpeed(final Vec3 deltaMovement) {
        Entity firstPassenger = this.minecart.getFirstPassenger();
        if (!(firstPassenger instanceof ServerPlayer)) {
            return deltaMovement;
        }
        ServerPlayer player = (ServerPlayer) firstPassenger;
        Vec3 moveIntent = player.getLastClientMoveIntent();
        if (moveIntent.lengthSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            Vec3 riderMovement = moveIntent.normalize();
            double ownDist = deltaMovement.horizontalDistanceSqr();
            if (riderMovement.lengthSqr() > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE && ownDist < 0.01d) {
                return deltaMovement.add(new Vec3(riderMovement.x, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, riderMovement.z).normalize().scale(0.001d));
            }
        }
        return deltaMovement;
    }

    private Vec3 calculateHaltTrackSpeed(final Vec3 deltaMovement, final BlockState state) {
        if (!state.is((BlockState) Blocks.POWERED_RAIL) || ((Boolean) state.getValue(PoweredRailBlock.POWERED)).booleanValue()) {
            return deltaMovement;
        }
        if (deltaMovement.length() < 0.03d) {
            return Vec3.ZERO;
        }
        return deltaMovement.scale(0.5d);
    }

    private Vec3 calculateBoostTrackSpeed(final Vec3 deltaMovement, final BlockPos pos, final BlockState state) {
        if (!state.is((BlockState) Blocks.POWERED_RAIL) || !((Boolean) state.getValue(PoweredRailBlock.POWERED)).booleanValue()) {
            return deltaMovement;
        }
        if (deltaMovement.length() > 0.01d) {
            return deltaMovement.normalize().scale(deltaMovement.length() + 0.06d);
        }
        Vec3 powerDirection = this.minecart.getRedstoneDirection(pos);
        if (powerDirection.lengthSqr() <= RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE) {
            return deltaMovement;
        }
        return powerDirection.scale(deltaMovement.length() + 0.2d);
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public double stepAlongTrack(final BlockPos pos, final RailShape shape, double movementLeft) {
        double movementLeft2;
        if (movementLeft < 9.999999747378752E-6d) {
            return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
        Vec3 oldPosition = position();
        Pair<Vec3i, Vec3i> exits = AbstractMinecart.exits(shape);
        Vec3i exit0 = (Vec3i) exits.getFirst();
        Vec3i exit1 = (Vec3i) exits.getSecond();
        Vec3 movement = getDeltaMovement().horizontal();
        if (movement.length() < 9.999999747378752E-6d) {
            setDeltaMovement(Vec3.ZERO);
            return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
        boolean inHill = exit0.getY() != exit1.getY();
        Vec3 horizontalInDirection = new Vec3(exit1).scale(0.5d).horizontal();
        Vec3 horizontalOutDirection = new Vec3(exit0).scale(0.5d).horizontal();
        if (movement.dot(horizontalOutDirection) < movement.dot(horizontalInDirection)) {
            horizontalOutDirection = horizontalInDirection;
        }
        Vec3 outPosition = Vec3.atBottomCenterOf(pos).add(horizontalOutDirection).add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.1d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE).add(horizontalOutDirection.normalize().scale(9.999999747378752E-6d));
        if (inHill && !isDecending(movement, shape)) {
            outPosition = outPosition.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 1.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        Vec3 towardsOut = outPosition.subtract(position()).normalize();
        Vec3 movement2 = towardsOut.scale(movement.length() / towardsOut.horizontalDistance());
        Vec3 newPosition = oldPosition.add(movement2.normalize().scale(movementLeft * (inHill ? Mth.SQRT_OF_TWO : 1.0f)));
        if (oldPosition.distanceToSqr(outPosition) <= oldPosition.distanceToSqr(newPosition)) {
            movementLeft2 = outPosition.subtract(newPosition).horizontalDistance();
            newPosition = outPosition;
        } else {
            movementLeft2 = 0.0d;
        }
        this.minecart.move(MoverType.SELF, newPosition.subtract(oldPosition));
        BlockState newBlockState = level().getBlockState(BlockPos.containing(newPosition));
        if (inHill) {
            if (BaseRailBlock.isRail(newBlockState)) {
                RailShape newRailShape = (RailShape) newBlockState.getValue(((BaseRailBlock) newBlockState.getBlock()).getShapeProperty());
                if (restAtVShape(shape, newRailShape)) {
                    return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
                }
            }
            double horizontalDistanceFromOut = outPosition.horizontal().distanceTo(position().horizontal());
            double projectYPos = outPosition.y + (isDecending(movement2, shape) ? horizontalDistanceFromOut : -horizontalDistanceFromOut);
            if (position().y < projectYPos) {
                setPos(position().x, projectYPos, position().z);
            }
        }
        if (position().distanceTo(oldPosition) < 9.999999747378752E-6d && newPosition.distanceTo(oldPosition) > 9.999999747378752E-6d) {
            setDeltaMovement(Vec3.ZERO);
            return RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
        }
        setDeltaMovement(movement2);
        return movementLeft2;
    }

    private boolean restAtVShape(final RailShape currentRailShape, final RailShape newRailShape) {
        if (getDeltaMovement().lengthSqr() < 0.005d && newRailShape.isSlope() && isDecending(getDeltaMovement(), currentRailShape) && !isDecending(getDeltaMovement(), newRailShape)) {
            setDeltaMovement(Vec3.ZERO);
            return true;
        }
        return false;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public double getMaxSpeed(final ServerLevel level) {
        return (((Integer) level.getGameRules().get(GameRules.MAX_MINECART_SPEED)).intValue() * (this.minecart.isInWater() ? 0.5d : 1.0d)) / 20.0d;
    }

    private boolean isDecending(final Vec3 movement, final RailShape shape) {
        switch (shape) {
            case ASCENDING_EAST:
                return movement.x < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            case ASCENDING_WEST:
                return movement.x > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            case ASCENDING_NORTH:
                return movement.z > RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            case ASCENDING_SOUTH:
                return movement.z < RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE;
            default:
                return false;
        }
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public double getSlowdownFactor() {
        return this.minecart.isVehicle() ? 0.997d : 0.975d;
    }

    @Override // net.minecraft.world.entity.vehicle.minecart.MinecartBehavior
    public boolean pushAndPickupEntities() {
        boolean pickedUp = pickupEntities(this.minecart.getBoundingBox().inflate(0.2d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, 0.2d));
        if (this.minecart.horizontalCollision || this.minecart.verticalCollision) {
            boolean pushed = pushEntities(this.minecart.getBoundingBox().inflate(1.0E-7d));
            return pickedUp && !pushed;
        }
        return false;
    }

    public boolean pickupEntities(final AABB hitbox) {
        if (this.minecart.isRideable() && !this.minecart.isVehicle()) {
            List<Entity> entities = level().getEntities(this.minecart, hitbox, EntitySelector.pushableBy(this.minecart));
            if (!entities.isEmpty()) {
                for (Entity entity : entities) {
                    if (!(entity instanceof Player) && !(entity instanceof IronGolem) && !(entity instanceof AbstractMinecart) && !this.minecart.isVehicle() && !entity.isPassenger()) {
                        boolean pickedUp = entity.startRiding(this.minecart);
                        if (pickedUp) {
                            return true;
                        }
                    }
                }
                return false;
            }
            return false;
        }
        return false;
    }

    public boolean pushEntities(final AABB hitbox) {
        boolean pushed = false;
        if (this.minecart.isRideable()) {
            List<Entity> entities = level().getEntities(this.minecart, hitbox, EntitySelector.pushableBy(this.minecart));
            if (!entities.isEmpty()) {
                for (Entity entity : entities) {
                    if ((entity instanceof Player) || (entity instanceof IronGolem) || (entity instanceof AbstractMinecart) || this.minecart.isVehicle() || entity.isPassenger()) {
                        entity.push(this.minecart);
                        pushed = true;
                    }
                }
            }
        } else {
            for (Entity entity2 : level().getEntities(this.minecart, hitbox)) {
                if (!this.minecart.hasPassenger(entity2) && entity2.isPushable() && (entity2 instanceof AbstractMinecart)) {
                    entity2.push(this.minecart);
                    pushed = true;
                }
            }
        }
        return pushed;
    }
}
