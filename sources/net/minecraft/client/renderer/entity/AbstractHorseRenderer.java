package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/AbstractHorseRenderer.class */
public abstract class AbstractHorseRenderer<T extends AbstractHorse, S extends EquineRenderState, M extends EntityModel<? super S>> extends AgeableMobRenderer<T, S, M> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractHorseRenderer<T, S, M>) ((AbstractHorse) entity), (AbstractHorse) ((EquineRenderState) state), partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractHorseRenderer<T, S, M>) ((AbstractHorse) entity), (AbstractHorse) ((EquineRenderState) state), partialTicks);
    }

    public AbstractHorseRenderer(final EntityRendererProvider.Context context, final M model, final M babyModel) {
        super(context, model, babyModel, 0.75f);
    }

    public void extractRenderState(final T entity, final S state, final float partialTicks) {
        super.extractRenderState((AbstractHorseRenderer<T, S, M>) entity, (T) state, partialTicks);
        state.saddle = entity.getItemBySlot(EquipmentSlot.SADDLE).copy();
        state.bodyArmorItem = entity.getBodyArmorItem().copy();
        state.isRidden = entity.isVehicle();
        state.eatAnimation = entity.getEatAnim(partialTicks);
        state.standAnimation = entity.getStandAnim(partialTicks);
        state.feedingAnimation = entity.getMouthAnim(partialTicks);
        state.animateTail = entity.tailCounter > 0;
    }
}
