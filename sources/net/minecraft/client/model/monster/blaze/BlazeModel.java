package net.minecraft.client.model.monster.blaze;

import java.util.Arrays;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/blaze/BlazeModel.class */
public class BlazeModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart[] upperBodyParts;
    private final ModelPart head;

    public BlazeModel(final ModelPart root) {
        super(root);
        this.head = root.getChild(PartNames.HEAD);
        this.upperBodyParts = new ModelPart[12];
        Arrays.setAll(this.upperBodyParts, i -> {
            return root.getChild(getPartName(i));
        });
    }

    private static String getPartName(final int i) {
        return "part" + i;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 8.0f), PartPose.ZERO);
        float angle = 0.0f;
        CubeListBuilder rod = CubeListBuilder.create().texOffs(0, 16).addBox(0.0f, 0.0f, 0.0f, 2.0f, 8.0f, 2.0f);
        for (int i = 0; i < 4; i++) {
            float x = Mth.cos(angle) * 9.0f;
            float y = (-2.0f) + Mth.cos(i * 2 * 0.25f);
            float z = Mth.sin(angle) * 9.0f;
            root.addOrReplaceChild(getPartName(i), rod, PartPose.offset(x, y, z));
            angle += 1.5707964f;
        }
        float angle2 = 0.7853982f;
        for (int i2 = 4; i2 < 8; i2++) {
            float x2 = Mth.cos(angle2) * 7.0f;
            float y2 = 2.0f + Mth.cos(i2 * 2 * 0.25f);
            float z2 = Mth.sin(angle2) * 7.0f;
            root.addOrReplaceChild(getPartName(i2), rod, PartPose.offset(x2, y2, z2));
            angle2 += 1.5707964f;
        }
        float angle3 = 0.47123894f;
        for (int i3 = 8; i3 < 12; i3++) {
            float x3 = Mth.cos(angle3) * 5.0f;
            float y3 = 11.0f + Mth.cos(i3 * 1.5f * 0.5f);
            float z3 = Mth.sin(angle3) * 5.0f;
            root.addOrReplaceChild(getPartName(i3), rod, PartPose.offset(x3, y3, z3));
            angle3 += 1.5707964f;
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final LivingEntityRenderState state) {
        super.setupAnim((BlazeModel) state);
        float angle = state.ageInTicks * 3.1415927f * (-0.1f);
        for (int i = 0; i < 4; i++) {
            this.upperBodyParts[i].y = (-2.0f) + Mth.cos(((i * 2) + state.ageInTicks) * 0.25f);
            this.upperBodyParts[i].x = Mth.cos(angle) * 9.0f;
            this.upperBodyParts[i].z = Mth.sin(angle) * 9.0f;
            angle += 1.5707964f;
        }
        float angle2 = 0.7853982f + (state.ageInTicks * 3.1415927f * 0.03f);
        for (int i2 = 4; i2 < 8; i2++) {
            this.upperBodyParts[i2].y = 2.0f + Mth.cos(((i2 * 2) + state.ageInTicks) * 0.25f);
            this.upperBodyParts[i2].x = Mth.cos(angle2) * 7.0f;
            this.upperBodyParts[i2].z = Mth.sin(angle2) * 7.0f;
            angle2 += 1.5707964f;
        }
        float angle3 = 0.47123894f + (state.ageInTicks * 3.1415927f * (-0.05f));
        for (int i3 = 8; i3 < 12; i3++) {
            this.upperBodyParts[i3].y = 11.0f + Mth.cos(((i3 * 1.5f) + state.ageInTicks) * 0.5f);
            this.upperBodyParts[i3].x = Mth.cos(angle3) * 5.0f;
            this.upperBodyParts[i3].z = Mth.sin(angle3) * 5.0f;
            angle3 += 1.5707964f;
        }
        this.head.yRot = state.yRot * 0.017453292f;
        this.head.xRot = state.xRot * 0.017453292f;
    }
}
