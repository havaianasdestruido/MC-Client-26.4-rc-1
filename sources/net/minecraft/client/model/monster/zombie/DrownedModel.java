package net.minecraft.client.model.monster.zombie;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/zombie/DrownedModel.class */
public class DrownedModel extends ZombieModel<ZombieRenderState> {
    public DrownedModel(final ModelPart root) {
        super(root);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.monster.zombie.ZombieModel, net.minecraft.client.model.HumanoidModel
    public void setupAttackAnimation(final ZombieRenderState state) {
        super.setupAttackAnimation((DrownedModel) state);
        AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, state.isAggressive, state);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.HumanoidModel
    public void setupSwimAnimation(final ZombieRenderState state, final float animationPos, final float swimAmount) {
        this.rightArm.xRot = Mth.rotLerpRad(swimAmount, this.rightArm.xRot, -2.5132742f) + (swimAmount * 0.35f * Mth.sin(0.1f * state.ageInTicks));
        this.leftArm.xRot = Mth.rotLerpRad(swimAmount, this.leftArm.xRot, -2.5132742f) - ((swimAmount * 0.35f) * Mth.sin(0.1f * state.ageInTicks));
        this.rightArm.zRot = Mth.rotLerpRad(swimAmount, this.rightArm.zRot, -0.15f);
        this.leftArm.zRot = Mth.rotLerpRad(swimAmount, this.leftArm.zRot, 0.15f);
        this.leftLeg.xRot -= (swimAmount * 0.55f) * Mth.sin(0.1f * state.ageInTicks);
        this.rightLeg.xRot += swimAmount * 0.55f * Mth.sin(0.1f * state.ageInTicks);
        this.head.xRot = 0.0f;
    }
}
