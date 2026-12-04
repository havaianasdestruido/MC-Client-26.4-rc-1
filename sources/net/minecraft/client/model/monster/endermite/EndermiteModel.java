package net.minecraft.client.model.monster.endermite;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/endermite/EndermiteModel.class */
public class EndermiteModel extends EntityModel<EntityRenderState> {
    private static final int BODY_COUNT = 4;
    private static final int[][] BODY_SIZES = {new int[]{4, 3, 2}, new int[]{6, 4, 5}, new int[]{3, 3, 1}, new int[]{1, 2, 1}};
    private static final int[][] BODY_TEXS = {new int[]{0, 0}, new int[]{0, 5}, new int[]{0, 14}, new int[]{0, 18}};
    private final ModelPart[] bodyParts;

    public EndermiteModel(final ModelPart root) {
        super(root);
        this.bodyParts = new ModelPart[4];
        for (int i = 0; i < 4; i++) {
            this.bodyParts[i] = root.getChild(createSegmentName(i));
        }
    }

    private static String createSegmentName(final int i) {
        return "segment" + i;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        float placement = -3.5f;
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild(createSegmentName(i), CubeListBuilder.create().texOffs(BODY_TEXS[i][0], BODY_TEXS[i][1]).addBox(BODY_SIZES[i][0] * (-0.5f), 0.0f, BODY_SIZES[i][2] * (-0.5f), BODY_SIZES[i][0], BODY_SIZES[i][1], BODY_SIZES[i][2]), PartPose.offset(0.0f, 24 - BODY_SIZES[i][1], placement));
            if (i < 3) {
                placement += (BODY_SIZES[i][2] + BODY_SIZES[i + 1][2]) * 0.5f;
            }
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final EntityRenderState state) {
        super.setupAnim((EndermiteModel) state);
        for (int i = 0; i < this.bodyParts.length; i++) {
            this.bodyParts[i].yRot = Mth.cos((state.ageInTicks * 0.9f) + (i * 0.15f * 3.1415927f)) * 3.1415927f * 0.01f * (1 + Math.abs(i - 2));
            this.bodyParts[i].x = Mth.sin((state.ageInTicks * 0.9f) + (i * 0.15f * 3.1415927f)) * 3.1415927f * 0.1f * Math.abs(i - 2);
        }
    }
}
