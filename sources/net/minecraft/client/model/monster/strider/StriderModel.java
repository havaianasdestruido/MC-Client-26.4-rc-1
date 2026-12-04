package net.minecraft.client.model.monster.strider;

import java.util.function.BiConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.renderer.entity.state.StriderRenderState;
import net.minecraft.util.Mth;

/* loaded from: client (1).jar:net/minecraft/client/model/monster/strider/StriderModel.class */
public abstract class StriderModel extends EntityModel<StriderRenderState> {
    protected static final float SPEED = 1.5f;
    protected final ModelPart rightLeg;
    protected final ModelPart leftLeg;
    protected final ModelPart body;

    protected abstract void customAnimations(final float animationPos, final float animationSpeed, final float ageInTicks);

    public StriderModel(final ModelPart root) {
        super(root);
        this.rightLeg = root.getChild(PartNames.RIGHT_LEG);
        this.leftLeg = root.getChild(PartNames.LEFT_LEG);
        this.body = root.getChild(PartNames.BODY);
    }

    @Override // net.minecraft.client.model.Model
    public void setupAnim(final StriderRenderState state) {
        super.setupAnim((StriderModel) state);
        float animationPos = state.walkAnimationPos;
        float animationSpeed = Math.min(state.walkAnimationSpeed, 0.25f);
        if (!state.isRidden) {
            this.body.xRot = state.xRot * 0.017453292f;
            this.body.yRot = state.yRot * 0.017453292f;
        } else {
            this.body.xRot = 0.0f;
            this.body.yRot = 0.0f;
        }
        this.body.zRot = 0.1f * Mth.sin(animationPos * 1.5f) * 4.0f * animationSpeed;
        this.leftLeg.xRot = Mth.sin(animationPos * 1.5f * 0.5f) * 2.0f * animationSpeed;
        this.rightLeg.xRot = Mth.sin((animationPos * 1.5f * 0.5f) + 3.1415927f) * 2.0f * animationSpeed;
        this.leftLeg.zRot = 0.17453292f * Mth.cos(animationPos * 1.5f * 0.5f) * animationSpeed;
        this.rightLeg.zRot = 0.17453292f * Mth.cos((animationPos * 1.5f * 0.5f) + 3.1415927f) * animationSpeed;
        customAnimations(animationPos, animationSpeed, state.ageInTicks);
    }

    public void animateBristle(final float ageInTicks, final float bristleFlow, final ModelPart firstBristle, final ModelPart secondBristle, final ModelPart thirdBristle, final BiConsumer<ModelPart, Float> addRotationFunction) {
        addRotationFunction.accept(firstBristle, Float.valueOf(bristleFlow * 0.6f));
        addRotationFunction.accept(secondBristle, Float.valueOf(bristleFlow * 1.2f));
        addRotationFunction.accept(thirdBristle, Float.valueOf(bristleFlow * 1.3f));
        addRotationFunction.accept(firstBristle, Float.valueOf(0.1f * Mth.sin(ageInTicks * 0.4f)));
        addRotationFunction.accept(secondBristle, Float.valueOf(0.1f * Mth.sin(ageInTicks * 0.2f)));
        addRotationFunction.accept(thirdBristle, Float.valueOf(0.05f * Mth.sin(ageInTicks * (-0.4f))));
    }
}
