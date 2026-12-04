package net.minecraft.client.model.monster.zombie;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/zombie/ZombieModel.class */
public class ZombieModel<S extends ZombieRenderState> extends HumanoidModel<S> {
    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.model.HumanoidModel
    public /* bridge */ /* synthetic */ void setupAttackAnimation(final HumanoidRenderState state) {
        setupAttackAnimation((ZombieModel<S>) ((ZombieRenderState) state));
    }

    public ZombieModel(final ModelPart root) {
        super(root);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setupAttackAnimation(final S state) {
        super.setupAttackAnimation((ZombieModel<S>) state);
        AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, state.isAggressive, state);
    }
}
