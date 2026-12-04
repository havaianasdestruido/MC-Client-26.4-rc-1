package net.minecraft.client.model.animal.chicken;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/chicken/AdultChickenModel.class */
public class AdultChickenModel extends ChickenModel {
    private static final String RED_THING = "red_thing";
    private final ModelPart head;

    public AdultChickenModel(final ModelPart root) {
        super(root);
        this.head = root.getChild(PartNames.HEAD);
    }

    @Override // net.minecraft.client.model.animal.chicken.ChickenModel, net.minecraft.client.model.Model
    public void setupAnim(final ChickenRenderState state) {
        super.setupAnim(state);
        this.head.xRot = state.xRot * 0.017453292f;
        this.head.yRot = state.yRot * 0.017453292f;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = createBaseChickenModel();
        return LayerDefinition.create(mesh, 64, 32);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static MeshDefinition createBaseChickenModel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -6.0f, -2.0f, 4.0f, 6.0f, 3.0f), PartPose.offset(0.0f, 15.0f, -4.0f));
        head.addOrReplaceChild(PartNames.BEAK, CubeListBuilder.create().texOffs(14, 0).addBox(-2.0f, -4.0f, -4.0f, 4.0f, 2.0f, 2.0f), PartPose.ZERO);
        head.addOrReplaceChild(RED_THING, CubeListBuilder.create().texOffs(14, 4).addBox(-1.0f, -2.0f, -3.0f, 2.0f, 2.0f, 2.0f), PartPose.ZERO);
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 9).addBox(-3.0f, -4.0f, -3.0f, 6.0f, 8.0f, 6.0f), PartPose.offsetAndRotation(0.0f, 16.0f, 0.0f, 1.5707964f, 0.0f, 0.0f));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(26, 0).addBox(-1.0f, 0.0f, -3.0f, 3.0f, 5.0f, 3.0f);
        root.addOrReplaceChild(PartNames.RIGHT_LEG, leg, PartPose.offset(-2.0f, 19.0f, 1.0f));
        root.addOrReplaceChild(PartNames.LEFT_LEG, leg, PartPose.offset(1.0f, 19.0f, 1.0f));
        root.addOrReplaceChild(PartNames.RIGHT_WING, CubeListBuilder.create().texOffs(24, 13).addBox(0.0f, 0.0f, -3.0f, 1.0f, 4.0f, 6.0f), PartPose.offset(-4.0f, 13.0f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_WING, CubeListBuilder.create().texOffs(24, 13).addBox(-1.0f, 0.0f, -3.0f, 1.0f, 4.0f, 6.0f), PartPose.offset(4.0f, 13.0f, 0.0f));
        return mesh;
    }
}
