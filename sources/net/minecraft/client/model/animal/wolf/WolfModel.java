package net.minecraft.client.model.animal.wolf;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/wolf/WolfModel.class */
public abstract class WolfModel extends EntityModel<WolfRenderState> {
    protected final ModelPart head;
    protected final ModelPart body;
    protected final ModelPart rightHindLeg;
    protected final ModelPart leftHindLeg;
    protected final ModelPart rightFrontLeg;
    protected final ModelPart leftFrontLeg;
    protected final ModelPart tail;

    public WolfModel(final ModelPart root) {
        super(root);
        this.head = root.getChild(PartNames.HEAD);
        this.body = root.getChild(PartNames.BODY);
        this.rightHindLeg = root.getChild(PartNames.RIGHT_HIND_LEG);
        this.leftHindLeg = root.getChild(PartNames.LEFT_HIND_LEG);
        this.rightFrontLeg = root.getChild(PartNames.RIGHT_FRONT_LEG);
        this.leftFrontLeg = root.getChild(PartNames.LEFT_FRONT_LEG);
        this.tail = root.getChild(PartNames.TAIL);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final WolfRenderState state) {
        super.setupAnim((WolfModel) state);
        float animationPos = state.walkAnimationPos;
        float animationSpeed = state.walkAnimationSpeed;
        if (state.isAngry) {
            this.tail.yRot = 0.0f;
        } else {
            this.tail.yRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
        }
        if (state.isSitting) {
            setSittingPose(state);
        } else {
            this.rightHindLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
            this.leftHindLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
            this.rightFrontLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
            this.leftFrontLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
        }
        shakeOffWater(state);
        this.head.xRot = state.xRot * 0.017453292f;
        this.head.yRot = state.yRot * 0.017453292f;
        this.tail.xRot = state.tailAngle;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void shakeOffWater(final WolfRenderState state) {
        this.body.zRot = state.getBodyRollAngle(-0.16f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setSittingPose(final WolfRenderState state) {
        float ageScale = state.ageScale;
        this.body.y += 4.0f * ageScale;
        this.body.z -= 2.0f * ageScale;
        this.body.xRot = 0.7853982f;
        this.tail.y += 9.0f * ageScale;
        this.tail.z -= 2.0f * ageScale;
        this.rightHindLeg.y += 6.7f * ageScale;
        this.rightHindLeg.z -= 5.0f * ageScale;
        this.rightHindLeg.xRot = 4.712389f;
        this.leftHindLeg.y += 6.7f * ageScale;
        this.leftHindLeg.z -= 5.0f * ageScale;
        this.leftHindLeg.xRot = 4.712389f;
        this.rightFrontLeg.xRot = 5.811947f;
        this.rightFrontLeg.x += 0.01f * ageScale;
        this.rightFrontLeg.y += 1.0f * ageScale;
        this.leftFrontLeg.xRot = 5.811947f;
        this.leftFrontLeg.x -= 0.01f * ageScale;
        this.leftFrontLeg.y += 1.0f * ageScale;
    }
}
