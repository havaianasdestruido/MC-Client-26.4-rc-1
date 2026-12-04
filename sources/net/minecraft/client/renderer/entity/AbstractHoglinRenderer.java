package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.monster.hoglin.BabyHoglinModel;
import net.minecraft.client.model.monster.hoglin.HoglinModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.hoglin.HoglinBase;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/AbstractHoglinRenderer.class */
public abstract class AbstractHoglinRenderer<T extends Mob & HoglinBase> extends AgeableMobRenderer<T, HoglinRenderState, HoglinModel> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractHoglinRenderer<T>) ((Mob) entity), (HoglinRenderState) state, partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractHoglinRenderer<T>) ((Mob) entity), (HoglinRenderState) state, partialTicks);
    }

    public AbstractHoglinRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation adultLayer, final ModelLayerLocation babyLayer, final float shadow) {
        super(context, new HoglinModel(context.bakeLayer(adultLayer)), new BabyHoglinModel(context.bakeLayer(babyLayer)), shadow);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public HoglinRenderState createRenderState() {
        return new HoglinRenderState();
    }

    public void extractRenderState(final T entity, final HoglinRenderState state, final float partialTicks) {
        super.extractRenderState((AbstractHoglinRenderer<T>) entity, (T) state, partialTicks);
        state.attackAnimationRemainingTicks = entity.getAttackAnimationRemainingTicks();
    }
}
