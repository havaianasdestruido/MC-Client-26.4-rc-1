package net.minecraft.client.model.animal.frog;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.definitions.FrogAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.FrogRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/frog/FrogModel.class */
public class FrogModel extends EntityModel<FrogRenderState> {
    private static final float MAX_WALK_ANIMATION_SPEED = 1.5f;
    private static final float MAX_SWIM_ANIMATION_SPEED = 1.0f;
    private static final float WALK_ANIMATION_SCALE_FACTOR = 2.5f;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart eyes;
    private final ModelPart tongue;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart croakingBody;
    private final KeyframeAnimation jumpAnimation;
    private final KeyframeAnimation croakAnimation;
    private final KeyframeAnimation tongueAnimation;
    private final KeyframeAnimation swimAnimation;
    private final KeyframeAnimation walkAnimation;
    private final KeyframeAnimation idleWaterAnimation;

    public FrogModel(final ModelPart root) {
        super(root.getChild("root"));
        this.body = this.root.getChild(PartNames.BODY);
        this.head = this.body.getChild(PartNames.HEAD);
        this.eyes = this.head.getChild(PartNames.EYES);
        this.tongue = this.body.getChild(PartNames.TONGUE);
        this.leftArm = this.body.getChild(PartNames.LEFT_ARM);
        this.rightArm = this.body.getChild(PartNames.RIGHT_ARM);
        this.leftLeg = this.root.getChild(PartNames.LEFT_LEG);
        this.rightLeg = this.root.getChild(PartNames.RIGHT_LEG);
        this.croakingBody = this.body.getChild(PartNames.CROAKING_BODY);
        this.jumpAnimation = FrogAnimation.FROG_JUMP.bake(root);
        this.croakAnimation = FrogAnimation.FROG_CROAK.bake(root);
        this.tongueAnimation = FrogAnimation.FROG_TONGUE.bake(root);
        this.swimAnimation = FrogAnimation.FROG_SWIM.bake(root);
        this.walkAnimation = FrogAnimation.FROG_WALK.bake(root);
        this.idleWaterAnimation = FrogAnimation.FROG_IDLE_WATER.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition modelRoot = root.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0f, 24.0f, 0.0f));
        PartDefinition body = modelRoot.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(3, 1).addBox(-3.5f, -2.0f, -8.0f, 7.0f, 3.0f, 9.0f).texOffs(23, 22).addBox(-3.5f, -1.0f, -8.0f, 7.0f, 0.0f, 9.0f), PartPose.offset(0.0f, -2.0f, 4.0f));
        PartDefinition head = body.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(23, 13).addBox(-3.5f, -1.0f, -7.0f, 7.0f, 0.0f, 9.0f).texOffs(0, 13).addBox(-3.5f, -2.0f, -7.0f, 7.0f, 3.0f, 9.0f), PartPose.offset(0.0f, -2.0f, -1.0f));
        PartDefinition eyes = head.addOrReplaceChild(PartNames.EYES, CubeListBuilder.create(), PartPose.offset(-0.5f, 0.0f, 2.0f));
        eyes.addOrReplaceChild(PartNames.RIGHT_EYE, CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 2.0f, 3.0f), PartPose.offset(-1.5f, -3.0f, -6.5f));
        eyes.addOrReplaceChild(PartNames.LEFT_EYE, CubeListBuilder.create().texOffs(0, 5).addBox(-1.5f, -1.0f, -1.5f, 3.0f, 2.0f, 3.0f), PartPose.offset(2.5f, -3.0f, -6.5f));
        body.addOrReplaceChild(PartNames.CROAKING_BODY, CubeListBuilder.create().texOffs(26, 5).addBox(-3.5f, -0.1f, -2.9f, 7.0f, 2.0f, 3.0f, new CubeDeformation(-0.1f)), PartPose.offset(0.0f, -1.0f, -5.0f));
        body.addOrReplaceChild(PartNames.TONGUE, CubeListBuilder.create().texOffs(17, 13).addBox(-2.0f, 0.0f, -7.1f, 4.0f, 0.0f, 7.0f), PartPose.offset(0.0f, -1.01f, 1.0f));
        PartDefinition leftArm = body.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(0, 32).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 3.0f), PartPose.offset(4.0f, -1.0f, -6.5f));
        leftArm.addOrReplaceChild(PartNames.LEFT_HAND, CubeListBuilder.create().texOffs(18, 40).addBox(-4.0f, 0.01f, -4.0f, 8.0f, 0.0f, 8.0f), PartPose.offset(0.0f, 3.0f, -1.0f));
        PartDefinition rightArm = body.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(0, 38).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 3.0f), PartPose.offset(-4.0f, -1.0f, -6.5f));
        rightArm.addOrReplaceChild(PartNames.RIGHT_HAND, CubeListBuilder.create().texOffs(2, 40).addBox(-4.0f, 0.01f, -5.0f, 8.0f, 0.0f, 8.0f), PartPose.offset(0.0f, 3.0f, 0.0f));
        PartDefinition leftLeg = modelRoot.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(14, 25).addBox(-1.0f, 0.0f, -2.0f, 3.0f, 3.0f, 4.0f), PartPose.offset(3.5f, -3.0f, 4.0f));
        leftLeg.addOrReplaceChild(PartNames.LEFT_FOOT, CubeListBuilder.create().texOffs(2, 32).addBox(-4.0f, 0.01f, -4.0f, 8.0f, 0.0f, 8.0f), PartPose.offset(2.0f, 3.0f, 0.0f));
        PartDefinition rightLeg = modelRoot.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(0, 25).addBox(-2.0f, 0.0f, -2.0f, 3.0f, 3.0f, 4.0f), PartPose.offset(-3.5f, -3.0f, 4.0f));
        rightLeg.addOrReplaceChild(PartNames.RIGHT_FOOT, CubeListBuilder.create().texOffs(18, 32).addBox(-4.0f, 0.01f, -4.0f, 8.0f, 0.0f, 8.0f), PartPose.offset(-2.0f, 3.0f, 0.0f));
        return LayerDefinition.create(mesh, 48, 48);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final FrogRenderState state) {
        super.setupAnim((FrogModel) state);
        this.jumpAnimation.apply(state.jumpAnimationState, state.ageInTicks);
        this.croakAnimation.apply(state.croakAnimationState, state.ageInTicks);
        this.tongueAnimation.apply(state.tongueAnimationState, state.ageInTicks);
        if (state.isSwimming) {
            this.swimAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1.0f, 2.5f);
        } else {
            this.walkAnimation.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1.5f, 2.5f);
        }
        this.idleWaterAnimation.apply(state.swimIdleAnimationState, state.ageInTicks);
        this.croakingBody.visible = state.croakAnimationState.isStarted();
    }
}
