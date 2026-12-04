package net.minecraft.client.model.animal.chicken;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/animal/chicken/ChickenModel.class */
public abstract class ChickenModel extends EntityModel<ChickenRenderState> {
    public static final float Y_OFFSET = 16.0f;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart rightWing;
    private final ModelPart leftWing;

    public ChickenModel(final ModelPart root) {
        super(root);
        this.rightLeg = root.getChild(PartNames.RIGHT_LEG);
        this.leftLeg = root.getChild(PartNames.LEFT_LEG);
        this.rightWing = root.getChild(PartNames.RIGHT_WING);
        this.leftWing = root.getChild(PartNames.LEFT_WING);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final ChickenRenderState state) {
        super.setupAnim((ChickenModel) state);
        float flapAngle = (Mth.sin(state.flap) + 1.0f) * state.flapSpeed;
        float animationSpeed = state.walkAnimationSpeed;
        float animationPos = state.walkAnimationPos;
        this.rightLeg.xRot = Mth.cos(animationPos * 0.6662f) * 1.4f * animationSpeed;
        this.leftLeg.xRot = Mth.cos((animationPos * 0.6662f) + 3.1415927f) * 1.4f * animationSpeed;
        this.rightWing.zRot = flapAngle;
        this.leftWing.zRot = -flapAngle;
    }
}
