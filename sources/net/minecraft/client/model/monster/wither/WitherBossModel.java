package net.minecraft.client.model.monster.wither;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.WitherRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/wither/WitherBossModel.class */
public class WitherBossModel extends EntityModel<WitherRenderState> {
    private static final String RIBCAGE = "ribcage";
    private static final String CENTER_HEAD = "center_head";
    private static final String RIGHT_HEAD = "right_head";
    private static final String LEFT_HEAD = "left_head";
    private static final float RIBCAGE_X_ROT_OFFSET = 0.065f;
    private static final float TAIL_X_ROT_OFFSET = 0.265f;
    private final ModelPart centerHead;
    private final ModelPart rightHead;
    private final ModelPart leftHead;
    private final ModelPart ribcage;
    private final ModelPart tail;

    public WitherBossModel(final ModelPart root) {
        super(root);
        this.ribcage = root.getChild(RIBCAGE);
        this.tail = root.getChild(PartNames.TAIL);
        this.centerHead = root.getChild(CENTER_HEAD);
        this.rightHead = root.getChild(RIGHT_HEAD);
        this.leftHead = root.getChild(LEFT_HEAD);
    }

    public static LayerDefinition createBodyLayer(final CubeDeformation g) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("shoulders", CubeListBuilder.create().texOffs(0, 16).addBox(-10.0f, 3.9f, -0.5f, 20.0f, 3.0f, 3.0f, g), PartPose.ZERO);
        root.addOrReplaceChild(RIBCAGE, CubeListBuilder.create().texOffs(0, 22).addBox(0.0f, 0.0f, 0.0f, 3.0f, 10.0f, 3.0f, g).texOffs(24, 22).addBox(-4.0f, 1.5f, 0.5f, 11.0f, 2.0f, 2.0f, g).texOffs(24, 22).addBox(-4.0f, 4.0f, 0.5f, 11.0f, 2.0f, 2.0f, g).texOffs(24, 22).addBox(-4.0f, 6.5f, 0.5f, 11.0f, 2.0f, 2.0f, g), PartPose.offsetAndRotation(-2.0f, 6.9f, -0.5f, 0.20420352f, 0.0f, 0.0f));
        root.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create().texOffs(12, 22).addBox(0.0f, 0.0f, 0.0f, 3.0f, 6.0f, 3.0f, g), PartPose.offsetAndRotation(-2.0f, 6.9f + (Mth.cos(0.2042035162448883d) * 10.0f), (-0.5f) + (Mth.sin(0.2042035162448883d) * 10.0f), 0.83252203f, 0.0f, 0.0f));
        root.addOrReplaceChild(CENTER_HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 8.0f, g), PartPose.ZERO);
        CubeListBuilder sideHead = CubeListBuilder.create().texOffs(32, 0).addBox(-4.0f, -4.0f, -4.0f, 6.0f, 6.0f, 6.0f, g);
        root.addOrReplaceChild(RIGHT_HEAD, sideHead, PartPose.offset(-8.0f, 4.0f, 0.0f));
        root.addOrReplaceChild(LEFT_HEAD, sideHead, PartPose.offset(10.0f, 4.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final WitherRenderState state) {
        super.setupAnim((WitherBossModel) state);
        setupHeadRotation(state, this.rightHead, 0);
        setupHeadRotation(state, this.leftHead, 1);
        float anim = Mth.cos(state.ageInTicks * 0.1f);
        this.ribcage.xRot = (RIBCAGE_X_ROT_OFFSET + (0.05f * anim)) * 3.1415927f;
        this.tail.setPos(-2.0f, 6.9f + (Mth.cos(this.ribcage.xRot) * 10.0f), (-0.5f) + (Mth.sin(this.ribcage.xRot) * 10.0f));
        this.tail.xRot = (TAIL_X_ROT_OFFSET + (0.1f * anim)) * 3.1415927f;
        this.centerHead.yRot = state.yRot * 0.017453292f;
        this.centerHead.xRot = state.xRot * 0.017453292f;
    }

    private static void setupHeadRotation(final WitherRenderState state, final ModelPart head, final int headIndex) {
        head.yRot = (state.yHeadRots[headIndex] - state.bodyRot) * 0.017453292f;
        head.xRot = state.xHeadRots[headIndex] * 0.017453292f;
    }
}
