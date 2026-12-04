package net.minecraft.client.model.monster.creeper;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/creeper/CreeperModel.class */
public class CreeperModel extends EntityModel<CreeperRenderState> {
    private final ModelPart head;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private static final int Y_OFFSET = 6;

    public CreeperModel(final ModelPart root) {
        super(root);
        this.head = root.getChild(PartNames.HEAD);
        this.leftHindLeg = root.getChild(PartNames.RIGHT_HIND_LEG);
        this.rightHindLeg = root.getChild(PartNames.LEFT_HIND_LEG);
        this.leftFrontLeg = root.getChild(PartNames.RIGHT_FRONT_LEG);
        this.rightFrontLeg = root.getChild(PartNames.LEFT_FRONT_LEG);
    }

    public static LayerDefinition createBodyLayer(final CubeDeformation g) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, g), PartPose.offset(0.0f, 6.0f, 0.0f));
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(16, 16).addBox(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, g), PartPose.offset(0.0f, 6.0f, 0.0f));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 16).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 4.0f, g);
        root.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, leg, PartPose.offset(-2.0f, 18.0f, 4.0f));
        root.addOrReplaceChild(PartNames.LEFT_HIND_LEG, leg, PartPose.offset(2.0f, 18.0f, 4.0f));
        root.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, leg, PartPose.offset(-2.0f, 18.0f, -4.0f));
        root.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, leg, PartPose.offset(2.0f, 18.0f, -4.0f));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final CreeperRenderState state) {
        super.setupAnim((CreeperModel) state);
        this.head.yRot = state.yRot * 0.017453292f;
        this.head.xRot = state.xRot * 0.017453292f;
        float animationSpeed = state.walkAnimationSpeed;
        float animationPos = state.walkAnimationPos;
        this.rightHindLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
        this.leftHindLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
        this.rightFrontLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
        this.leftFrontLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
    }
}
