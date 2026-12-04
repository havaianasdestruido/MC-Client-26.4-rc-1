package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.item.CrossbowItem;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/IllagerRenderer.class */
public abstract class IllagerRenderer<T extends AbstractIllager, S extends IllagerRenderState> extends MobRenderer<T, S, IllagerModel<S>> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((IllagerRenderer<T, S>) ((AbstractIllager) entity), (AbstractIllager) ((IllagerRenderState) state), partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((IllagerRenderer<T, S>) ((AbstractIllager) entity), (AbstractIllager) ((IllagerRenderState) state), partialTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public IllagerRenderer(final EntityRendererProvider.Context context, final IllagerModel<S> model, final float shadow) {
        super(context, model, shadow);
        addLayer(new CustomHeadLayer(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
    }

    public void extractRenderState(final T entity, final S state, final float partialTicks) {
        super.extractRenderState((IllagerRenderer<T, S>) entity, (T) state, partialTicks);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTicks);
        state.isRiding = entity.isPassenger();
        state.mainArm = entity.getMainArm();
        state.armPose = entity.getArmPose();
        state.maxCrossbowChargeDuration = state.armPose == AbstractIllager.IllagerArmPose.CROSSBOW_CHARGE ? CrossbowItem.getChargeDuration(entity.getUseItem(), entity) : 0;
        state.ticksUsingItem = entity.getTicksUsingItem(partialTicks);
        state.isAggressive = entity.isAggressive();
    }
}
