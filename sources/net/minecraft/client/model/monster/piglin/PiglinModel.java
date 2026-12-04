package net.minecraft.client.model.monster.piglin;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.PiglinRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.piglin.PiglinArmPose;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/piglin/PiglinModel.class */
public abstract class PiglinModel extends AbstractPiglinModel<PiglinRenderState> {
    public PiglinModel(final ModelPart root) {
        super(root);
    }

    @Override // net.minecraft.client.model.monster.piglin.AbstractPiglinModel, net.minecraft.client.model.HumanoidModel, net.minecraft.client.model.Model
    public void setupAnim(final PiglinRenderState state) {
        super.setupAnim((PiglinModel) state);
        float swingAnimation = state.swingAnimation;
        PiglinArmPose pose = state.armPose;
        if (pose == PiglinArmPose.DANCING) {
            float dancePos = state.ageInTicks / 60.0f;
            this.rightEar.zRot = 0.5235988f + (0.017453292f * Mth.sin(dancePos * 30.0f) * 10.0f);
            this.leftEar.zRot = (-0.5235988f) - ((0.017453292f * Mth.cos(dancePos * 30.0f)) * 10.0f);
            this.head.x += Mth.sin(dancePos * 10.0f);
            this.head.y += Mth.sin(dancePos * 40.0f) + 0.4f;
            this.rightArm.zRot = 0.017453292f * (70.0f + (Mth.cos(dancePos * 40.0f) * 10.0f));
            this.leftArm.zRot = this.rightArm.zRot * (-1.0f);
            this.rightArm.y += (Mth.sin(dancePos * 40.0f) * 0.5f) - 0.5f;
            this.leftArm.y += (Mth.sin(dancePos * 40.0f) * 0.5f) + 0.5f;
            this.body.y += Mth.sin(dancePos * 40.0f) * 0.35f;
        } else if (pose == PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON && swingAnimation == 0.0f) {
            holdWeaponHigh(state);
        } else if (pose == PiglinArmPose.CROSSBOW_HOLD) {
            AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, state.mainArm == HumanoidArm.RIGHT);
        } else if (pose == PiglinArmPose.CROSSBOW_CHARGE) {
            AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, state.maxCrossbowChageDuration, state.ticksUsingItem, state.mainArm == HumanoidArm.RIGHT);
        } else if (pose == PiglinArmPose.ADMIRING_ITEM) {
            this.head.xRot = 0.5f;
            this.head.yRot = 0.0f;
            if (state.mainArm == HumanoidArm.LEFT) {
                this.rightArm.yRot = -0.5f;
                this.rightArm.xRot = -0.9f;
                return;
            }
            this.leftArm.yRot = 0.5f;
            this.leftArm.xRot = -0.9f;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.HumanoidModel
    public void setupAttackAnimation(final PiglinRenderState state) {
        float swingAnimation = state.swingAnimation;
        if (swingAnimation > 0.0f && state.armPose == PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON) {
            AnimationUtils.swingWeaponDown(this.rightArm, this.leftArm, state.mainArm, swingAnimation, state.ageInTicks);
        } else {
            super.setupAttackAnimation((PiglinModel) state);
        }
    }

    private void holdWeaponHigh(final PiglinRenderState state) {
        if (state.mainArm == HumanoidArm.LEFT) {
            this.leftArm.xRot = -1.8f;
        } else {
            this.rightArm.xRot = -1.8f;
        }
    }
}
