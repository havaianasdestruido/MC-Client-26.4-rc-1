package net.minecraft.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.UndeadRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/client/model/AnimationUtils.class */
public class AnimationUtils {
    public static void animateCrossbowHold(final ModelPart rightArm, final ModelPart leftArm, final ModelPart head, final boolean holdingInRightArm) {
        ModelPart holdingArm = holdingInRightArm ? rightArm : leftArm;
        ModelPart shootingArm = holdingInRightArm ? leftArm : rightArm;
        holdingArm.yRot = (holdingInRightArm ? -0.3f : 0.3f) + head.yRot;
        shootingArm.yRot = (holdingInRightArm ? 0.6f : -0.6f) + head.yRot;
        holdingArm.xRot = (-1.5707964f) + head.xRot + 0.1f;
        shootingArm.xRot = (-1.5f) + head.xRot;
    }

    public static void animateCrossbowCharge(final ModelPart rightArm, final ModelPart leftArm, final float maxCrossbowChargeDuration, final float ticksUsingItem, final boolean holdingInRightArm) {
        ModelPart holdingArm = holdingInRightArm ? rightArm : leftArm;
        ModelPart pullingArm = holdingInRightArm ? leftArm : rightArm;
        holdingArm.yRot = holdingInRightArm ? -0.8f : 0.8f;
        holdingArm.xRot = -0.97079635f;
        pullingArm.xRot = holdingArm.xRot;
        float useTicks = Math.clamp(ticksUsingItem, 0.0f, maxCrossbowChargeDuration);
        float lerpAlpha = useTicks / maxCrossbowChargeDuration;
        pullingArm.yRot = Mth.lerp(lerpAlpha, 0.4f, 0.85f) * (holdingInRightArm ? 1 : -1);
        pullingArm.xRot = Mth.lerp(lerpAlpha, pullingArm.xRot, -1.5707964f);
    }

    public static void swingWeaponDown(final ModelPart rightArm, final ModelPart leftArm, final HumanoidArm mainArm, final float attackTime, final float ageInTicks) {
        float attack2 = Mth.sin(attackTime * 3.1415927f);
        float attack = Mth.sin((1.0f - ((1.0f - attackTime) * (1.0f - attackTime))) * 3.1415927f);
        rightArm.zRot = 0.0f;
        leftArm.zRot = 0.0f;
        rightArm.yRot = 0.15707964f;
        leftArm.yRot = -0.15707964f;
        if (mainArm == HumanoidArm.RIGHT) {
            rightArm.xRot = (-1.8849558f) + (Mth.cos(ageInTicks * 0.09f) * 0.15f);
            leftArm.xRot = (-0.0f) + (Mth.cos(ageInTicks * 0.19f) * 0.5f);
            rightArm.xRot += (attack2 * 2.2f) - (attack * 0.4f);
            leftArm.xRot += (attack2 * 1.2f) - (attack * 0.4f);
        } else {
            rightArm.xRot = (-0.0f) + (Mth.cos(ageInTicks * 0.19f) * 0.5f);
            leftArm.xRot = (-1.8849558f) + (Mth.cos(ageInTicks * 0.09f) * 0.15f);
            rightArm.xRot += (attack2 * 1.2f) - (attack * 0.4f);
            leftArm.xRot += (attack2 * 2.2f) - (attack * 0.4f);
        }
        bobArms(rightArm, leftArm, ageInTicks);
    }

    public static void bobModelPart(final ModelPart modelPart, final float ageInTicks, final float scale) {
        modelPart.zRot += scale * ((Mth.cos(ageInTicks * 0.09f) * 0.05f) + 0.05f);
        modelPart.xRot += scale * Mth.sin(ageInTicks * 0.067f) * 0.05f;
    }

    public static void bobArms(final ModelPart rightArm, final ModelPart leftArm, final float ageInTicks) {
        bobModelPart(rightArm, ageInTicks, 1.0f);
        bobModelPart(leftArm, ageInTicks, -1.0f);
    }

    public static <T extends UndeadRenderState> void animateZombieArms(final ModelPart leftArm, final ModelPart rightArm, final boolean aggressive, final T state) {
        float f;
        boolean usingSpear = state.rightArmPose == HumanoidModel.ArmPose.SPEAR || state.leftArmPose == HumanoidModel.ArmPose.SPEAR;
        if (usingSpear) {
            return;
        }
        boolean raiseArms = !state.isBaby || state.getMainHandItemStack() == ItemStack.EMPTY;
        if (raiseArms) {
            f = (-3.1415927f) / (aggressive ? 1.5f : 2.25f);
        } else {
            f = 0.0f;
        }
        float armDrop = f;
        float attackYRotModifier = (raiseArms ? 1.0f : -1.0f) * Mth.sin(state.swingAnimation * 3.1415927f);
        float attackXRotModifier = Mth.sin((1.0f - ((1.0f - state.swingAnimation) * (1.0f - state.swingAnimation))) * 3.1415927f);
        float xRot = (armDrop + (attackYRotModifier * 1.2f)) - (attackXRotModifier * 0.4f);
        float yRot = 0.1f - (attackYRotModifier * 0.6f);
        if (state.rightArmPose != HumanoidModel.ArmPose.THROW_TRIDENT) {
            rightArm.xRot = xRot;
            rightArm.yRot = raiseArms ? -yRot : yRot;
            rightArm.zRot = 0.0f;
        }
        if (state.leftArmPose != HumanoidModel.ArmPose.THROW_TRIDENT) {
            leftArm.xRot = xRot;
            leftArm.yRot = raiseArms ? yRot : -yRot;
            leftArm.zRot = 0.0f;
        }
    }
}
