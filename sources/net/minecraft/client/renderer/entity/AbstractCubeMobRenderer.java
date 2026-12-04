package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/AbstractCubeMobRenderer.class */
public abstract class AbstractCubeMobRenderer<T extends AbstractCubeMob, S extends SlimeRenderState, M extends EntityModel<? super S>> extends MobRenderer<T, S, M> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractCubeMobRenderer<T, S, M>) ((AbstractCubeMob) entity), (AbstractCubeMob) ((SlimeRenderState) state), partialTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void scale(final LivingEntityRenderState state, final PoseStack poseStack) {
        scale((AbstractCubeMobRenderer<T, S, M>) ((SlimeRenderState) state), poseStack);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractCubeMobRenderer<T, S, M>) ((AbstractCubeMob) entity), (AbstractCubeMob) ((SlimeRenderState) state), partialTicks);
    }

    public AbstractCubeMobRenderer(final EntityRendererProvider.Context context, final M model) {
        super(context, model, 0.25f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.MobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public float getShadowRadius(final SlimeRenderState state) {
        return state.size * 0.25f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void scale(final S state, final PoseStack poseStack) {
        super.scale((AbstractCubeMobRenderer<T, S, M>) state, poseStack);
        applySizeAndSquish(state, poseStack);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void downscaleSlightly(final PoseStack poseStack) {
        poseStack.scale(0.999f, 0.999f, 0.999f);
        poseStack.translate(0.0f, 0.001f, 0.0f);
    }

    protected void applySizeAndSquish(final S state, final PoseStack poseStack) {
        float size = state.size;
        float ss = state.squish / ((size * 0.5f) + 1.0f);
        float w = 1.0f / (ss + 1.0f);
        poseStack.scale(w * size, (1.0f / w) * size, w * size);
    }

    public void extractRenderState(final T entity, final S state, final float partialTicks) {
        super.extractRenderState((AbstractCubeMobRenderer<T, S, M>) entity, (T) state, partialTicks);
        state.squish = Mth.lerp(partialTicks, entity.oSquish, entity.squish);
        state.size = entity.getSize();
    }
}
