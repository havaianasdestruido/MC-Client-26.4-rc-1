package net.minecraft.client.renderer.entity.player;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.BeeStingerLayer;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.Deadmau5EarsLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ParrotOnShoulderLayer;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/player/AvatarRenderer.class */
public class AvatarRenderer<AvatarlikeEntity extends Avatar & ClientAvatarEntity> extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final LivingEntity entity, final AvatarRenderState state, final float partialTicks) {
        extractRenderState((AvatarRenderer<AvatarlikeEntity>) ((Avatar) entity), state, partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ boolean isEntityUpsideDown(final LivingEntity mob) {
        return isEntityUpsideDown((AvatarRenderer<AvatarlikeEntity>) ((Avatar) mob));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public /* bridge */ /* synthetic */ boolean shouldShowName(final LivingEntity entity, final double distanceToCameraSq) {
        return shouldShowName((AvatarRenderer<AvatarlikeEntity>) ((Avatar) entity), distanceToCameraSq);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((AvatarRenderer<AvatarlikeEntity>) ((Avatar) entity), (AvatarRenderState) state, partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer, net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ boolean shouldShowName(final Entity entity, final double distanceToCameraSq) {
        return shouldShowName((AvatarRenderer<AvatarlikeEntity>) ((Avatar) entity), distanceToCameraSq);
    }

    public AvatarRenderer(final EntityRendererProvider.Context context, final boolean slimSteve) {
        super(context, new PlayerModel(context.bakeLayer(slimSteve ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slimSteve), 0.5f);
        addLayer(new HumanoidArmorLayer(this, ArmorModelSet.bake(slimSteve ? ModelLayers.PLAYER_SLIM_ARMOR : ModelLayers.PLAYER_ARMOR, context.getModelSet(), part -> {
            return new PlayerModel(part, slimSteve);
        }), context.getEquipmentRenderer()));
        addLayer(new PlayerItemInHandLayer(this));
        addLayer(new ArrowLayer(this, context));
        addLayer(new Deadmau5EarsLayer(this, context.getModelSet()));
        addLayer(new CapeLayer(this, context.getModelSet(), context.getEquipmentAssets()));
        addLayer(new CustomHeadLayer(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        addLayer(new WingsLayer(this, context.getModelSet(), context.getEquipmentRenderer()));
        addLayer(new ParrotOnShoulderLayer(this, context.getModelSet()));
        addLayer(new SpinAttackEffectLayer(this, context.getModelSet()));
        addLayer(new BeeStingerLayer(this, context));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public boolean shouldRenderLayers(final AvatarRenderState state) {
        return !state.isSpectator;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public Vec3 getRenderOffset(final AvatarRenderState state) {
        Vec3 offset = super.getRenderOffset((AvatarRenderer<AvatarlikeEntity>) state);
        if (state.isCrouching) {
            return offset.add(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, (state.scale * (-2.0f)) / 16.0d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
        }
        return offset;
    }

    private static HumanoidModel.ArmPose getArmPose(final Avatar avatar, final HumanoidArm arm) {
        ItemStack mainHandItem = avatar.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHandItem = avatar.getItemInHand(InteractionHand.OFF_HAND);
        HumanoidModel.ArmPose mainHandPose = getArmPose(avatar, mainHandItem, InteractionHand.MAIN_HAND);
        HumanoidModel.ArmPose offHandPose = getArmPose(avatar, offHandItem, InteractionHand.OFF_HAND);
        if (mainHandPose.isTwoHanded()) {
            offHandPose = offHandItem.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        }
        if (avatar.getMainArm() == arm) {
            return mainHandPose;
        }
        return offHandPose;
    }

    private static HumanoidModel.ArmPose getArmPose(final Avatar avatar, final ItemStack itemInHand, final InteractionHand hand) {
        if (itemInHand.isEmpty()) {
            return HumanoidModel.ArmPose.EMPTY;
        }
        if (!avatar.isSwinging() && itemInHand.is((ItemStack) Items.CROSSBOW) && CrossbowItem.isCharged(itemInHand)) {
            return HumanoidModel.ArmPose.CROSSBOW_HOLD;
        }
        if (avatar.getUsedItemHand() == hand && avatar.getUseItemRemainingTicks() > 0) {
            ItemUseAnimation anim = itemInHand.getUseAnimation();
            if (anim == ItemUseAnimation.BLOCK) {
                return HumanoidModel.ArmPose.BLOCK;
            }
            if (anim == ItemUseAnimation.BOW) {
                return HumanoidModel.ArmPose.BOW_AND_ARROW;
            }
            if (anim == ItemUseAnimation.TRIDENT) {
                return HumanoidModel.ArmPose.THROW_TRIDENT;
            }
            if (anim == ItemUseAnimation.CROSSBOW) {
                return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
            }
            if (anim == ItemUseAnimation.SPYGLASS) {
                return HumanoidModel.ArmPose.SPYGLASS;
            }
            if (anim == ItemUseAnimation.TOOT_HORN) {
                return HumanoidModel.ArmPose.TOOT_HORN;
            }
            if (anim == ItemUseAnimation.BRUSH) {
                return HumanoidModel.ArmPose.BRUSH;
            }
            if (anim == ItemUseAnimation.SPEAR) {
                return HumanoidModel.ArmPose.SPEAR;
            }
        }
        if (HumanoidMobRenderer.usesSpearPose(itemInHand, hand.asArm(avatar.getMainArm()), avatar)) {
            return HumanoidModel.ArmPose.SPEAR;
        }
        return HumanoidModel.ArmPose.ITEM;
    }

    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public Identifier getTextureLocation(final AvatarRenderState state) {
        return state.skin.body().texturePath();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void scale(final AvatarRenderState state, final PoseStack poseStack) {
        poseStack.scale(0.9375f, 0.9375f, 0.9375f);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submitNameDisplay(final AvatarRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        poseStack.pushPose();
        int offset = state.showExtraEars ? -10 : 0;
        submitNameDisplay(state, poseStack, submitNodeCollector, camera, offset);
        poseStack.popPose();
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public AvatarRenderState createRenderState() {
        return new AvatarRenderState();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void extractRenderState(final AvatarlikeEntity entity, final AvatarRenderState state, final float partialTicks) {
        super.extractRenderState((AvatarRenderer<AvatarlikeEntity>) entity, (AvatarlikeEntity) state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
        state.leftArmPose = getArmPose(entity, HumanoidArm.LEFT);
        state.rightArmPose = getArmPose(entity, HumanoidArm.RIGHT);
        state.skin = entity.getSkin();
        state.arrowCount = entity.getArrowCount();
        state.stingerCount = entity.getStingerCount();
        state.isSpectator = entity.isSpectator();
        state.showHat = entity.isModelPartShown(PlayerModelPart.HAT);
        state.showJacket = entity.isModelPartShown(PlayerModelPart.JACKET);
        state.showLeftPants = entity.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
        state.showRightPants = entity.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
        state.showLeftSleeve = entity.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
        state.showRightSleeve = entity.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
        state.showCape = entity.isModelPartShown(PlayerModelPart.CAPE);
        extractFlightData(entity, state, partialTicks);
        extractCapeState(entity, state, partialTicks);
        state.parrotOnLeftShoulder = entity.getParrotVariantOnShoulder(true);
        state.parrotOnRightShoulder = entity.getParrotVariantOnShoulder(false);
        state.id = entity.getId();
        state.showExtraEars = entity.showExtraEars();
        state.heldOnHead.clear();
        if (state.isUsingItem) {
            ItemStack useItem = entity.getItemInHand(state.useItemHand);
            if (useItem.is((ItemStack) Items.SPYGLASS)) {
                this.itemModelResolver.updateForLiving(state.heldOnHead, useItem, ItemDisplayContext.HEAD, entity);
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected boolean shouldShowName(final AvatarlikeEntity entity, final double distanceToCameraSq) {
        return super.shouldShowName((AvatarRenderer<AvatarlikeEntity>) entity, distanceToCameraSq) && (entity.shouldShowName() || (entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity));
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void extractFlightData(final AvatarlikeEntity entity, final AvatarRenderState state, final float partialTicks) {
        state.fallFlyingTimeInTicks = entity.getFallFlyingTicks() + partialTicks;
        Vec3 lookAngle = entity.getViewVector(partialTicks);
        Vec3 movement = entity.avatarState().deltaMovementOnPreviousTick().lerp(entity.getDeltaMovement(), partialTicks);
        if (movement.horizontalDistanceSqr() > 9.999999747378752E-6d && lookAngle.horizontalDistanceSqr() > 9.999999747378752E-6d) {
            state.shouldApplyFlyingYRot = true;
            double dot = movement.horizontal().normalize().dot(lookAngle.horizontal().normalize());
            double sign = (movement.x * lookAngle.z) - (movement.z * lookAngle.x);
            state.flyingYRot = (float) (Math.signum(sign) * Math.acos(Math.min(1.0d, Math.abs(dot))));
            return;
        }
        state.shouldApplyFlyingYRot = false;
        state.flyingYRot = 0.0f;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void extractCapeState(final AvatarlikeEntity entity, final AvatarRenderState state, final float partialTicks) {
        ClientAvatarState clientState = entity.avatarState();
        double deltaX = clientState.getInterpolatedCloakX(partialTicks) - Mth.lerp(partialTicks, entity.xo, entity.getX());
        double deltaY = clientState.getInterpolatedCloakY(partialTicks) - Mth.lerp(partialTicks, entity.yo, entity.getY());
        double deltaZ = clientState.getInterpolatedCloakZ(partialTicks) - Mth.lerp(partialTicks, entity.zo, entity.getZ());
        float yBodyRot = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        double forwardX = Mth.sin(yBodyRot * 0.017453292f);
        double forwardZ = -Mth.cos(yBodyRot * 0.017453292f);
        state.capeFlap = ((float) deltaY) * 10.0f;
        state.capeFlap = Math.clamp(state.capeFlap, -6.0f, 32.0f);
        state.capeLean = ((float) ((deltaX * forwardX) + (deltaZ * forwardZ))) * 100.0f;
        state.capeLean *= 1.0f - state.fallFlyingScale();
        state.capeLean = Math.clamp(state.capeLean, 0.0f, 150.0f);
        state.capeLean2 = ((float) ((deltaX * forwardZ) - (deltaZ * forwardX))) * 100.0f;
        state.capeLean2 = Math.clamp(state.capeLean2, -20.0f, 20.0f);
        float pow = clientState.getInterpolatedBob(partialTicks);
        float walkDistance = clientState.getInterpolatedWalkDistance(partialTicks);
        state.capeFlap += Mth.sin(walkDistance * 6.0f) * 32.0f * pow;
    }

    public void submitRightHand(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final Identifier skinTexture, final boolean hasSleeve) {
        submitHand(poseStack, submitNodeCollector, lightCoords, skinTexture, ((PlayerModel) this.model).rightArm, hasSleeve);
    }

    public void submitLeftHand(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final Identifier skinTexture, final boolean hasSleeve) {
        submitHand(poseStack, submitNodeCollector, lightCoords, skinTexture, ((PlayerModel) this.model).leftArm, hasSleeve);
    }

    private void submitHand(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final Identifier skinTexture, final ModelPart arm, final boolean hasSleeve) {
        PlayerModel model = getModel();
        arm.resetPose();
        arm.visible = true;
        model.leftSleeve.visible = hasSleeve;
        model.rightSleeve.visible = hasSleeve;
        model.leftArm.zRot = -0.1f;
        model.rightArm.zRot = 0.1f;
        submitNodeCollector.submitModelPart(arm, poseStack, RenderTypes.entityTranslucent(skinTexture), lightCoords, OverlayTexture.NO_OVERLAY, null);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.renderer.entity.LivingEntityRenderer
    public void setupRotations(final AvatarRenderState state, final PoseStack poseStack, final float bodyRot, final float entityScale) {
        float swimAmount = state.swimAmount;
        float xRot = state.xRot;
        if (state.isFallFlying) {
            super.setupRotations((AvatarRenderer<AvatarlikeEntity>) state, poseStack, bodyRot, entityScale);
            float scale = state.fallFlyingScale();
            if (!state.isAutoSpinAttack) {
                poseStack.rotateDegrees(Axis.XP, scale * ((-90.0f) - xRot));
            }
            if (state.shouldApplyFlyingYRot) {
                poseStack.rotate(Axis.YP, state.flyingYRot);
            }
        } else if (swimAmount > 0.0f) {
            super.setupRotations((AvatarRenderer<AvatarlikeEntity>) state, poseStack, bodyRot, entityScale);
            float targetXRot = state.isInWater ? (-90.0f) - xRot : -90.0f;
            float xAngle = Mth.lerp(swimAmount, 0.0f, targetXRot);
            poseStack.rotateDegrees(Axis.XP, xAngle);
            if (state.isVisuallySwimming) {
                poseStack.translate(0.0f, -1.0f, 0.3f);
            }
        } else {
            super.setupRotations((AvatarRenderer<AvatarlikeEntity>) state, poseStack, bodyRot, entityScale);
        }
    }

    public boolean isEntityUpsideDown(final AvatarlikeEntity mob) {
        if (mob.isModelPartShown(PlayerModelPart.CAPE)) {
            if (mob instanceof Player) {
                Player player = (Player) mob;
                return isPlayerUpsideDown(player);
            }
            return super.isEntityUpsideDown((AvatarRenderer<AvatarlikeEntity>) mob);
        }
        return false;
    }

    public static boolean isPlayerUpsideDown(final Player player) {
        return isUpsideDownName(player.getGameProfile().name());
    }
}
