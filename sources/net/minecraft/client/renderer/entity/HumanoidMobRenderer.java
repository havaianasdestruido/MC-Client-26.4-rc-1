package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwingAnimationType;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/HumanoidMobRenderer.class */
public abstract class HumanoidMobRenderer<T extends Mob, S extends HumanoidRenderState, M extends HumanoidModel<S>> extends AgeableMobRenderer<T, S, M> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final LivingEntityRenderState state, final float partialTicks) {
        extractRenderState((HumanoidMobRenderer<T, S, M>) ((Mob) entity), (Mob) ((HumanoidRenderState) state), partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((HumanoidMobRenderer<T, S, M>) ((Mob) entity), (Mob) ((HumanoidRenderState) state), partialTicks);
    }

    public HumanoidMobRenderer(final EntityRendererProvider.Context context, final M model, final float shadow) {
        this(context, model, model, shadow);
    }

    public HumanoidMobRenderer(final EntityRendererProvider.Context context, final M model, final M babyModel, final float shadow) {
        this(context, model, babyModel, shadow, CustomHeadLayer.Transforms.DEFAULT);
    }

    public HumanoidMobRenderer(final EntityRendererProvider.Context context, final M model, final M babyModel, final float shadow, final CustomHeadLayer.Transforms customHeadTransforms) {
        super(context, model, babyModel, shadow);
        addLayer(new CustomHeadLayer(this, context.getModelSet(), context.getPlayerSkinRenderCache(), customHeadTransforms));
        addLayer(new WingsLayer(this, context.getModelSet(), context.getEquipmentRenderer()));
        addLayer(new ItemInHandLayer(this));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public HumanoidModel.ArmPose getArmPose(final T mob, final HumanoidArm arm) {
        ItemStack itemHeldByArm = mob.getItemHeldByArm(arm);
        if (usesSpearPose(itemHeldByArm, arm, mob)) {
            return HumanoidModel.ArmPose.SPEAR;
        }
        return HumanoidModel.ArmPose.EMPTY;
    }

    public static boolean usesSpearPose(final ItemStack item, final HumanoidArm arm, final LivingEntity entity) {
        LivingEntity.SwingDescription currentSwing = entity.getCurrentSwing();
        return (currentSwing != null && currentSwing.hand().asArm(entity.getMainArm()) == arm && currentSwing.animation().type() == SwingAnimationType.STAB) || item.is((TagKey) ItemTags.SPEARS);
    }

    public void extractRenderState(final T entity, final S state, final float partialTicks) {
        super.extractRenderState((HumanoidMobRenderer<T, S, M>) entity, (T) state, partialTicks);
        extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
        state.leftArmPose = getArmPose(entity, HumanoidArm.LEFT);
        state.rightArmPose = getArmPose(entity, HumanoidArm.RIGHT);
    }

    public static void extractHumanoidRenderState(final LivingEntity entity, final HumanoidRenderState state, final float partialTicks, final ItemModelResolver itemModelResolver) {
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, itemModelResolver, partialTicks);
        state.isCrouching = entity.isCrouching();
        state.isFallFlying = entity.isFallFlying();
        state.isVisuallySwimming = entity.isVisuallySwimming();
        state.isPassenger = entity.isPassenger();
        state.speedValue = 1.0f;
        if (state.isFallFlying) {
            state.speedValue = (float) entity.getDeltaMovement().lengthSqr();
            state.speedValue /= 0.2f;
            state.speedValue *= state.speedValue * state.speedValue;
        }
        if (state.speedValue < 1.0f) {
            state.speedValue = 1.0f;
        }
        state.swimAmount = entity.getSwimAmount(partialTicks);
        state.useItemHand = entity.getUsedItemHand();
        state.maxCrossbowChargeDuration = CrossbowItem.getChargeDuration(entity.getUseItem(), entity);
        state.ticksUsingItem = entity.getTicksUsingItem(partialTicks);
        state.isUsingItem = entity.isUsingItem();
        state.elytraRotX = entity.elytraAnimationState.getRotX(partialTicks);
        state.elytraRotY = entity.elytraAnimationState.getRotY(partialTicks);
        state.elytraRotZ = entity.elytraAnimationState.getRotZ(partialTicks);
        state.headEquipment = getEquipmentIfRenderable(entity, EquipmentSlot.HEAD);
        state.chestEquipment = getEquipmentIfRenderable(entity, EquipmentSlot.CHEST);
        state.legsEquipment = getEquipmentIfRenderable(entity, EquipmentSlot.LEGS);
        state.feetEquipment = getEquipmentIfRenderable(entity, EquipmentSlot.FEET);
    }

    private static ItemStack getEquipmentIfRenderable(final LivingEntity entity, final EquipmentSlot slot) {
        ItemStack itemStack = entity.getItemBySlot(slot);
        return HumanoidArmorLayer.shouldRender(itemStack, slot) ? itemStack.copy() : ItemStack.EMPTY;
    }
}
