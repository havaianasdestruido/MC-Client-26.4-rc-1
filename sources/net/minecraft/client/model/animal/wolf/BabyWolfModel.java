package net.minecraft.client.model.animal.wolf;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.WolfRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/wolf/BabyWolfModel.class */
public class BabyWolfModel extends WolfModel {
    public BabyWolfModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 12).addBox(-2.99f, -3.25f, -3.0f, 6.0f, 5.0f, 5.0f, new CubeDeformation(0.025f)).texOffs(17, 12).addBox(-1.5f, -0.24f, -5.0f, 3.0f, 2.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offset(0.0f, 18.25f, -4.0f));
        head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create().texOffs(0, 5).addBox(-1.0f, -1.0f, -0.5f, 2.0f, 2.0f, 1.0f), PartPose.offset(-2.0f, -4.25f, -0.5f));
        head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create().texOffs(20, 5).addBox(-1.0f, -1.0f, -0.5f, 2.0f, 2.0f, 1.0f), PartPose.offset(2.0f, -4.25f, -0.5f));
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -2.0f, -4.0f, 6.0f, 4.0f, 8.0f), PartPose.offset(0.0f, 19.0f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, CubeListBuilder.create().texOffs(0, 22).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f), PartPose.offset(-1.5f, 21.0f, 3.0f));
        root.addOrReplaceChild(PartNames.LEFT_HIND_LEG, CubeListBuilder.create().texOffs(8, 22).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f), PartPose.offset(1.5f, 21.0f, 3.0f));
        root.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, CubeListBuilder.create().texOffs(0, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f), PartPose.offset(-1.5f, 21.0f, -3.0f));
        root.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, CubeListBuilder.create().texOffs(20, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f), PartPose.offset(1.5f, 21.0f, -3.0f));
        PartDefinition tail = root.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create(), PartPose.offsetAndRotation(0.0f, 19.0f, 3.0f, -0.5236f, 0.0f, 0.0f));
        tail.addOrReplaceChild("tail_r1", CubeListBuilder.create().texOffs(22, 16).addBox(-1.0f, -5.7f, -1.0f, 2.0f, 6.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offsetAndRotation(0.0f, -0.6f, 0.2f, -3.1f, 0.0f, 0.0f));
        return LayerDefinition.create(mesh, 32, 32);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.animal.wolf.WolfModel
    public void shakeOffWater(final WolfRenderState state) {
        super.shakeOffWater(state);
        this.head.zRot = state.headRollAngle + state.getBodyRollAngle(0.0f);
        this.tail.zRot = state.getBodyRollAngle(-0.2f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.model.animal.wolf.WolfModel
    public void setSittingPose(final WolfRenderState state) {
        super.setSittingPose(state);
        this.body.xRot -= 1.5707964f;
    }
}
