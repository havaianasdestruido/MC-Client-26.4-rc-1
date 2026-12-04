package net.minecraft.client.model.animal.llama;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LlamaRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/llama/LlamaModel.class */
public class LlamaModel extends EntityModel<LlamaRenderState> {
    private final ModelPart head;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightChest;
    private final ModelPart leftChest;

    public LlamaModel(final ModelPart root) {
        super(root);
        this.head = root.getChild(PartNames.HEAD);
        this.rightChest = root.getChild(PartNames.RIGHT_CHEST);
        this.leftChest = root.getChild(PartNames.LEFT_CHEST);
        this.rightHindLeg = root.getChild(PartNames.RIGHT_HIND_LEG);
        this.leftHindLeg = root.getChild(PartNames.LEFT_HIND_LEG);
        this.rightFrontLeg = root.getChild(PartNames.RIGHT_FRONT_LEG);
        this.leftFrontLeg = root.getChild(PartNames.LEFT_FRONT_LEG);
    }

    public static LayerDefinition createBodyLayer(final CubeDeformation g) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, -14.0f, -10.0f, 4.0f, 4.0f, 9.0f, g).texOffs(0, 14).addBox(PartNames.NECK, -4.0f, -16.0f, -6.0f, 8.0f, 18.0f, 6.0f, g).texOffs(17, 0).addBox("ear", -4.0f, -19.0f, -4.0f, 3.0f, 3.0f, 2.0f, g).texOffs(17, 0).addBox("ear", 1.0f, -19.0f, -4.0f, 3.0f, 3.0f, 2.0f, g), PartPose.offset(0.0f, 7.0f, -6.0f));
        root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(29, 0).addBox(-6.0f, -10.0f, -7.0f, 12.0f, 18.0f, 10.0f, g), PartPose.offsetAndRotation(0.0f, 5.0f, 2.0f, 1.5707964f, 0.0f, 0.0f));
        root.addOrReplaceChild(PartNames.RIGHT_CHEST, CubeListBuilder.create().texOffs(45, 28).addBox(-3.0f, 0.0f, 0.0f, 8.0f, 8.0f, 3.0f, g), PartPose.offsetAndRotation(-8.5f, 3.0f, 3.0f, 0.0f, 1.5707964f, 0.0f));
        root.addOrReplaceChild(PartNames.LEFT_CHEST, CubeListBuilder.create().texOffs(45, 41).addBox(-3.0f, 0.0f, 0.0f, 8.0f, 8.0f, 3.0f, g), PartPose.offsetAndRotation(5.5f, 3.0f, 3.0f, 0.0f, 1.5707964f, 0.0f));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(29, 29).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 14.0f, 4.0f, g);
        root.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, leg, PartPose.offset(-3.5f, 10.0f, 6.0f));
        root.addOrReplaceChild(PartNames.LEFT_HIND_LEG, leg, PartPose.offset(3.5f, 10.0f, 6.0f));
        root.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, leg, PartPose.offset(-3.5f, 10.0f, -5.0f));
        root.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, leg, PartPose.offset(3.5f, 10.0f, -5.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final LlamaRenderState state) {
        super.setupAnim((LlamaModel) state);
        this.head.xRot = state.xRot * 0.017453292f;
        this.head.yRot = state.yRot * 0.017453292f;
        float animationSpeed = state.walkAnimationSpeed;
        float animationPos = state.walkAnimationPos;
        this.rightHindLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
        this.leftHindLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
        this.rightFrontLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
        this.leftFrontLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
        this.rightChest.visible = state.hasChest;
        this.leftChest.visible = state.hasChest;
    }
}
