package net.minecraft.client.model.animal.armadillo;

import net.minecraft.client.animation.definitions.BabyArmadilloAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/armadillo/BabyArmadilloModel.class */
public class BabyArmadilloModel extends ArmadilloModel {
    public BabyArmadilloModel(final ModelPart root) {
        super(root, BabyArmadilloAnimation.ARMADILLO_BABY_WALK, BabyArmadilloAnimation.ARMADILLO_BABY_ROLL_OUT, BabyArmadilloAnimation.ARMADILLO_BABY_ROLL_UP, BabyArmadilloAnimation.ARMADILLO_BABY_PEEK);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -2.0f, -3.5f, 5.0f, 4.0f, 7.0f, new CubeDeformation(0.3f)).texOffs(0, 11).addBox(-2.5f, -2.0f, -3.0f, 5.0f, 4.0f, 6.0f), PartPose.offset(0.0f, 20.0f, 0.5f));
        PartDefinition tail = body.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 3.4f));
        tail.addOrReplaceChild("right_ear_cube", CubeListBuilder.create().texOffs(22, 11).addBox(-0.5f, -0.5f, -2.0f, 1.0f, 1.0f, 4.0f), PartPose.offsetAndRotation(0.0f, 1.5f, 1.0f, -1.0472f, 0.0f, 0.0f));
        PartDefinition head = body.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, -3.2f));
        PartDefinition headGroup = head.addOrReplaceChild("head_cube", CubeListBuilder.create().texOffs(20, 17).addBox(-1.0f, -2.0f, -4.0f, 2.0f, 2.0f, 4.0f), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.7417649f, 0.0f, 0.0f));
        headGroup.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create().texOffs(28, 8).mirror().addBox(-1.8f, -2.0f, 0.0f, 2.0f, 3.0f, 0.0f).mirror(false), PartPose.offsetAndRotation(-1.0f, -2.0f, -0.3f, -0.4363f, -0.1134f, 0.0524f));
        headGroup.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create().texOffs(28, 8).addBox(-0.2f, -2.0f, 0.0f, 2.0f, 3.0f, 0.0f), PartPose.offsetAndRotation(1.0f, -2.0f, -0.3f, -0.4363f, 0.1134f, -0.0524f));
        root.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, CubeListBuilder.create().texOffs(20, 27).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 2.0f, 2.0f).mirror(false), PartPose.offset(-1.5f, 22.0f, 2.5f));
        root.addOrReplaceChild(PartNames.LEFT_HIND_LEG, CubeListBuilder.create().texOffs(20, 27).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 2.0f, 2.0f), PartPose.offset(1.5f, 22.0f, 2.5f));
        root.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, CubeListBuilder.create().texOffs(20, 23).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 2.0f, 2.0f), PartPose.offset(1.5f, 22.0f, -1.5f));
        root.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, CubeListBuilder.create().texOffs(24, 0).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 2.0f, 2.0f).mirror(false), PartPose.offset(-1.5f, 22.0f, -1.5f));
        root.addOrReplaceChild(PartNames.CUBE, CubeListBuilder.create().texOffs(0, 25).addBox(-3.0f, -3.0f, -3.0f, 6.0f, 6.0f, 6.0f, new CubeDeformation(0.3f)), PartPose.offset(0.0f, 20.7f, 0.5f));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
