package net.minecraft.client.model.animal.camel;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.state.CamelRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/camel/CamelModel.class */
public abstract class CamelModel extends EntityModel<CamelRenderState> {
    private static final float MAX_WALK_ANIMATION_SPEED = 2.0f;
    private static final float WALK_ANIMATION_SCALE_FACTOR = 2.5f;
    protected final ModelPart head;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation sitAnimation;
    private final KeyframeAnimation sitPoseAnimation;
    private final KeyframeAnimation standupAnimation;
    private final KeyframeAnimation idleAnimation;
    private final KeyframeAnimation dashAnimation;

    public CamelModel(final ModelPart root, final AnimationDefinition walk, final AnimationDefinition sit, final AnimationDefinition sitPose, final AnimationDefinition standup, final AnimationDefinition idle, final AnimationDefinition dash) {
        super(root);
        ModelPart body = root.getChild(PartNames.BODY);
        this.head = body.getChild(PartNames.HEAD);
        this.walkAnimation = walk.bake(root);
        this.sitAnimation = sit.bake(root);
        this.sitPoseAnimation = sitPose.bake(root);
        this.standupAnimation = standup.bake(root);
        this.idleAnimation = idle.bake(root);
        this.dashAnimation = dash.bake(root);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final CamelRenderState state) {
        super.setupAnim((CamelModel) state);
        applyHeadRotation(state, state.yRot, state.xRot);
        this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.0f, 2.5f);
        this.sitAnimation.apply(state.sitAnimationState, state.ageInTicks);
        this.sitPoseAnimation.apply(state.sitPoseAnimationState, state.ageInTicks);
        this.standupAnimation.apply(state.sitUpAnimationState, state.ageInTicks);
        this.idleAnimation.apply(state.idleAnimationState, state.ageInTicks);
        this.dashAnimation.apply(state.dashAnimationState, state.ageInTicks);
    }

    private void applyHeadRotation(final CamelRenderState state, float yRot, float xRot) {
        float yRot2 = Math.clamp(yRot, -30.0f, 30.0f);
        float xRot2 = Math.clamp(xRot, -25.0f, 45.0f);
        if (state.jumpCooldown > 0.0f) {
            float headRotation = (45.0f * state.jumpCooldown) / 55.0f;
            xRot2 = Math.clamp(xRot2 + headRotation, -25.0f, 70.0f);
        }
        this.head.yRot = yRot2 * 0.017453292f;
        this.head.xRot = xRot2 * 0.017453292f;
    }
}
