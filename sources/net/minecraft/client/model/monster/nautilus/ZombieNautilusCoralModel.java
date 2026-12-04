package net.minecraft.client.model.monster.nautilus;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.model.animal.nautilus.NautilusModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.NautilusRenderState;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/nautilus/ZombieNautilusCoralModel.class */
public class ZombieNautilusCoralModel extends NautilusModel {
    private final ModelPart corals;

    public ZombieNautilusCoralModel(final ModelPart root) {
        super(root);
        ModelPart shell = this.nautilus.getChild(PartNames.SHELL);
        this.corals = shell.getChild("corals");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = createBodyMesh();
        PartDefinition corals = mesh.getRoot().getChild("root").getChild(PartNames.SHELL).addOrReplaceChild("corals", CubeListBuilder.create(), PartPose.offset(8.0f, 4.5f, -8.0f));
        PartDefinition yellowCoral = corals.addOrReplaceChild(PartNames.YELLOW_CORAL, CubeListBuilder.create(), PartPose.offset(0.0f, -11.0f, 11.0f));
        yellowCoral.addOrReplaceChild(PartNames.YELLOW_CORAL_SECOND, CubeListBuilder.create().texOffs(0, 85).addBox(-4.5f, -3.5f, 0.0f, 6.0f, 8.0f, 0.0f), PartPose.offsetAndRotation(0.0f, 0.0f, 2.0f, 0.0f, -0.7854f, 0.0f));
        yellowCoral.addOrReplaceChild(PartNames.YELLOW_CORAL_FIRST, CubeListBuilder.create().texOffs(0, 85).addBox(-4.5f, -3.5f, 0.0f, 6.0f, 8.0f, 0.0f), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.7854f, 0.0f));
        PartDefinition pinkCoral = corals.addOrReplaceChild(PartNames.PINK_CORAL, CubeListBuilder.create().texOffs(-8, 94).addBox(-4.5f, 4.5f, 0.0f, 6.0f, 0.0f, 8.0f), PartPose.offset(-12.5f, -18.0f, 11.0f));
        pinkCoral.addOrReplaceChild(PartNames.PINK_CORAL_SECOND, CubeListBuilder.create().texOffs(-8, 94).addBox(-3.0f, 0.0f, -4.0f, 6.0f, 0.0f, 8.0f), PartPose.offsetAndRotation(-1.5f, 4.5f, 4.0f, 0.0f, 0.0f, 1.5708f));
        PartDefinition blueCoral = corals.addOrReplaceChild(PartNames.BLUE_CORAL, CubeListBuilder.create(), PartPose.offset(-14.0f, 0.0f, 5.5f));
        blueCoral.addOrReplaceChild(PartNames.BLUE_CORAL_SECOND, CubeListBuilder.create().texOffs(0, 102).addBox(-3.5f, -5.5f, 0.0f, 5.0f, 10.0f, 0.0f), PartPose.offsetAndRotation(0.0f, 0.0f, -2.0f, 0.0f, 0.7854f, 0.0f));
        blueCoral.addOrReplaceChild(PartNames.BLUE_CORAL_FIRST, CubeListBuilder.create().texOffs(0, 102).addBox(-3.5f, -5.5f, 0.0f, 5.0f, 10.0f, 0.0f), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, -0.7854f, 0.0f));
        PartDefinition redCoral = corals.addOrReplaceChild(PartNames.RED_CORAL, CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f));
        redCoral.addOrReplaceChild(PartNames.RED_CORAL_SECOND, CubeListBuilder.create().texOffs(0, InputConstants.KEY_F21).addBox(-2.5f, -5.5f, 0.0f, 4.0f, 10.0f, 0.0f), PartPose.offsetAndRotation(-0.5f, -1.0f, 1.5f, 0.0f, -0.829f, 0.0f));
        redCoral.addOrReplaceChild(PartNames.RED_CORAL_FIRST, CubeListBuilder.create().texOffs(0, InputConstants.KEY_F21).addBox(-4.5f, -5.5f, 0.0f, 6.0f, 10.0f, 0.0f), PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 0.7854f, 0.0f));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override // net.minecraft.client.model.animal.nautilus.NautilusModel, net.minecraft.client.model.Model
    public void setupAnim(final NautilusRenderState state) {
        super.setupAnim(state);
        this.corals.visible = state.bodyArmorItem.isEmpty();
    }
}
