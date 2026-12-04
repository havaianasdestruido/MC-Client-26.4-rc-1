package net.minecraft.client.model.monster.vex;

import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.renderer.entity.state.VexRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/vex/VexModel.class */
public class VexModel extends EntityModel<VexRenderState> implements ArmedModel<VexRenderState> {
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart head;

    public VexModel(final ModelPart root) {
        super(root.getChild("root"), RenderTypes::entityTranslucent);
        this.body = this.root.getChild(PartNames.BODY);
        this.rightArm = this.body.getChild(PartNames.RIGHT_ARM);
        this.leftArm = this.body.getChild(PartNames.LEFT_ARM);
        this.rightWing = this.body.getChild(PartNames.RIGHT_WING);
        this.leftWing = this.body.getChild(PartNames.LEFT_WING);
        this.head = this.root.getChild(PartNames.HEAD);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0f, -2.5f, 0.0f));
        root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -5.0f, -2.5f, 5.0f, 5.0f, 5.0f, new CubeDeformation(0.0f)), PartPose.offset(0.0f, 20.0f, 0.0f));
        PartDefinition body = root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 10).addBox(-1.5f, 0.0f, -1.0f, 3.0f, 4.0f, 2.0f, new CubeDeformation(0.0f)).texOffs(0, 16).addBox(-1.5f, 1.0f, -1.0f, 3.0f, 5.0f, 2.0f, new CubeDeformation(-0.2f)), PartPose.offset(0.0f, 20.0f, 0.0f));
        body.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(23, 0).addBox(-1.25f, -0.5f, -1.0f, 2.0f, 4.0f, 2.0f, new CubeDeformation(-0.1f)), PartPose.offset(-1.75f, 0.25f, 0.0f));
        body.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(23, 6).addBox(-0.75f, -0.5f, -1.0f, 2.0f, 4.0f, 2.0f, new CubeDeformation(-0.1f)), PartPose.offset(1.75f, 0.25f, 0.0f));
        body.addOrReplaceChild(PartNames.LEFT_WING, CubeListBuilder.create().texOffs(16, 14).mirror().addBox(0.0f, 0.0f, 0.0f, 0.0f, 5.0f, 8.0f, new CubeDeformation(0.0f)).mirror(false), PartPose.offset(0.5f, 1.0f, 1.0f));
        body.addOrReplaceChild(PartNames.RIGHT_WING, CubeListBuilder.create().texOffs(16, 14).addBox(0.0f, 0.0f, 0.0f, 0.0f, 5.0f, 8.0f, new CubeDeformation(0.0f)), PartPose.offset(-0.5f, 1.0f, 1.0f));
        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final VexRenderState state) {
        super.setupAnim((VexModel) state);
        this.head.yRot = state.yRot * 0.017453292f;
        this.head.xRot = state.xRot * 0.017453292f;
        float movingArmZBob = Mth.cos(state.ageInTicks * 5.5f * 0.017453292f) * 0.1f;
        this.rightArm.zRot = 0.62831855f + movingArmZBob;
        this.leftArm.zRot = -(0.62831855f + movingArmZBob);
        if (state.isCharging) {
            this.body.xRot = 0.0f;
            setArmsCharging(!state.rightHandItemState.isEmpty(), !state.leftHandItemState.isEmpty(), movingArmZBob);
        } else {
            this.body.xRot = 0.15707964f;
        }
        this.leftWing.yRot = 1.0995574f + (Mth.cos(state.ageInTicks * 45.836624f * 0.017453292f) * 0.017453292f * 16.2f);
        this.rightWing.yRot = -this.leftWing.yRot;
        this.leftWing.xRot = 0.47123888f;
        this.leftWing.zRot = -0.47123888f;
        this.rightWing.xRot = 0.47123888f;
        this.rightWing.zRot = 0.47123888f;
    }

    private void setArmsCharging(final boolean hasItemInRightHand, final boolean hasItemInLeftHand, final float movingArmZBob) {
        if (!hasItemInRightHand && !hasItemInLeftHand) {
            this.rightArm.xRot = -1.2217305f;
            this.rightArm.yRot = 0.2617994f;
            this.rightArm.zRot = (-0.47123888f) - movingArmZBob;
            this.leftArm.xRot = -1.2217305f;
            this.leftArm.yRot = -0.2617994f;
            this.leftArm.zRot = 0.47123888f + movingArmZBob;
            return;
        }
        if (hasItemInRightHand) {
            this.rightArm.xRot = 3.6651914f;
            this.rightArm.yRot = 0.2617994f;
            this.rightArm.zRot = (-0.47123888f) - movingArmZBob;
        }
        if (hasItemInLeftHand) {
            this.leftArm.xRot = 3.6651914f;
            this.leftArm.yRot = -0.2617994f;
            this.leftArm.zRot = 0.47123888f + movingArmZBob;
        }
    }

    @Override // net.minecraft.client.model.ArmedModel
    public void translateToHand(final VexRenderState state, final HumanoidArm arm, final PoseStack poseStack) {
        boolean mainArm = arm == HumanoidArm.RIGHT;
        ModelPart activeArm = mainArm ? this.rightArm : this.leftArm;
        this.root.translateAndRotate(poseStack);
        this.body.translateAndRotate(poseStack);
        activeArm.translateAndRotate(poseStack);
        poseStack.scale(0.55f, 0.55f, 0.55f);
        offsetStackPosition(poseStack, mainArm);
    }

    private void offsetStackPosition(final PoseStack poseStack, final boolean mainArm) {
        if (mainArm) {
            poseStack.translate(0.046875d, -0.15625d, 0.078125d);
        } else {
            poseStack.translate(-0.046875d, -0.15625d, 0.078125d);
        }
    }
}
