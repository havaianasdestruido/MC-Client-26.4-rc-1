package net.minecraft.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwingAnimationType;

/* loaded from: client (1).jar:net/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer.class */
public class FirstPersonHandsAndItemsRenderer {
    private static final RenderType MAP_BACKGROUND = RenderTypes.text(Identifier.withDefaultNamespace("textures/map/map_background.png"));
    private static final RenderType MAP_BACKGROUND_CHECKERBOARD = RenderTypes.text(Identifier.withDefaultNamespace("textures/map/map_background_checkerboard.png"));
    private static final float ITEM_SWING_X_POS_SCALE = -0.4f;
    private static final float ITEM_SWING_Y_POS_SCALE = 0.2f;
    private static final float ITEM_SWING_Z_POS_SCALE = -0.2f;
    private static final float ITEM_HEIGHT_SCALE = -0.6f;
    private static final float ITEM_POS_X = 0.56f;
    private static final float ITEM_POS_Y = -0.52f;
    private static final float ITEM_POS_Z = -0.72f;
    private static final float ITEM_PRESWING_ROT_Y = 45.0f;
    private static final float ITEM_SWING_X_ROT_AMOUNT = -80.0f;
    private static final float ITEM_SWING_Y_ROT_AMOUNT = -20.0f;
    private static final float ITEM_SWING_Z_ROT_AMOUNT = -20.0f;
    private static final float EAT_JIGGLE_X_ROT_AMOUNT = 10.0f;
    private static final float EAT_JIGGLE_Y_ROT_AMOUNT = 90.0f;
    private static final float EAT_JIGGLE_Z_ROT_AMOUNT = 30.0f;
    private static final float EAT_JIGGLE_X_POS_SCALE = 0.6f;
    private static final float EAT_JIGGLE_Y_POS_SCALE = -0.5f;
    private static final float EAT_JIGGLE_Z_POS_SCALE = 0.0f;
    private static final double EAT_JIGGLE_EXPONENT = 27.0d;
    private static final float EAT_EXTRA_JIGGLE_CUTOFF = 0.8f;
    private static final float EAT_EXTRA_JIGGLE_SCALE = 0.1f;
    private static final float ARM_SWING_X_POS_SCALE = -0.3f;
    private static final float ARM_SWING_Y_POS_SCALE = 0.4f;
    private static final float ARM_SWING_Z_POS_SCALE = -0.4f;
    private static final float ARM_SWING_Y_ROT_AMOUNT = 70.0f;
    private static final float ARM_SWING_Z_ROT_AMOUNT = -20.0f;
    private static final float ARM_HEIGHT_SCALE = -0.6f;
    private static final float ARM_POS_SCALE = 0.8f;
    private static final float ARM_POS_X = 0.8f;
    private static final float ARM_POS_Y = -0.75f;
    private static final float ARM_POS_Z = -0.9f;
    private static final float ARM_PRESWING_ROT_Y = 45.0f;
    private static final float ARM_PREROTATION_X_OFFSET = -1.0f;
    private static final float ARM_PREROTATION_Y_OFFSET = 3.6f;
    private static final float ARM_PREROTATION_Z_OFFSET = 3.5f;
    private static final float ARM_POSTROTATION_X_OFFSET = 5.6f;
    private static final int ARM_ROT_X = 200;
    private static final int ARM_ROT_Y = -135;
    private static final int ARM_ROT_Z = 120;
    private static final float MAP_SWING_X_POS_SCALE = -0.4f;
    private static final float MAP_SWING_Z_POS_SCALE = -0.2f;
    private static final float MAP_HANDS_POS_X = 0.0f;
    private static final float MAP_HANDS_POS_Y = 0.04f;
    private static final float MAP_HANDS_POS_Z = -0.72f;
    private static final float MAP_HANDS_HEIGHT_SCALE = -1.2f;
    private static final float MAP_HANDS_TILT_SCALE = -0.5f;
    private static final float MAP_PLAYER_PITCH_SCALE = 45.0f;
    private static final float MAP_HANDS_Z_ROT_AMOUNT = -85.0f;
    private static final float MAPHAND_X_ROT_AMOUNT = 45.0f;
    private static final float MAPHAND_Y_ROT_AMOUNT = 92.0f;
    private static final float MAPHAND_Z_ROT_AMOUNT = -41.0f;
    private static final float MAP_HAND_X_POS = 0.3f;
    private static final float MAP_HAND_Y_POS = -1.1f;
    private static final float MAP_HAND_Z_POS = 0.45f;
    private static final float MAP_SWING_X_ROT_AMOUNT = 20.0f;
    private static final float MAP_PRE_ROT_SCALE = 0.38f;
    private static final float MAP_GLOBAL_X_POS = -0.5f;
    private static final float MAP_GLOBAL_Y_POS = -0.5f;
    private static final float MAP_GLOBAL_Z_POS = 0.0f;
    private static final float MAP_FINAL_SCALE = 0.0078125f;
    private static final int MAP_BORDER = 7;
    private static final int MAP_HEIGHT = 128;
    private static final int MAP_WIDTH = 128;
    private static final float BOW_CHARGE_X_POS_SCALE = 0.0f;
    private static final float BOW_CHARGE_Y_POS_SCALE = 0.0f;
    private static final float BOW_CHARGE_Z_POS_SCALE = 0.04f;
    private static final float BOW_CHARGE_SHAKE_X_SCALE = 0.0f;
    private static final float BOW_CHARGE_SHAKE_Y_SCALE = 0.004f;
    private static final float BOW_CHARGE_SHAKE_Z_SCALE = 0.0f;
    private static final float BOW_CHARGE_Z_SCALE = 0.2f;
    private static final float BOW_MIN_SHAKE_CHARGE = 0.1f;
    private final Minecraft minecraft;

