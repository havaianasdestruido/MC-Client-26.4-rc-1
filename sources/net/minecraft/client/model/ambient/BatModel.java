package net.minecraft.client.model.ambient;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.definitions.BatAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/* loaded from: client (1).jar:net/minecraft/client/model/ambient/BatModel.class */
public class BatModel extends EntityModel<BatRenderState> {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightWingTip;
    private final ModelPart leftWingTip;
    private final ModelPart feet;
    private final KeyframeAnimation flyingAnimation;
    private final KeyframeAnimation restingAnimation;

    public BatModel(final ModelPart root) {
        super(root, RenderTypes::entityCutoutCull);
        this.body = root.getChild(PartNames.BODY);
        this.head = root.getChild(PartNames.HEAD);
        this.rightWing = this.body.getChild(PartNames.RIGHT_WING);
        this.rightWingTip = this.rightWing.getChild(PartNames.RIGHT_WING_TIP);
        this.leftWing = this.body.getChild(PartNames.LEFT_WING);
        this.leftWingTip = this.leftWing.getChild(PartNames.LEFT_WING_TIP);
        this.feet = this.body.getChild(PartNames.FEET);
        this.flyingAnimation = BatAnimation.BAT_FLYING.bake(root);
        this.restingAnimation = BatAnimation.BAT_RESTING.bake(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition body = partdefinition.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, 0.0f, -1.0f, 3.0f, 5.0f, 2.0f), PartPose.offset(0.0f, 17.0f, 0.0f));
        PartDefinition head = partdefinition.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create().texOffs(0, 7).addBox(-2.0f, -3.0f, -1.0f, 4.0f, 3.0f, 2.0f), PartPose.offset(0.0f, 17.0f, 0.0f));
        head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create().texOffs(1, 15).addBox(-2.5f, -4.0f, 0.0f, 3.0f, 5.0f, 0.0f), PartPose.offset(-1.5f, -2.0f, 0.0f));
        head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create().texOffs(8, 15).addBox(-0.1f, -3.0f, 0.0f, 3.0f, 5.0f, 0.0f), PartPose.offset(1.1f, -3.0f, 0.0f));
        PartDefinition rightWing = body.addOrReplaceChild(PartNames.RIGHT_WING, CubeListBuilder.create().texOffs(12, 0).addBox(-2.0f, -2.0f, 0.0f, 2.0f, 7.0f, 0.0f), PartPose.offset(-1.5f, 0.0f, 0.0f));
        rightWing.addOrReplaceChild(PartNames.RIGHT_WING_TIP, CubeListBuilder.create().texOffs(16, 0).addBox(-6.0f, -2.0f, 0.0f, 6.0f, 8.0f, 0.0f), PartPose.offset(-2.0f, 0.0f, 0.0f));
        PartDefinition leftWing = body.addOrReplaceChild(PartNames.LEFT_WING, CubeListBuilder.create().texOffs(12, 7).addBox(0.0f, -2.0f, 0.0f, 2.0f, 7.0f, 0.0f), PartPose.offset(1.5f, 0.0f, 0.0f));
        leftWing.addOrReplaceChild(PartNames.LEFT_WING_TIP, CubeListBuilder.create().texOffs(16, 8).addBox(0.0f, -2.0f, 0.0f, 6.0f, 8.0f, 0.0f), PartPose.offset(2.0f, 0.0f, 0.0f));
        body.addOrReplaceChild(PartNames.FEET, CubeListBuilder.create().texOffs(16, 16).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 2.0f, 0.0f), PartPose.offset(0.0f, 5.0f, 0.0f));
        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final BatRenderState state) {
        super.setupAnim((BatModel) state);
        if (state.isResting) {
            applyHeadRotation(state.yRot);
        }
        this.flyingAnimation.apply(state.flyAnimationState, state.ageInTicks);
        this.restingAnimation.apply(state.restAnimationState, state.ageInTicks);
    }

    private void applyHeadRotation(final float yRot) {
        this.head.yRot = yRot * 0.017453292f;
    }
}
