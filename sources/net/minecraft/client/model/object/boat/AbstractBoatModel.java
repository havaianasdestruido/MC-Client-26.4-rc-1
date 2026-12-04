package net.minecraft.client.model.object.boat;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/object/boat/AbstractBoatModel.class */
public abstract class AbstractBoatModel extends EntityModel<BoatRenderState> {
    private final ModelPart leftPaddle;
    private final ModelPart rightPaddle;

    public AbstractBoatModel(final ModelPart root) {
        super(root);
        this.leftPaddle = root.getChild(PartNames.LEFT_PADDLE);
        this.rightPaddle = root.getChild(PartNames.RIGHT_PADDLE);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final BoatRenderState state) {
        super.setupAnim((AbstractBoatModel) state);
        animatePaddle(state.rowingTimeLeft, 0, this.leftPaddle);
        animatePaddle(state.rowingTimeRight, 1, this.rightPaddle);
    }

    private static void animatePaddle(final float time, final int side, final ModelPart paddle) {
        paddle.xRot = Mth.clampedLerp((Mth.sin(-time) + 1.0f) / 2.0f, -1.0471976f, -0.2617994f);
        paddle.yRot = Mth.clampedLerp((Mth.sin((-time) + 1.0f) + 1.0f) / 2.0f, -0.7853982f, 0.7853982f);
        if (side == 1) {
            paddle.yRot = 3.1415927f - paddle.yRot;
        }
    }
}
