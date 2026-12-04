package net.minecraft.client.model.monster.zombie;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ZombieVillagerRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/zombie/BabyZombieVillagerModel.class */
public class BabyZombieVillagerModel<S extends ZombieVillagerRenderState> extends ZombieVillagerModel<S> {
    private static final float CUSTOM_HEAD_LAYER_SCALE = 0.85f;

    public BabyZombieVillagerModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 15).addBox(-2.0f, -2.75f, -1.5f, 4.0f, 5.0f, 3.0f).texOffs(16, 22).addBox(-2.0f, -2.75f, -1.5f, 4.0f, 6.0f, 3.0f, new CubeDeformation(0.1f)), PartPose.offset(0.0f, 18.75f, 0.0f));
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -8.0f, -3.5f, 8.0f, 8.0f, 7.0f), PartPose.offset(0.0f, 16.0f, 0.0f));
        head.addOrReplaceChild(PartNames.HAT, CubeListBuilder.create().texOffs(0, 31).addBox(-4.0f, -4.0f, -3.5f, 8.0f, 8.0f, 7.0f, new CubeDeformation(0.3f)), PartPose.offset(0.0f, -4.0f, 0.0f));
        head.addOrReplaceChild(PartNames.HAT_RIM, CubeListBuilder.create().texOffs(0, 46).addBox(-7.0f, -0.5f, -6.0f, 14.0f, 1.0f, 12.0f), PartPose.offset(0.0f, -4.5f, 0.0f));
        head.addOrReplaceChild(PartNames.NOSE, CubeListBuilder.create().texOffs(23, 0).addBox(-1.0f, -1.0f, -0.5f, 2.0f, 2.0f, 1.0f), PartPose.offset(0.0f, -1.0f, -4.0f));
        root.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create().texOffs(24, 15).addBox(-1.0f, -0.5f, -1.0f, 2.0f, 5.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offset(-3.0f, 15.5f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().texOffs(16, 15).addBox(-1.0f, -0.5f, -1.0f, 2.0f, 5.0f, 2.0f, new CubeDeformation(0.0f)), PartPose.offset(3.0f, 15.5f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create().texOffs(8, 23).addBox(-1.0f, -0.5f, -1.0f, 2.0f, 3.0f, 2.0f), PartPose.offset(-1.0f, 21.5f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().texOffs(0, 23).addBox(-1.0f, -0.5f, -1.0f, 2.0f, 3.0f, 2.0f), PartPose.offset(1.0f, 21.5f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createNoHatLayer() {
        return createBodyLayer().apply(mesh -> {
            mesh.getRoot().clearChild(PartNames.HEAD).clearRecursively();
            return mesh;
        });
    }

    @Override // net.minecraft.client.model.HeadedModel
    public float getCustomHeadLayerScale() {
        return CUSTOM_HEAD_LAYER_SCALE;
    }
}