    public FirstPersonHandsAndItemsRenderer(final Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    private float calculateMapTilt(final float xRot) {
        float tilt = (1.0f - (xRot / 45.0f)) + 0.1f;
        return ((-Mth.cos(Math.clamp(tilt, 0.0f, 1.0f) * 3.1415927f)) * 0.5f) + 0.5f;
    }

    private void submitPlayerHand(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final HumanoidArm arm, final PlayerRenderState playerState) {
        AvatarRenderState avatarRenderState = playerState.avatarRenderState;
        if (avatarRenderState == null) {
            return;
        }
        AvatarRenderer<?> avatarRenderer = this.minecraft.getEntityRenderDispatcher().getRenderer(avatarRenderState);
        Identifier skinTexture = avatarRenderState.skin.body().texturePath();
        if (arm == HumanoidArm.RIGHT) {
            avatarRenderer.submitRightHand(poseStack, submitNodeCollector, lightCoords, skinTexture, avatarRenderState.showRightSleeve);
        } else {
            avatarRenderer.submitLeftHand(poseStack, submitNodeCollector, lightCoords, skinTexture, avatarRenderState.showLeftSleeve);
        }
    }

    private void submitMapHand(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final HumanoidArm arm, final PlayerRenderState playerState) {
        poseStack.pushPose();
        float invert = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        poseStack.rotateDegrees(Axis.YP, MAPHAND_Y_ROT_AMOUNT);
        poseStack.rotateDegrees(Axis.XP, 45.0f);
        poseStack.rotateDegrees(Axis.ZP, invert * MAPHAND_Z_ROT_AMOUNT);
        poseStack.translate(invert * 0.3f, MAP_HAND_Y_POS, MAP_HAND_Z_POS);
        submitPlayerHand(poseStack, submitNodeCollector, lightCoords, arm, playerState);
        poseStack.popPose();
    }

    private void submitOneHandedMap(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final float inverseArmHeight, final InteractionHand hand, final HumanoidArm arm, final float attackValue, final PlayerRenderState playerState, final FirstPersonHandsAndItemsRenderState state) {
        float invert = arm == HumanoidArm.RIGHT ? 1.0f : -1.0f;
        poseStack.translate(invert * 0.125f, -0.125f, 0.0f);
        AvatarRenderState avatarRenderState = playerState.avatarRenderState;
        if (avatarRenderState == null) {
            return;
        }
        if (!avatarRenderState.isInvisible) {
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.ZP, invert * 10.0f);
            submitPlayerArm(poseStack, submitNodeCollector, lightCoords, inverseArmHeight, attackValue, hand, arm, playerState);
            poseStack.popPose();
        }
        poseStack.pushPose();
        poseStack.translate(invert * 0.51f, (-0.08f) + (inverseArmHeight * MAP_HANDS_HEIGHT_SCALE), ARM_POS_Y);
        LivingEntity.SwingDescription currentSwing = avatarRenderState.currentSwing;
        if (currentSwing != null && currentSwing.hand() == hand) {
            switch (currentSwing.animation().type()) {
                case WHACK:
                    float sqrtAttackValue = Mth.sqrt(attackValue);
                    float xSwing = Mth.sin(sqrtAttackValue * 3.1415927f);
                    float xSwingPosition = (-0.5f) * xSwing;
                    float ySwingPosition = 0.4f * Mth.sin(sqrtAttackValue * 6.2831855f);
                    float zSwingPosition = (-0.3f) * Mth.sin(attackValue * 3.1415927f);
                    poseStack.translate(invert * xSwingPosition, ySwingPosition - (0.3f * xSwing), zSwingPosition);
                    poseStack.rotateDegrees(Axis.XP, xSwing * (-45.0f));
                    poseStack.rotateDegrees(Axis.YP, invert * xSwing * (-30.0f));
                    break;
                case STAB:
                    SpearAnimations.firstPersonAttack(attackValue, poseStack, (int) invert, -0.3d, true);
                    break;
            }
        }
        submitMap(poseStack, submitNodeCollector, lightCoords, arm == avatarRenderState.mainArm, state);
        poseStack.popPose();
    }

