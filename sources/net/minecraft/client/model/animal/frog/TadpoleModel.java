package net.minecraft.client.model.animal.frog;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/frog/TadpoleModel.class */
public class TadpoleModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart tail;

    public TadpoleModel(final ModelPart root) {
        super(root, RenderTypes::entityCutout);
        this.tail = root.getChild(PartNames.TAIL);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -1.0f, 0.0f, 3.0f, 2.0f, 3.0f), PartPose.offset(0.0f, 22.0f, -3.0f));
        root.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create().texOffs(0, 0).addBox(0.0f, -1.0f, 0.0f, 0.0f, 2.0f, 7.0f), PartPose.offset(0.0f, 22.0f, 0.0f));
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final LivingEntityRenderState state) {
        super.setupAnim((TadpoleModel) state);
        float amplitudeMultiplier = state.isInWater ? 1.0f : 1.5f;
        this.tail.yRot = (-amplitudeMultiplier) * 0.25f * Mth.sin(0.3f * state.ageInTicks);
    }
}
