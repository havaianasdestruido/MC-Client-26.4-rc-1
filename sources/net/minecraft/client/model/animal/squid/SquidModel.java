package net.minecraft.client.model.animal.squid;

import java.util.Arrays;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.SquidRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/squid/SquidModel.class */
public class SquidModel extends EntityModel<SquidRenderState> {
    private final ModelPart[] tentacles;

    public SquidModel(final ModelPart root) {
        super(root);
        this.tentacles = new ModelPart[8];
        Arrays.setAll(this.tentacles, i -> {
            return root.getChild(createTentacleName(i));
        });
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String createTentacleName(final int i) {
        return "tentacle" + i;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation g = new CubeDeformation(0.02f);
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 0).addBox(-6.0f, -8.0f, -6.0f, 12.0f, 16.0f, 12.0f, g), PartPose.offset(0.0f, 8.0f, 0.0f));
        CubeListBuilder tentacle = CubeListBuilder.create().texOffs(48, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 18.0f, 2.0f);
        for (int i = 0; i < 8; i++) {
            double angle = ((i * 3.141592653589793d) * 2.0d) / 8.0d;
            float x = ((float) Math.cos(angle)) * 5.0f;
            float z = ((float) Math.sin(angle)) * 5.0f;
            float yRot = (float) ((((i * 3.141592653589793d) * (-2.0d)) / 8.0d) + 1.5707963267948966d);
            root.addOrReplaceChild(createTentacleName(i), tentacle, PartPose.offsetAndRotation(x, 15.0f, z, 0.0f, yRot, 0.0f));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final SquidRenderState state) {
        ModelPart[] modelPartArr;
        super.setupAnim((SquidModel) state);
        for (ModelPart tentacle : this.tentacles) {
            tentacle.xRot = state.tentacleAngle;
        }
    }
}
