package net.minecraft.world.entity;

import java.util.List;
import java.util.Objects;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.util.ArrayListDeque;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/world/entity/SteppedInterpolationHandler.class */
public class SteppedInterpolationHandler extends AbstractInterpolationHandler {
    private final InterpolationData interpolationData;
    private final int updateInterval;

    private SteppedInterpolationHandler(final Entity entity, final int interpolationSteps) {
        super(entity, interpolationSteps);
        this.interpolationData = new InterpolationData();
        this.updateInterval = entity.getType().updateInterval();
    }

    private SteppedInterpolationHandler(final Entity entity) {
        super(entity, entity.getType().updateInterval());
        this.interpolationData = new InterpolationData();
        this.updateInterval = this.interpolationSteps;
    }

    public static InterpolationHandler create(final Entity entity, final int interpolationSteps) {
        if (entity.level().isClientSide()) {
            return new SteppedInterpolationHandler(entity, interpolationSteps);
        }
        return new SteppedInterpolationTracker(entity);
    }

    public static InterpolationHandler create(final Entity entity) {
        if (entity.level().isClientSide()) {
            return new SteppedInterpolationHandler(entity);
        }
        return new SteppedInterpolationTracker(entity);
    }

    @Override // net.minecraft.world.entity.AbstractInterpolationHandler
    protected PositionAndRotation.Mutable interpolationData() {
        return this.interpolationData;
    }

    @Override // net.minecraft.world.entity.AbstractInterpolationHandler
    protected void startInterpolating(final PositionPath position, final float yRot, final float xRot) {
        if (position instanceof PositionPath.Stepped) {
            PositionPath.Stepped stepped = (PositionPath.Stepped) position;
            if (stepped.startImmediately()) {
                cancel();
            }
        }
        if (!hasActiveInterpolation()) {
            this.interpolationData.setStartingPoint(this.entity.position(), this.entity.getYRot(), this.entity.getXRot());
        }
        Vec3 endPosition = position.endPosition();
        if (Objects.equals(endPosition, this.interpolationData.position())) {
            this.interpolationData.addStep(endPosition, yRot, xRot, this.updateInterval);
        } else {
            this.interpolationData.addSteps(position, yRot, xRot, this.updateInterval);
        }
        this.interpolationData.set(endPosition, yRot, xRot);
        this.interpolationData.remainingTicks = this.interpolationSteps;
    }

    @Override // net.minecraft.world.entity.AbstractInterpolationHandler
    protected void doInterpolate() {
        this.interpolationData.advance(this.entity.level().getRelativeTickSpeed());
        PositionAndRotation target = this.interpolationData.currentStepPosRot;
        this.entity.setPos(target.position());
        this.entity.setRot(target.yRot(), target.xRot());
    }

    @Override // net.minecraft.world.entity.InterpolationHandler
    public boolean hasActiveInterpolation() {
        return this.interpolationData.remainingTicks > 0.0f;
    }

    @Override // net.minecraft.world.entity.InterpolationHandler
    public void cancel() {
        this.interpolationData.reset();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/SteppedInterpolationHandler$Step.class */
    public static class Step extends PositionAndRotation.Mutable {
        private float weight;

        public Step(final Vec3 position, final float yRot, final float xRot, final int weight) {
            this.weight = weight;
            set(position, yRot, xRot);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/world/entity/SteppedInterpolationHandler$InterpolationData.class */
    public static class InterpolationData extends PositionAndRotation.Mutable {
        private final List<Step> remainingSteps = new ArrayListDeque();
        private final PositionAndRotation.Mutable currentStepPosRot = new PositionAndRotation.Mutable();
        private float remainingTicks;
        private float totalWeight;

        /*  JADX ERROR: Dependency scan failed at insn: 0x000F: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x000F: INVOKE_CUSTOM, method: net.minecraft.world.entity.SteppedInterpolationHandler.InterpolationData.addSteps(net.minecraft.world.entity.PositionPath, float, float, int):void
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
        private void addSteps(net.minecraft.world.entity.PositionPath r8, float r9, float r10, int r11) {
            /*
                Method dump skipped, instructions count: 308
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.entity.SteppedInterpolationHandler.InterpolationData.addSteps(net.minecraft.world.entity.PositionPath, float, float, int):void");
        }

        private InterpolationData() {
        }

        private void advance(final float ticks) {
            float advanceByWeight = (ticks * this.totalWeight) / this.remainingTicks;
            this.totalWeight -= advanceByWeight;
            this.remainingTicks -= ticks;
            if (!advanceToNextStep(advanceByWeight)) {
                reset();
            }
        }

        private boolean advanceToNextStep(float advanceByWeight) {
            while (!this.remainingSteps.isEmpty()) {
                Step step = (Step) this.remainingSteps.getFirst();
                float weight = step.weight;
                if (advanceByWeight < weight) {
                    float a = advanceByWeight / weight;
                    if (a > 0.0f) {
                        this.currentStepPosRot.set(this.currentStepPosRot.position().lerp(step.position(), a), Mth.rotLerp(a, this.currentStepPosRot.yRot(), step.yRot()), Mth.lerp(a, this.currentStepPosRot.xRot(), step.xRot()));
                    }
                    step.weight -= advanceByWeight;
                    return true;
                }
                advanceByWeight -= weight;
                this.currentStepPosRot.set(step.position(), step.yRot(), step.xRot());
                this.remainingSteps.removeFirst();
            }
            return false;
        }

        private void reset() {
            this.remainingSteps.clear();
            this.remainingTicks = 0.0f;
            this.totalWeight = 0.0f;
        }

        @Override // net.minecraft.core.PositionAndRotation.Mutable
        public void addDelta(final Vec3 delta) {
            super.addDelta(delta);
            for (Step step : this.remainingSteps) {
                step.addDelta(delta);
            }
            this.currentStepPosRot.addDelta(delta);
        }

        @Override // net.minecraft.core.PositionAndRotation.Mutable
        public void addRotation(final float yRot, final float xRot) {
            super.addRotation(yRot, xRot);
            for (Step step : this.remainingSteps) {
                step.addRotation(yRot, xRot);
            }
            this.currentStepPosRot.addRotation(yRot, xRot);
        }

        private void setStartingPoint(final Vec3 position, final float yRot, final float xRot) {
            this.currentStepPosRot.set(position, yRot, xRot);
        }

        private void addStep(final Vec3 position, final float yRot, final float xRot, final int weight) {
            this.remainingSteps.add(new Step(position, yRot, xRot, weight));
            this.totalWeight += weight;
        }

        private static int getInterpolationTicks(final List<PositionStep> steps) {
            int ticks = 0;
            for (PositionStep step : steps) {
                ticks += step.tickOffset();
            }
            return ticks;
        }
    }
}
