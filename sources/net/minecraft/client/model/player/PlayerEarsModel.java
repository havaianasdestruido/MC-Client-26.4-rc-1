package net.minecraft.client.model.player;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/* loaded from: client (1).jar:net/minecraft/client/model/player/PlayerEarsModel.class */
public class PlayerEarsModel extends PlayerModel {
    public PlayerEarsModel(final ModelPart root) {
        super(root, false);
    }

    public static LayerDefinition createEarsLayer() {
        MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, false);
        PartDefinition root = mesh.getRoot().clearRecursively();
        PartDefinition head = root.getChild(PartNames.HEAD);
        CubeListBuilder earCube = CubeListBuilder.create().texOffs(24, 0).addBox(-3.0f, -6.0f, -1.0f, 6.0f, 6.0f, 1.0f, new CubeDeformation(1.0f));
        head.addOrReplaceChild(PartNames.LEFT_EAR, earCube, PartPose.offset(-6.0f, -6.0f, 0.0f));
        head.addOrReplaceChild(PartNames.RIGHT_EAR, earCube, PartPose.offset(6.0f, -6.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
