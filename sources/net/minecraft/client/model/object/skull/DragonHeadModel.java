package net.minecraft.client.model.object.skull;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.object.skull.SkullModelBase;

/* loaded from: client (1).jar:net/minecraft/client/model/object/skull/DragonHeadModel.class */
public class DragonHeadModel extends SkullModelBase {
    private final ModelPart head;
    private final ModelPart jaw;

    public DragonHeadModel(final ModelPart root) {
        super(root);
        this.head = root.getChild(PartNames.HEAD);
        this.jaw = this.head.getChild(PartNames.JAW);
    }

    public static LayerDefinition createHeadLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().addBox("upper_lip", -6.0f, -1.0f, -24.0f, 12, 5, 16, 176, 44).addBox("upper_head", -8.0f, -8.0f, -10.0f, 16, 16, 16, InputConstants.KEY_F21, 30).mirror(true).addBox("scale", -5.0f, -12.0f, -4.0f, 2, 4, 6, 0, 0).addBox("nostril", -5.0f, -3.0f, -22.0f, 2, 2, 4, InputConstants.KEY_F21, 0).mirror(false).addBox("scale", 3.0f, -12.0f, -4.0f, 2, 4, 6, 0, 0).addBox("nostril", 3.0f, -3.0f, -22.0f, 2, 2, 4, InputConstants.KEY_F21, 0), PartPose.offset(0.0f, -7.986666f, 0.0f).scaled(0.75f));
        head.addOrReplaceChild(PartNames.JAW, CubeListBuilder.create().texOffs(176, 65).addBox(PartNames.JAW, -6.0f, 0.0f, -16.0f, 12.0f, 4.0f, 16.0f), PartPose.offset(0.0f, 4.0f, -8.0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final SkullModelBase.State state) {
        super.setupAnim((DragonHeadModel) state);
        this.jaw.xRot = ((float) (Math.sin(state.animationPos * 3.1415927f * 0.2f) + 1.0d)) * 0.2f;
        this.head.yRot = state.yRot * 0.017453292f;
        this.head.xRot = state.xRot * 0.017453292f;
    }
}
