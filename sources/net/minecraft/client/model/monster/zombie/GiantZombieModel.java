package net.minecraft.client.model.monster.zombie;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/zombie/GiantZombieModel.class */
public class GiantZombieModel extends HumanoidModel<ZombieRenderState> {
    public GiantZombieModel(final ModelPart root) {
        super(root);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.HumanoidModel
    public void setupAttackAnimation(final ZombieRenderState state) {
        super.setupAttackAnimation((GiantZombieModel) state);
        AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, state.isAggressive, state);
    }
}
