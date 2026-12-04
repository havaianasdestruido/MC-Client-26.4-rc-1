package net.minecraft.client.model.monster.piglin;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/piglin/BabyPiglinModel.class */
public class BabyPiglinModel extends PiglinModel {
    private static final float CUSTOM_HEAD_LAYER_SCALE = 0.9f;

    public BabyPiglinModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 13).addBox(-3.0f, -3.0f, -1.0f, 6.0f, 5.0f, 3.0f), PartPose.offset(0.0f, 18.0f, -0.5f));
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(21, 30).addBox(-1.5f, -3.0f, -4.5f, 3.0f, 3.0f, 1.0f).texOffs(0, 0).addBox(-4.5f, -6.0f, -3.5f, 9.0f, 6.0f, 7.0f), PartPose.offset(0.0f, 15.0f, 0.0f));
        head.addOrReplaceChild(PartNames.HAT, CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f));
        PartDefinition leftear = head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create(), PartPose.offset(4.2f, -4.0f, 0.0f));
        leftear.addOrReplaceChild("left_ear_r1", CubeListBuilder.create().texOffs(0, 21).addBox(-0.5f, -3.0f, -2.0f, 1.0f, 6.0f, 4.0f), PartPose.offsetAndRotation(1.0f, 1.75f, 0.0f, 0.0f, 0.0f, -0.6109f));
        PartDefinition rightear = head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create(), PartPose.offset(-4.2f, -4.0f, 0.0f));
        rightear.addOrReplaceChild("right_ear_r1", CubeListBuilder.create().texOffs(18, 13).addBox(-0.5f, -3.0f, -2.0f, 1.0f, 6.0f, 4.0f), PartPose.offsetAndRotation(-1.0f, 1.75f, 0.0f, 0.0f, 0.0f, 0.6109f));
        root.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(28, 13).addBox(-1.0f, 0.0f, -1.5f, 2.0f, 5.0f, 3.0f), PartPose.offset(4.0f, 15.0f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(10, 30).addBox(-1.0f, 0.0f, -1.5f, 2.0f, 5.0f, 3.0f), PartPose.offset(-4.0f, 15.0f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(22, 23).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 4.0f, 3.0f), PartPose.offset(-1.5f, 20.0f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(10, 23).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 4.0f, 3.0f), PartPose.offset(1.5f, 20.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override // net.minecraft.client.model.monster.piglin.AbstractPiglinModel
    protected float getDefaultEarAngleInDegrees() {
        return 5.0f;
    }

    @Override // net.minecraft.client.model.HeadedModel
    public float getCustomHeadLayerScale() {
        return 0.9f;
    }
}
