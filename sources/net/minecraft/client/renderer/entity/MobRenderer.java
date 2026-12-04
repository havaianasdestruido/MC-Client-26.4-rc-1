package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/MobRenderer.class */
public abstract class MobRenderer<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends LivingEntityRenderer<T, S, M> {
    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ boolean shouldShowName(final LivingEntity entity, final double distanceToCameraSq) {
        return shouldShowName((MobRenderer<T, S, M>) ((Mob) entity), distanceToCameraSq);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ float getShadowRadius(final EntityRenderState state) {
        return getShadowRadius((MobRenderer<T, S, M>) ((LivingEntityRenderState) state));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ boolean shouldShowName(final Entity entity, final double distanceToCameraSq) {
        return shouldShowName((MobRenderer<T, S, M>) ((Mob) entity), distanceToCameraSq);
    }

    public MobRenderer(final EntityRendererProvider.Context context, final M model, final float shadow) {
        super(context, model, shadow);
    }

    protected boolean shouldShowName(final T entity, final double distanceToCameraSq) {
        return super.shouldShowName((MobRenderer<T, S, M>) entity, distanceToCameraSq) && (entity.shouldShowName() || (entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public float getShadowRadius(final S state) {
        return super.getShadowRadius((MobRenderer<T, S, M>) state) * state.ageScale;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean checkMagicName(final Entity entity, final String magicName) {
        Component customName = entity.getCustomName();
        return customName != null && magicName.equals(customName.getString(magicName.length() + 1));
    }
}
