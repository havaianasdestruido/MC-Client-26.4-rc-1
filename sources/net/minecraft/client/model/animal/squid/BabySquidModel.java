package net.minecraft.client.model.animal.squid;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/squid/BabySquidModel.class */
public class BabySquidModel extends SquidModel {
    public BabySquidModel(final ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition root = meshdefinition.getRoot();
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -5.0f, -4.0f, 8.0f, 10.0f, 8.0f, new CubeDeformation(0.0f)), PartPose.offset(0.0f, 13.0f, 0.0f));
        CubeListBuilder tentacle = CubeListBuilder.create().texOffs(0, 18).addBox(-1.0f, -0.5f, -1.0f, 2.0f, 6.0f, 2.0f);
        for (int i = 0; i < 8; i++) {
            double angle = ((i * 3.141592653589793d) * 2.0d) / 8.0d;
            float x = ((float) Math.cos(angle)) * 3.0f;
            float z = ((float) Math.sin(angle)) * 3.0f;
            float yRot = (float) ((((i * 3.141592653589793d) * (-2.0d)) / 8.0d) + 1.5707963267948966d);
            root.addOrReplaceChild(createTentacleName(i), tentacle, PartPose.offsetAndRotation(x, 18.5f, z, 0.0f, yRot, 0.0f));
        }
        return LayerDefinition.create(meshdefinition, 32, 32);
    }
}
