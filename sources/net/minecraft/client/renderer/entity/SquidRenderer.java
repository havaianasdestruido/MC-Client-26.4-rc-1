package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.animal.squid.SquidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.squid.Squid;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/SquidRenderer.class */
public class SquidRenderer<T extends Squid> extends AgeableMobRenderer<T, SquidRenderState, SquidModel> {
    private static final Identifier SQUID_LOCATION = Identifier.withDefaultNamespace("textures/entity/squid/squid.png");
    private static final Identifier SQUID_BABY_LOCATION = Identifier.withDefaultNamespace("textures/entity/squid/squid_baby.png");

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((SquidRenderer<T>) ((Squid) entity), (SquidRenderState) state, partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((SquidRenderer<T>) ((Squid) entity), (SquidRenderState) state, partialTicks);
    }

    public SquidRenderer(final EntityRendererProvider.Context context, final SquidModel model, final SquidModel babyModel) {
        super(context, model, babyModel, 0.7f);
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final SquidRenderState state) {
        return state.isBaby ? SQUID_BABY_LOCATION : SQUID_LOCATION;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public SquidRenderState createRenderState() {
        return new SquidRenderState();
    }

    public void extractRenderState(final T entity, final SquidRenderState state, final float partialTicks) {
        super.extractRenderState((SquidRenderer<T>) entity, (T) state, partialTicks);
        state.tentacleAngle = Mth.lerp(partialTicks, entity.oldTentacleAngle, entity.tentacleAngle);
        state.xBodyRot = Mth.lerp(partialTicks, entity.xBodyRotO, entity.xBodyRot);
        state.zBodyRot = Mth.lerp(partialTicks, entity.zBodyRotO, entity.zBodyRot);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final SquidRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        poseStack.translate(0.0f, state.isBaby ? 0.25f : 0.5f, 0.0f);
        poseStack.rotateDegrees(Axis.YP, 180.0f - bodyRot);
        poseStack.rotateDegrees(Axis.XP, state.xBodyRot);
        poseStack.rotateDegrees(Axis.YP, state.zBodyRot);
        poseStack.translate(0.0f, state.isBaby ? -0.6f : -1.2f, 0.0f);
    }
}
