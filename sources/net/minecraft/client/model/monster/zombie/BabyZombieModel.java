package net.minecraft.client.model.monster.zombie;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/zombie/BabyZombieModel.class */
public class BabyZombieModel<S extends ZombieRenderState> extends ZombieModel<S> {
    private static final float CUSTOM_HEAD_LAYER_SCALE = 0.75f;

    public BabyZombieModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer(final CubeDeformation g) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(16, 16).addBox(-2.0f, -2.5f, -1.0f, 4.0f, 5.0f, 2.0f, g), PartPose.offset(0.0f, 17.5f, 0.0f));
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(3, 3).addBox(-3.0f, -6.25f, -3.0f, 6.0f, 6.0f, 6.0f, new CubeDeformation(0.0f)).texOffs(35, 3).addBox(-3.0f, -6.15f, -3.0f, 6.0f, 6.0f, 6.0f, new CubeDeformation(0.25f)), PartPose.offset(0.0f, 15.25f, 0.0f));
        head.addOrReplaceChild(PartNames.HAT, CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(36, 16).addBox(-1.0f, -0.5f, -1.0f, 2.0f, 5.0f, 2.0f, g), PartPose.offset(-3.0f, 15.5f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(28, 16).addBox(-1.0f, -0.5f, -1.0f, 2.0f, 5.0f, 2.0f, g), PartPose.offset(3.0f, 15.5f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(8, 16).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f, g), PartPose.offset(-1.0f, 20.0f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(0, 16).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f, g), PartPose.offset(1.0f, 20.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override // net.minecraft.client.model.HeadedModel
    public float getCustomHeadLayerScale() {
        return CUSTOM_HEAD_LAYER_SCALE;
    }
}
