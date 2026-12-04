package net.minecraft.client.model.effects;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Ease;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.KineticWeapon;

/* loaded from: client (1).jar:net/minecraft/client/model/effects/SpearAnimations.class */
public class SpearAnimations {
    private static float progress(final float time, final float start, final float end) {
        return Math.clamp(Mth.inverseLerp(time, start, end), 0.0f, 1.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/model/effects/SpearAnimations$UseParams.class */
    public static final class UseParams extends Record {
        private final float raiseProgress;
        private final float raiseProgressStart;
        private final float raiseProgressMiddle;
        private final float raiseProgressEnd;
        private final float swayProgress;
        private final float lowerProgress;
        private final float raiseBackProgress;
        private final float swayIntensity;
        private final float swayScaleSlow;
        private final float swayScaleFast;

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.model.effects.SpearAnimations.UseParams.toString():java.lang.String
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.model.effects.SpearAnimations.UseParams.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.model.effects.SpearAnimations.UseParams.hashCode():int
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.model.effects.SpearAnimations.UseParams.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.model.effects.SpearAnimations.UseParams.equals(java.lang.Object):boolean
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.model.effects.SpearAnimations.UseParams.equals(java.lang.Object):boolean");
        }

        private UseParams(float raiseProgress, float raiseProgressStart, float raiseProgressMiddle, float raiseProgressEnd, float swayProgress, float lowerProgress, float raiseBackProgress, float swayIntensity, float swayScaleSlow, float swayScaleFast) {
            this.raiseProgress = raiseProgress;
            this.raiseProgressStart = raiseProgressStart;
            this.raiseProgressMiddle = raiseProgressMiddle;
            this.raiseProgressEnd = raiseProgressEnd;
            this.swayProgress = swayProgress;
            this.lowerProgress = lowerProgress;
            this.raiseBackProgress = raiseBackProgress;
            this.swayIntensity = swayIntensity;
            this.swayScaleSlow = swayScaleSlow;
            this.swayScaleFast = swayScaleFast;
        }

        public float raiseProgress() {
            return this.raiseProgress;
        }

        public float raiseProgressStart() {
            return this.raiseProgressStart;
        }

        public float raiseProgressMiddle() {
            return this.raiseProgressMiddle;
        }

        public float raiseProgressEnd() {
            return this.raiseProgressEnd;
        }

        public float swayProgress() {
            return this.swayProgress;
        }

        public float lowerProgress() {
            return this.lowerProgress;
        }

        public float raiseBackProgress() {
            return this.raiseBackProgress;
        }

        public float swayIntensity() {
            return this.swayIntensity;
        }

        public float swayScaleSlow() {
            return this.swayScaleSlow;
        }

        public float swayScaleFast() {
            return this.swayScaleFast;
        }

        public static UseParams fromKineticWeapon(final KineticWeapon kineticWeapon, final float time) {
            int finishRaisingTick = kineticWeapon.delayTicks();
            int finishSwayingTick = ((Integer) kineticWeapon.dismountConditions().map((v0) -> {
                return v0.maxDurationTicks();
            }).orElse(0)).intValue() + finishRaisingTick;
            int startSwayingTick = finishSwayingTick - 20;
            int finishLoweringTick = ((Integer) kineticWeapon.knockbackConditions().map((v0) -> {
                return v0.maxDurationTicks();
            }).orElse(0)).intValue() + finishRaisingTick;
            int startLoweringTick = finishLoweringTick - 40;
            int finishRaisingBackTick = ((Integer) kineticWeapon.damageConditions().map((v0) -> {
                return v0.maxDurationTicks();
            }).orElse(0)).intValue() + finishRaisingTick;
            float raiseProgress = SpearAnimations.progress(time, 0.0f, finishRaisingTick);
            float raiseProgressStart = SpearAnimations.progress(raiseProgress, 0.0f, 0.5f);
            float raiseProgressMiddle = SpearAnimations.progress(raiseProgress, 0.5f, 0.8f);
            float raiseProgressEnd = SpearAnimations.progress(raiseProgress, 0.8f, 1.0f);
            float swayProgress = SpearAnimations.progress(time, startSwayingTick, finishSwayingTick);
            float lowerProgress = Ease.outCubic(Ease.inOutElastic(SpearAnimations.progress(time - 20.0f, startLoweringTick, finishLoweringTick)));
            float raiseBackProgress = SpearAnimations.progress(time, finishRaisingBackTick - 5, finishRaisingBackTick);
            float swayIntensity = (2.0f * Ease.outCirc(swayProgress)) - (2.0f * Ease.inCirc(raiseBackProgress));
            float swayScaleSlow = Mth.sin(time * 19.0f * 0.017453292f) * swayIntensity;
            float swayScaleFast = Mth.sin(time * 30.0f * 0.017453292f) * swayIntensity;
            return new UseParams(raiseProgress, raiseProgressStart, raiseProgressMiddle, raiseProgressEnd, swayProgress, lowerProgress, raiseBackProgress, swayIntensity, swayScaleSlow, swayScaleFast);
        }
    }

    public static <T extends HumanoidRenderState> void thirdPersonHandUse(final ModelPart arm, final ModelPart head, final HumanoidArm holdingArm, final ItemStack item, final T state) {
        KineticWeapon kineticWeapon;
        int invert = holdingArm == HumanoidArm.RIGHT ? 1 : -1;
        arm.yRot = ((-0.1f) * invert) + head.yRot;
        arm.xRot = (-1.5707964f) + head.xRot + 0.8f;
        if (state.isFallFlying || state.swimAmount > 0.0f) {
            arm.xRot -= 0.9599311f;
        }
        arm.yRot = 0.017453292f * Math.clamp(57.295776f * arm.yRot, -60.0f, 60.0f);
        arm.xRot = 0.017453292f * Math.clamp(57.295776f * arm.xRot, -120.0f, 30.0f);
        if (state.ticksUsingItem <= 0.0f) {
            return;
        }
        if ((state.isUsingItem && state.useItemHand.asArm(state.mainArm) != holdingArm) || (kineticWeapon = (KineticWeapon) item.get(DataComponents.KINETIC_WEAPON)) == null) {
            return;
        }
        UseParams params = UseParams.fromKineticWeapon(kineticWeapon, state.ticksUsingItem);
        arm.yRot += (-invert) * params.swayScaleFast() * 0.017453292f * params.swayIntensity() * 1.0f;
        arm.zRot += (-invert) * params.swayScaleSlow() * 0.017453292f * params.swayIntensity() * 0.5f;
        arm.xRot += 0.017453292f * (((-40.0f) * params.raiseProgressStart()) + (30.0f * params.raiseProgressMiddle()) + ((-20.0f) * params.raiseProgressEnd()) + (20.0f * params.lowerProgress()) + (10.0f * params.raiseBackProgress()) + (0.6f * params.swayScaleSlow() * params.swayIntensity()));
    }

    public static <S extends ArmedEntityRenderState> void thirdPersonUseItem(final S state, final PoseStack poseStack, final float timeHeld, final HumanoidArm arm, final ItemStack actualItem) {
        KineticWeapon kineticWeapon = (KineticWeapon) actualItem.get(DataComponents.KINETIC_WEAPON);
        if (kineticWeapon == null || timeHeld == 0.0f) {
            return;
        }
        float attack = Ease.inQuad(progress(state.swingAnimation, 0.05f, 0.2f));
        float retract = Ease.inOutExpo(progress(state.swingAnimation, 0.4f, 1.0f));
        UseParams params = UseParams.fromKineticWeapon(kineticWeapon, timeHeld);
        int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
        float raiseProgressModified = 1.0f - Ease.outBack(1.0f - params.raiseProgress());
        float hitFeedback = hitFeedbackAmount(state.ticksSinceKineticHitFeedback);
        poseStack.translate(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (-hitFeedback) * 0.4d, ((-kineticWeapon.forwardMovement()) * (raiseProgressModified - params.raiseBackProgress())) + hitFeedback);
        poseStack.rotateAround(Axis.XN.rotationDegrees((70.0f * (params.raiseProgress() - params.raiseBackProgress())) - (40.0f * (attack - retract))), 0.0f, -0.03125f, 0.125f);
        poseStack.rotateAround(Axis.YP.rotationDegrees(invert * 90 * ((params.raiseProgress() - params.swayProgress()) + (3.0f * retract) + attack)), 0.0f, 0.0f, 0.125f);
    }

    public static <T extends HumanoidRenderState> void thirdPersonAttackHand(final HumanoidModel<T> model, final float animation, final HumanoidArm arm) {
        model.rightArm.yRot -= model.body.yRot;
        model.leftArm.yRot -= model.body.yRot;
        model.leftArm.xRot -= model.body.yRot;
        float prepare = Ease.inOutSine(progress(animation, 0.0f, 0.05f));
        float attack = Ease.inQuad(progress(animation, 0.05f, 0.2f));
        float retract = Ease.inOutExpo(progress(animation, 0.4f, 1.0f));
        model.getArm(arm).xRot += (((90.0f * prepare) - (120.0f * attack)) + (30.0f * retract)) * 0.017453292f;
    }

    public static <S extends ArmedEntityRenderState> void thirdPersonAttackItem(final S state, final PoseStack poseStack) {
        float animation = state.swingAnimation;
        if (animation <= 0.0f) {
            return;
        }
        KineticWeapon kineticWeapon = (KineticWeapon) state.getMainHandItemStack().get(DataComponents.KINETIC_WEAPON);
        float jetForward = kineticWeapon != null ? kineticWeapon.forwardMovement() : 0.0f;
        float attack = Ease.inQuad(progress(animation, 0.05f, 0.2f));
        float retract = Ease.inOutExpo(progress(animation, 0.4f, 1.0f));
        poseStack.rotateAround(Axis.XN.rotationDegrees(70.0f * (attack - retract)), 0.0f, -0.125f, 0.125f);
        poseStack.translate(0.0f, jetForward * (attack - retract), 0.0f);
    }

    private static float hitFeedbackAmount(final float ticksSinceFeedbackStart) {
        return 0.4f * (Ease.outQuart(progress(ticksSinceFeedbackStart, 1.0f, 3.0f)) - Ease.inOutSine(progress(ticksSinceFeedbackStart, 3.0f, 10.0f)));
    }

    public static void firstPersonUse(final float ticksSinceKineticHitFeedback, final PoseStack poseStack, final float timeHeld, final HumanoidArm arm, final ItemStack itemStack) {
        KineticWeapon kineticWeapon = (KineticWeapon) itemStack.get(DataComponents.KINETIC_WEAPON);
        if (kineticWeapon == null) {
            return;
        }
        UseParams params = UseParams.fromKineticWeapon(kineticWeapon, timeHeld);
        int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(invert * ((params.raiseProgress() * 0.15f) + (params.raiseProgressEnd() * (-0.05f)) + (params.swayProgress() * (-0.1f)) + (params.swayScaleSlow() * 0.005f)), (params.raiseProgress() * (-0.075f)) + (params.raiseProgressMiddle() * 0.075f) + (params.swayScaleFast() * 0.01f), (params.raiseProgressStart() * 0.05d) + (params.raiseProgressEnd() * (-0.05d)) + (params.swayScaleSlow() * 0.005f));
        poseStack.rotateAround(Axis.XP.rotationDegrees((((-65.0f) * Ease.inOutBack(params.raiseProgress())) - (35.0f * params.lowerProgress())) + (100.0f * params.raiseBackProgress()) + ((-0.5f) * params.swayScaleFast())), 0.0f, 0.1f, 0.0f);
        poseStack.rotateAround(Axis.YN.rotationDegrees(invert * (((-90.0f) * progress(params.raiseProgress(), 0.5f, 0.55f)) + (90.0f * params.swayProgress()) + (2.0f * params.swayScaleSlow()))), invert * 0.15f, 0.0f, 0.0f);
        poseStack.translate(0.0f, -hitFeedbackAmount(ticksSinceKineticHitFeedback), 0.0f);
    }

    public static void firstPersonAttack(final float attack, final PoseStack poseStack, final int invert) {
        firstPersonAttack(attack, poseStack, invert, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, true);
    }

    public static void firstPersonAttack(final float attack, final PoseStack poseStack, final int invert, final double translation, final boolean rotate) {
        float startingAmount = Ease.inOutSine(progress(attack, 0.0f, 0.05f));
        float middleAmount = Ease.outBack(progress(attack, 0.05f, 0.2f));
        float endingAmount = Ease.inOutExpo(progress(attack, 0.4f, 1.0f));
        poseStack.translate(invert * 0.1f * (startingAmount - middleAmount), ((-0.075f) * (startingAmount - endingAmount)) + translation, 0.65f * (startingAmount - middleAmount));
        if (rotate) {
            poseStack.rotateDegrees(Axis.XP, (-70.0f) * (startingAmount - endingAmount));
        }
        poseStack.translate(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -translation, (-0.25d) * (endingAmount - middleAmount));
    }
}
