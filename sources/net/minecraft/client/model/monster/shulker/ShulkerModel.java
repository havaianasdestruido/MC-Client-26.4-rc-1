package net.minecraft.client.model.monster.shulker;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ShulkerRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/shulker/ShulkerModel.class */
public class ShulkerModel extends EntityModel<ShulkerRenderState> {
    public static final String LID = "lid";
    private static final String BASE = "base";
    private final ModelPart lid;
    private final ModelPart head;

    public ShulkerModel(final ModelPart root) {
        super(root, RenderTypes::entityCutoutZOffset);
        this.lid = root.getChild(LID);
        this.head = root.getChild(PartNames.HEAD);
    }

    private static MeshDefinition createShellMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(LID, CubeListBuilder.create().texOffs(0, 0).addBox(-8.0f, -16.0f, -8.0f, 16.0f, 12.0f, 16.0f), PartPose.offset(0.0f, 24.0f, 0.0f));
        root.addOrReplaceChild(BASE, CubeListBuilder.create().texOffs(0, 28).addBox(-8.0f, -8.0f, -8.0f, 16.0f, 8.0f, 16.0f), PartPose.offset(0.0f, 24.0f, 0.0f));
        return mesh;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = createShellMesh();
        mesh.getRoot().addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 52).addBox(-3.0f, 0.0f, -3.0f, 6.0f, 6.0f, 6.0f), PartPose.offset(0.0f, 12.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createBoxLayer() {
        MeshDefinition mesh = createShellMesh();
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final ShulkerRenderState state) {
        super.setupAnim((ShulkerModel) state);
        float bs = (0.5f + state.peekAmount) * 3.1415927f;
        float q = (-1.0f) + Mth.sin(bs);
        float extra = 0.0f;
        if (bs > 3.1415927f) {
            extra = Mth.sin(state.ageInTicks * 0.1f) * 0.7f;
        }
        this.lid.setPos(0.0f, 16.0f + (Mth.sin(bs) * 8.0f) + extra, 0.0f);
        if (state.peekAmount > 0.3f) {
            this.lid.yRot = q * q * q * q * 3.1415927f * 0.125f;
        } else {
            this.lid.yRot = 0.0f;
        }
        this.head.xRot = state.xRot * 0.017453292f;
        this.head.yRot = ((state.yHeadRot - 180.0f) - state.yBodyRot) * 0.017453292f;
    }
}
