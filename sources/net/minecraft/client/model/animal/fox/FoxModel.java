package net.minecraft.client.model.animal.fox;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/fox/FoxModel.class */
public abstract class FoxModel extends EntityModel<FoxRenderState> {
    public final ModelPart head;
    protected final ModelPart body;
    protected final ModelPart rightHindLeg;
    protected final ModelPart leftHindLeg;
    protected final ModelPart rightFrontLeg;
    protected final ModelPart leftFrontLeg;
    protected final ModelPart tail;
    private float legMotionPos;

    public FoxModel(final ModelPart root) {
        super(root);
        this.head = root.getChild(PartNames.HEAD);
        this.body = root.getChild(PartNames.BODY);
        this.rightHindLeg = root.getChild(PartNames.RIGHT_HIND_LEG);
        this.leftHindLeg = root.getChild(PartNames.LEFT_HIND_LEG);
        this.rightFrontLeg = root.getChild(PartNames.RIGHT_FRONT_LEG);
        this.leftFrontLeg = root.getChild(PartNames.LEFT_FRONT_LEG);
        this.tail = this.body.getChild(PartNames.TAIL);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final FoxRenderState state) {
        super.setupAnim((FoxModel) state);
        setWalkingPose(state);
        if (state.isCrouching) {
            setCrouchingPose(state);
        } else if (state.isSleeping) {
            setSleepingPose(state);
        } else if (state.isSitting) {
            setSittingPose(state);
        }
        if (state.isPouncing) {
            setPouncingPose(state);
        }
        if (!state.isSleeping && !state.isFaceplanted && !state.isCrouching) {
            this.head.xRot = state.xRot * 0.017453292f;
            this.head.yRot = state.yRot * 0.017453292f;
        }
        if (state.isSleeping) {
            this.head.xRot = 0.0f;
            this.head.yRot = -2.0943952f;
            this.head.zRot = Mth.cos(state.ageInTicks * 0.027f) / 22.0f;
        }
        if (state.isFaceplanted) {
            this.legMotionPos += 0.67f;
            this.rightHindLeg.xRot = Mth.cos(this.legMotionPos * 0.4662f) * 0.1f;
            this.leftHindLeg.xRot = Mth.cos((this.legMotionPos * 0.4662f) + 3.1415927f) * 0.1f;
            this.rightFrontLeg.xRot = Mth.cos((this.legMotionPos * 0.4662f) + 3.1415927f) * 0.1f;
            this.leftFrontLeg.xRot = Mth.cos(this.legMotionPos * 0.4662f) * 0.1f;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setSittingPose(final FoxRenderState state) {
        this.head.xRot = 0.0f;
        this.head.yRot = 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setSleepingPose(final FoxRenderState state) {
        this.rightHindLeg.visible = false;
        this.leftHindLeg.visible = false;
        this.rightFrontLeg.visible = false;
        this.leftFrontLeg.visible = false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setWalkingPose(final FoxRenderState state) {
        this.head.zRot = state.headRollAngle;
        this.rightHindLeg.visible = true;
        this.leftHindLeg.visible = true;
        this.rightFrontLeg.visible = true;
        this.leftFrontLeg.visible = true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setCrouchingPose(final FoxRenderState state) {
        this.body.xRot += 0.10471976f;
        this.head.y += state.crouchAmount * state.ageScale;
        float wiggleAmount = Mth.cos(state.ageInTicks) * 0.05f;
        this.body.yRot = wiggleAmount;
        this.rightHindLeg.zRot = wiggleAmount;
        this.leftHindLeg.zRot = wiggleAmount;
        this.rightFrontLeg.zRot = wiggleAmount / 2.0f;
        this.leftFrontLeg.zRot = wiggleAmount / 2.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setPouncingPose(final FoxRenderState state) {
    }
}
