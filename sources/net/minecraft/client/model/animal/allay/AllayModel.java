package net.minecraft.client.model.animal.allay;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AllayRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/allay/AllayModel.class */
public class AllayModel extends EntityModel<AllayRenderState> implements ArmedModel<AllayRenderState> {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart right_arm;
    private final ModelPart left_arm;
    private final ModelPart right_wing;
    private final ModelPart left_wing;
    private static final float FLYING_ANIMATION_X_ROT = 0.7853982f;
    private static final float MAX_HAND_HOLDING_ITEM_X_ROT_RAD = -1.134464f;
    private static final float MIN_HAND_HOLDING_ITEM_X_ROT_RAD = -1.0471976f;

    public AllayModel(final ModelPart root) {
        super(root.getChild("root"), RenderTypes::entityTranslucent);
        this.head = this.root.getChild(PartNames.HEAD);
        this.body = this.root.getChild(PartNames.BODY);
        this.right_arm = this.body.getChild(PartNames.RIGHT_ARM);
        this.left_arm = this.body.getChild(PartNames.LEFT_ARM);
        this.right_wing = this.body.getChild(PartNames.RIGHT_WING);
        this.left_wing = this.body.getChild(PartNames.LEFT_WING);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0f, 23.5f, 0.0f));
        root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -5.0f, -2.5f, 5.0f, 5.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset(0.0f, -3.99f, 0.0f));
        PartDefinition body = root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 10).addBox(-1.5f, 0.0f, -1.0f, 3.0f, 4.0f, 2.0f, new CubeDeformation(0.0f)).texOffs(0, 16).addBox(-1.5f, 0.0f, -1.0f, 3.0f, 5.0f, 2.0f, new CubeDeformation(-0.2f)), PartPose.offset(0.0f, -4.0f, 0.0f));
        body.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(23, 0).addBox(-0.75f, -0.5f, -1.0f, 1.0f, 4.0f, 2.0f, new CubeDeformation(-0.01f)), PartPose.offset(-1.75f, 0.5f, 0.0f));
        body.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(23, 6).addBox(-0.25f, -0.5f, -1.0f, 1.0f, 4.0f, 2.0f, new CubeDeformation(-0.01f)), PartPose.offset(1.75f, 0.5f, 0.0f));
        body.addOrReplaceChild(PartNames.RIGHT_WING, CubeListBuilder.create().texOffs(16, 14).addBox(0.0f, 1.0f, 0.0f, 0.0f, 5.0f, 8.0f, new CubeDeformation(0.0f)), PartPose.offset(-0.5f, 0.0f, 0.6f));
        body.addOrReplaceChild(PartNames.LEFT_WING, CubeListBuilder.create().texOffs(16, 14).addBox(0.0f, 1.0f, 0.0f, 0.0f, 5.0f, 8.0f, new CubeDeformation(0.0f)), PartPose.offset(0.5f, 0.0f, 0.6f));
        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final AllayRenderState state) {
        super.setupAnim((AllayModel) state);
        float animationSpeed = state.walkAnimationSpeed;
        float animationPos = state.walkAnimationPos;
        float flapSpeed = (state.ageInTicks * 20.0f * 0.017453292f) + animationPos;
        float flapAmount = (Mth.cos(flapSpeed) * 3.1415927f * 0.15f) + animationSpeed;
        float idleBobSpeed = state.ageInTicks * 9.0f * 0.017453292f;
        float flyingFactor = Math.min(animationSpeed / 0.3f, 1.0f);
        float idleBobFactor = 1.0f - flyingFactor;
        float holdingItemFactor = state.holdingAnimationProgress;
        if (state.isDancing) {
            float danceSpeed = (state.ageInTicks * 8.0f * 0.017453292f) + animationSpeed;
            float danceFrequency = Mth.cos(danceSpeed) * 16.0f * 0.017453292f;
            float spinningRotation = state.spinningProgress;
            float headTiltZ = Mth.cos(danceSpeed) * 14.0f * 0.017453292f;
            float headTiltY = Mth.cos(danceSpeed) * 30.0f * 0.017453292f;
            this.root.yRot = state.isSpinning ? 12.566371f * spinningRotation : this.root.yRot;
            this.root.zRot = danceFrequency * (1.0f - spinningRotation);
            this.head.yRot = headTiltY * (1.0f - spinningRotation);
            this.head.zRot = headTiltZ * (1.0f - spinningRotation);
        } else {
            this.head.xRot = state.xRot * 0.017453292f;
            this.head.yRot = state.yRot * 0.017453292f;
        }
        this.right_wing.xRot = 0.43633232f * (1.0f - flyingFactor);
        this.right_wing.yRot = (-0.7853982f) + flapAmount;
        this.left_wing.xRot = 0.43633232f * (1.0f - flyingFactor);
        this.left_wing.yRot = FLYING_ANIMATION_X_ROT - flapAmount;
        this.body.xRot = flyingFactor * FLYING_ANIMATION_X_ROT;
        float armFlyingRotX = holdingItemFactor * Mth.lerp(flyingFactor, (float) MIN_HAND_HOLDING_ITEM_X_ROT_RAD, (float) MAX_HAND_HOLDING_ITEM_X_ROT_RAD);
        this.root.y += ((float) Math.cos(idleBobSpeed)) * 0.25f * idleBobFactor;
        this.right_arm.xRot = armFlyingRotX;
        this.left_arm.xRot = armFlyingRotX;
        float armIdleBobFactor = idleBobFactor * (1.0f - holdingItemFactor);
        float armIdleBobAmount = 0.43633232f - (((Mth.cos(idleBobSpeed + 4.712389f) * 3.1415927f) * 0.075f) * armIdleBobFactor);
        this.left_arm.zRot = -armIdleBobAmount;
        this.right_arm.zRot = armIdleBobAmount;
        this.right_arm.yRot = 0.27925268f * holdingItemFactor;
        this.left_arm.yRot = (-0.27925268f) * holdingItemFactor;
    }

    @Override // net.minecraft.client.model.ArmedModel
    public void translateToHand(final AllayRenderState state, final HumanoidArm arm, final PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        poseStack.translate(0.0f, 0.0625f, 0.1875f);
        poseStack.rotate(Axis.XP, this.right_arm.xRot);
        poseStack.scale(0.7f, 0.7f, 0.7f);
        poseStack.translate(0.0625f, 0.0f, 0.0f);
    }
}
