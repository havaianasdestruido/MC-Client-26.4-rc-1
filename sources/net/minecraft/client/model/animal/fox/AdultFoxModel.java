package net.minecraft.client.model.animal.fox;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/fox/AdultFoxModel.class */
public class AdultFoxModel extends FoxModel {
    private static final int LEG_SIZE = 6;
    private static final float HEAD_HEIGHT = 16.5f;
    private static final float LEG_POS = 17.5f;

    public AdultFoxModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(1, 5).addBox(-3.0f, -2.0f, -5.0f, 8.0f, 6.0f, 6.0f), PartPose.offset(-1.0f, HEAD_HEIGHT, -3.0f));
        head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create().texOffs(8, 1).addBox(-3.0f, -4.0f, -4.0f, 2.0f, 2.0f, 1.0f), PartPose.ZERO);
        head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create().texOffs(15, 1).addBox(3.0f, -4.0f, -4.0f, 2.0f, 2.0f, 1.0f), PartPose.ZERO);
        head.addOrReplaceChild(PartNames.NOSE, CubeListBuilder.create().texOffs(6, 18).addBox(-1.0f, 2.01f, -8.0f, 4.0f, 2.0f, 3.0f), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(24, 15).addBox(-3.0f, 3.999f, -3.5f, 6.0f, 11.0f, 6.0f), PartPose.offsetAndRotation(0.0f, 16.0f, -6.0f, 1.5707964f, 0.0f, 0.0f));
        CubeDeformation fudge = new CubeDeformation(0.001f);
        CubeListBuilder leftLeg = CubeListBuilder.create().texOffs(4, 24).addBox(2.0f, 0.5f, -1.0f, 2.0f, 6.0f, 2.0f, fudge);
        CubeListBuilder rightLeg = CubeListBuilder.create().texOffs(13, 24).addBox(2.0f, 0.5f, -1.0f, 2.0f, 6.0f, 2.0f, fudge);
        root.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, rightLeg, PartPose.offset(-5.0f, LEG_POS, 7.0f));
        root.addOrReplaceChild(PartNames.LEFT_HIND_LEG, leftLeg, PartPose.offset(-1.0f, LEG_POS, 7.0f));
        root.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, rightLeg, PartPose.offset(-5.0f, LEG_POS, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, leftLeg, PartPose.offset(-1.0f, LEG_POS, 0.0f));
        body.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create().texOffs(30, 0).addBox(2.0f, 0.0f, -1.0f, 4.0f, 9.0f, 5.0f), PartPose.offsetAndRotation(-4.0f, 15.0f, -1.0f, -0.05235988f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 48, 32);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.animal.fox.FoxModel
    public void setSittingPose(final FoxRenderState state) {
        super.setSittingPose(state);
        this.body.xRot = 0.5235988f;
        this.body.y -= 7.0f;
        this.body.z += 3.0f;
        this.tail.xRot = 0.7853982f;
        this.head.y -= 6.5f;
        this.head.z += 2.75f;
        this.rightFrontLeg.xRot = -0.2617994f;
        this.leftFrontLeg.xRot = -0.2617994f;
        this.rightHindLeg.xRot = -1.3089969f;
        this.rightHindLeg.y += 4.0f;
        this.rightHindLeg.z -= 0.25f;
        this.leftHindLeg.xRot = -1.3089969f;
        this.leftHindLeg.y += 4.0f;
        this.leftHindLeg.z -= 0.25f;
        this.tail.z -= 1.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.animal.fox.FoxModel
    public void setSleepingPose(final FoxRenderState state) {
        super.setSleepingPose(state);
        this.body.zRot = -1.5707964f;
        this.body.y += 5.0f;
        this.tail.xRot = -2.6179938f;
        this.head.x += 2.0f;
        this.head.y += 2.99f;
        this.head.yRot = -2.0943952f;
        this.head.zRot = 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.animal.fox.FoxModel
    public void setWalkingPose(final FoxRenderState state) {
        super.setWalkingPose(state);
        float animationSpeed = state.walkAnimationSpeed;
        float animationPos = state.walkAnimationPos;
        this.rightHindLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
        this.leftHindLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
        this.rightFrontLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
        this.leftFrontLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.animal.fox.FoxModel
    public void setCrouchingPose(final FoxRenderState state) {
        super.setCrouchingPose(state);
        this.body.y += state.crouchAmount;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.animal.fox.FoxModel
    public void setPouncingPose(final FoxRenderState state) {
        super.setPouncingPose(state);
        float crouch = state.crouchAmount / 2.0f;
        this.body.y -= crouch;
        this.head.y -= crouch;
    }
}
