package net.minecraft.client.model.animal.rabbit;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.state.RabbitRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/rabbit/RabbitModel.class */
public abstract class RabbitModel extends EntityModel<RabbitRenderState> {
    protected static final String FRONT_LEGS = "frontlegs";
    protected static final String BACK_LEGS = "backlegs";
    protected static final String LEFT_HAUNCH = "left_haunch";
    protected static final String RIGHT_HAUNCH = "right_haunch";
    private final KeyframeAnimation hopAnimation;
    private final KeyframeAnimation idleHeadTiltAnimation;
    private final ModelPart head;

    public RabbitModel(final ModelPart root, final AnimationDefinition hop, final AnimationDefinition idleHeadTilt) {
        super(root);
        this.head = root.getChild(PartNames.BODY).getChild(PartNames.HEAD);
        this.hopAnimation = hop.bake(root);
        this.idleHeadTiltAnimation = idleHeadTilt.bake(root);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final RabbitRenderState state) {
        super.setupAnim((RabbitModel) state);
        if (!state.idleHeadTiltAnimationState.isStarted()) {
            this.head.yRot = state.yRot * 0.017453292f;
            this.head.xRot = state.xRot * 0.017453292f;
        }
        this.hopAnimation.apply(state.hopAnimationState, state.ageInTicks);
        this.idleHeadTiltAnimation.apply(state.idleHeadTiltAnimationState, state.ageInTicks);
    }
}
