package net.minecraft.client.model.effects;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EvokerFangsRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/effects/EvokerFangsModel.class */
public class EvokerFangsModel extends EntityModel<EvokerFangsRenderState> {
    private static final String BASE = "base";
    private static final String UPPER_JAW = "upper_jaw";
    private static final String LOWER_JAW = "lower_jaw";
    private final ModelPart base;
    private final ModelPart upperJaw;
    private final ModelPart lowerJaw;

    public EvokerFangsModel(final ModelPart root) {
        super(root);
        this.base = root.getChild(BASE);
        this.upperJaw = this.base.getChild(UPPER_JAW);
        this.lowerJaw = this.base.getChild(LOWER_JAW);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition base = root.addOrReplaceChild(BASE, CubeListBuilder.create().texOffs(0, 0).addBox(0.0f, 0.0f, 0.0f, 10.0f, 12.0f, 10.0f), PartPose.offset(-5.0f, 24.0f, -5.0f));
        CubeListBuilder jaw = CubeListBuilder.create().texOffs(40, 0).addBox(0.0f, 0.0f, 0.0f, 4.0f, 14.0f, 8.0f);
        base.addOrReplaceChild(UPPER_JAW, jaw, PartPose.offsetAndRotation(6.5f, 0.0f, 1.0f, 0.0f, 0.0f, 2.042035f));
        base.addOrReplaceChild(LOWER_JAW, jaw, PartPose.offsetAndRotation(3.5f, 0.0f, 9.0f, 0.0f, 3.1415927f, 4.2411504f));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final EvokerFangsRenderState state) {
        super.setupAnim((EvokerFangsModel) state);
        float biteProgress = state.biteProgress;
        float biteAmount = Math.min(biteProgress * 2.0f, 1.0f);
        float biteAmount2 = 1.0f - ((biteAmount * biteAmount) * biteAmount);
        this.upperJaw.zRot = 3.1415927f - ((biteAmount2 * 0.35f) * 3.1415927f);
        this.lowerJaw.zRot = 3.1415927f + (biteAmount2 * 0.35f * 3.1415927f);
        this.base.y -= (biteProgress + Mth.sin(biteProgress * 2.7f)) * 7.2f;
        float preScale = 1.0f;
        if (biteProgress > 0.9f) {
            preScale = 1.0f * ((1.0f - biteProgress) / 0.1f);
        }
        this.root.y = 24.0f - (20.0f * preScale);
        this.root.xScale = preScale;
        this.root.yScale = preScale;
        this.root.zScale = preScale;
    }
}
