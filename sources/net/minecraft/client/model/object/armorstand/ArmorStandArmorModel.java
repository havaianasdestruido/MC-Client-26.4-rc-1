package net.minecraft.client.model.object.armorstand;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/object/armorstand/ArmorStandArmorModel.class */
public class ArmorStandArmorModel extends HumanoidModel<ArmorStandRenderState> {
    public ArmorStandArmorModel(final ModelPart root) {
        super(root);
    }

    public static ArmorModelSet<LayerDefinition> createArmorLayerSet(final CubeDeformation innerDeformation, final CubeDeformation outerDeformation) {
        return createArmorMeshSet(ArmorStandArmorModel::createBaseMesh, ADULT_ARMOR_PARTS_PER_SLOT, innerDeformation, outerDeformation).map(mesh -> {
            return LayerDefinition.create(mesh, 64, 32);
        });
    }

    private static MeshDefinition createBaseMesh(final CubeDeformation g) {
        MeshDefinition mesh = HumanoidModel.createMesh(g, 0.0f);
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, g), PartPose.offset(0.0f, 1.0f, 0.0f));
        head.addOrReplaceChild(PartNames.HAT, CubeListBuilder.create().texOffs(32, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, g.extend(0.5f)), PartPose.ZERO);
        root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(0, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, g.extend(-0.1f)), PartPose.offset(-1.9f, 11.0f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, g.extend(-0.1f)), PartPose.offset(1.9f, 11.0f, 0.0f));
        return mesh;
    }

    @Override // net.minecraft.client.model.HumanoidModel, net.minecraft.client.model.Model
    public void setupAnim(final ArmorStandRenderState state) {
        super.setupAnim((ArmorStandArmorModel) state);
        this.head.xRot = 0.017453292f * state.headPose.x();
        this.head.yRot = 0.017453292f * state.headPose.y();
        this.head.zRot = 0.017453292f * state.headPose.z();
        this.body.xRot = 0.017453292f * state.bodyPose.x();
        this.body.yRot = 0.017453292f * state.bodyPose.y();
        this.body.zRot = 0.017453292f * state.bodyPose.z();
        this.leftArm.xRot = 0.017453292f * state.leftArmPose.x();
        this.leftArm.yRot = 0.017453292f * state.leftArmPose.y();
        this.leftArm.zRot = 0.017453292f * state.leftArmPose.z();
        this.rightArm.xRot = 0.017453292f * state.rightArmPose.x();
        this.rightArm.yRot = 0.017453292f * state.rightArmPose.y();
        this.rightArm.zRot = 0.017453292f * state.rightArmPose.z();
        this.leftLeg.xRot = 0.017453292f * state.leftLegPose.x();
        this.leftLeg.yRot = 0.017453292f * state.leftLegPose.y();
        this.leftLeg.zRot = 0.017453292f * state.leftLegPose.z();
        this.rightLeg.xRot = 0.017453292f * state.rightLegPose.x();
        this.rightLeg.yRot = 0.017453292f * state.rightLegPose.y();
        this.rightLeg.zRot = 0.017453292f * state.rightLegPose.z();
    }
}
