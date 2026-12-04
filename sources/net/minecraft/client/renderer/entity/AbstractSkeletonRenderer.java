package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/AbstractSkeletonRenderer.class */
public abstract class AbstractSkeletonRenderer<T extends AbstractSkeleton, S extends SkeletonRenderState> extends HumanoidMobRenderer<T, S, SkeletonModel<S>> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.HumanoidMobRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Mob entity, final HumanoidRenderState state, final float partialTicks) {
        extractRenderState((AbstractSkeletonRenderer<T, S>) ((AbstractSkeleton) entity), (AbstractSkeleton) ((SkeletonRenderState) state), partialTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.HumanoidMobRenderer
    public /* bridge */ /* synthetic */ HumanoidModel.ArmPose getArmPose(final Mob mob, final HumanoidArm arm) {
        return getArmPose((AbstractSkeletonRenderer<T, S>) ((AbstractSkeleton) mob), arm);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.HumanoidMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractSkeletonRenderer<T, S>) ((AbstractSkeleton) entity), (AbstractSkeleton) ((SkeletonRenderState) state), partialTicks);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ boolean isShaking(final LivingEntityRenderState state) {
        return isShaking((AbstractSkeletonRenderer<T, S>) ((SkeletonRenderState) state));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.HumanoidMobRenderer, net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((AbstractSkeletonRenderer<T, S>) ((AbstractSkeleton) entity), (AbstractSkeleton) ((SkeletonRenderState) state), partialTicks);
    }

    public AbstractSkeletonRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation body, final ArmorModelSet<ModelLayerLocation> armorSet) {
        this(context, armorSet, new SkeletonModel(context.bakeLayer(body)));
    }

    public AbstractSkeletonRenderer(final EntityRendererProvider.Context context, final ArmorModelSet<ModelLayerLocation> armorSet, final SkeletonModel<S> bodyModel) {
        super(context, bodyModel, 0.5f);
        addLayer(new HumanoidArmorLayer(this, ArmorModelSet.bake(armorSet, context.getModelSet(), SkeletonModel::new), context.getEquipmentRenderer()));
    }

    public void extractRenderState(final T entity, final S state, final float partialTicks) {
        super.extractRenderState((AbstractSkeletonRenderer<T, S>) entity, (T) state, partialTicks);
        state.isAggressive = entity.isAggressive();
        state.isShaking = entity.isShaking();
        state.isHoldingBow = entity.getMainHandItem().is((ItemStack) Items.BOW);
    }

    protected boolean isShaking(final S state) {
        return state.isShaking;
    }

    protected HumanoidModel.ArmPose getArmPose(final T mob, final HumanoidArm arm) {
        if (mob.getMainArm() == arm && mob.isAggressive() && mob.getMainHandItem().is((ItemStack) Items.BOW)) {
            return HumanoidModel.ArmPose.BOW_AND_ARROW;
        }
        return super.getArmPose((AbstractSkeletonRenderer<T, S>) mob, arm);
    }
}
