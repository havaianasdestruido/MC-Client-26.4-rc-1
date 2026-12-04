package net.minecraft.client.model.monster.slime;

import java.util.Arrays;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/slime/MagmaCubeModel.class */
public class MagmaCubeModel extends EntityModel<SlimeRenderState> {
    private static final int SEGMENT_COUNT = 8;
    private final ModelPart[] bodyCubes;

    public MagmaCubeModel(final ModelPart root) {
        super(root);
        this.bodyCubes = new ModelPart[8];
        Arrays.setAll(this.bodyCubes, i -> {
            return root.getChild(getSegmentName(i));
        });
    }

    private static String getSegmentName(final int i) {
        return "cube" + i;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (int i = 0; i < 8; i++) {
            int u = 0;
            int v = 0;
            if (i > 0 && i < 4) {
                v = 0 + (9 * i);
            } else if (i > 3) {
                u = 32;
                v = 0 + ((9 * i) - 36);
            }
            root.addOrReplaceChild(getSegmentName(i), CubeListBuilder.create().texOffs(u, v).addBox(-4.0f, 16 + i, -4.0f, 8.0f, 1.0f, 8.0f), PartPose.ZERO);
        }
        root.addOrReplaceChild("inside_cube", CubeListBuilder.create().texOffs(24, 40).addBox(-2.0f, 18.0f, -2.0f, 4.0f, 4.0f, 4.0f), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final SlimeRenderState state) {
        super.setupAnim((MagmaCubeModel) state);
        float slimeSquish = Math.max(0.0f, state.squish);
        for (int i = 0; i < this.bodyCubes.length; i++) {
            this.bodyCubes[i].y = (-(4 - i)) * slimeSquish * 1.7f;
        }
    }
}
