package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.Team;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/LivingEntityRenderer.class */
public abstract class LivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends EntityRenderer<T, S> implements RenderLayerParent<S, M> {
    private static final float EYE_BED_OFFSET = 0.1f;
    protected M model;
    protected final ItemModelResolver itemModelResolver;
    protected final List<RenderLayer<S, M>> layers;

    public abstract Identifier getTextureLocation(final S state);

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ void extractNameTags(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractNameTags((LivingEntityRenderer<T, S, M>) ((LivingEntity) entity), (LivingEntity) ((LivingEntityRenderState) state), partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final EntityRenderState state, final float partialTicks) {
        extractRenderState((LivingEntityRenderer<T, S, M>) ((LivingEntity) entity), (LivingEntity) ((LivingEntityRenderState) state), partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ float getShadowRadius(final EntityRenderState state) {
        return getShadowRadius((LivingEntityRenderer<T, S, M>) ((LivingEntityRenderState) state));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ boolean shouldShowName(final Entity entity, final double distanceToCameraSq) {
        return shouldShowName((LivingEntityRenderer<T, S, M>) ((LivingEntity) entity), distanceToCameraSq);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void submit(final EntityRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        submit((LivingEntityRenderer<T, S, M>) ((LivingEntityRenderState) state), poseStack, submitNodeCollector, camera);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ AABB getBoundingBoxForCulling(final Entity entity, final float partialTicks) {
        return getBoundingBoxForCulling((LivingEntityRenderer<T, S, M>) ((LivingEntity) entity), partialTicks);
    }

    public LivingEntityRenderer(final EntityRendererProvider.Context context, final M model, final float shadow) {
        super(context);
        this.layers = new ArrayList();
        this.itemModelResolver = context.getItemModelResolver();
        this.model = model;
        this.shadowRadius = shadow;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final boolean addLayer(final RenderLayer<S, M> layer) {
        return this.layers.add(layer);
    }

    @Override // net.minecraft.client.renderer.entity.RenderLayerParent
    public M getModel() {
        return this.model;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AABB getBoundingBoxForCulling(final T entity, final float partialTicks) {
        AABB aabb = super.getBoundingBoxForCulling((LivingEntityRenderer<T, S, M>) entity, partialTicks);
        if (entity.getItemBySlot(EquipmentSlot.HEAD).is((ItemStack) Items.DRAGON_HEAD)) {
            return aabb.inflate(0.5d, 0.5d, 0.5d);
        }
        return aabb;
    }

    public void submit(final S state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        Direction bedOrientation;
        poseStack.pushPose();
        if (state.hasPose(Pose.SLEEPING) && (bedOrientation = state.bedOrientation) != null) {
            float headOffset = state.eyeHeight - 0.1f;
            poseStack.translate((-bedOrientation.getStepX()) * headOffset, 0.0f, (-bedOrientation.getStepZ()) * headOffset);
        }
        float scale = state.scale;
        poseStack.scale(scale, scale, scale);
        setupRotations(state, poseStack, state.bodyRot, scale);
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        scale(state, poseStack);
        poseStack.translate(0.0f, -1.501f, 0.0f);
        boolean isBodyVisible = isBodyVisible(state);
        boolean forceTransparent = (isBodyVisible || state.isInvisibleToPlayer) ? false : true;
        RenderType renderType = getRenderType(state, isBodyVisible, forceTransparent, state.appearsGlowing());
        if (renderType != null) {
            int overlayCoords = getOverlayCoords(state, getWhiteOverlayProgress(state));
            int baseColor = forceTransparent ? 654311423 : -1;
            int tintedColor = ARGB.multiply(baseColor, getModelTint(state));
            submitNodeCollector.submitModel((Model<? super M>) this.model, (M) state, poseStack, renderType, state.lightCoords, overlayCoords, tintedColor, (UvMapping) null, state.outlineColor);
        }
        if (shouldRenderLayers(state) && !this.layers.isEmpty()) {
            this.model.setupAnim(state);
            for (RenderLayer<S, M> layer : this.layers) {
                layer.submit(poseStack, submitNodeCollector, state.lightCoords, state, state.yRot, state.xRot);
            }
        }
        poseStack.popPose();
        super.submit((LivingEntityRenderer<T, S, M>) state, poseStack, submitNodeCollector, camera);
    }

    protected boolean shouldRenderLayers(final S state) {
        return true;
    }

    protected int getModelTint(final S state) {
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public RenderType getRenderType(final S state, final boolean isBodyVisible, final boolean forceTransparent, final boolean appearGlowing) {
        Identifier texture = getTextureLocation(state);
        if (forceTransparent) {
            return RenderTypes.entityTranslucentCull(texture);
        }
        if (isBodyVisible) {
            return this.model.renderType(texture);
        }
        if (appearGlowing) {
            return RenderTypes.outline(texture);
        }
        return null;
    }

    public static int getOverlayCoords(final LivingEntityRenderState state, final float whiteOverlayProgress) {
        return OverlayTexture.pack(OverlayTexture.u(whiteOverlayProgress), OverlayTexture.v(state.hasRedOverlay));
    }

    protected boolean isBodyVisible(final S state) {
        return !state.isInvisible;
    }

    private static float sleepDirectionToRotation(final Direction direction) {
        switch (direction) {
            case SOUTH:
                return 90.0f;
            case WEST:
                return 0.0f;
            case NORTH:
                return 270.0f;
            case EAST:
                return 180.0f;
            default:
                return 0.0f;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isShaking(final S state) {
        return state.isFullyFrozen;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void setupRotations(final S state, final PoseStack poseStack, float bodyRot, final float entityScale) {
        if (isShaking(state)) {
            bodyRot += (float) (Math.cos(Mth.floor(state.ageInTicks) * 3.25f) * 3.141592653589793d * 0.4000000059604645d);
        }
        if (!state.hasPose(Pose.SLEEPING)) {
            poseStack.rotateDegrees(Axis.YP, 180.0f - bodyRot);
        }
        if (state.deathTime > 0.0f) {
            float fall = Mth.sqrt(((state.deathTime - 1.0f) / 20.0f) * 1.6f);
            if (fall > 1.0f) {
                fall = 1.0f;
            }
            poseStack.rotateDegrees(Axis.ZP, fall * getFlipDegrees());
        } else if (state.isAutoSpinAttack) {
            poseStack.rotateDegrees(Axis.XP, (-90.0f) - state.xRot);
            poseStack.rotateDegrees(Axis.YP, state.ageInTicks * (-75.0f));
        } else if (!state.hasPose(Pose.SLEEPING)) {
            if (state.isUpsideDown) {
                poseStack.translate(0.0f, (state.boundingBoxHeight + 0.1f) / entityScale, 0.0f);
                poseStack.rotateDegrees(Axis.ZP, 180.0f);
            }
        } else {
            Direction bedOrientation = state.bedOrientation;
            float angle = bedOrientation != null ? sleepDirectionToRotation(bedOrientation) : bodyRot;
            poseStack.rotateDegrees(Axis.YP, angle);
            poseStack.rotateDegrees(Axis.ZP, getFlipDegrees());
            poseStack.rotateDegrees(Axis.YP, 270.0f);
        }
    }

    protected float getFlipDegrees() {
        return 90.0f;
    }

    protected float getWhiteOverlayProgress(final S state) {
        return 0.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void scale(final S state, final PoseStack poseStack) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean shouldShowName(final T entity, final double distanceToCameraSq) {
        if (entity.isDiscrete() && distanceToCameraSq >= 1024.0d) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        boolean isVisibleToPlayer = !entity.isInvisibleTo(player);
        if (entity != player) {
            Team team = entity.getTeam();
            Team myTeam = player.getTeam();
            if (team != null) {
                Team.Visibility visibility = team.getNameTagVisibility();
                switch (visibility) {
                    case ALWAYS:
                        return isVisibleToPlayer;
                    case NEVER:
                        return false;
                    case HIDE_FOR_OTHER_TEAMS:
                        return myTeam == null ? isVisibleToPlayer : team.isAlliedTo(myTeam) && (team.canSeeFriendlyInvisibles() || isVisibleToPlayer);
                    case HIDE_FOR_OWN_TEAM:
                        return myTeam == null ? isVisibleToPlayer : !team.isAlliedTo(myTeam) && isVisibleToPlayer;
                    default:
                        throw new MatchException((String) null, (Throwable) null);
                }
            }
        }
        return (Minecraft.getInstance().gui.hud.isHidden() || entity == minecraft.getCameraEntity() || !isVisibleToPlayer || entity.isVehicle()) ? false : true;
    }

    public boolean isEntityUpsideDown(final T mob) {
        Component customName = mob.getCustomName();
        return customName != null && isUpsideDownName(customName.getString(11));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static boolean isUpsideDownName(final String name) {
        return "Dinnerbone".equals(name) || "Grumm".equals(name);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getShadowRadius(final S state) {
        return super.getShadowRadius((LivingEntityRenderer<T, S, M>) state) * state.scale;
    }

    /* JADX WARN: Removed duplicated region for block: B:35:0x01be  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x01c8  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void extractRenderState(final T r7, final S r8, final float r9) {
        /*
            Method dump skipped, instructions count: 494
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.renderer.entity.LivingEntityRenderer.extractRenderState(net.minecraft.world.entity.LivingEntity, net.minecraft.client.renderer.entity.state.LivingEntityRenderState, float):void");
    }

    protected void extractNameTags(final T entity, final S state, final float partialTicks) {
        double nameTagDistance = entity.getAttribute(Attributes.NAME_TAG_DISTANCE).getValue();
        double belowNameDistance = entity.getAttribute(Attributes.BELOW_NAME_DISTANCE).getValue();
        super.extractNameTags(entity, state, partialTicks, nameTagDistance, belowNameDistance);
    }

    private static float solveBodyRot(final LivingEntity entity, final float headRot, final float partialTicks) {
        Entity vehicle = entity.getVehicle();
        if (vehicle instanceof LivingEntity) {
            LivingEntity riding = (LivingEntity) vehicle;
            float headDiff = Math.clamp(Mth.wrapDegrees(headRot - Mth.rotLerp(partialTicks, riding.yBodyRotO, riding.yBodyRot)), -85.0f, 85.0f);
            float bodyRot = headRot - headDiff;
            if (Math.abs(headDiff) > 50.0f) {
                bodyRot += headDiff * 0.2f;
            }
            return bodyRot;
        }
        return Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
    }
}
