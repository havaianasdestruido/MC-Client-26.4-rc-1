package net.minecraft.client.model.object.banner;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/object/banner/BannerFlagModel.class */
public class BannerFlagModel extends Model<Float> {
    private final ModelPart flag;

    public BannerFlagModel(final ModelPart root) {
        super(root, RenderTypes::entitySolid);
        this.flag = root.getChild(BannerModel.FLAG);
    }

    public static LayerDefinition createFlagLayer(final boolean standing) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(BannerModel.FLAG, CubeListBuilder.create().texOffs(0, 0).addBox(-10.0f, 0.0f, -2.0f, 20.0f, 40.0f, 1.0f), PartPose.offset(0.0f, standing ? -44.0f : -20.5f, standing ? 0.0f : 10.5f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final Float phase) {
        super.setupAnim((BannerFlagModel) phase);
        this.flag.xRot = ((-0.0125f) + (0.01f * Mth.cos(6.2831855f * phase.floatValue()))) * 3.1415927f;
    }
}
