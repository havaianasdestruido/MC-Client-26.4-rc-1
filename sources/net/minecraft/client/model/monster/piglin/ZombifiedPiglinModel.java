package net.minecraft.client.model.monster.piglin;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ZombifiedPiglinRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/piglin/ZombifiedPiglinModel.class */
public abstract class ZombifiedPiglinModel extends AbstractPiglinModel<ZombifiedPiglinRenderState> {
    public ZombifiedPiglinModel(final ModelPart root) {
        super(root);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.HumanoidModel
    public void setupAttackAnimation(final ZombifiedPiglinRenderState state) {
        super.setupAttackAnimation((ZombifiedPiglinModel) state);
        AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, state.isAggressive, state);
    }
}
