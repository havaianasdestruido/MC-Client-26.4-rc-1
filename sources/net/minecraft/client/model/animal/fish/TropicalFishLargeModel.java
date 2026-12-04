package net.minecraft.client.model.animal.fish;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/fish/TropicalFishLargeModel.class */
public class TropicalFishLargeModel extends EntityModel<TropicalFishRenderState> {
    private final ModelPart tail;

    public TropicalFishLargeModel(final ModelPart root) {
        super(root);
        this.tail = root.getChild(PartNames.TAIL);
    }

    public static LayerDefinition createBodyLayer(final CubeDeformation g) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 20).addBox(-1.0f, -3.0f, -3.0f, 2.0f, 6.0f, 6.0f, g), PartPose.offset(0.0f, 19.0f, 0.0f));
        root.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create().texOffs(21, 16).addBox(0.0f, -3.0f, 0.0f, 0.0f, 6.0f, 5.0f, g), PartPose.offset(0.0f, 19.0f, 3.0f));
        root.addOrReplaceChild(PartNames.RIGHT_FIN, CubeListBuilder.create().texOffs(2, 16).addBox(-2.0f, 0.0f, 0.0f, 2.0f, 2.0f, 0.0f, g), PartPose.offsetAndRotation(-1.0f, 20.0f, 0.0f, 0.0f, 0.7853982f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_FIN, CubeListBuilder.create().texOffs(2, 12).addBox(0.0f, 0.0f, 0.0f, 2.0f, 2.0f, 0.0f, g), PartPose.offsetAndRotation(1.0f, 20.0f, 0.0f, 0.0f, -0.7853982f, 0.0f));
        root.addOrReplaceChild(PartNames.TOP_FIN, CubeListBuilder.create().texOffs(20, 11).addBox(0.0f, -4.0f, 0.0f, 0.0f, 4.0f, 6.0f, g), PartPose.offset(0.0f, 16.0f, -3.0f));
        root.addOrReplaceChild(PartNames.BOTTOM_FIN, CubeListBuilder.create().texOffs(20, 21).addBox(0.0f, 0.0f, 0.0f, 0.0f, 4.0f, 6.0f, g), PartPose.offset(0.0f, 22.0f, -3.0f));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final TropicalFishRenderState state) {
        super.setupAnim((TropicalFishLargeModel) state);
        float amplitudeMultiplier = state.isInWater ? 1.0f : 1.5f;
        this.tail.yRot = (-amplitudeMultiplier) * 0.45f * Mth.sin(0.6f * state.ageInTicks);
    }
}