    private void submitTwoHandedMap(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final float xRot, final float inverseArmHeight, final float attackValue, final PlayerRenderState playerState, final FirstPersonHandsAndItemsRenderState state) {
        boolean hasSwung;
        boolean z;
        float sqrtAttackValue = Mth.sqrt(attackValue);
        LivingEntity.SwingDescription currentSwing = playerState.avatarRenderState.currentSwing;
        if (currentSwing != null) {
            SwingAnimationType type = currentSwing.animation().type();
            switch (type) {
                case WHACK:
                    float ySwingPosition = (-0.2f) * Mth.sin(attackValue * 3.1415927f);
                    float zSwingPosition = (-0.4f) * Mth.sin(sqrtAttackValue * 3.1415927f);
                    poseStack.translate(0.0f, (-ySwingPosition) / 2.0f, zSwingPosition);
                    z = true;
                    break;
                case STAB:
                    SpearAnimations.firstPersonAttack(attackValue, poseStack, 1, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, false);
                    z = true;
                    break;
                case NONE:
                    z = false;
                    break;
                default:
                    throw new MatchException((String) null, (Throwable) null);
            }
            hasSwung = z;
        } else {
            hasSwung = false;
        }
        applyTwoHandedMapTilt(poseStack, xRot, inverseArmHeight);
        AvatarRenderState avatarRenderState = playerState.avatarRenderState;
        if (avatarRenderState == null) {
            return;
        }
        if (!avatarRenderState.isInvisible) {
            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.YP, EAT_JIGGLE_Y_ROT_AMOUNT);
            submitMapHand(poseStack, submitNodeCollector, lightCoords, HumanoidArm.RIGHT, playerState);
            submitMapHand(poseStack, submitNodeCollector, lightCoords, HumanoidArm.LEFT, playerState);
            poseStack.popPose();
        }
        if (hasSwung) {
            float xzSwingRotation = Mth.sin(sqrtAttackValue * 3.1415927f);
            poseStack.rotateDegrees(Axis.XP, xzSwingRotation * 20.0f);
        }
        poseStack.scale(2.0f, 2.0f, 2.0f);
        submitMap(poseStack, submitNodeCollector, lightCoords, true, state);
    }

    private void applyTwoHandedMapTilt(final PoseStack poseStack, final float xRot, final float inverseArmHeight) {
        float mapTilt = calculateMapTilt(xRot);
        poseStack.translate(0.0f, 0.04f + (inverseArmHeight * MAP_HANDS_HEIGHT_SCALE) + (mapTilt * (-0.5f)), -0.72f);
        poseStack.rotateDegrees(Axis.XP, mapTilt * MAP_HANDS_Z_ROT_AMOUNT);
    }

    private void submitMap(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final boolean mainHand, final FirstPersonHandsAndItemsRenderState state) {
        poseStack.rotateDegrees(Axis.YP, 180.0f);
        poseStack.rotateDegrees(Axis.ZP, 180.0f);
        poseStack.scale(MAP_PRE_ROT_SCALE, MAP_PRE_ROT_SCALE, MAP_PRE_ROT_SCALE);
        poseStack.translate(-0.5f, -0.5f, 0.0f);
        poseStack.scale(0.0078125f, 0.0078125f, 0.0078125f);
        boolean hasMapData = mainHand ? state.hasMainHandMapData : state.hasOffHandMapData;
        MapRenderState mapRenderState = mainHand ? state.mainHandMapRenderState : state.offHandMapRenderState;
        RenderType renderType = hasMapData ? MAP_BACKGROUND_CHECKERBOARD : MAP_BACKGROUND;
        submitNodeCollector.submitCustomGeometry(poseStack, renderType, pose, buffer -> {
            buffer.addVertex(pose, -7.0f, 135.0f, 0.0f).setColor(-1).setUv(0.0f, 1.0f).setLight(lightCoords);
            buffer.addVertex(pose, 135.0f, 135.0f, 0.0f).setColor(-1).setUv(1.0f, 1.0f).setLight(lightCoords);
            buffer.addVertex(pose, 135.0f, -7.0f, 0.0f).setColor(-1).setUv(1.0f, 0.0f).setLight(lightCoords);
            buffer.addVertex(pose, -7.0f, -7.0f, 0.0f).setColor(-1).setUv(0.0f, 0.0f).setLight(lightCoords);
        });
        if (hasMapData) {
            this.minecraft.getMapRenderer().submit(mapRenderState, poseStack, submitNodeCollector, false, lightCoords);
        }
    }

    private void submitPlayerArm(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final float inverseArmHeight, final float attackValue, final InteractionHand hand, final HumanoidArm arm, final PlayerRenderState playerState) {
        boolean isRightArm = arm != HumanoidArm.LEFT;
        float invert = isRightArm ? 1.0f : -1.0f;
        LivingEntity.SwingDescription currentSwing = playerState.avatarRenderState.currentSwing;
        if (currentSwing != null && currentSwing.hand() == hand) {
            applyArmSwing(poseStack, inverseArmHeight, attackValue, invert, currentSwing.animation().type());
        } else {
            positionArmPreSwing(poseStack, inverseArmHeight, 0.0f, 0.0f, invert);
        }
        poseStack.translate(invert * (-1.0f), ARM_PREROTATION_Y_OFFSET, 3.5f);
        poseStack.rotateDegrees(Axis.ZP, invert * 120.0f);
        poseStack.rotateDegrees(Axis.XP, 200.0f);
        poseStack.rotateDegrees(Axis.YP, invert * (-135.0f));
        poseStack.translate(invert * ARM_POSTROTATION_X_OFFSET, 0.0f, 0.0f);
        submitPlayerHand(poseStack, submitNodeCollector, lightCoords, arm, playerState);
    }

    private void applyArmSwing(final PoseStack poseStack, final float inverseArmHeight, final float attackValue, final float invert, final SwingAnimationType swingAnimationType) {
        switch (swingAnimationType) {
            case WHACK:
                float sqrtAttackValue = Mth.sqrt(attackValue);
                positionArmPreSwing(poseStack, inverseArmHeight, attackValue, sqrtAttackValue, invert);
                float zSwingRotation = Mth.sin(attackValue * attackValue * 3.1415927f);
                float ySwingRotation = Mth.sin(sqrtAttackValue * 3.1415927f);
                poseStack.rotateDegrees(Axis.YP, invert * ySwingRotation * 70.0f);
                poseStack.rotateDegrees(Axis.ZP, invert * zSwingRotation * (-20.0f));
                return;
            case STAB:
                positionArmPreSwing(poseStack, inverseArmHeight, 0.0f, 0.0f, invert);
                SpearAnimations.firstPersonAttack(attackValue, poseStack, (int) invert);
                return;
            case NONE:
                positionArmPreSwing(poseStack, inverseArmHeight, 0.0f, 0.0f, invert);
                return;
            default:
                return;
        }
    }

    private void positionArmPreSwing(final PoseStack poseStack, final float inverseArmHeight, final float attackValue, final float sqrtAttackValue, final float invert) {
        float xSwingPosition = (-0.3f) * Mth.sin(sqrtAttackValue * 3.1415927f);
        float ySwingPosition = 0.4f * Mth.sin(sqrtAttackValue * 6.2831855f);
        float zSwingPosition = (-0.4f) * Mth.sin(attackValue * 3.1415927f);
        poseStack.translate(invert * (xSwingPosition + 0.64000005f), (ySwingPosition - 0.6f) + (inverseArmHeight * (-0.6f)), zSwingPosition - 0.71999997f);
        poseStack.rotateDegrees(Axis.YP, invert * 45.0f);
    }

    private void applyEatTransform(final PoseStack poseStack, final float partialTicks, final HumanoidArm arm, final float useItemRemainingTicks, final int useDuration) {
        float currUsageTime = (useItemRemainingTicks - partialTicks) + 1.0f;
        float scaledUsageTime = currUsageTime / useDuration;
        if (scaledUsageTime < 0.8f) {
            float extraHeightOffset = Mth.abs(Mth.cos((currUsageTime / 4.0f) * 3.1415927f) * 0.1f);
            poseStack.translate(0.0f, extraHeightOffset, 0.0f);
        }
        float eatJiggle = 1.0f - ((float) Math.pow(scaledUsageTime, EAT_JIGGLE_EXPONENT));
        int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(eatJiggle * 0.6f * invert, eatJiggle * (-0.5f), eatJiggle * 0.0f);
        poseStack.rotateDegrees(Axis.YP, invert * eatJiggle * EAT_JIGGLE_Y_ROT_AMOUNT);
        poseStack.rotateDegrees(Axis.XP, eatJiggle * 10.0f);
        poseStack.rotateDegrees(Axis.ZP, invert * eatJiggle * 30.0f);
    }

    private void applyBrushTransform(final PoseStack poseStack, final float partialTicks, final HumanoidArm arm, final float useItemRemainingTicks) {
        float brushAnimationRemainingTicks = useItemRemainingTicks % 10.0f;
        float deltaSinceLastUpdate = (brushAnimationRemainingTicks - partialTicks) + 1.0f;
        float scaledUsageTime = 1.0f - (deltaSinceLastUpdate / 10.0f);
        float currentSwipeAngle = (-15.0f) + (75.0f * Mth.cos(scaledUsageTime * 2.0f * 3.1415927f));
        if (arm != HumanoidArm.RIGHT) {
            poseStack.translate(0.1d, 0.83d, 0.35d);
            poseStack.rotateDegrees(Axis.XP, ITEM_SWING_X_ROT_AMOUNT);
            poseStack.rotateDegrees(Axis.YP, -90.0f);
            poseStack.rotateDegrees(Axis.XP, currentSwipeAngle);
            poseStack.translate(-0.3d, 0.22d, 0.35d);
            return;
        }
        poseStack.translate(-0.25d, 0.22d, 0.35d);
        poseStack.rotateDegrees(Axis.XP, ITEM_SWING_X_ROT_AMOUNT);
        poseStack.rotateDegrees(Axis.YP, EAT_JIGGLE_Y_ROT_AMOUNT);
        poseStack.rotateDegrees(Axis.ZP, 0.0f);
        poseStack.rotateDegrees(Axis.XP, currentSwipeAngle);
    }

    private void applyItemArmAttackTransform(final PoseStack poseStack, final HumanoidArm arm, final float attackValue) {
        int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
        float ySwingRotation = Mth.sin(attackValue * attackValue * 3.1415927f);
        poseStack.rotateDegrees(Axis.YP, invert * (45.0f + (ySwingRotation * (-20.0f))));
        float xzSwingRotation = Mth.sin(Mth.sqrt(attackValue) * 3.1415927f);
        poseStack.rotateDegrees(Axis.ZP, invert * xzSwingRotation * (-20.0f));
        poseStack.rotateDegrees(Axis.XP, xzSwingRotation * ITEM_SWING_X_ROT_AMOUNT);
        poseStack.rotateDegrees(Axis.YP, invert * (-45.0f));
    }

    private void applyItemArmTransform(final PoseStack poseStack, final HumanoidArm arm, final float inverseArmHeight) {
        int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(invert * ITEM_POS_X, ITEM_POS_Y + (inverseArmHeight * (-0.6f)), -0.72f);
    }

    public void submitHandsWithItems(final float partialTicks, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final PlayerRenderState playerState, final FirstPersonHandsAndItemsRenderState state) {
        AvatarRenderState avatarRenderState = playerState.avatarRenderState;
        if (avatarRenderState == null || state.handRenderSelection == null) {
            return;
        }
        float attackValue = avatarRenderState.swingAnimation;
        InteractionHand attackHand = state.attackHand;
        float xRot = avatarRenderState.xRot;
        poseStack.rotateDegrees(Axis.XP, (state.viewXRot - state.xBob) * 0.1f);
        poseStack.rotateDegrees(Axis.YP, (state.viewYRot - state.yBob) * 0.1f);
        if (state.handRenderSelection.renderMainHand) {
            float mainHandAttack = attackHand == InteractionHand.MAIN_HAND ? attackValue : 0.0f;
            float mainhandInverseArmHeight = state.mainHandSwapScale * (1.0f - Mth.lerp(partialTicks, state.oldMainHandHeight, state.mainHandHeight));
            submitArmWithItem(playerState, state, partialTicks, xRot, InteractionHand.MAIN_HAND, mainHandAttack, state.mainHandItem, mainhandInverseArmHeight, poseStack, submitNodeCollector, playerState.avatarRenderState.lightCoords);
        }
        if (state.handRenderSelection.renderOffHand) {
            float offHandAttack = attackHand == InteractionHand.OFF_HAND ? attackValue : 0.0f;
            float offhandInverseArmHeight = state.offHandSwapScale * (1.0f - Mth.lerp(partialTicks, state.oldOffHandHeight, state.offHandHeight));
            submitArmWithItem(playerState, state, partialTicks, xRot, InteractionHand.OFF_HAND, offHandAttack, state.offHandItem, offhandInverseArmHeight, poseStack, submitNodeCollector, playerState.avatarRenderState.lightCoords);
        }
    }

    private void submitArmWithItem(final PlayerRenderState playerState, final FirstPersonHandsAndItemsRenderState state, final float partialTicks, final float xRot, final InteractionHand hand, final float attack, final ItemStack itemStack, final float inverseArmHeight, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords) {
        AvatarRenderState avatarRenderState;
        if (state.isScoping || (avatarRenderState = playerState.avatarRenderState) == null) {
            return;
        }
        boolean isMainHand = hand == InteractionHand.MAIN_HAND;
        HumanoidArm arm = isMainHand ? avatarRenderState.mainArm : avatarRenderState.mainArm.getOpposite();
        int useDuration = isMainHand ? state.mainHandUseDuration : state.offHandUseDuration;
        int chargeDuration = isMainHand ? state.mainHandChargeDuration : state.offHandChargeDuration;
        poseStack.pushPose();
        if (itemStack.isEmpty()) {
            if (isMainHand && !avatarRenderState.isInvisible) {
                submitPlayerArm(poseStack, submitNodeCollector, lightCoords, inverseArmHeight, attack, hand, arm, playerState);
            }
        } else if (itemStack.has(DataComponents.MAP_ID)) {
            if (isMainHand && state.offHandItem.isEmpty()) {
                submitTwoHandedMap(poseStack, submitNodeCollector, lightCoords, xRot, inverseArmHeight, attack, playerState, state);
            } else {
                submitOneHandedMap(poseStack, submitNodeCollector, lightCoords, inverseArmHeight, hand, arm, attack, playerState, state);
            }
        } else if (itemStack.is((ItemStack) Items.CROSSBOW)) {
            applyItemArmTransform(poseStack, arm, inverseArmHeight);
            boolean charged = CrossbowItem.isCharged(itemStack);
            boolean isRightArm = arm == HumanoidArm.RIGHT;
            int invert = isRightArm ? 1 : -1;
            if (avatarRenderState.isUsingItem && state.useItemRemainingTicks > 0 && avatarRenderState.useItemHand == hand && !charged) {
                poseStack.translate(invert * (-0.4785682f), -0.094387f, 0.05731531f);
                poseStack.rotateDegrees(Axis.XP, -11.935f);
                poseStack.rotateDegrees(Axis.YP, invert * 65.3f);
                poseStack.rotateDegrees(Axis.ZP, invert * (-9.785f));
                float timeHeld = useDuration - ((state.useItemRemainingTicks - partialTicks) + 1.0f);
                float power = timeHeld / chargeDuration;
                if (power > 1.0f) {
                    power = 1.0f;
                }
                if (power > 0.1f) {
                    float shakeOffset = Mth.sin((timeHeld - 0.1f) * 1.3f);
                    float shakeIntensity = power - 0.1f;
                    float shake = shakeOffset * shakeIntensity;
                    poseStack.translate(shake * 0.0f, shake * BOW_CHARGE_SHAKE_Y_SCALE, shake * 0.0f);
                }
                poseStack.translate(power * 0.0f, power * 0.0f, power * 0.04f);
                poseStack.scale(1.0f, 1.0f, 1.0f + (power * 0.2f));
                poseStack.rotateDegrees(Axis.YN, invert * 45.0f);
            } else {
                applyItemSwingAnimation(hand, attack, poseStack, avatarRenderState.currentSwing, invert, arm);
                if (charged && attack < 0.001f && isMainHand) {
                    poseStack.translate(invert * (-0.641864f), 0.0f, 0.0f);
                    poseStack.rotateDegrees(Axis.YP, invert * 10.0f);
                }
            }
            (isMainHand ? state.mainHandRenderState : state.offHandRenderState).submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, 0);
        } else {
            boolean isRightArm2 = arm == HumanoidArm.RIGHT;
            int invert2 = isRightArm2 ? 1 : -1;
            if (avatarRenderState.isUsingItem && state.useItemRemainingTicks > 0 && avatarRenderState.useItemHand == hand) {
                ItemUseAnimation useAnimation = itemStack.getUseAnimation();
                if (!useAnimation.hasCustomArmTransform()) {
                    applyItemArmTransform(poseStack, arm, inverseArmHeight);
                }
                switch (useAnimation) {
                    case EAT:
                    case DRINK:
                        applyEatTransform(poseStack, partialTicks, arm, state.useItemRemainingTicks, useDuration);
                        applyItemArmTransform(poseStack, arm, inverseArmHeight);
                        break;
                    case BLOCK:
                        if (!(itemStack.getItem() instanceof ShieldItem)) {
                            poseStack.translate(invert2 * (-0.14142136f), 0.08f, 0.14142136f);
                            poseStack.rotateDegrees(Axis.XP, -102.25f);
                            poseStack.rotateDegrees(Axis.YP, invert2 * 13.365f);
                            poseStack.rotateDegrees(Axis.ZP, invert2 * 78.05f);
                            break;
                        }
                        break;
                    case BOW:
                        poseStack.translate(invert2 * (-0.2785682f), 0.18344387f, 0.15731531f);
                        poseStack.rotateDegrees(Axis.XP, -13.935f);
                        poseStack.rotateDegrees(Axis.YP, invert2 * 35.3f);
                        poseStack.rotateDegrees(Axis.ZP, invert2 * (-9.785f));
                        float timeHeld2 = useDuration - ((state.useItemRemainingTicks - partialTicks) + 1.0f);
                        float power2 = timeHeld2 / 20.0f;
                        float power3 = ((power2 * power2) + (power2 * 2.0f)) / 3.0f;
                        if (power3 > 1.0f) {
                            power3 = 1.0f;
                        }
                        if (power3 > 0.1f) {
                            float shakeOffset2 = Mth.sin((timeHeld2 - 0.1f) * 1.3f);
                            float shakeIntensity2 = power3 - 0.1f;
                            float shake2 = shakeOffset2 * shakeIntensity2;
                            poseStack.translate(shake2 * 0.0f, shake2 * BOW_CHARGE_SHAKE_Y_SCALE, shake2 * 0.0f);
                        }
                        poseStack.translate(power3 * 0.0f, power3 * 0.0f, power3 * 0.04f);
                        poseStack.scale(1.0f, 1.0f, 1.0f + (power3 * 0.2f));
                        poseStack.rotateDegrees(Axis.YN, invert2 * 45.0f);
                        break;
                    case TRIDENT:
                        poseStack.translate(invert2 * (-0.5f), 0.7f, 0.1f);
                        poseStack.rotateDegrees(Axis.XP, -55.0f);
                        poseStack.rotateDegrees(Axis.YP, invert2 * 35.3f);
                        poseStack.rotateDegrees(Axis.ZP, invert2 * (-9.785f));
                        float timeHeld3 = useDuration - ((state.useItemRemainingTicks - partialTicks) + 1.0f);
                        float power4 = timeHeld3 / 10.0f;
                        if (power4 > 1.0f) {
                            power4 = 1.0f;
                        }
                        if (power4 > 0.1f) {
                            float shakeOffset3 = Mth.sin((timeHeld3 - 0.1f) * 1.3f);
                            float shakeIntensity3 = power4 - 0.1f;
                            float shake3 = shakeOffset3 * shakeIntensity3;
                            poseStack.translate(shake3 * 0.0f, shake3 * BOW_CHARGE_SHAKE_Y_SCALE, shake3 * 0.0f);
                        }
                        poseStack.translate(0.0f, 0.0f, power4 * 0.2f);
                        poseStack.scale(1.0f, 1.0f, 1.0f + (power4 * 0.2f));
                        poseStack.rotateDegrees(Axis.YN, invert2 * 45.0f);
                        break;
                    case BRUSH:
                        applyBrushTransform(poseStack, partialTicks, arm, state.useItemRemainingTicks);
                        break;
                    case BUNDLE:
                        swingArmWithItem(attack, poseStack, invert2, arm);
                        break;
                    case SPEAR:
                        poseStack.translate(invert2 * ITEM_POS_X, ITEM_POS_Y, -0.72f);
                        SpearAnimations.firstPersonUse(avatarRenderState.ticksSinceKineticHitFeedback, poseStack, useDuration - ((state.useItemRemainingTicks - partialTicks) + 1.0f), arm, itemStack);
                        break;
                }
            } else if (avatarRenderState.isAutoSpinAttack) {
                applyItemArmTransform(poseStack, arm, inverseArmHeight);
                poseStack.translate(invert2 * (-0.4f), 0.8f, 0.3f);
                poseStack.rotateDegrees(Axis.YP, invert2 * 65.0f);
                poseStack.rotateDegrees(Axis.ZP, invert2 * MAP_HANDS_Z_ROT_AMOUNT);
            } else {
                applyItemArmTransform(poseStack, arm, inverseArmHeight);
                applyItemSwingAnimation(hand, attack, poseStack, avatarRenderState.currentSwing, invert2, arm);
            }
            (isMainHand ? state.mainHandRenderState : state.offHandRenderState).submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }
        poseStack.popPose();
    }

    private void applyItemSwingAnimation(final InteractionHand hand, final float attack, final PoseStack poseStack, final LivingEntity.SwingDescription currentSwing, final int invert, final HumanoidArm arm) {
        if (currentSwing != null && hand == currentSwing.hand()) {
            switch (currentSwing.animation().type()) {
                case WHACK:
                    swingArmWithItem(attack, poseStack, invert, arm);
                    return;
                case STAB:
                    SpearAnimations.firstPersonAttack(attack, poseStack, invert);
                    return;
                case NONE:
                default:
                    return;
            }
        }
    }

    private void swingArmWithItem(final float animation, final PoseStack poseStack, final int invert, final HumanoidArm arm) {
        float xSwingPosition = (-0.4f) * Mth.sin(Mth.sqrt(animation) * 3.1415927f);
        float ySwingPosition = 0.2f * Mth.sin(Mth.sqrt(animation) * 6.2831855f);
        float zSwingPosition = (-0.2f) * Mth.sin(animation * 3.1415927f);
        poseStack.translate(invert * xSwingPosition, ySwingPosition, zSwingPosition);
        applyItemArmAttackTransform(poseStack, arm, animation);
    }
}
