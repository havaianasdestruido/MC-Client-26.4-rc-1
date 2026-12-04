package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;

/* loaded from: client (1).jar:net/minecraft/client/renderer/entity/ItemFrameRenderer.class */
public class ItemFrameRenderer<T extends ItemFrame> extends EntityRenderer<T, ItemFrameRenderState> {
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
    public static final int GLOW_FRAME_BRIGHTNESS = 5;
    public static final int BRIGHT_MAP_LIGHT_ADJUSTMENT = 30;
    private final BlockModelResolver blockModelResolver;
    private final ItemModelResolver itemModelResolver;
    private final MapRenderer mapRenderer;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ void extractRenderState(final Entity entity, final ItemFrameRenderState state, final float partialTicks) {
        extractRenderState((ItemFrameRenderer<T>) ((ItemFrame) entity), state, partialTicks);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ Component getNameTag(final Entity entity) {
        return getNameTag((ItemFrameRenderer<T>) ((ItemFrame) entity));
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    protected /* bridge */ /* synthetic */ boolean shouldShowName(final Entity entity, final double distanceToCameraSq) {
        return shouldShowName((ItemFrameRenderer<T>) ((ItemFrame) entity), distanceToCameraSq);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Multi-variable type inference failed */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public /* bridge */ /* synthetic */ int getBlockLightLevel(final Entity entity, final BlockPos blockPos) {
        return getBlockLightLevel((ItemFrameRenderer<T>) ((ItemFrame) entity), blockPos);
    }

    public ItemFrameRenderer(final EntityRendererProvider.Context context) {
        super(context);
        this.blockModelResolver = context.getBlockModelResolver();
        this.itemModelResolver = context.getItemModelResolver();
        this.mapRenderer = context.getMapRenderer();
    }

    protected int getBlockLightLevel(final T entity, final BlockPos blockPos) {
        if (entity.is(EntityTypes.GLOW_ITEM_FRAME)) {
            return Math.max(5, super.getBlockLightLevel((ItemFrameRenderer<T>) entity, blockPos));
        }
        return super.getBlockLightLevel((ItemFrameRenderer<T>) entity, blockPos);
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public void submit(final ItemFrameRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
        float xRot;
        float yRot;
        super.submit((ItemFrameRenderer<T>) state, poseStack, submitNodeCollector, camera);
        poseStack.pushPose();
        Direction direction = state.direction;
        Vec3 renderOffset = getRenderOffset(state);
        poseStack.translate(-renderOffset.x(), -renderOffset.y(), -renderOffset.z());
        poseStack.translate(direction.getStepX() * 0.46875d, direction.getStepY() * 0.46875d, direction.getStepZ() * 0.46875d);
        if (direction.getAxis().isHorizontal()) {
            xRot = 0.0f;
            yRot = 180.0f - direction.toYRot();
        } else {
            xRot = (-90) * direction.getAxisDirection().getStep();
            yRot = 180.0f;
        }
        poseStack.rotateDegrees(Axis.XP, xRot);
        poseStack.rotateDegrees(Axis.YP, yRot);
        if (!state.frameModel.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(-0.5f, -0.5f, -0.5f);
            state.frameModel.submitWithZOffset(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
        if (state.isInvisible) {
            poseStack.translate(0.0f, 0.0f, 0.5f);
        } else {
            poseStack.translate(0.0f, 0.0f, 0.4375f);
        }
        if (state.mapId != null) {
            int rotation = (state.rotation % 4) * 2;
            poseStack.rotateDegrees(Axis.ZP, (rotation * 360.0f) / 8.0f);
            poseStack.rotateDegrees(Axis.ZP, 180.0f);
            poseStack.scale(0.0078125f, 0.0078125f, 0.0078125f);
            poseStack.translate(-64.0f, -64.0f, 0.0f);
            poseStack.translate(0.0f, 0.0f, -1.0f);
            int lightCoords = getLightCoords(state.isGlowFrame, 15728850, state.lightCoords);
            this.mapRenderer.submit(state.mapRenderState, poseStack, submitNodeCollector, true, lightCoords);
        } else if (!state.item.isEmpty()) {
            poseStack.rotateDegrees(Axis.ZP, (state.rotation * 360.0f) / 8.0f);
            int lightVal = getLightCoords(state.isGlowFrame, LightCoordsUtil.FULL_BRIGHT, state.lightCoords);
            poseStack.scale(0.5f, 0.5f, 0.5f);
            state.item.submit(poseStack, submitNodeCollector, lightVal, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        poseStack.popPose();
    }

    private int getLightCoords(final boolean isGlowFrame, final int glowLightCoords, final int originalLightCoords) {
        return isGlowFrame ? glowLightCoords : originalLightCoords;
    }

    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public Vec3 getRenderOffset(final ItemFrameRenderState state) {
        return new Vec3(state.direction.getStepX() * 0.3f, -0.25d, state.direction.getStepZ() * 0.3f);
    }

    protected boolean shouldShowName(final T entity, final double distanceToCameraSq) {
        return (Minecraft.getInstance().gui.hud.isHidden() || this.entityRenderDispatcher.crosshairPickEntity != entity || entity.getItem().getCustomName() == null) ? false : true;
    }

    protected Component getNameTag(final T entity) {
        return entity.getItem().getHoverName();
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.client.renderer.entity.EntityRenderer
    public ItemFrameRenderState createRenderState() {
        return new ItemFrameRenderState();
    }

    public void extractRenderState(final T entity, final ItemFrameRenderState state, final float partialTicks) {
        MapId framedMapId;
        MapItemSavedData mapData;
        super.extractRenderState((ItemFrameRenderer<T>) entity, (T) state, partialTicks);
        state.direction = entity.getDirection();
        ItemStack itemStack = entity.getItem();
        this.itemModelResolver.updateForNonLiving(state.item, itemStack, ItemDisplayContext.FIXED, entity);
        state.rotation = entity.getRotation();
        state.isGlowFrame = entity.is(EntityTypes.GLOW_ITEM_FRAME);
        state.mapId = null;
        if (!itemStack.isEmpty() && (framedMapId = entity.getFramedMapId(itemStack)) != null && (mapData = entity.level().getMapData(framedMapId)) != null) {
            this.mapRenderer.extractRenderState(framedMapId, mapData, state.mapRenderState);
            state.mapId = framedMapId;
        }
        if (!state.isInvisible) {
            this.blockModelResolver.updateForItemFrame(state.frameModel, state.isGlowFrame, state.mapId != null);
        } else {
            state.frameModel.clear();
        }
    }
}
