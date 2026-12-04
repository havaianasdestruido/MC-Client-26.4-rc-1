package net.minecraft.client.model.animal.equine;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.DonkeyRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/equine/DonkeyModel.class */
public class DonkeyModel extends AbstractEquineModel<DonkeyRenderState> {
    public static final float DONKEY_SCALE = 0.87f;
    public static final float MULE_SCALE = 0.92f;
    private static final MeshTransformer DONKEY_TRANSFORMER = mesh -> {
        modifyMesh(mesh.getRoot());
        return mesh;
    };
    private final ModelPart leftChest;
    private final ModelPart rightChest;

    public DonkeyModel(final ModelPart root) {
        super(root);
        this.leftChest = this.body.getChild(PartNames.LEFT_CHEST);
        this.rightChest = this.body.getChild(PartNames.RIGHT_CHEST);
    }

    public DonkeyModel(final ModelPart root, final ModelPart headParts, final ModelPart rightHindLeg, final ModelPart rightFrontLeg, final ModelPart leftHindLeg, final ModelPart leftFrontLeg, final ModelPart tail) {
        super(root, headParts, rightHindLeg, rightFrontLeg, leftHindLeg, leftFrontLeg, tail);
        this.leftChest = this.body.getChild(PartNames.LEFT_CHEST);
        this.rightChest = this.body.getChild(PartNames.RIGHT_CHEST);
    }

    public static LayerDefinition createBodyLayer(final float scale) {
        return LayerDefinition.create(AbstractEquineModel.createBodyMesh(CubeDeformation.NONE), 64, 64).apply(DONKEY_TRANSFORMER).apply(MeshTransformer.scaling(scale));
    }

    public static LayerDefinition createSaddleLayer(final float scale) {
        return EquineSaddleModel.createSaddleLayer().apply(DONKEY_TRANSFORMER).apply(MeshTransformer.scaling(scale));
    }

    private static void modifyMesh(final PartDefinition root) {
        PartDefinition body = root.getChild(PartNames.BODY);
        CubeListBuilder chest = CubeListBuilder.create().texOffs(26, 21).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 8.0f, 3.0f);
        body.addOrReplaceChild(PartNames.LEFT_CHEST, chest, PartPose.offsetAndRotation(6.0f, -8.0f, 0.0f, 0.0f, -1.5707964f, 0.0f));
        body.addOrReplaceChild(PartNames.RIGHT_CHEST, chest, PartPose.offsetAndRotation(-6.0f, -8.0f, 0.0f, 0.0f, 1.5707964f, 0.0f));
        PartDefinition head = root.getChild("head_parts").getChild(PartNames.HEAD);
        CubeListBuilder ear = CubeListBuilder.create().texOffs(0, 12).addBox(-1.0f, -7.0f, 0.0f, 2.0f, 7.0f, 1.0f);
        head.addOrReplaceChild(PartNames.LEFT_EAR, ear, PartPose.offsetAndRotation(1.25f, -10.0f, 4.0f, 0.2617994f, 0.0f, 0.2617994f));
        head.addOrReplaceChild(PartNames.RIGHT_EAR, ear, PartPose.offsetAndRotation(-1.25f, -10.0f, 4.0f, 0.2617994f, 0.0f, -0.2617994f));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.model.animal.equine.AbstractEquineModel, net.minecraft.client.model.Model
    public void setupAnim(final DonkeyRenderState state) {
        super.setupAnim((DonkeyModel) state);
        this.leftChest.visible = state.hasChest;
        this.rightChest.visible = state.hasChest;
    }
}
