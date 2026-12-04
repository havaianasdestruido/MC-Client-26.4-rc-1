package net.minecraft.client.model.animal.bee;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.state.BeeRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/bee/BeeModel.class */
public abstract class BeeModel extends EntityModel<BeeRenderState> {
    protected static final String BONE = "bone";
    protected static final String STINGER = "stinger";
    protected static final String FRONT_LEGS = "front_legs";
    protected static final String MIDDLE_LEGS = "middle_legs";
    protected static final String BACK_LEGS = "back_legs";
    protected final ModelPart bone;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart frontLeg;
    private final ModelPart midLeg;
    private final ModelPart backLeg;
    private final ModelPart stinger;

    public BeeModel(final ModelPart root) {
        super(root);
        this.bone = root.getChild("bone");
        ModelPart body = this.bone.getChild(PartNames.BODY);
        this.stinger = body.getChild(STINGER);
        this.rightWing = this.bone.getChild(PartNames.RIGHT_WING);
        this.leftWing = this.bone.getChild(PartNames.LEFT_WING);
        this.frontLeg = this.bone.getChild(FRONT_LEGS);
        this.midLeg = this.bone.getChild(MIDDLE_LEGS);
        this.backLeg = this.bone.getChild(BACK_LEGS);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final BeeRenderState state) {
        super.setupAnim((BeeModel) state);
        this.stinger.visible = state.hasStinger;
        if (!state.isOnGround) {
            float speed = state.ageInTicks * 120.32113f * 0.017453292f;
            this.rightWing.yRot = 0.0f;
            this.rightWing.zRot = Mth.cos(speed) * 3.1415927f * 0.15f;
            this.leftWing.xRot = this.rightWing.xRot;
            this.leftWing.yRot = this.rightWing.yRot;
            this.leftWing.zRot = -this.rightWing.zRot;
            this.frontLeg.xRot = 0.7853982f;
            this.midLeg.xRot = 0.7853982f;
            this.backLeg.xRot = 0.7853982f;
        }
        if (!state.isAngry && !state.isOnGround) {
            float speed2 = Mth.cos(state.ageInTicks * 0.18f);
            bobUpAndDown(speed2, state.ageInTicks);
        }
        float rollAmount = state.rollAmount;
        if (rollAmount > 0.0f) {
            this.bone.xRot = Mth.rotLerpRad(rollAmount, this.bone.xRot, 3.0915928f);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void bobUpAndDown(final float speed, final float ageInTicks) {
        this.bone.xRot = 0.1f + (speed * 3.1415927f * 0.025f);
        this.bone.y -= Mth.cos(ageInTicks * 0.18f) * 0.9f;
        this.frontLeg.xRot = ((-speed) * 3.1415927f * 0.1f) + 0.3926991f;
        this.backLeg.xRot = ((-speed) * 3.1415927f * 0.05f) + 0.7853982f;
    }
}
